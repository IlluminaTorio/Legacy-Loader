package com.legacybridge;

import java.io.File;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

   
                                                                            
                                                                      
  
                                                                            
                                                                
   
public class LegacyRegistryBridge {

                                                                        
    private static final String[] BLOCK_CLASSES = {
            "net.minecraft.core.block.Block", "net.minecraft.src.Block", "Block"
    };
    private static final String[] ITEM_CLASSES = {
            "net.minecraft.core.item.Item", "net.minecraft.src.Item", "Item"
    };

    private final Class<?> btaBlockClass = ReflectionHelper.classForName(BLOCK_CLASSES);
    private final Class<?> btaItemClass = ReflectionHelper.classForName(ITEM_CLASSES);

    private final List<Object> registeredBlocks = new ArrayList<Object>();
    private final List<Object> registeredItems = new ArrayList<Object>();
    private final List<String> displayNames = new ArrayList<String>();
    private final List<String> recipes = new ArrayList<String>();
    private final List<String> smelting = new ArrayList<String>();

    private int nextBlockId = 4096;                                  
    private int nextItemId = 32000;

    public Class<?> blockClass() {
        return btaBlockClass;
    }

    public Class<?> itemClass() {
        return btaItemClass;
    }

                                                                              

    public void registerBlock(LegacyModContainer owner, Object block) {
        if (block == null) return;
        String modId = owner == null ? "?" : owner.id;
        Integer legacyId = readBlockId(block);
                                                                               
                                                                          
        registeredBlocks.add(block);
        String label = block.getClass().getName() + " legacyId=" + legacyId;
        if (owner != null) owner.registeredBlocks.add(label);
        BridgeRuntime.REGISTRY_LOG.add(new String[]{modId, "block-shim", label});
        Logger.info("RegisterBlock[" + modId + "] " + label);
    }

