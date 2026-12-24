package com.legacybridge;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

   
                                                                              
                                                                           
                                                                         
   
public final class BridgeRuntime {

    private BridgeRuntime() {
    }

                                                                          
    public static final List<Object> REGISTERED_MODS = new ArrayList<Object>();

                                                           
    public static final List<String[]> REGISTRY_LOG = new ArrayList<String[]>();

    private static final StackWalker CALLERS = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
                                                                             
                                                                              
                                                                           
                                                 
    private static final ThreadLocal<java.util.Deque<LegacyModContainer>> CURRENT = new ThreadLocal<>();

    private static LegacyRegistryBridge registry = new LegacyRegistryBridge();
    private static LegacyTextureBridge textures = new LegacyTextureBridge();

                                                                                   
    public static void bindOwner(ClassLoader legacyClassLoader, LegacyModContainer c) {
        if (legacyClassLoader instanceof LegacyClassLoader loader) loader.bind(c);
    }

                                                                             
    public static void pushOwner(LegacyModContainer c) {
        var owners = CURRENT.get();
        if (owners == null) CURRENT.set(owners = new java.util.ArrayDeque<>());
        owners.push(c);
    }

    public static void popOwner() {
        var owners = CURRENT.get();
        if (owners != null && !owners.isEmpty()) owners.pop();
        if (owners == null || owners.isEmpty()) CURRENT.remove();
    }

                                                                        
                                                                            
                                                            
    public static LegacyModContainer ownerOfClass(String className) {
        if (className == null) return null;
        try {
            return LegacyArchiveCache.ownerOfClass(LegacyBridge.get().getModManager().getLoaded(), className);
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static LegacyModContainer owner(ClassLoader legacyModClassLoader) {
        var owners = CURRENT.get();
        LegacyModContainer cur = owners == null ? null : owners.peek();
        if (cur != null) return LegacyRedPowerCompat.moduleOwner(cur);
        ClassLoader cl = legacyModClassLoader instanceof LegacyClassLoader
                ? legacyModClassLoader : Thread.currentThread().getContextClassLoader();
        if (cl instanceof LegacyClassLoader legacy) {
            LegacyModContainer sole = legacy.soleOwner();
            if (sole != null) return sole;
        }
                                                                           
                                                                         
        return CALLERS.walk(frames -> frames.limit(40)
                .map(StackWalker.StackFrame::getDeclaringClass)
                .filter(c -> c.getClassLoader() instanceof LegacyClassLoader)
                .map(c -> ((LegacyClassLoader) c.getClassLoader()).ownerOf(c.getName()))
                .filter(java.util.Objects::nonNull).findFirst().orElse(null));
    }

    public static LegacyRegistryBridge registry() {
        return registry;
    }

    public static LegacyTextureBridge textures() {
        return textures;
    }

                                                                               

                                                                    
    public static void registerMod(Object mod, ClassLoader loader) {
        for (Object current : REGISTERED_MODS) if (current == mod) return;
        REGISTERED_MODS.add(mod);
        LegacyModContainer c = owner(loader);
        if (c != null) c.baseMods.add(mod);
    }

    static void discardFailed(LegacyModContainer c, String name, Object mod) {
        if (mod != null) {
            REGISTERED_MODS.removeIf(candidate -> candidate == mod);
            c.baseMods.removeIf(candidate -> candidate == mod);
        }
                                                                              
                                                                           
        IN_GAME_HOOKS.removeIf(candidate -> candidate != null && name.equals(candidate.getClass().getName())
                && candidate.getClass().getClassLoader() == c.classLoader);
        com.legacybridge.bridge.LegacyInputBridge.unregister(c.classLoader, name);
    }

                                                                                             
    static java.lang.invoke.MethodHandle findLifecycleMethod(Class<?> c, String name) {
                                                                           
                                                                              
                                                                               
                                                                              
                                                                           
        String alt = Character.isUpperCase(name.charAt(0))
                ? Character.toLowerCase(name.charAt(0)) + name.substring(1)
                : Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (Class<?> k = c; k != null && k != Object.class; k = k.getSuperclass()) {
            if (k == net.minecraft.src.BaseMod.class || k == net.minecraft.src.BaseModMp.class) break;
            for (String n : new String[]{name, alt}) {
                try {
                    java.lang.reflect.Method m = k.getDeclaredMethod(n);
                    if (java.lang.reflect.Modifier.isStatic(m.getModifiers()) || m.getReturnType() != void.class) continue;
                    m.setAccessible(true);
                    return java.lang.invoke.MethodHandles.lookup().unreflect(m);
                } catch (NoSuchMethodException ignored) {
                } catch (IllegalAccessException failed) {
                    throw new IllegalStateException("Legacy lifecycle method not accessible",failed);
                } catch (LinkageError resolution) {
                                                                                  
                                                                                
                                                                                 
                    try(var in=k.getClassLoader().getResourceAsStream(k.getName().replace('.','/')+".class")){
                        if(in==null)throw resolution;
                        var node=new org.objectweb.asm.tree.ClassNode();
                        new org.objectweb.asm.ClassReader(in).accept(node,org.objectweb.asm.ClassReader.SKIP_CODE|org.objectweb.asm.ClassReader.SKIP_DEBUG|org.objectweb.asm.ClassReader.SKIP_FRAMES);
                        if(!node.name.equals(k.getName().replace('.','/')))throw resolution;
                        boolean declared=node.methods.stream().anyMatch(x->x.name.equals(n)&&x.desc.equals("()V")&&(x.access&org.objectweb.asm.Opcodes.ACC_STATIC)==0);
                        if(!declared)continue;
                        return java.lang.invoke.MethodHandles.privateLookupIn(k,java.lang.invoke.MethodHandles.lookup()).findVirtual(k,n,java.lang.invoke.MethodType.methodType(void.class));
                    }catch(java.io.IOException|ReflectiveOperationException failed){resolution.addSuppressed(failed);throw resolution;}
                }
            }
        }
        return null;
    }

    public static void shimAddName(ClassLoader cl, Object instance, String name) {
                                                                                
        LegacyContentRegistry.addName(instance, name);
        registry.addName(owner(cl), instance, name);
    }

                                                   
    public static void shimTrackItem(Object shimItem, int legacyId) {
        LegacyModContainer c = owner(null);
        LegacyContentRegistry.trackItem(c == null ? "unknown" : c.id, shimItem, legacyId);
    }

                                                    
    public static void shimTrackBlock(Object shimBlock, int legacyId) {
        LegacyModContainer c = owner(null);
        LegacyContentRegistry.trackBlock(c == null ? "unknown" : c.id, shimBlock, legacyId);
    }

                                                                             
    public static void shimTrackHookItem(Object hook, int legacyId, int slot) {
        LegacyModContainer c = owner(null);
        LegacyContentRegistry.trackHookItem(c == null ? "unknown" : c.id, hook, legacyId, slot);
    }

                                                                               
    public static void shimTrackHookBlock(Object hook, int legacyId, int id) {
        LegacyModContainer c = owner(null);
        LegacyContentRegistry.trackHookBlock(c == null ? "unknown" : c.id, hook, legacyId, id);
    }

                                                                       
    public static void shimTrackTileEntity(Object te) {
    }

    public static void shimRegisterBlock(ClassLoader cl, Object block) {
        registry.registerBlock(owner(cl), block);
    }

    public static void shimAddRecipe(ClassLoader cl, Object output, Object[] params) {
        registry.addRecipe(owner(cl), output, params);
    }

    public static void shimAddShapelessRecipe(ClassLoader cl, Object output, Object[] params) {
        registry.addShapelessRecipe(owner(cl), output, params);
    }

    public static void shimAddSmelting(ClassLoader cl, int input, Object output) {
        registry.addSmelting(owner(cl), input, output);
    }

    public static void shimAddSmeltingWithDamage(ClassLoader cl, int input, int damage, Object output) {
        registry.addSmeltingWithDamage(owner(cl), input, damage, output);
    }

    public static void shimRegisterTileEntity(ClassLoader cl, Class<?> tileClass, String id) {
        registry.registerTileEntity(owner(cl), tileClass, id);
    }

    public static void shimRegisterEntityID(ClassLoader cl, Class<?> entityClass, String name, int id) {
        LegacyModContainer owner = owner(cl);
        LegacyEntityRegistry.registerEntity(owner == null ? "unknown" : owner.id, entityClass, name, id);
        registry.registerEntityID(owner, entityClass, name, id);
        LegacySpawnOverlay.invalidateFactories();
    }

                                                                      
    public static void shimAddRenderer(ClassLoader cl, Class<?> entityClass, Object render) {
        LegacyEntityRegistry.addRenderer(entityClass, render);
    }

    public static void shimAddSpawn(ClassLoader cl, Class<?> entityClass, int weightedProb,
                                    int min, int max, Object creatureType, Object biomes) {
        registry.addSpawn(owner(cl), entityClass, weightedProb, min, max, creatureType, biomes);
        LegacyEntityRegistry.addSpawn(entityClass, weightedProb, min, max, creatureType, biomes);
        LegacySpawnOverlay.add(entityClass, weightedProb, creatureType, biomes);
    }

    public static void shimRemoveSpawn(ClassLoader cl, Class<?> entityClass, Object creatureType, Object biomes) {
        if (entityClass == null) return;
        LegacySpawnOverlay.remove(entityClass, creatureType, biomes);
        LegacyModContainer container = owner(cl);
        REGISTRY_LOG.add(new String[]{container == null ? "?" : container.id, "spawn-remove", entityClass.getName()});
    }

    public static int shimAddOverride(ClassLoader cl, String file, String texture) {
                                                                                 
        return textures.addOverride(owner(cl), null, file, texture);
    }

                                                                          
    public static void shimAddOverrideAt(ClassLoader cl, String file, String texture, int index) {
        textures.addOverrideAt(owner(cl), null, file, texture, index);
    }

    public static int shimGetUniqueSpriteIndex(ClassLoader cl, String file) {
        return textures.getUniqueSpriteIndex(owner(cl),file);
    }

    public static Object shimGetMinecraftInstance() {
        return registry.minecraftInstance();
    }

    public static void shimSetInGameHook(Object baseMod, boolean enable, boolean useClock) {
        if (enable) {
            IN_GAME_HOOKS.add(baseMod);
            Logger.info("in-game hook registered: " + baseMod.getClass().getSimpleName());
        }
    }

                                                                                   
    public static final List<Object> IN_GAME_HOOKS = new ArrayList<Object>();

                                                                               

                                                                            
                                                                              
                                                                              
    private static volatile java.util.List<Object> legacyRecipeList;
    private static volatile int legacyRecipeStamp = -1;

                                                                      
                                                                           
                                                            
    public static java.util.List<Object> buildLegacyRecipeList() {
        try {
            Class<?> recipesCls = Class.forName("net.minecraft.core.data.registry.Registries");
            Object registry = recipesCls.getField("RECIPES").get(null);
            java.util.Collection<?> all = net.minecraft.core.data.registry.Registries.RECIPES.WORKBENCH.getAllRecipes();
            int stamp = all == null ? 0 : all.size();
            java.util.List<Object> cached = legacyRecipeList;
            if (cached != null && stamp == legacyRecipeStamp) return cached;
            java.util.List<Object> out = new ArrayList<Object>();
            int shaped = 0, shapeless = 0, skipped = 0;
            if (all != null) {
                Class<?> shapedCls = Class.forName("net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped");
                Class<?> shapelessCls = Class.forName("net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless");
                Class<?> baseCls = Class.forName("net.minecraft.core.data.registry.recipe.RecipeEntryBase");
                java.lang.reflect.Method getInput=baseCls.getMethod("getInput"), getOutput=baseCls.getMethod("getOutput");
                java.lang.reflect.Field fW = shapedCls.getDeclaredField("recipeWidth");
                java.lang.reflect.Field fH = shapedCls.getDeclaredField("recipeHeight");
                fW.setAccessible(true);fH.setAccessible(true);
                java.lang.reflect.Method mGetStack = Class.forName("net.minecraft.core.data.registry.recipe.RecipeSymbol")
                        .getMethod("getStack");
                java.lang.reflect.Method mResolve = Class.forName("net.minecraft.core.data.registry.recipe.RecipeSymbol")
                        .getMethod("resolve");
                for (Object e : all) {
                    try {
                        Object outBta = getOutput.invoke(e);
                        net.minecraft.src.ItemStack outShim = outBta == null ? null
                                : com.legacybridge.LegacyCompat.stackOf((net.minecraft.core.item.ItemStack) outBta);
                        if (outShim == null || outShim.itemID <= 0) { skipped++; continue; }
                        if (shapedCls.isInstance(e)) {
                            int w = fW.getInt(e), h = fH.getInt(e);
                            Object grid = getInput.invoke(e);                  
                            int n = w * h;
                            net.minecraft.src.ItemStack[] items = new net.minecraft.src.ItemStack[n];
                            for (int i = 0; i < n && grid != null; i++) {
                                Object sym = java.lang.reflect.Array.get(grid, i);
                                items[i] = symbolToShim(sym, mGetStack, mResolve);
                            }
                            out.add(new net.minecraft.src.ShapedRecipes(w, h, items, outShim));
                            shaped++;
                        } else if (shapelessCls.isInstance(e)) {
                            Object list = getInput.invoke(e);                      
                            java.util.List<Object> items = new ArrayList<Object>();
                            if (list instanceof java.util.List) {
                                for (Object sym : (java.util.List<?>) list) {
                                    net.minecraft.src.ItemStack s = symbolToShim(sym, mGetStack, mResolve);
                                    if (s != null) items.add(s);
                                }
                            }
                            out.add(new net.minecraft.src.ShapelessRecipes(outShim, items));
                            shapeless++;
                        } else {
                            skipped++;
                        }
                    } catch (Throwable ignored) {
                        skipped++;
                    }
                }
            }
            legacyRecipeList = out;
            legacyRecipeStamp = stamp;
            Logger.info("[recipe] legacy view built for TMI: " + out.size() + " recipes ("
                    + shaped + " shaped, " + shapeless + " shapeless, " + skipped + " skipped)");
            return out;
        } catch (Throwable t) {
            Logger.warn("[recipe] legacy recipe view failed: " + t);
            return new ArrayList<Object>();
        }
    }

                                                                         
                                                                          
    private static net.minecraft.src.ItemStack symbolToShim(Object sym,
            java.lang.reflect.Method mGetStack, java.lang.reflect.Method mResolve) {
        if (sym == null) return null;
        try {
            Object st = mGetStack.invoke(sym);
            if (st instanceof net.minecraft.core.item.ItemStack) {
                return com.legacybridge.LegacyCompat.stackOf((net.minecraft.core.item.ItemStack) st);
            }
            Object resolved = mResolve.invoke(sym);
            if (resolved instanceof java.util.List && !((java.util.List<?>) resolved).isEmpty()) {
                Object first = ((java.util.List<?>) resolved).get(0);
                if (first instanceof net.minecraft.core.item.ItemStack) {
                    return com.legacybridge.LegacyCompat.stackOf((net.minecraft.core.item.ItemStack) first);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

                                                                              
    public static Object shimGetSmelting(int legacyItemId) {
        try {
            return com.legacybridge.LegacyRecipeBridge.getSmeltingResult(legacyItemId);
        } catch (Throwable t) {
            return null;
        }
    }

                                                                               
    public static void shimPlaySoundFX(String sound, float volume, float pitch) {
        if (sound == null || sound.isBlank()) return;
        try {
            var mc = net.minecraft.client.Minecraft.getMinecraft();
            if (mc != null && mc.sndManager != null) mc.sndManager.playSound(sound,
                    net.minecraft.core.sound.SoundCategory.GUI_SOUNDS, volume, pitch);
        } catch (LinkageError | RuntimeException e) {
            Logger.debug("playSoundFX: " + sound + " (" + e + ")");
        }
    }

                                                                             
                                                                   
    public static void shimAddChatMessage(String message) {
        if (message == null) return;
        try {
            Object player = findLocalPlayer();
            if (player == null) return;
            java.lang.reflect.Method m = player.getClass().getMethod("sendMessage", String.class);
            m.invoke(player, message);
        } catch (Throwable t) {
            Logger.debug("addChatMessage: " + message + " (" + t + ")");
        }
    }

                                                                           
                                                                                
    private static Object findLocalPlayer() {
        Object mc = findMinecraftInstance();
        if (mc == null) return null;
        try {
            java.lang.reflect.Field p = mc.getClass().getField("thePlayer");
            return p.get(mc);
        } catch (Throwable ignored) {
            return null;
        }
    }

                                                                               
                                                                          
    public static Object findMinecraftInstance() {
        ClassLoader[] loaders = {
                Thread.currentThread().getContextClassLoader(),
                BridgeRuntime.class.getClassLoader(),
                BridgeRuntime.class.getClassLoader().getParent(),
                ClassLoader.getSystemClassLoader() };
        for (ClassLoader cl : loaders) {
            if (cl == null) continue;
            try {
                Class<?> mc = Class.forName("net.minecraft.client.Minecraft", false, cl);
                for (java.lang.reflect.Field f : mc.getDeclaredFields()) {
                    if (!java.lang.reflect.Modifier.isStatic(f.getModifiers()) || !mc.isAssignableFrom(f.getType())) {
                        continue;
                    }
                    f.setAccessible(true);
                    Object inst = f.get(null);
                    if (inst == null || inst.getClass() != mc) continue;                   
                    return inst;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

                                                                            

    public static void shimAddSpawnBiomes(ClassLoader cl, Class<?> entityClass, int weightedProb,
                    Object type, Object[] biomes) {
        shimAddSpawn(cl, entityClass, weightedProb, 1, 4, type, biomes == null ? null : java.util.Arrays.asList(biomes));
    }

    public static void shimSetHook(ClassLoader cl, Object baseMod, boolean enable, boolean inGame) {
        shimSetInGameHook(baseMod, enable, true);
    }

    public static void shimAddAnimation(ClassLoader cl, Object anim) {
                                                                              
                                                                         
        try {
            registry().noteAnimation(anim,owner(cl));
        } catch (Throwable t) {
            Logger.debug("[bridge] addAnimation: " + t);
        }
    }

    private static int nextBlockModelId = 1000;

    public static int shimUniqueBlockModelId(ClassLoader cl, Object mod, boolean full3D) {
        return nextBlockModelId++;
    }

                                                                         
                                                                         
                         
    private static volatile java.lang.reflect.Method sGetMinecraft;
    private static volatile java.lang.reflect.Field sCurrentScreen;

    public static boolean shimIsGuiOpen(ClassLoader cl, Class<?> screenClass) {
                                                                             
                                                                          
                                                                            
                                                                 
                                                      
                                                             
                                                                             
                                                                        
                                          
        try {
            java.lang.reflect.Method gm = sGetMinecraft;
            if (gm == null) {
                Class<?> mcCls = Class.forName("net.minecraft.client.Minecraft",
                                true, BridgeRuntime.class.getClassLoader());
                gm = mcCls.getMethod("getMinecraft");
                sGetMinecraft = gm;
            }
            Object mc = gm.invoke(null);
            if (mc == null) return screenClass == null;                               
            java.lang.reflect.Field cs = sCurrentScreen;
            if (cs == null) {
                cs = mc.getClass().getField("currentScreen");
                sCurrentScreen = cs;
            }
            Object screen = cs.get(mc);
            if (screenClass == null) return screen == null;
            return screenClass.isInstance(screen);
        } catch (Throwable t) {
            Logger.debug("[bridge] isGUIOpen failed: " + t);
            return screenClass == null;
        }
    }

    public static void shimAddTileRenderer(ClassLoader cl, Class<?> tileClass, Object renderer) {
        try {
            LegacyEntityRegistry.registerTileRenderer(tileClass, renderer);
                                                                              
                                                                            
                                                                      
            com.legacybridge.bridge.LegacyEntityBridge.noteTileSpecialRenderer(tileClass, renderer);
        } catch (Throwable t) {
            Logger.debug("[bridge] tile renderer: " + t);
        }
    }

    public static void shimRegisterAllTextureOverrides(ClassLoader cl, Object engine) {
        textures().replayOverrides(engine);
    }

    public static Object shimMinecraftServer() {
        return null;
    }

                                                                                    
    public static net.minecraft.server.MinecraftServer shimMinecraftServer2() {
        return null;
    }
}
