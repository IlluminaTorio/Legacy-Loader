package com.legacybridge;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

   
                                                                                
                                          
  
                                                                       
                                                                       
                                                                          
                                                                
                                                                                       
  
                                                                               
                                                                                 
                                                                                 
                                                                 
                                                                               
                                                     
   
public final class LegacyClientHooks {

    private static boolean applied;

    private LegacyClientHooks() {
    }

    public static void apply() {
        if (applied) return;
        applied = true;
        if (!isClient()) {
            Logger.info("[client] client classes not found; hooks skipped");
            return;
        }
                                                                                 
        try {
            Object[] itemsList = (Object[]) Class.forName("net.minecraft.core.item.Item")
                    .getField("itemsList").get(null);
            if (itemsList == null || itemsList[1] == null) {
                Logger.warn("[client] Item.itemsList[1] is null - hooks run too early, skipping "
                        + "(item models / block models / creative menu will be missing)");
                return;
            }
        } catch (Throwable t) {
            Logger.warn("[client] boot sentinel check failed: " + t);
        }
        try {
                                                                           
                                                                         
                                                             
            applyBlockModels();
        } catch (Throwable t) {
            Logger.error("[client] block model wiring failed", t);
        }
                                                                            
                                                                             
                                                                             
        try {
            com.legacybridge.bridge.LegacyBTA73Bridge.runDeferredModelInits();
        } catch (Throwable t) {
            Logger.warn("[client] 7.3x deferred initModels failed: " + t);
        }
        try {
            applyItemModels();
        } catch (Throwable t) {
            Logger.error("[client] item model wiring failed", t);
        }
        try {
                                                                             
                                                                           
                                                                         
                                                                             
                                                                              
            applyWiredBlockItemModels();
        } catch (Throwable t) {
            Logger.error("[client] wired block item model wiring failed", t);
        }
        try {
                                                                                 
                                                                            
                                                       
            Object mc = BridgeRuntime.findMinecraftInstance();
            if (mc != null) {
                try {
                    java.lang.reflect.Field sfw = mc.getClass().getField("statFileWriter");
                    if (sfw.get(mc) == null) {
                        sfw.set(mc, new net.minecraft.src.StatFileWriter());
                    }
                } catch (NoSuchFieldException ignored) {
                                                                          
                }
            }
        } catch (Throwable t) {
            Logger.warn("[client] statFileWriter init failed: " + t);
        }
        try {
            applyBlockColors();
        } catch (Throwable t) {
            Logger.error("[client] block tint wiring failed", t);
        }
        try {
            SteelUnifier.refresh();
            applyCreativeMenu();
            SteelUnifier.normalizeCreative();
        } catch (Throwable t) {
            Logger.error("[client] creative menu wiring failed", t);
        }
        try {
                                                                   
                                                                           
                                                                          
                                                                       
            com.legacybridge.client.BlockRenderCommand.registerCommand();
        } catch (Throwable t) {
            Logger.warn("[client] /blockrender command registration failed: " + t);
        }
                                                                             
                                                                            
                                                                             
                                                                          
                                                                              
                                
        try {
            Class<?> tmb = Class.forName("turing.tmb.TMB");
            tmb.getMethod("reloadTMB").invoke(null);
            Logger.info("[client] TMB ingredient index reloaded (legacy items now searchable)");
        } catch (ClassNotFoundException notInstalled) {
                                     
        } catch (Throwable t) {
            Logger.warn("[client] TMB reload failed (search index may be stale): " + t);
        }
        try {
            checkTextures();
        } catch (Throwable t) {
            Logger.error("[client] texture verification failed", t);
        }
                                                                          
                                                                            
                                                                              
                                                                          
                                                                           
                                                 
        try {
            reapplyBlockModels();
        } catch (Throwable t) {
            Logger.warn("[client] post-verify model rebuild failed: " + t);
        }
        try {
            applyTranslationsNow();
        } catch (Throwable t) {
            Logger.warn("[client] translation re-apply failed: " + t);
        }
        try {
            LegacyRecipeBridge.flush();
        } catch (Throwable t) {
            Logger.warn("[client] recipe flush failed: " + t);
        }
        try {
                                                                           
                                                                      
                                                                         
                                                                           
                                                                           
            int collected = collectModRenderers();
            Logger.info("[client] renderer callbacks collected: " + collected + " renderers");
        } catch (Throwable t) {
            Logger.warn("[client] renderer callback collection failed: " + t);
        }
        try {
                                                                      
            LegacyEntityRegistry.applyRenderers();
        } catch (Throwable t) {
            Logger.warn("[client] entity renderer wiring failed: " + t);
        }
        try {
                                                                                   
                                                   
            com.legacybridge.client.LegacyTileEntityRendererAdapter.installAll();
        } catch (Throwable t) {
            Logger.warn("[client] tile special renderer wiring failed: " + t);
        }
        try {
            refreshTMB();
        } catch (Throwable t) {
            Logger.warn("[client] TMB refresh failed: " + t);
        }

    }

                                                                         
                                                                            
                                                                          
    private static int collectModRenderers() {
        int collected = 0;
        List<LegacyModContainer> containers;
        try {
            containers = LegacyBridge.get().getModManager().getLoaded();
        } catch (Throwable t) {
            Logger.warn("[client] mod manager unavailable for renderer callbacks: " + t);
            return 0;
        }
        if (containers == null) return 0;
        int totalMods = 0;
        for (LegacyModContainer c : containers) totalMods += c.baseMods.size();
        Logger.info("[client] renderer callback scan: " + containers.size() + " containers, "
                + totalMods + " base mods");
        for (LegacyModContainer c : containers) {
            for (Object mod : c.baseMods) {
                try {
                    LegacyExactHook.Hook m = findRendererCallback(mod.getClass());
                    if (m == null) continue;
                    java.util.Map<Object, Object> map = new java.util.HashMap<Object, Object>();
                    m.handle().invoke(mod, map);
                    int added = 0;
                    for (Object eo : map.entrySet()) {
                        java.util.Map.Entry<?, ?> e = (java.util.Map.Entry<?, ?>) eo;
                        if (e.getKey() instanceof Class && e.getValue() != null) {
                            LegacyEntityRegistry.addRenderer((Class<?>) e.getKey(), e.getValue());
                            added++;
                                                                                
                                                                                  
                                                                              
                                                                                 
                                                                                 
                                                                                  
                            LegacyEntityRegistry.registerNetEntry((Class<?>) e.getKey());
                        }
                    }
                    collected += added;
                    Logger.info("[client] " + mod.getClass().getName() + "."
                            + m.name() + "(Map) yielded " + added + " renderers");
                } catch (Throwable t) {
                    Throwable cause = t instanceof java.lang.reflect.InvocationTargetException
                            && t.getCause() != null ? t.getCause() : t;
                    Logger.warn("[client] renderer callback failed for "
                            + mod.getClass().getName() + ": " + cause);
                }
            }
        }
        return collected;
    }

                                                                 
                                                                               
                                                                         
                             