    private Integer readBlockId(Object block) {
        for (String fname : new String[]{"id", "blockID", "ca", "bF"}) {
            try {
                Field f = block.getClass().getField(fname);
                if (f.getType() == int.class) return f.getInt(block);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private boolean tryPatchBlockId(Object block, int newId) {
        for (Class<?> c = block.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (String fname : new String[]{"id", "blockID"}) {
                try {
                    Field f = c.getDeclaredField(fname);
                    if (f.getType() != int.class) continue;
                    f.setAccessible(true);
                    Field mod = Field.class.getDeclaredField("modifiers");
                    mod.setAccessible(true);
                    mod.setInt(f, f.getModifiers() & ~Modifier.FINAL);
                    f.setInt(block, newId);
                    return true;
                } catch (Throwable ignored) {
                                                                                              
                }
            }
        }
        return false;
    }

                                                                               

    public void addItem(LegacyModContainer owner, Object item) {
        if (item == null) return;
        registeredItems.add(item);
        String label = item.getClass().getName();
        if (owner != null) owner.registeredItems.add(label);
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "item", label});
    }

                                                                               

    public void addName(LegacyModContainer owner, Object instance, String name) {
        String label = (instance == null ? "null" : instance.getClass().getSimpleName()) + " = \"" + name + "\"";
        displayNames.add((owner == null ? "?" : owner.id) + ": " + label);
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "name", label});
        Logger.info("AddName[" + (owner == null ? "?" : owner.id) + "] " + label);
        if (instance == null) return;
        boolean named = trySetStringField(instance, "itemName", name);
        if (!named) named = trySetStringField(instance, "name", name);
        if (!named) tryInvokeSetter(instance, new String[]{"setName", "setTranslatedName", "setLanguageKey"}, name);
    }

    private boolean trySetStringField(Object target, String field, String value) {
        try {
            Field f = target.getClass().getField(field);
            if (f.getType() == String.class && !Modifier.isFinal(f.getModifiers())) {
                f.set(target, value);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private boolean tryInvokeSetter(Object target, String[] names, String value) {
        for (String n : names) {
            Method m = ReflectionHelper.findMethod(target.getClass(), n, value);
            if (m != null) {
                ReflectionHelper.invoke(m, target, value);
                return true;
            }
        }
        return false;
    }

                                                                              

    public void addRecipe(LegacyModContainer owner, Object output, Object[] params) {
        String modId = owner == null ? "legacy" : owner.id;
        String desc = describeRecipe(output, params);
        recipes.add(modId + ": " + desc);
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "recipe-legacy", desc});
        Logger.info("AddRecipe[" + modId + "] " + desc);
        LegacyRecipeBridge.addShaped(modId, output, params);
    }

    public void addShapelessRecipe(LegacyModContainer owner, Object output, Object[] params) {
        String modId = owner == null ? "legacy" : owner.id;
        String desc = describeRecipe(output, params);
        recipes.add(modId + ": shapeless " + desc);
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "shapeless-legacy", desc});
        Logger.info("AddShapelessRecipe[" + modId + "] " + desc);
        LegacyRecipeBridge.addShapeless(modId, output, params);
    }

    public void addSmelting(LegacyModContainer owner, int input, Object output) {
        String modId = owner == null ? "legacy" : owner.id;
        String desc = "input=" + input + " -> " + output;
        smelting.add(modId + ": " + desc);
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "smelting-legacy", desc});
        Logger.info("AddSmelting[" + modId + "] " + desc);
        LegacyRecipeBridge.addSmelting(modId, input, output);
    }

    public void addSmeltingWithDamage(LegacyModContainer owner, int input, int damage, Object output) {
        String modId = owner == null ? "legacy" : owner.id;
        String desc = "input=" + input + ":" + damage + " -> " + output;
        smelting.add(modId + ": " + desc);
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "smelting-legacy", desc});
        Logger.info("AddSmelting[" + modId + "] " + desc);
        LegacyRecipeBridge.addSmeltingWithDamage(modId, input, damage, output);
    }

    private String describeRecipe(Object output, Object[] params) {
                                                                              
                                                                         
        try {
            StringBuilder sb = new StringBuilder();
            appendDesc(sb, output);
            sb.append(" <- ");
            for (Object o : params) {
                if (o != null && o.getClass().isArray()) {
                    Object[] arr = (Object[]) o;
                    for (Object a : arr) appendDesc(sb, a).append(",");
                } else {
                    appendDesc(sb, o).append(",");
                }
            }
            return sb.toString();
        } catch (Throwable t) {
            return "<recipe " + (output == null ? "?" : output.getClass().getName()) + ">";
        }
    }

    private static StringBuilder appendDesc(StringBuilder sb, Object o) {
        try {
            sb.append(o);
        } catch (Throwable t) {
            sb.append("<").append(o == null ? "null" : o.getClass().getSimpleName()).append(">");
        }
        return sb;
    }

                                                                              

    public void registerTileEntity(LegacyModContainer owner, Class<?> tileClass, String id) {
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "tileentity",
                tileClass.getName() + " = " + id});
        Logger.info("RegisterTileEntity[" + (owner == null ? "?" : owner.id) + "] "
                + tileClass.getName() + " = " + id);
        registerWithBtaDispatcher(tileClass, id, owner == null ? null : owner.id);
    }

                                                                           
    private final java.util.Set<String> usedDispatcherPaths = new java.util.HashSet<String>();

       
                                                                                      
                                                                                     
                                                                                 
      
                                                                                     
                                                                                   
                                                                                   
                                                       
       
    private void registerWithBtaDispatcher(Class<?> tileClass, String id, String ownerModId) {
        try {
            Class<?> teBase = Class.forName("net.minecraft.core.block.entity.TileEntity");
            if (!teBase.isAssignableFrom(tileClass)) {
                Logger.warn("[TE] " + tileClass.getName() + " does not extend BTA TileEntity"
                        + " (shim hierarchy broken?); skipping dispatcher mapping");
                return;
            }
            Class<?> nsidClass = Class.forName("net.minecraft.core.util.collection.NamespaceID");
            Class<?> dispatcher = Class.forName("net.minecraft.core.block.entity.TileEntityDispatcher");
            String path = sanitizeId(id);
            if (ownerModId != null && ownerModId.length() > 0) {
                path = sanitizeId(ownerModId) + "/" + path;
            }
            if (!usedDispatcherPaths.add(path)) {
                String cls = sanitizeId(tileClass.getSimpleName());
                String alt = path + "/" + cls;
                int i = 1;
                while (!usedDispatcherPaths.add(alt)) {
                    alt = path + "/" + cls + "_" + (++i);
                }
                Logger.warn("[TE] dispatcher id collision on '" + path + "' ("
                        + tileClass.getName() + ") - using '" + alt + "'");
                path = alt;
            }
            Object nsid = nsidClass.getMethod("fromPool", String.class, String.class)
                    .invoke(null, "legacybridge", path);
            dispatcher.getMethod("addMapping", Class.class, nsidClass)
                    .invoke(null, tileClass, nsid);
            Logger.info("[TE] dispatcher map: " + tileClass.getName() + " -> legacybridge:" + path);
                                                                                
            try {
                Class<?> legacy = Class.forName(
                        "net.minecraft.core.block.entity.TileEntityDispatcher$Legacy");
                legacy.getMethod("addMapping", Class.class, String.class).invoke(null, tileClass, id);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Logger.error("[TE] dispatcher mapping FAILED for " + tileClass.getName()
                    + " (" + id + "): " + t, t);
        }
    }

    private static String sanitizeId(String s) {
        String v = (s == null || s.length() == 0) ? "te" : s.toLowerCase();
        StringBuilder b = new StringBuilder(v.length());
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '_' || c == '-' || c == '.' || c == '/') {
                b.append(c);
            } else {
                b.append('_');
            }
        }
        return b.toString();
    }

    public void registerEntityID(LegacyModContainer owner, Class<?> entityClass, String name, int id) {
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "entity",
                entityClass.getName() + " = " + name + ":" + id});
        Logger.info("RegisterEntityID[" + (owner == null ? "?" : owner.id) + "] "
                + entityClass.getName() + " = " + name + ":" + id);
    }

    public void addSpawn(LegacyModContainer owner, Class<?> entityClass, int weightedProb, int min,
                         int max, Object creatureType, Object biomes) {
        BridgeRuntime.REGISTRY_LOG.add(new String[]{owner == null ? "?" : owner.id, "spawn",
                entityClass.getName() + " w=" + weightedProb + " " + min + "-" + max});
        Logger.info("AddSpawn[" + (owner == null ? "?" : owner.id) + "] " + entityClass.getName()
                + " w=" + weightedProb + " " + min + "-" + max);
    }

    public Object minecraftInstance() {
                                                                                
                                                                             
                                                                              
        try {
            if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()
                    == net.fabricmc.api.EnvType.SERVER) return null;
        } catch (IllegalStateException | LinkageError ignored) { }
        try {
            Class<?> mc = Class.forName("net.minecraft.client.Minecraft");
            for (Field f : mc.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && f.getType() == mc) {
                    f.setAccessible(true);
                    return f.get(null);
                }
            }
        } catch (Throwable ignored) {
        }
        Logger.warn("Minecraft instance not found (getMinecraftInstance returns null)");
        return null;
    }

    private Class<?> registryOwner() {
        return ReflectionHelper.classForName(
                "net.minecraft.core.registry.Registry", "net.minecraft.src.Registry");
    }

                                                                              

    public static void dumpRegistered(java.nio.file.Path target) {
        try {
            File f = target.toFile();
            f.getParentFile().mkdirs();
            PrintWriter w = new PrintWriter(f, "UTF-8");
            w.println("# LegacyBridge registry dump");
            for (String[] e : BridgeRuntime.REGISTRY_LOG) {
                w.println(e[0] + "\t" + e[1] + "\t" + e[2]);
            }
            w.close();
        } catch (Throwable t) {
            Logger.error("registry dump failed", t);
        }
    }

                                                                              
        public void noteAnimation(Object anim,LegacyModContainer owner) {
                if(anim==null)return;
                if(owner!=null)animationOwners.put(anim,owner);
                if(!ANIMATIONS.contains(anim))ANIMATIONS.add(anim);
        }
        public LegacyModContainer animationOwner(Object anim){return animationOwners.get(anim);}
        private final java.util.Map<Object,LegacyModContainer> animationOwners=java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());
        public final java.util.List<Object> ANIMATIONS = new java.util.concurrent.CopyOnWriteArrayList<Object>();
}