    private static LegacyExactHook.Hook findRendererCallback(Class<?> c) {
        try{
            for(Class<?> k=c;k!=null&&k!=Object.class;k=k.getSuperclass()){
                for(Method m:k.getDeclaredMethods()){
                    if(!m.getName().equals("AddRenderer")&&!m.getName().equals("addRenderer"))continue;
                    Class<?>[] pt=m.getParameterTypes();
                    if(pt.length==1&&java.util.Map.class.isAssignableFrom(pt[0])){
                        m.setAccessible(true);return new LegacyExactHook.Hook(m.getName(),java.lang.invoke.MethodHandles.lookup().unreflect(m));
                    }
                }
            }
            return null;
        }catch(LinkageError optional){return LegacyExactHook.find(c,new String[]{"AddRenderer","addRenderer"},new String[]{"(Ljava/util/Map;)V","(Ljava/util/HashMap;)V"},optional);}
        catch(IllegalAccessException failed){throw new IllegalStateException("Legacy renderer callback not accessible",failed);}
    }

                                                                         
                                                                      
                                                                              
                                                  
    private static void applyTranslationsNow() {
        try {
            java.lang.reflect.Method m = LegacyContentRegistry.class
                    .getDeclaredMethod("applyTranslationsPublic");
            m.setAccessible(true);
            m.invoke(null);
        } catch (Throwable t) {
            Logger.warn("[client] applyTranslations unavailable: " + t);
        }
    }

                                                                             
                                                                              
                                                                          
                                                                  
    private static void refreshTMB() {
        try {
            Class<?> fl = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object loader = fl.getMethod("getInstance").invoke(null);
            Boolean loaded = (Boolean) fl.getMethod("isModLoaded", String.class).invoke(loader, "tmb");
            if (loaded == null || !loaded) return;
            Class<?> tmb = Class.forName("turing.tmb.TMB");
            tmb.getMethod("reloadTMB").invoke(null);
            Logger.info("[client] TMB reloaded with legacy content");
        } catch (ClassNotFoundException absent) {
                                       
        } catch (Throwable t) {
            Logger.warn("[client] TMB reload failed: " + t);
        }
    }

    private static boolean isClient() {
                                                                 
        try {
            Class<?> fl = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object inst = fl.getMethod("getInstance").invoke(null);
            Object env = fl.getMethod("getEnvironmentType").invoke(inst);
            if (env != null) {
                return String.valueOf(env).toUpperCase().contains("CLIENT");
            }
        } catch (Throwable ignored) {
        }
                                                                              
        try {
            Class.forName("net.minecraft.client.Minecraft", false,
                    LegacyClientHooks.class.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

                                                                               

                                                                             
    public static net.minecraft.core.entity.player.Player currentPlayer() {
        try {
            Object mc = Class.forName("net.minecraft.client.Minecraft")
                    .getMethod("getMinecraft").invoke(null);
            Object player = mc.getClass().getField("thePlayer").get(mc);
            return (net.minecraft.core.entity.player.Player) player;
        } catch (Throwable t) {
            return null;
        }
    }

                                                                         
    public static boolean isShiftDown() {
        try {
            Class<?> kb = Class.forName("org.lwjgl.input.Keyboard");
            Object r = kb.getMethod("isKeyDown", int.class).invoke(null, 42);
            return r instanceof Boolean && (Boolean) r;
        } catch (Throwable t) {
            return false;
        }
    }

                                                                               

    private static void applyItemModels() throws Exception {
        Class<?> standard = Class.forName("net.minecraft.client.render.item.model.ItemModelStandard");
        Constructor<?> ctor = standard.getDeclaredConstructor(Class.forName("net.minecraft.core.item.Item"));
        ctor.setAccessible(true);
        Class<?> dispatcher = Class.forName("net.minecraft.client.render.item.model.ItemModelDispatcher");
        Object instance = dispatcher.getMethod("getInstance").invoke(null);
        Method addDispatch = null;
        for (Method m : dispatcher.getMethods()) {
            if (m.getName().equals("addDispatch") && m.getParameterCount() == 1) {
                addDispatch = m;
                break;
            }
        }
        int n = 0, flat = 0, blocks3d = 0, multi = 0;
        Class<?> nsidCls = null;
        try {
            nsidCls = Class.forName("net.minecraft.core.util.collection.NamespaceID");
        } catch (Throwable ignored) {
        }
        java.lang.reflect.Method setIcon = null;
        if (nsidCls != null) {
            try {
                setIcon = standard.getMethod("setIcon", nsidCls);
            } catch (Throwable ignored) {
            }
        }
                                                                          
        java.lang.reflect.Method getTexture = null;
        try {
            Class<?> texReg = Class.forName("net.minecraft.client.render.texture.stitcher.TextureRegistry");
            for (Method m : texReg.getMethods()) {
                if (m.getName().equals("getTexture") && m.getParameterCount() == 1
                                && m.getParameterTypes()[0] == String.class
                                && java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                    getTexture = m;
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
            if (p.btaItem == null) continue;
            try {
                Object model;
                Object btaBlock = btaBlockOfItem(p);
                                                                          
                                                                             
                java.util.List<Integer> metas = LegacyContentRegistry.itemMetasWithTextures(p.modId, p.slug);
                Object multiModel = null;
                if (metas.size() > 1 && getTexture != null
                                && p.btaItem instanceof net.minecraft.core.item.Item) {
                    try {
                        String baseNsid = LegacyContentRegistry.namespaceIdOf(
                                        p.btaItem, p.modId + ":item/" + p.slug);
                        java.util.Map<Integer, net.minecraft.client.render.texture.stitcher.IconCoordinate> icons =
                                        new java.util.HashMap<Integer, net.minecraft.client.render.texture.stitcher.IconCoordinate>();
                        for (Integer meta : metas) {
                            Object icon = getTexture.invoke(null, baseNsid + "_" + meta);
                            if (icon instanceof net.minecraft.client.render.texture.stitcher.IconCoordinate) {
                                icons.put(meta, (net.minecraft.client.render.texture.stitcher.IconCoordinate) icon);
                            }
                        }
                        if (icons.size() > 1) {
                            multiModel = "blockstorage".equals(p.modId)&&LegacyDeepStorageCompat.storage(p.shimItem)
                                            ?new com.legacybridge.client.LegacyDeepStorageItemModel((net.minecraft.core.item.Item)p.btaItem,icons)
                                            :new com.legacybridge.client.LegacyItemModelMulti((net.minecraft.core.item.Item)p.btaItem, icons);
                            multi++;
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (multiModel != null) {
                    model = multiModel;
                } else if (btaBlock instanceof net.minecraft.core.block.Block) {
                                                                                       
                                                                  
                    model = new com.legacybridge.client.LegacyItemModelBlock3D(
                            (net.minecraft.core.item.Item) p.btaItem,
                            (net.minecraft.core.block.Block) btaBlock);
                    blocks3d++;
                } else {
                    model = ctor.newInstance(p.btaItem);
                    flat++;
                }
                                                                         
                                                                             
                                                                            
                if (setIcon != null && multiModel == null) {
                    try {
                        String nsidStr = LegacyContentRegistry.namespaceIdOf(
                                p.btaItem, p.modId + ":item/" + p.slug);
                        Object nsid = nsidCls.getConstructor(String.class).newInstance(nsidStr);
                        setIcon.invoke(model, nsid);
                    } catch (Throwable ignored) {
                    }
                }
                addDispatch.invoke(instance, model);
                n++;
            } catch (Throwable t) {
                Logger.warn("[client] item model failed for " + p.modId + ":" + p.slug + " (" + t + ")");
            }
        }
        Logger.info("[client] item models registered: " + n
                        + " (" + blocks3d + " 3D block, " + flat + " flat, " + multi + " multi-meta)");
        try {
            net.minecraft.src.Achievement.flushPendingRegistrations();
            net.minecraft.src.StatBasic.flushPendingRegistrations();
        } catch (Throwable ignored) {
        }
    }

                                                                             
                                                                                
                                                                             
                                                                         
                                                                                
    private static Object btaBlockOfItem(LegacyContentRegistry.PendingItem p) {
        Object shim = p.shimItem;
        if (!(shim instanceof net.minecraft.src.ItemBlock)) return null;
        int legacyBlockId = ((net.minecraft.src.ItemBlock) shim).blockLegacyId;
        Object btaBlock = LegacyIdMap.blockHandleById(p.modId, legacyBlockId);
        if (btaBlock == null) btaBlock = LegacyIdMap.blockHandleById(legacyBlockId);
        if (!(btaBlock instanceof net.minecraft.core.block.Block)) return null;
                                                                          
                                                                              
        return btaBlock;
    }

                                                                        
                                                                            
                                                                           
                                                                              
                                                               
    private static void applyWiredBlockItemModels() throws Exception {
        Class<?> dispatcher = Class.forName("net.minecraft.client.render.item.model.ItemModelDispatcher");
        Object instance = dispatcher.getMethod("getInstance").invoke(null);
        Method addDispatch = null;
        for (Method m : dispatcher.getMethods()) {
            if (m.getName().equals("addDispatch") && m.getParameterCount() == 1) {
                addDispatch = m;
                break;
            }
        }
        if (addDispatch == null) return;
        Object[] itemsList = (Object[]) Class.forName("net.minecraft.core.item.Item")
                .getField("itemsList").get(null);
                                                                             
                                                                              
        Class<?> nsidCls = null;
        java.lang.reflect.Method setIcon = null;
        try {
            nsidCls = Class.forName("net.minecraft.core.util.collection.NamespaceID");
            setIcon = Class.forName("net.minecraft.client.render.item.model.ItemModelStandard")
                    .getMethod("setIcon", nsidCls);
        } catch (Throwable ignored) {
        }
        int n = 0;
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (!(p.btaBlock instanceof net.minecraft.core.block.Block)) continue;
            try {
                if (p.btaId < 0 || p.btaId >= itemsList.length) continue;
                Object wiredItem = itemsList[p.btaId];
                if (!(wiredItem instanceof net.minecraft.core.item.Item)) continue;
                net.minecraft.client.render.item.model.ItemModelStandard model;
                String zipIcon=LegacyZiplineCompat.inventoryIcon(p);
                if(zipIcon!=null)model=new net.minecraft.client.render.item.model.ItemModelStandard((net.minecraft.core.item.Item)wiredItem);
                else if(p.shimBlock.getClass().getName().equals("BC_BlockBanner")){
                    var icons=new java.util.HashMap<Integer,net.minecraft.client.render.texture.stitcher.IconCoordinate>();
                    String ns=LegacyContentRegistry.namespaceIdOf(p.btaBlock,p.modId+":block/"+p.slug);
                    for(int meta=0;meta<16;meta++){
                        var icon=net.minecraft.client.render.texture.stitcher.TextureRegistry.getTexture(ns+"_m"+meta+"_north");
                        if(icon!=null)icons.put(meta,icon);
                    }
                    model=new com.legacybridge.client.LegacyItemModelMulti((net.minecraft.core.item.Item)wiredItem,icons);
                }else model = new com.legacybridge.client.LegacyItemModelBlock3D(
                                (net.minecraft.core.item.Item) wiredItem,
                                (net.minecraft.core.block.Block) p.btaBlock);
                if (setIcon != null && !p.shimBlock.getClass().getName().equals("BC_BlockBanner")) {
                    try {
                        String nsidStr = zipIcon!=null ? "zipline:item/"+zipIcon : LegacyContentRegistry.namespaceIdOf(
                                wiredItem, p.modId + ":item/" + p.slug);
                        Object nsid = nsidCls.getConstructor(String.class).newInstance(nsidStr);
                        setIcon.invoke(model, nsid);
                    } catch (Throwable ignored) {
                    }
                }
                addDispatch.invoke(instance, model);
                n++;
            } catch (Throwable t) {
                Logger.warn("[client] wired block item model failed for "
                        + p.modId + ":" + p.slug + " (" + t + ")");
            }
        }
        Logger.info("[client] wired block item models registered: " + n);
    }

                                                                       
                                                                        
                                                                          
                                                                      
                                                 
    public static void reapplyItemModels() {
        try {
            applyItemModels();
            applyWiredBlockItemModels();
        } catch (Throwable t) {
            Logger.warn("[client] item model re-apply failed: " + t);
        }
    }

                                                                              

                                                                        
                                                                             
                                                                              
    public static void reapplyBlockColors() {
        applyBlockColors();
    }

                                                                          
                                                                               
    public static void reapplyBlockModels() {
        try {
            applyBlockModels();
        } catch (Throwable t) {
            Logger.warn("[client] block model re-apply failed: " + t);
        }
    }

                                                                             
                                                                                
                                                                                
                                                                       
    private static void applyBlockColors() {
        try {
            Class<?> dispatcherCls = Class.forName("net.minecraft.client.render.block.color.BlockColorDispatcher");
            Object dispatcher = dispatcherCls.getMethod("getInstance").invoke(null);
            if (dispatcher == null) {
                                                                           
                                                                              
                                                                             
                                                                            
                                                                            
                return;
            }
            Method addDispatch = null;
            for (Method m : dispatcherCls.getMethods()) {
                if (m.getName().equals("addDispatch") && m.getParameterCount() == 2) {
                    addDispatch = m;
                    break;
                }
            }
            if (addDispatch == null) {
                Logger.warn("[tint] BlockColorDispatcher.addDispatch not found; tints skipped");
                return;
            }
            int colored = 0, skipped = 0;
            java.util.Set<String> skipReasons = new java.util.LinkedHashSet<String>();
            for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
                if (p.btaBlock == null || !(p.btaBlock instanceof net.minecraft.core.block.Block)) {
                    skipReasons.add("nobta:" + p.modId + ":" + p.slug);
                    continue;
                }
                if (!(p.shimBlock instanceof net.minecraft.src.Block)) {
                    skipReasons.add("noshim:" + p.modId + ":" + p.slug);
                    continue;                     
                }
                if (!overridesColorHooks(p.shimBlock)) {
                    skipped++;
                    if (skipReasons.size() < 6) skipReasons.add("nocolor:" + p.shimBlock.getClass().getName());
                    continue;
                }
                try {
                    Object handler = new com.legacybridge.client.LegacyBlockColor(
                            (net.minecraft.src.Block) p.shimBlock);
                    addDispatch.invoke(dispatcher, p.btaBlock, handler);
                    colored++;
                } catch (Throwable t) {
                    Logger.warn("[tint] dispatch failed for " + p.modId + ":" + p.slug);
                    Logger.error("[tint] stack", t);
                }
            }
            Logger.info("[tint] BlockColor dispatch registered for " + colored
                    + " legacy block(s) (" + skipped + " without color overrides)"
                    + (skipReasons.isEmpty() ? "" : (" skips=" + skipReasons)));
        } catch (ClassNotFoundException noClient) {
                                               
        } catch (Throwable t) {
            Logger.warn("[tint] dispatcher unavailable: " + t);
        }
    }

                                                                              
                                                                  
                                                                           
                                                                       
                                                                          
                                                                           
                                                                        
                             
    private static boolean overridesColorHooks(Object shimBlock) {
        if (shimBlock == null) return false;
        try {
            Class<?> iblockAccess = Class.forName("net.minecraft.src.IBlockAccess");
            for (Class<?> c = shimBlock.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                String cn = c.getName();
                if ("net.minecraft.src.Block".equals(cn)) break;                         
                for (Method m : c.getDeclaredMethods()) {
                    if (m.getName().equals("colorMultiplier")) {
                                                                                                 
                        Class<?>[] pt = m.getParameterTypes();
                        if (pt.length == 4 && pt[0] == iblockAccess) return true;
                    }
                    if (m.getName().equals("getRenderColor")) {
                        Class<?>[] pt = m.getParameterTypes();
                        if (pt.length == 1 && pt[0] == int.class) return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

                                                                               

                                                                           
                                                                          
                                                                            
                                                                        
    private static final java.util.List<Object> LEGACY_DISPATCHED = new java.util.ArrayList<Object>();

                                                                        
                                                                          
                                                
    private static boolean isGlassFamily(LegacyContentRegistry.PendingBlock p) {
        try {
            if (!(p.shimBlock instanceof net.minecraft.src.Block)) return false;
            net.minecraft.src.Block sb = (net.minecraft.src.Block) p.shimBlock;
            Object mat = sb.blockMaterial;
            return mat == net.minecraft.src.Material.glass
                            || mat == net.minecraft.src.Material.ice;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void applyBlockModels() throws Exception {
        com.legacybridge.client.LegacyOldStorageModels.apply();
        com.legacybridge.client.LegacySandCastlesModels.apply();
        Class<?> dispatcherCls = Class.forName("net.minecraft.client.render.block.model.BlockModelDispatcher");
        Object instance = dispatcherCls.getMethod("getInstance").invoke(null);
                                                                            
                                                                 
                                                                              
                                                                              
                                                                            
                                         
        try {
            if (!LEGACY_DISPATCHED.isEmpty()) {
                                                                            
                                                                  
                java.lang.reflect.Field f = null;
                for (Class<?> c = instance.getClass(); c != null && f == null; c = c.getSuperclass()) {
                    try {
                        f = c.getDeclaredField("dispatches");
                    } catch (NoSuchFieldException ignored) {
                    }
                }
                if (f != null) {
                    f.setAccessible(true);
                    Object mapObj = f.get(instance);
                    if (mapObj instanceof java.util.Map) {
                        java.util.Map<?, ?> m = (java.util.Map<?, ?>) mapObj;
                        int removed = 0;
                        for (Object b : LEGACY_DISPATCHED) {
                            if (m.remove(b) != null) removed++;
                        }
                        Logger.info("[client] block model refresh: dropped " + removed
                                        + " stale dispatches (atlas-ready rebuild)");
                    }
                }
            }
        } catch (Throwable t) {
            Logger.warn("[client] block model refresh drop failed: " + t);
        }
        LEGACY_DISPATCHED.clear();
        Method loadDataModel = null;
        for (Method m : dispatcherCls.getMethods()) {
            if (m.getName().equals("loadDataModel") && m.getParameterCount() == 1) {
                loadDataModel = m;
                break;
            }
        }
        Method addDispatch2 = null;
        for (Method m : dispatcherCls.getMethods()) {
            if (m.getName().equals("addDispatch") && m.getParameterCount() == 2
                    && m.getParameterTypes()[0] == Class.forName("net.minecraft.core.block.Block")) {
                addDispatch2 = m;
                break;
            }
        }
        Class<?> generic = Class.forName("net.minecraft.client.render.block.model.generic.BlockModelGeneric");
        Constructor<?> ctor = null;
        Class<?> modelDataType = Class.forName("org.useless.dragonfly.data.block.BlockModelData");
        for (Constructor<?> c : generic.getDeclaredConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
                                                                                     
                                                                                
            if (pt.length == 2 && pt[0] == Class.forName("net.minecraft.core.block.Block")
                    && pt[1] == modelDataType) {
                ctor = c;
                ctor.setAccessible(true);
                break;
            }
        }
        if (loadDataModel == null || addDispatch2 == null || ctor == null) {
            Logger.warn("[client] block model API shapes not found; block models skipped");
            return;
        }
                                                                         
                                                                            
                                                                     
                                                                       
                                                                         
        Constructor<?> crossCtor = null;
        try {
            Class<?> crossed = Class.forName("net.minecraft.client.render.block.model.BlockModelCrossedSquares");
            for (Constructor<?> c : crossed.getDeclaredConstructors()) {
                Class<?>[] pt = c.getParameterTypes();
                if (pt.length == 1 && pt[0] == Class.forName("net.minecraft.core.block.Block")) {
                    crossCtor = c;
                    crossCtor.setAccessible(true);
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
        int n = 0, skipped = 0, nCross = 0, nCable = 0, nRail = 0, nDoor = 0, nCrossMulti = 0, nCustom = 0;
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.btaBlock == null) continue;
            try {
                                                                             
                String nsid;
                try {
                    nsid = String.valueOf(p.btaBlock.getClass().getMethod("namespaceId").invoke(p.btaBlock));
                } catch (Throwable t) {
                    nsid = p.modId + ":block/" + p.slug;
                }
                Object modelData = loadDataModel.invoke(null, nsid);
                if (modelData == null) {
                                                                                   
                                                         
                    skipped++;
                    Logger.warn("[client] block model data not found for " + nsid + " (check assets exposure + namespace registration)");
                    continue;
                }
                Object model;
                boolean cross = false;
                boolean cable = false;
                boolean rail = false;
                boolean door = false;
                                                                              
                boolean custom = false;
                int customRt = -1;
                try {
                    if (p.shimBlock instanceof net.minecraft.src.Block) {
                        net.minecraft.src.Block sb = (net.minecraft.src.Block) p.shimBlock;
                        cross = sb.lb$isCrossBlock();
                        if (!cross) cable = sb.lb$isCableBlock();
                        if (!cross && !cable) rail = sb.lb$isRailBlock();
                        if (!cross && !cable && !rail) {
                            try {
                                                                             
                                                                             
                                door = sb.getRenderType() == 7
                                                || p.shimBlock.getClass().getSimpleName().contains("Door");
                            } catch (Throwable ignored) {
                            }
                        }
                        try {
                            customRt = sb.getRenderType();
                            custom = com.legacybridge.LegacyShapeRegistry.isCustomModelId(customRt);
                        } catch (Throwable ignored) {
                        }
                    }
                } catch (Throwable ignored) {
                }
                if("sdkflasher".equals(p.modId)&&java.util.Set.of("SdkBlockRope","SdkBlockGrapplingHook").contains(p.shimBlock.getClass().getName())){
                    model=new com.legacybridge.client.LegacyBlockModelSdkClimbing((net.minecraft.core.block.Block)p.btaBlock,nsid,p.shimBlock.getClass().getName().equals("SdkBlockGrapplingHook"));
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("sdkflasher".equals(p.modId)&&p.shimBlock.getClass().getName().equals("SdkBlockPlaque")){
                    model=new com.legacybridge.client.LegacyBlockModelWallPlane((net.minecraft.core.block.Block)p.btaBlock,nsid);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("freerun".equals(p.modId)&&p.shimBlock.getClass().getName().equals("frun_BlockEdge")){
                    model=new com.legacybridge.client.LegacyBlockModelWallPlane((net.minecraft.core.block.Block)p.btaBlock,nsid);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if ("train".equals(p.modId) && p.shimBlock.getClass().getName().equals("BlockSignal")) {
                    model = new com.legacybridge.client.LegacyBlockModelTrainSignal((net.minecraft.core.block.Block)p.btaBlock, nsid);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if(LegacyIronFenceCompat.exactFence(p.shimBlock)||("machinecraft".equals(p.modId)&&LegacyMachineCraftCompat.exactFence(p.shimBlock))){
                    model=new com.legacybridge.client.LegacyBlockModelIronFence((net.minecraft.core.block.Block)p.btaBlock);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if(LegacyCctvCompat.originalCamera(p.modId,p.shimBlock)){
                    model=new com.legacybridge.client.LegacyBlockModelCctvCamera((net.minecraft.core.block.Block)p.btaBlock,nsid);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("secretswitches".equals(p.modId)&&p.shimBlock.getClass().getName().equals("BlockSecretSwitch")){
                    model=new com.legacybridge.client.LegacySecretSwitchModel((net.minecraft.core.block.Block)p.btaBlock);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("2by2".equals(p.modId)&&p.shimBlock.getClass().getName().equals("E22_BlockDirectionalMarker")){
                    model=new com.legacybridge.client.LegacyBlockModelE22Marker((net.minecraft.core.block.Block)p.btaBlock,nsid);
                } else if("2by2".equals(p.modId)&&java.util.Set.of("E22_BlockTopiary","E22_BlockBranch").contains(p.shimBlock.getClass().getName())){
                    model=new com.legacybridge.client.LegacyBlockModelE22Topiary((net.minecraft.core.block.Block)p.btaBlock,p.shimBlock.getClass().getName().equals("E22_BlockTopiary"));
                } else if(p.shimBlock instanceof net.minecraft.src.Block sb&&LegacyArmorStandCompat.ownsBlock(sb)){
                    model=new com.legacybridge.client.LegacyBlockModelArmorStand((net.minecraft.core.block.Block)p.btaBlock,sb);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if(LegacyBookCompat.bookshelf(p.modId,p.shimBlock)){
                    model=new com.legacybridge.client.LegacyBlockModelBookShelf((net.minecraft.core.block.Block)p.btaBlock,nsid);
                } else if("easychest".equals(p.modId)&&p.shimBlock instanceof net.minecraft.src.Block sb&&sb.getClass().getName().equals("EasyChest_BlockEasyChest")){
                    model=new com.legacybridge.client.LegacyBlockModelMagicChest((net.minecraft.core.block.Block)p.btaBlock,sb);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("floodgate".equals(p.modId)&&p.shimBlock instanceof net.minecraft.src.Block sb&&java.util.Set.of("BlockFloodgateControl","BlockFloodgate").contains(sb.getClass().getName())){
                    model=new com.legacybridge.client.LegacyBlockModelFloodgate((net.minecraft.core.block.Block)p.btaBlock,sb);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("deko".equals(p.modId)&&p.shimBlock.getClass().getName().equals("BlockGlassTrapDoor")){
                    model=new com.legacybridge.client.LegacyBlockModelGlassTrapdoor((net.minecraft.core.block.Block)p.btaBlock);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("coloredwood".equals(p.modId)&&p.shimBlock.getClass().getName().equals("BlockColoredStairs")){
                    model=new com.legacybridge.client.LegacyBlockModelColoredStairs((net.minecraft.core.block.Block)p.btaBlock,nsid);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if(p.shimBlock instanceof net.minecraft.src.Block bs&&LegacyWecraftCompat.block(p.modId,bs)){
                    model=new com.legacybridge.client.LegacyBlockModelWecraft((net.minecraft.core.block.Block)p.btaBlock,bs);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("minefactory".equals(p.modId)&&p.shimBlock instanceof net.minecraft.src.Block bs&&java.util.Set.of("BlockFactoryPlanter","BlockFactoryHarvester").contains(bs.getClass().getName())){
                    model=new com.legacybridge.client.LegacyBlockModelMineFactory((net.minecraft.core.block.Block)p.btaBlock,bs);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("materialmaniacs".equals(p.modId)&&customRt==10&&p.shimBlock instanceof net.minecraft.src.Block bs){
                    model=new com.legacybridge.client.LegacyBlockModelSourceStairs((net.minecraft.core.block.Block)p.btaBlock,bs);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if(p.shimBlock instanceof net.minecraft.src.Block bs&&(bs.legacyStairBase!=null||customRt==10&&!custom)){
                    model=new com.legacybridge.client.LegacyBlockModelStairs((net.minecraft.core.block.Block)p.btaBlock);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if("icemod".equals(p.modId)&&p.shimBlock.getClass().getName().equals("BlockBlueFire")){
                    model=new net.minecraft.client.render.block.model.BlockModelFire((net.minecraft.core.block.Block)p.btaBlock);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if(p.shimBlock instanceof net.minecraft.src.BlockFire){
                                                                           
                                                                              
                                                                           
                    model=new net.minecraft.client.render.block.model.BlockModelFire((net.minecraft.core.block.Block)p.btaBlock);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,"minecraft:block/fire");
                } else if (("castlegates".equals(p.modId)&&p.shimBlock.getClass().getName().equals("BlockCastleGate"))||("garages".equals(p.modId)&&p.shimBlock.getClass().getName().equals("BlockGarage"))) {
                    model=new com.legacybridge.client.LegacyBlockModelCastleGate((net.minecraft.core.block.Block)p.btaBlock);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if (p.shimBlock instanceof net.minecraft.src.Block bs&&LegacyEquivalentExchangeCompat.privateCube(p.modId,bs)) {
                    model=new com.legacybridge.client.LegacyBlockModelEquivalentExchange((net.minecraft.core.block.Block)p.btaBlock,bs);
                    model.getClass().getMethod("setAllTextures",String.class).invoke(model,nsid);
                } else if (p.shimBlock.getClass().getName().equals("BC_BlockBanner")) {
                    model=new com.legacybridge.client.LegacyBlockModelCustom((net.minecraft.core.block.Block)p.btaBlock,p.shimBlock,
                        com.legacybridge.LegacyShapeRegistry.customModelMod(customRt),customRt);
                } else if (AdvizeCurtainModels.generated(p)) {
                    model = new com.legacybridge.client.LegacyBlockModelCurtain(
                            (net.minecraft.core.block.Block) p.btaBlock,
                            (org.useless.dragonfly.data.block.BlockModelData) modelData, nsid);
                } else if (p.shimBlock instanceof net.minecraft.src.Block
                        && "portal".equals(((net.minecraft.src.Block) p.shimBlock).lb$shapeTag())) {
                    model = new com.legacybridge.client.LegacyBlockModelPortal(
                            (net.minecraft.core.block.Block) p.btaBlock,
                            (org.useless.dragonfly.data.block.BlockModelData) modelData, nsid);
                } else if (p.shimBlock instanceof net.minecraft.src.Block
                        && "torch".equals(((net.minecraft.src.Block) p.shimBlock).lb$shapeTag())) {
                    model = new net.minecraft.client.render.block.model.generic.BlockModelGenericTorch(
                                    (net.minecraft.core.block.Block) p.btaBlock, nsid);
                } else if (cable) {
                                                                             
                                                                
                    nCable++;
                    model = new com.legacybridge.client.LegacyBlockModelCable(
                                    (net.minecraft.core.block.Block) p.btaBlock,
                                    p.shimBlock, nsid);
                                                                               
                                                                              
                                                                             
                                                                            
                    try {
                        Method setAll = model.getClass().getMethod("setAllTextures", String.class);
                        setAll.invoke(model, nsid);
                    } catch (Throwable ignored) {
                    }
                } else if (rail) {
                                                                          
                                                                       
                    nRail++;
                    model = new com.legacybridge.client.LegacyBlockModelRail(
                                    (net.minecraft.core.block.Block) p.btaBlock,
                                    p.shimBlock, nsid);
                                                                           
                    try {
                        Method setAll = model.getClass().getMethod("setAllTextures", String.class);
                        setAll.invoke(model, nsid);
                    } catch (Throwable ignored) {
                    }
                } else if (door) {
                                                                              
                                                                             
                                                                               
                                                                             
                                                                 
                    nDoor++;
                    model = new com.legacybridge.client.LegacyBlockModelDoor(
                                    (net.minecraft.core.block.Block) p.btaBlock, nsid,
                                    LegacyContentRegistry.metaModelIds(p, nsid));
                    try {
                        Method setAll = model.getClass().getMethod("setAllTextures", String.class);
                        setAll.invoke(model, nsid);
                    } catch (Throwable ignored) {
                    }
                } else if (cross && "pamdesertcraft".equals(p.modId)
                        && "BlockPamCactusFruitCrop".equals(p.shimBlock.getClass().getName())
                        && LegacyContentRegistry.isMultiMetaBlock(p)) {
                                                                               
                                                                                    
                    model=new com.legacybridge.client.LegacyBlockModelMulti((net.minecraft.core.block.Block)p.btaBlock,
                            (org.useless.dragonfly.data.block.BlockModelData)modelData,LegacyContentRegistry.metaModelIds(p,nsid));
                } else if (cross && crossCtor != null && !LegacyContentRegistry.isMultiMetaBlock(p)) {
                    nCross++;
                                                                               
                                                                               
                                                                     
                    model = crossCtor.newInstance(p.btaBlock);
                    try {
                        Method setAll = model.getClass().getMethod("setAllTextures", String.class);
                        setAll.invoke(model, nsid);
                    } catch (Throwable ignored) {
                    }
                } else if (cross && LegacyContentRegistry.isMultiMetaBlock(p)) {
                                                                            
                                                                         
                                                                          
                    nCrossMulti++;
                    String[] metaIds = LegacyContentRegistry.metaModelIds(p, nsid);
                    String[] texIds = new String[16];
                    for (int i = 0; i < 16 && metaIds != null; i++) {
                        texIds[i] = metaIds[i] != null ? metaIds[i] : null;
                    }
                    model = new com.legacybridge.client.LegacyBlockModelCrossMulti(
                                    (net.minecraft.core.block.Block) p.btaBlock, nsid, texIds);
                } else if (AdvizeGateModels.generated(p)) {
                    model = new com.legacybridge.client.LegacyBlockModelAdvizeGate(
                            (net.minecraft.core.block.Block) p.btaBlock,
                            (org.useless.dragonfly.data.block.BlockModelData) modelData, nsid);
                } else if (LegacyPremiumWoodCompat.leaves(p.modId,p.shimBlock)||LegacyPremiumWoodCompat.planks(p.modId,p.shimBlock)) {
                    model=new com.legacybridge.client.LegacyBlockModelMulti(
                            (net.minecraft.core.block.Block)p.btaBlock,
                            (org.useless.dragonfly.data.block.BlockModelData)modelData,LegacyContentRegistry.metaModelIds(p,nsid));
                } else if (custom) {
                                                                                 
                                                                                 
                                                                               
                                                                                
                                                                    
                    nCustom++;
                    if (nCustom <= 8) Logger.info("[client] custom block model: " + nsid);
                    model = new com.legacybridge.client.LegacyBlockModelCustom(
                                    (net.minecraft.core.block.Block) p.btaBlock,
                                    p.shimBlock,
                                    com.legacybridge.LegacyShapeRegistry.customModelMod(customRt),
                                    customRt);
                    try {
                        Method setAll = model.getClass().getMethod("setAllTextures", String.class);
                        setAll.invoke(model, nsid);
                    } catch (Throwable ignored) {
                    }
                } else if (LegacyGlowMushCompat.exactPoison(p)) {
                                                                                                
                    var cloud = new net.minecraft.client.render.block.model.BlockModelTransparent(
                            (net.minecraft.core.block.Block)p.btaBlock,true);
                    cloud.setAllTextures(nsid);
                    cloud.onRenderLayer(1);
                    model=cloud;
                } else if (isGlassFamily(p) && LegacyContentRegistry.isMultiMetaBlock(p)
                        && !"onewayglass".equals(p.modId)) {
                                                                                  
                                                                               
                    int pass=p.shimBlock instanceof net.minecraft.src.Block b?b.getRenderBlockPass():0;
                    model=new com.legacybridge.client.LegacyBlockModelTransparentMulti(
                            (net.minecraft.core.block.Block)p.btaBlock,nsid,pass==1?1:0,LegacyContentRegistry.metaModelIds(p,nsid));
                } else if (isGlassFamily(p) && !("onewayglass".equals(p.modId)&&LegacyContentRegistry.isMultiMetaBlock(p))) {
                                                                               
                                                                                  
                                                                               
                                                                               
                                                                              
                                              
                    try {
                        Class<?> transCls = Class.forName("net.minecraft.client.render.block.model.BlockModelTransparent");
                        Constructor<?> tc = null;
                        for (Constructor<?> c : transCls.getDeclaredConstructors()) {
                            Class<?>[] pt = c.getParameterTypes();
                            if (pt.length == 2 && pt[0] == Class.forName("net.minecraft.core.block.Block")
                                            && pt[1] == boolean.class) {
                                tc = c;
                                tc.setAccessible(true);
                                break;
                            }
                        }
                        if (tc != null) {
                            model = tc.newInstance(p.btaBlock, Boolean.FALSE);
                            try {
                                Method setAll = model.getClass().getMethod("setAllTextures", String.class);
                                setAll.invoke(model, nsid);
                            } catch (Throwable ignored) {
                            }
                        } else {
                            model = ctor.newInstance(p.btaBlock, modelData);
                        }
                    } catch (Throwable t) {
                        model = ctor.newInstance(p.btaBlock, modelData);
                    }
                } else if (LegacyContentRegistry.isMultiMetaBlock(p)) {
                                                                               
                                                                     
                                                                          
                                                                   
                    String[] metaIds = LegacyContentRegistry.metaModelIds(p, nsid);
                    model = new com.legacybridge.client.LegacyBlockModelMulti(
                                    (net.minecraft.core.block.Block) p.btaBlock,
                                    (org.useless.dragonfly.data.block.BlockModelData) modelData, metaIds,
                                    LegacyContentRegistry.isIc2MachineBlock(p.shimBlock) ? nsid : null);
                } else {
                    model = ctor.newInstance(p.btaBlock, modelData);
                }
                addDispatch2.invoke(instance, p.btaBlock, model);
                LEGACY_DISPATCHED.add(p.btaBlock);
                n++;
            } catch (Throwable t) {
                Logger.warn("[client] block model failed for " + p.modId + ":" + p.slug + " (" + t + ")"
                                + (t.getCause() != null ? " CAUSE: " + t.getCause() : ""));
            }
        }
        Logger.info("[client] block models registered: " + n + (skipped > 0 ? " (skipped " + skipped + ")" : "")
                        + " [cross=" + nCross + " crossMulti=" + nCrossMulti + " cable=" + nCable
                        + " rail=" + nRail + " door=" + nDoor + "]");
    }

                                                                               

                                                                         
                                                                           
                                                                
    private static boolean isExplicitDebugBlockName(String value) {
        if (value == null) return false;
        String key = value.toLowerCase(java.util.Locale.ROOT)
                .replaceFirst("_[0-9]+$", "").replaceAll("[^a-z0-9]", "");
        return key.equals("debug") || key.equals("debugblock") || key.equals("blockdebug")
                || key.equals("testblock") || key.equals("blocktest")
                || key.equals("dummyblock") || key.equals("blockdummy")
                || key.equals("placeholderblock") || key.equals("blockplaceholder");
    }

                                                                              
    private static boolean isTechnicalCreativeBlock(LegacyContentRegistry.PendingBlock p) {
        String cls = p.shimBlock == null ? "" : p.shimBlock.getClass().getName();
        String simple = cls.substring(cls.lastIndexOf('.') + 1);
        if(LegacyWecraftCompat.hidden(p))return true;
        if (isExplicitDebugBlockName(p.slug) || isExplicitDebugBlockName(p.display)
                || isExplicitDebugBlockName(simple)) return true;
                                                                          
                                                                           
                                                                       
        if(p.shimBlock instanceof net.minecraft.src.BlockContainer container&&container.blockHardness<0&&p.display!=null){
            String lower=p.display.toLowerCase(java.util.Locale.ROOT);
            if(lower.contains("unbreakable")&&lower.contains("inventory storage"))return true;
        }
                                                                          
                                                                       
        if("2by2".equals(p.modId)&&(cls.equals("E22_BlockStep")||cls.equals("E22_BlockCoalStep")))try{
            if(p.shimBlock.getClass().getField("fullStep").get(p.shimBlock)==p.shimBlock&&
               p.shimBlock.getClass().getField("halfStep").get(p.shimBlock)!=p.shimBlock)return true;
        }catch(ReflectiveOperationException ignored){}
                                                                                    
        if("allocator".equals(p.modId)&&cls.equals("BlockFan"))try{
            var active=p.shimBlock.getClass().getDeclaredField("isActive");active.setAccessible(true);
            if(active.getBoolean(p.shimBlock))return true;
        }catch(ReflectiveOperationException ignored){}
                                                                          
                                                                           
                                                                                
                                                                                
        if ("ic2".equals(p.modId)) {
            if (cls.equals("ic2.BlockMiningTip") || cls.equals("ic2.BlockResin")
                    || cls.equals("ic2.BlockDynamite") || cls.equals("ic2.BlockIC2Door")
                    || cls.equals("ic2.BlockCable")) return true;
        }
                                                                         
                                                                           
                                                                             
        if ("beer".equals(p.modId)) {
            if (cls.equals("BlockPompe") && p.legacyId == 168
                    || cls.equals("BlockTonneau") && p.legacyId == 163
                    || cls.equals("BlockCropRice") && p.legacyId == 165
                    || cls.equals("BlockCropMalt") && p.legacyId == 166) return true;
        }
                                                                      
                                                                         
                                                                     
        if ("nether".equals(p.modId)) {
            if (cls.equals("BlockNFurnace") && p.slug != null
                    && p.slug.matches("activefurnace(?:_[0-9]+)?")) return true;
            if (cls.equals("BlockNDoor") || cls.equals("BlockNetherCrops")
                    || cls.equals("BlockNetherReed")) return true;
        }
                                                                      
                                                                             
        if ("sunday_drive".equals(p.modId)&&simple.equals("BlockHeadlightBlock"))return true;
        if ("camping".equals(p.modId)&&simple.equals("BlockFabricDoor"))return true;
        if ("fcbetterthanwolves".equals(p.modId)&&simple.equals("FCBlockStokedFire"))return true;
        return p.btaBlock instanceof net.minecraft.core.block.Block<?> b
                && b.hasTag(net.minecraft.core.block.tag.BlockTags.NOT_IN_CREATIVE_MENU);
    }

    private static void applyCreativeMenu() throws Exception {
        Class<?> menu = Class.forName("net.minecraft.core.player.inventory.menu.MenuInventoryCreative");
        Field f = menu.getDeclaredField("creativeContents");
        f.setAccessible(true);
        Object listObj = f.get(null);
        if (!(listObj instanceof List)) {
            Logger.warn("[client] creativeContents is not a List; creative wiring skipped");
            return;
        }
        List<Object> contents = castList(listObj);
        int n = 0;
                                                                         
                                                                          
                                                                           
                                                                                  
        java.util.Set<Object> seenItems = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        int itemVariants = 0;
        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
            if (p.btaItem == null || !p.registered) continue;
            if(p.shimItem instanceof net.minecraft.src.Item original&&LegacyE22Compat.nativeStock(original)!=null)continue;
            if(LegacyXieCompat.hideAlias(p)||LegacyXieCompat.hiddenDebug(p)||LegacyWecraftCompat.hiddenItem(p))continue;
            if (p.btaItem instanceof net.minecraft.core.item.Item nativeItem
                    && nativeItem.hasTag(net.minecraft.core.item.tag.ItemTags.NOT_IN_CREATIVE_MENU)) continue;
                                                                               
                                                                                
            if (p.btaItem instanceof net.minecraft.src.ItemBlock
                    || p.shimItem instanceof net.minecraft.src.ItemBlock) continue;
            if (!seenItems.add(p.btaItem)) continue;
            try {
                Object stack = Class.forName("net.minecraft.core.item.Item")
                        .getMethod("getDefaultStack").invoke(p.btaItem);
                contents.add(stack);
                n++;
                                                                             
                                                                               
                                                                             
                                                                               
                                                                               
                                                                           
                                                                            
                boolean subtypes;
                if (p.btaItem instanceof net.minecraft.src.Item) {
                    try {
                        subtypes = ((net.minecraft.src.Item) p.btaItem).toCore().getHasSubtypes();
                    } catch (Throwable t) {
                        subtypes = ((net.minecraft.src.Item) p.btaItem).hasSubtypes;
                    }
                } else {
                    subtypes = false;
                }
                if (subtypes) {
                    try {
                        Class<?> stackCls0 = Class.forName("net.minecraft.core.item.ItemStack");
                        java.lang.reflect.Constructor<?> ctor0 = stackCls0.getConstructor(
                                        Class.forName("net.minecraft.core.item.Item"), int.class, int.class);
                        java.util.Set<String> seenKeys = new java.util.HashSet<String>();
                        for (int meta = 0; meta < 16; meta++) {
                            String key;
                            try {
                                                                               
                                                                            
                                                                               
                                                                 
                                net.minecraft.src.ItemStack shimStack = new net.minecraft.src.ItemStack(
                                                p.legacyId, 1, meta);
                                key = ((net.minecraft.src.Item) p.btaItem).getItemNameIS(shimStack);
                            } catch (Throwable t) {
                                key = null;
                            }
                                                                                       
                                                                                        
                                                                                         
                            boolean valid=key!=null&&!key.isBlank()&&!key.contains("null");
                            boolean first=valid&&seenKeys.add(key);
                            if(meta==0)continue;                                      
                            String explicit=LegacyContentRegistry.itemVariantNameKey(p.shimItem,meta);
                            if(explicit==null&&!first)continue;
                            Object st = ctor0.newInstance(p.btaItem, 1, meta);
                            contents.add(st);
                            itemVariants++;
                        }
                    } catch (Throwable t) {
                        Logger.warn("[client] item meta-scan failed for " + p.modId + ":" + p.slug + " (" + t + ")");
                    }
                }
            } catch (Throwable t) {
                Logger.warn("[client] creative stack failed for " + p.modId + ":" + p.slug + " (" + t + ")");
            }
        }
        Class<?> stackCls = Class.forName("net.minecraft.core.item.ItemStack");
        Class<?> itemCls = Class.forName("net.minecraft.core.item.Item");
        java.lang.reflect.Constructor<?> stackCtor = stackCls.getConstructor(
                Class.forName("net.minecraft.core.item.IItemConvertible"), int.class, int.class);
        java.lang.reflect.Method langKey = itemCls.getMethod("getLanguageKey", stackCls);
        int metaEntries = 0;
        int hiddenBlocks = 0, invalidVariants = 0;
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.btaBlock == null) continue;
            if (isTechnicalCreativeBlock(p)) {
                hiddenBlocks++;
                Logger.info("[client] hidden technical creative block " + p.modId + ":" + p.slug);
                continue;
            }
            try {
                                                                          
                                                                           
                                                                         
                                                                           
                java.util.Set<String> seenKeys = new java.util.HashSet<String>();
                net.minecraft.src.ItemBlock provider = LegacyContentRegistry.creativeBlockNameProvider(p);
                                                                              
                                                                         
                                                                             
                                                                                     
                if(provider!=null&&"redpowerwiring".equals(p.modId)&&
                    "eloraam.wiring.ItemRedwire".equals(provider.getClass().getName())){
                    java.util.Set<Integer> already=new java.util.HashSet<>();
                    for(Object v:contents)if(v instanceof net.minecraft.core.item.ItemStack stack&&stack.getItem()==((net.minecraft.core.block.Block<?>)p.btaBlock).asItem())already.add(stack.getMetadata());
                    for(int type:new int[]{0,1,2,3,16,17,18,19,20,21,22,23,24,25,26,32,33}){
                        int limit=(type==1)?1:(type==2||type==3)?16:256;
                        for(int material=0;material<limit;material++){
                            int damage=(type<<8)|material;
                            if(already.contains(damage))continue;
                            try{
                                String key=provider.getItemNameIS(new net.minecraft.src.ItemStack(provider,1,damage));
                                if(key==null||key.isBlank()||key.contains("null"))continue;
                                Object stack=stackCtor.newInstance(p.btaBlock,1,damage);
                                contents.add(stack);already.add(damage);metaEntries++;
                            }catch(RuntimeException|LinkageError rejected){invalidVariants++;}
                        }
                    }
                    n++;continue;
                }
                boolean[] validMeta = new boolean[16];
                boolean providerHasValidMeta = false;
                if (provider != null) {
                    for (int meta = 0; meta < validMeta.length; meta++) {
                        try {
                            String name = provider.getItemNameIS(new net.minecraft.src.ItemStack(provider, 1, meta));
                            validMeta[meta] = name != null && !name.isBlank() && !"null".equalsIgnoreCase(name);
                            providerHasValidMeta |= validMeta[meta];
                        } catch (RuntimeException | LinkageError incompatibleMeta) {
                                                                                    
                        }
                    }
                }
                int metaLimit=LegacyUsefulTntCompat.cube(p)?3:16;
                if ("2by2".equals(p.modId)&&java.util.Set.of("E22_BlockTopiary","E22_BlockBranch").contains(p.shimBlock.getClass().getName())&&LegacyContentRegistry.hasExplicitBlockVariant(p,2))metaLimit=3;
                for (int meta = 0; meta < metaLimit; meta++) {
                                                                         
                                                                              
                                                                         
                    if (providerHasValidMeta && !validMeta[meta] && !LegacyContentRegistry.hasExplicitBlockVariant(p,meta)) {
                        invalidVariants++;
                        continue;
                    }
                    Object st = stackCtor.newInstance(p.btaBlock, 1, meta);
                    Object nativeItem = stackCls.getMethod("getItem").invoke(st);
                    if (nativeItem instanceof net.minecraft.core.item.Item it
                            && it.hasTag(net.minecraft.core.item.tag.ItemTags.NOT_IN_CREATIVE_MENU)) continue;
                                                                            
                                                                          
                    String key = LegacyContentRegistry.hasExplicitBlockVariant(p,meta)
                            ? LegacyContentRegistry.blockNameKey(p.btaBlock,meta)
                            : String.valueOf(langKey.invoke(nativeItem, st));
                    if (!seenKeys.add(key)) continue;
                    contents.add(st);
                    metaEntries++;
                }
                n++;
            } catch (Throwable t) {
                Logger.warn("[client] creative stack failed for " + p.modId + ":" + p.slug + " (" + t + ")");
            }
        }
        Logger.info("[client] creative menu entries appended: " + n + " blocks, " + metaEntries + " block stacks (meta-scan), " + itemVariants + " item variants; hidden " + hiddenBlocks
                + " technical blocks, " + invalidVariants + " invalid metadata slots");
    }

    @SuppressWarnings("unchecked")
    private static List<Object> castList(Object o) {
        return (List<Object>) o;
    }

                                                                               

                                                                                 
                                                                                
                                                                                 
    private static void checkTextures() throws Exception {
        Class<?> tr = Class.forName("net.minecraft.client.render.texture.stitcher.TextureRegistry");
        Method hasTexture = tr.getMethod("hasTexture", String.class);
        int n = 0, itemOk = 0, itemBad = 0, blockOk = 0, blockBad = 0;
        String firstMiss = null;
        for (LegacyContentRegistry.PendingItem p : LegacyContentRegistry.items()) {
            if (p.btaItem == null) continue;
            n++;
                                                                             
                                                                                 
            String probe = LegacyContentRegistry.namespaceIdOf(p.btaItem, p.modId + ":item/" + p.slug);
            if (Boolean.TRUE.equals(hasTexture.invoke(null, probe))) {
                itemOk++;
            } else {
                itemBad++;
                if (firstMiss == null) firstMiss = probe;
            }
        }
        for (LegacyContentRegistry.PendingBlock p : LegacyContentRegistry.blocks()) {
            if (p.btaBlock == null) continue;
            n++;
            String probe = LegacyContentRegistry.namespaceIdOf(p.btaBlock, p.modId + ":block/" + p.slug);
            if (Boolean.TRUE.equals(hasTexture.invoke(null, probe))) {
                blockOk++;
            } else {
                blockBad++;
                if (firstMiss == null) firstMiss = probe;
            }
        }
        Logger.info("[client] textures resolved: items " + itemOk + "/" + (itemOk + itemBad)
                + ", blocks " + blockOk + "/" + (blockOk + blockBad) + " of " + n + " probed by real nsid"
                + (firstMiss != null ? " (first missing: " + firstMiss + ")" : " (all)"));
        if (itemBad + blockBad > 0) {
                                                                                   
            try {
                Class.forName("net.minecraft.core.data.registry.Registries");                 
                tr.getMethod("init").invoke(null);
                Object mc = Class.forName("net.minecraft.client.Minecraft")
                        .getMethod("getMinecraft").invoke(null);
                Object tm = mc.getClass().getField("textureManager").get(mc);
                List<Object> errors = new ArrayList<Object>();
                tm.getClass().getMethod("refreshTextures", List.class).invoke(tm, errors);
                boolean itemOk2 = Boolean.TRUE.equals(hasTexture.invoke(null,
                        firstMiss != null ? firstMiss : "legacybridge:probe"));
                Logger.info("[client] atlas re-init + re-stitch done, first-miss resolved: " + itemOk2
                        + (errors.isEmpty() ? "" : ", errors: " + errors.size()));
            } catch (Throwable t) {
                Logger.warn("[client] atlas re-init failed: " + t);
            }
        }
    }
}
