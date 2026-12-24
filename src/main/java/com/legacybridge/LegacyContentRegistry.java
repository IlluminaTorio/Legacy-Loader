package com.legacybridge;

import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

   
                                                          
  
                                                                              
                                                                               
                                                                               
                                                                            
                                                                                
                                       
  
                                                                             
                                                                           
                                                                          
                                                                   
                                                                            
                                                                  
  
                                                                               
                                                                                
                                                              
   
public final class LegacyContentRegistry {

    public static class PendingItem {
        public String modId;
        public int legacyId;
        public int btaSlot;
        public Object shimItem;
        public Object btaItem;                                                     
        public String display;                                   
        public String slug;
        public boolean registered;
    }

    public static class PendingBlock {
        public String modId;
        public int legacyId;
        public int btaId;
        public Object shimBlock;
        public Object btaBlock;                                                      
        public String display;
        public String slug;
        public boolean registered;
    }

    private static final Map<String, PendingItem> pendingItems = new LinkedHashMap<String, PendingItem>();
    private static final Map<String, PendingBlock> pendingBlocks = new LinkedHashMap<String, PendingBlock>();

                                                                           
                                                                             
                                                           
    private static final java.util.concurrent.ConcurrentHashMap<String, java.util.List<String>> MOD_SHEETS =
                    new java.util.concurrent.ConcurrentHashMap<String, java.util.List<String>>();
    private static final java.util.concurrent.ConcurrentHashMap<String, BufferedImage> MOD_SHEET_IMG =
                    new java.util.concurrent.ConcurrentHashMap<String, BufferedImage>();
    private static final List<String> namespaces = new ArrayList<String>();
    private static final Map<String, String> translations = new LinkedHashMap<String, String>();
    private static final java.util.Set<Object> explicitlyNamedItems=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    private static final java.util.Set<String> explicitLocalizationKeys=new java.util.HashSet<>();
    private static final java.util.Set<String> usedNsids = new java.util.HashSet<String>();
                                                                         
    private static final Map<String, String> legacyNames = new LinkedHashMap<String, String>();
                                                                              
                                                                              
    private static final Map<String,String> ownerLocalization=new LinkedHashMap<>();
    private static String ownerName(String owner,String internal){return owner+"\t"+internal;}
    public static synchronized String itemCallbackNameKey(Object item,int meta,String internal){
        if(internal==null||internal.isBlank())return null;
        PendingItem p=itemOf(item);if(p==null||!p.registered||p.slug==null)return null;
        String raw=internal.endsWith(".name")?internal.substring(0,internal.length()-5):internal;
        String stripped=raw.startsWith("item.")?raw.substring(5):raw;
        String display=ownerLocalization.get(ownerName(p.modId,raw));
        if(display==null)display=ownerLocalization.get(ownerName(p.modId,stripped));
        if(display==null)return null;
        String key="item."+p.modId+"."+p.slug+"."+meta;
        if(!display.equals(translations.get(key+".name"))){
            putTranslation(key+".name",display);
            String desc=LegacyConfigManager.descriptionFor(p.modId,"item",p.slug,p.shimItem.getClass().getName(),display,meta,p.display);
            if(desc!=null)putTranslation(key+".desc",desc);
            if(finalized)applyTranslations();
        }
        return key;
    }
                                                                                                      
                                                                                            
    private static final Map<Object, net.minecraft.src.ItemBlock> customBlockNameProviders = new java.util.IdentityHashMap<>();
    private static final Map<net.minecraft.src.ItemBlock, Object> nativeBlocksByCustomItem = new java.util.IdentityHashMap<>();
                                                                                  
    private static final Map<Object, Map<Integer,String>> explicitBlockVariantNames = new java.util.IdentityHashMap<>();
    public static boolean hasExplicitBlockVariant(PendingBlock block, int meta) {
        Map<Integer,String> labels = explicitBlockVariantNames.get(block.shimBlock);
        return labels != null && labels.containsKey(meta);
    }

                                                                                
                                                                                  
    private static final Map<Object, Map<Integer,String>> explicitItemVariantNames = new java.util.IdentityHashMap<>();
    public static String itemVariantNameKey(Object item, int meta) {
        Map<Integer,String> labels=explicitItemVariantNames.get(item);
        if(labels==null || !labels.containsKey(meta))return null;
        PendingItem p=itemOf(item);
        if(p==null || !p.registered || p.slug==null)return null;
        return "item."+p.modId+"."+p.slug+"."+meta;
    }
    private static void registerItemNamesByMeta() {
        for(var e:explicitItemVariantNames.entrySet()) {
            PendingItem p=itemOf(e.getKey());
            if(p==null||!p.registered||p.slug==null)continue;
            for(var label:e.getValue().entrySet()){
                String key="item."+p.modId+"."+p.slug+"."+label.getKey();
                putTranslation(key+".name",label.getValue());
                String desc=LegacyConfigManager.descriptionFor(p.modId,"item",p.slug,p.shimItem.getClass().getName(),label.getValue(),label.getKey());
                if(desc!=null)putTranslation(key+".desc",desc);
            }
        }
    }

    private static final Map<Object, String[]> blockNamesByMeta = new java.util.IdentityHashMap<>();
    private static final Map<Object, String[]> blockItemNamesByMeta = new java.util.IdentityHashMap<>();

    public static String blockNameKey(Object block, int meta) {
        String[] keys = blockNamesByMeta.get(block);
        return keys == null ? null : keys[meta >= 0 && meta < keys.length ? meta : 0];
    }

    public static String blockItemNameKey(Object item, int meta) {
        String[] keys = blockItemNamesByMeta.get(item);
                                                                               
                                                                          
                                                                                    
        return keys == null || meta < 0 || meta >= keys.length ? null : keys[meta];
    }

       
                                                                             
                                                                        
                                                                           
                                                                            
       
    static net.minecraft.src.ItemBlock creativeBlockNameProvider(PendingBlock block) {
        return customBlockNameProviders.get(block.btaBlock);
    }

                                                                               
                                                                           
    public static net.minecraft.src.ItemBlock originalBlockItem(Object nativeBlock) {
        return customBlockNameProviders.get(nativeBlock);
    }

                                                                            
                                                                               
    public static Object nativeBlockForOriginalItem(net.minecraft.src.ItemBlock original) {
        return nativeBlocksByCustomItem.get(original);
    }

                                                                           
                                                                                 
    public static Integer pickDamageForMetadata(Object nativeBlock, int worldMeta) {
        if(worldMeta>=0&&worldMeta<3){for(PendingBlock p:pendingBlocks.values())if(p.btaBlock==nativeBlock&&LegacyUsefulTntCompat.cube(p))return worldMeta;}
        net.minecraft.src.ItemBlock original = originalBlockItem(nativeBlock);
        if (original == null) return null;
        for (int pass = -1; pass < 16; pass++) {
            int damage = pass == -1 ? worldMeta : pass;
            if (damage < 0 || damage > 15) continue;
            try {
                if (original.getPlacedBlockMetadata(damage) != worldMeta) continue;
                String name = original.getItemNameIS(new net.minecraft.src.ItemStack(original, 1, damage));
                if (name != null && !name.isBlank() && !"null".equalsIgnoreCase(name)) return damage;
            } catch (RuntimeException | LinkageError ignored) {}
        }
        return null;
    }

    private static void registerBlockNamesByMeta() {
        int count = 0;
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || p.btaBlock == null || p.slug == null) continue;
            String base = "tile." + p.modId + "." + p.slug;
            String[] keys = new String[16];
            java.util.Arrays.fill(keys, base);
            net.minecraft.src.ItemBlock nameProvider = customBlockNameProviders.get(p.btaBlock);
            if (nameProvider != null) {
                for (int meta = 0; meta < keys.length; meta++) {
                    try {
                        String internal = nameProvider.getItemNameIS(new net.minecraft.src.ItemStack(nameProvider, 1, meta));
                        if (internal == null || internal.isBlank()) continue;
                        if (internal.endsWith(".name")) internal = internal.substring(0, internal.length() - 5);
                                                                                    
                                                                                   
                                                                                       
                        String ordinary=nameProvider.getItemName();
                        if(internal.equals(ordinary)&&!explicitlyNamedItems.contains(nameProvider)
                                &&!explicitLocalizationKeys.contains(internal)&&!explicitLocalizationKeys.contains(internal+".name"))continue;
                        String stripped=internal.startsWith("tile.")||internal.startsWith("item.")?internal.substring(5):internal;
                        String display=ownerLocalization.get(ownerName(p.modId,internal));
                        if(display==null)display=ownerLocalization.get(ownerName(p.modId,stripped));
                        if(display==null)display=translations.get(internal + ".name");
                        if (display == null) display = translations.get(internal);
                        if (display == null) continue;
                        String variant = base + "." + meta;
                        putTranslation(variant + ".name", display);
                        String desc=LegacyConfigManager.descriptionFor(p.modId,"block",p.slug,p.shimBlock.getClass().getName(),display,meta);
                        if(desc!=null)putTranslation(variant+".desc",desc);
                        keys[meta] = variant;
                        count++;
                    } catch (RuntimeException | LinkageError ignored) {}
                }
                blockItemNamesByMeta.put(nameProvider, keys);
            }
                                                                              
                                                                             
                                                                             
            if("2by2".equals(p.modId)&&originalE22Armor()){
                String cl=p.shimBlock.getClass().getName();String label=null;int limit=0;
                if(cl.equals("E22_BlockTopiary")){label="Topiary Block";limit=3;}
                else if(cl.equals("E22_BlockBranch")){label="Branch Block";limit=3;}
                else if(cl.equals("E22_BlockDirectionalMarker")){label=p.legacyId==212?"Directional Marker - Glowing":"Directional Marker";limit=16;}
                if(limit>0){var source=explicitBlockVariantNames.computeIfAbsent(p.shimBlock,k->new LinkedHashMap<>());for(int i=0;i<limit;i++)source.put(i,label);}
            }
            if(LegacyUsefulTntCompat.cube(p)){
                var labels=explicitBlockVariantNames.computeIfAbsent(p.shimBlock,k->new LinkedHashMap<>());
                labels.put(0,"Cube TNT");labels.put(1,"Cube TNT (Medium)");labels.put(2,"Cube TNT (Small)");
            }
            Map<Integer,String> explicit = explicitBlockVariantNames.get(p.shimBlock);
            if (explicit != null) for (Map.Entry<Integer,String> label : explicit.entrySet()) {
                int meta = label.getKey();
                if (meta < 0 || meta >= keys.length) continue;
                String variant = base + "." + meta;
                putTranslation(variant + ".name", label.getValue());
                String desc=LegacyConfigManager.descriptionFor(p.modId,"block",p.slug,p.shimBlock.getClass().getName(),label.getValue(),meta);
                if(desc!=null)putTranslation(variant+".desc",desc);
                keys[meta] = variant;
                count++;
            }
            blockNamesByMeta.put(p.btaBlock, keys);
                                                                                                
            for (PendingItem item : pendingItems.values()) {
                if (item.registered && p.modId.equals(item.modId) && isItemBlockFor(item, p.legacyId)) {
                    blockItemNamesByMeta.put(item.shimItem, keys);
                    if (item.btaItem != null) blockItemNamesByMeta.put(item.btaItem, keys);
                }
            }
        }
        Logger.info("[content] resolved " + count + " original legacy block metadata names");
    }


                                                                                     
    private static final Map<Object, Method> btaTileFactories = new java.util.IdentityHashMap<Object, Method>();
                                                                        
    private static final Map<Object, Object> btaToShim = new java.util.IdentityHashMap<Object, Object>();

                                                                        
                                                                          
                                                 
    public static Object shimOf(Object btaBlock) {
        return btaBlock == null ? null : btaToShim.get(btaBlock);
    }
                                                                              
                                                                     
    private static final java.util.Set<String> tileFactoryErrLogged = new java.util.HashSet<String>();
                                                                                          
                                                                             
                                                                            
                                                            
    private static final Map<String, Class<?>> blockItemClasses = new LinkedHashMap<String, Class<?>>();
    private static boolean finalized;

    private LegacyContentRegistry() {
    }

       
                                                                         
                                                                      
                                                 
                                                                          
                                                           
                                                                           
                                                                              
                                                                              
                                                                              
                                                                             
       
    static Method findModTileFactory(Class<?> start) {
        for (Class<?> c = start; c != null && c != Object.class; c = c.getSuperclass()) {
            String cn = c.getName();
            if (cn.startsWith("net.minecraft.src.") || cn.startsWith("net.minecraft.core.")) break;
            Method m = tryDecl(c, "getBlockEntity", int.class);
            if (m == null) m = tryDecl(c, "getBlockEntity");
            if (m == null) m = tryDecl(c, "lb$getBlockEntityShim");
            if (m != null) return m;
        }
        return null;
    }

    private static Method tryDecl(Class<?> c, String name, Class<?>... params) {
        try {
            Method m = c.getDeclaredMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

       
                                                 
                                                                     
                                                                             
                                                                            
       
    public static Object createTileEntity(Object btaBlock, int meta) {
        Method f = btaTileFactories.get(btaBlock);
        if (f == null) return null;
        Object shim = btaToShim.get(btaBlock);
        if (shim == null) return null;
        try {
            return f.getParameterCount() == 1 ? f.invoke(shim, meta) : f.invoke(shim);
        } catch (Throwable t) {
            Throwable cause = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null
                            ? t.getCause() : t;
            String key = f.getDeclaringClass().getName() + "." + f.getName();
            if (tileFactoryErrLogged.add(key)) {
                com.legacybridge.Logger.warn("[te] legacy tile factory " + key
                                + " failed for " + shim.getClass().getName() + ": " + cause);
                StackTraceElement[] st = cause.getStackTrace();
                if (st.length > 0) {
                    com.legacybridge.Logger.warn("[te]   at " + st[0]
                                    + (st.length > 1 ? " / " + st[1] : ""));
                }
            }
            return null;
        }
    }

                                                                      
    public static boolean hasLegacyTileFactory(Object btaBlock) {
        return btaTileFactories.containsKey(btaBlock);
    }

    private static String keyOf(String modId, int legacyId) {
        return modId + "#" + legacyId;
    }

                                                                             

                                                                                    
    public static synchronized int trackItem(String modId, Object shimItem, int legacyId) {
                                                                               
                                                                                
        int slot = LegacyIdMap.allocItem(modId, legacyId);
        if (finalized) return slot;                                                        
        PendingItem p = new PendingItem();
        p.modId = modId == null ? "unknown" : modId;
        p.legacyId = legacyId;
        p.btaSlot = slot;
        p.shimItem = shimItem;
        pendingItems.put(keyOf(p.modId, legacyId), p);
        return slot;
    }

                                                                               
    public static synchronized void trackHookItem(String modId, Object hookItem, int legacyId, int slot) {
        if (finalized) return;
        PendingItem p = new PendingItem();
        p.modId = modId == null ? "unknown" : modId;
        p.legacyId = legacyId;
        p.btaSlot = slot;
        p.shimItem = hookItem;
        p.btaItem = hookItem;
        String key=keyOf(p.modId,legacyId);
        PendingItem previous=pendingItems.get(key);
                                                                              
                                                                         
                                                                             
                                                                              
                                                                            
                                                                                  
        if(previous!=null&&previous.shimItem!=hookItem&&previous.btaSlot!=slot&&
                previous.shimItem instanceof net.minecraft.src.Item&&hookItem instanceof net.minecraft.src.Item&&
                !(previous.shimItem instanceof net.minecraft.src.ItemBlock)&&!(hookItem instanceof net.minecraft.src.ItemBlock)){
            pendingItems.put(key+"~native"+previous.btaSlot,previous);
            Logger.info("[content] retained prior concrete item identity for duplicate legacy ID "+key+" slot="+previous.btaSlot);
        }
        pendingItems.put(key,p);
    }

                                                                           
    public static synchronized void trackHookBlock(String modId, Object hookBlock, int legacyId, int id) {
        if (finalized) return;
        PendingBlock p = new PendingBlock();
        p.modId = modId == null ? "unknown" : modId;
        p.legacyId = legacyId;
        p.btaId = id;
        p.shimBlock = hookBlock;
        p.btaBlock = com.legacybridge.bridge.LegacyContentRegistryBridge.blockWrapperOf(legacyId);
        pendingBlocks.put(keyOf(p.modId, legacyId), p);
    }

                                                                                    
    public static synchronized int trackBlock(String modId, Object shimBlock, int legacyId) {
        int id = LegacyIdMap.allocBlock(modId, legacyId);
        if (finalized) return id;
        PendingBlock p = new PendingBlock();
        p.modId = modId == null ? "unknown" : modId;
        p.legacyId = legacyId;
        p.btaId = id;
        p.shimBlock = shimBlock;
        pendingBlocks.put(keyOf(p.modId, legacyId), p);
        return id;
    }

                                                                                      
    public static PendingItem itemOf(Object shimItem) {
        synchronized (LegacyContentRegistry.class) {
            for (PendingItem p : pendingItems.values()) {
                if (p.shimItem == shimItem) return p;
            }
        }
        return null;
    }

    public static PendingBlock blockOf(Object shimBlock) {
        synchronized (LegacyContentRegistry.class) {
            for (PendingBlock p : pendingBlocks.values()) {
                if (p.shimBlock == shimBlock) return p;
            }
        }
        return null;
    }

                                                                           

       
                                                                                
                                                                            
                                                                                
                                                                               
                                                                     
       
    public static void noteLegacyName(String internal) {
        if (internal == null || internal.length() == 0) return;
        String key = internal + ".name";
        if (legacyNames.containsKey(internal)) {
                                                               
            String v = translations.get(key);
            if (v != null) legacyNames.put(internal, v);
            else {putTranslation(key,legacyNames.get(internal));if(finalized)applyTranslations();}
            return;
        }
        String display = translations.get(key);
        if (display == null) display = prettify(internal);
        legacyNames.put(internal, display);
        putTranslation(key, display);
        putTranslation(internal, display);
        if (finalized) applyTranslations();
    }

                                                                                      
    public static String prettify(String internal) {
        if (internal == null || internal.length() == 0) return "content";
        StringBuilder b = new StringBuilder();
        boolean lastLower = false;
        for (char c : internal.toCharArray()) {
            if (c == '_' || c == ' ') {
                if (b.length() > 0 && b.charAt(b.length() - 1) != ' ') b.append(' ');
                lastLower = false;
            } else if (c >= 'A' && c <= 'Z') {
                if (lastLower && b.length() > 0 && b.charAt(b.length() - 1) != ' ') b.append(' ');
                b.append(c);
                lastLower = false;
            } else {
                b.append(c);
                lastLower = true;
            }
        }
        String s = b.toString().trim();
        if (s.length() == 0) return "content";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

       
                                                                            
                                                                               
                                                                               
                                                                           
                                                                        
       
    public static void noteBlockItemClass(Object shimBlock, Class<?> itemClass) {
        if (shimBlock == null || itemClass == null) return;
        PendingBlock p = blockOf(shimBlock);
        int legacyId = p != null ? p.legacyId : legacyIdOf(shimBlock);
        if (legacyId <= 0) return;
        String modId = p != null ? p.modId : "unknown";
        blockItemClasses.put(modId + "#" + legacyId, itemClass);
        if (p != null && p.registered && p.btaBlock != null) {
            try {
                installCustomItemBlock(p, itemClass);
            } catch (Throwable t) {
                Logger.warn("[content] custom itemblock failed for " + p.modId + ":" + p.slug
                        + " (" + rootCause(t) + ")");
            }
        }
    }

    private static int legacyIdOf(Object shimBlock) {
        try {
            java.lang.reflect.Field f = shimBlock.getClass().getField("legacyId");
            f.setAccessible(true);
            return ((Integer) f.get(shimBlock)).intValue();
        } catch (Throwable t) {
            return -1;
        }
    }

                                                                          
                                                                          
    private static PendingItem itemBlockPendingFor(PendingBlock p) {
        if (p == null || p.legacyId < 0) return null;
                                                                   
                                                                           
                                                                           
                                                                             
                                                                          
        PendingItem byOwner = itemByLegacyId(p.modId, p.legacyId);
        return isItemBlockFor(byOwner, p.legacyId) ? byOwner : null;
    }

    private static boolean isItemBlockFor(PendingItem pi, int legacyBlockId) {
        return pi != null && pi.shimItem instanceof net.minecraft.src.ItemBlock
                && ((net.minecraft.src.ItemBlock) pi.shimItem).blockLegacyId == legacyBlockId;
    }

                                                                                
    private static void installCustomItemBlock(PendingBlock p, Class<?> itemClass) throws Exception {
        Object customItem = null;
        for (java.lang.reflect.Constructor<?> c : itemClass.getDeclaredConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
            if (pt.length == 1 && pt[0] == int.class) {
                c.setAccessible(true);
                customItem = c.newInstance(Integer.valueOf(p.legacyId - 256));
                break;
            }
        }
        if (!(customItem instanceof net.minecraft.core.item.Item)) {
            Logger.warn("[content] custom itemblock is not an engine item: " + itemClass.getName());
            return;
        }
        net.minecraft.core.item.Item nativeItem = (net.minecraft.core.item.Item)customItem;
        if (customItem instanceof net.minecraft.src.ItemBlock original) {
            customBlockNameProviders.put(p.btaBlock, original);
            nativeBlocksByCustomItem.put(original, p.btaBlock);
        }
        String blockSlug = p.slug == null ? "block_" + p.legacyId : p.slug;
        if (p.modId.startsWith("redpower")) {
            LegacyIdentity.renameItem(nativeItem, p.modId, blockSlug, "item/" + blockSlug);
        }
                                                                            
        Class<?> itemClass0 = Class.forName("net.minecraft.core.item.Item");
        java.lang.reflect.Field itemsField = itemClass0.getField("itemsList");
        Object[] itemsList = (Object[]) itemsField.get(null);
        if (itemsList != null && p.btaId < itemsList.length) {
            itemsList[p.btaId] = customItem;
        }
        LegacyIdMap.registerItem(p.modId, p.legacyId, customItem);
                                                 
        try {
            java.lang.reflect.Field il = net.minecraft.src.Item.class.getField("itemsList");
            Object[] arr = (Object[]) il.get(null);
            if (p.legacyId >= 0 && p.legacyId < arr.length) arr[p.legacyId] = customItem;
        } catch (Throwable ignored) {
        }
        Logger.info("[content] custom itemblock installed: " + itemClass.getName()
                + " for block " + p.modId + ":" + p.slug + " (bta id " + p.btaId + ")");
    }

                                                                             

                                                                         
                                                                      
                                                                
    private static String normalizeLegacyColorCodes(String name) {
        if (name == null || name.indexOf('\u00c2') < 0) return name;
        return name.replaceAll("\u00c2(?=\u00a7[0-9a-fk-orA-FK-OR])", "");
    }

                                                                       
    public static void addName(Object shim, String name) {
        if (shim == null || name == null || name.length() == 0) return;
        name = normalizeLegacyColorCodes(name);
                                                              
                                                                  
        if (shim instanceof net.minecraft.src.ItemStack stack) {
            try {
                Object namedBlock = stack.originalNamedBlock();
                PendingBlock pb = namedBlock == null ? null : blockOf(namedBlock);
                if (pb == null && stack.getItem() instanceof net.minecraft.src.ItemBlock original) {
                    Object core = nativeBlockForOriginalItem(original);
                    if (core != null) for (PendingBlock candidate : pendingBlocks.values()) {
                        if (candidate.btaBlock == core) { pb = candidate; break; }
                    }
                }
                int damage = stack.getItemDamage();
                if (pb != null && damage >= 0 && damage < 16) {
                    Map<Integer,String> explicit = explicitBlockVariantNames.computeIfAbsent(pb.shimBlock, ignored -> new LinkedHashMap<>());
                    explicit.put(damage, name);
                    if (pb.display == null || damage == 0) addName(pb.shimBlock, name);
                    if (finalized) registerBlockNamesByMeta();
                    return;
                }
                Object item = stack.getItem();
                if (item != null && item != shim) {
                    int meta = stack.getItemDamage();
                    PendingItem pi = itemOf(item);
                    if (pi != null && meta >= 0) {
                        explicitItemVariantNames.computeIfAbsent(item,ignored->new LinkedHashMap<>()).put(meta,name);
                                                                                 
                                                                                
                                                                              
                        if (!pi.registered || pi.display==null || meta==0) addName(item,name);
                        if (pi.slug!=null)putTranslation("item."+pi.modId+"."+pi.slug+"."+meta+".name",name);
                        return;
                    }
                    addName(item,name);
                }
            } catch (Throwable ignored) {
            }
        }
        PendingItem pi = itemOf(shim);
        if (pi != null) {
            explicitlyNamedItems.add(shim);
            boolean first = pi.display == null;
            pi.display = name;
                                                                          
            String internal = strField(pi.shimItem, "itemName");
            if (internal != null && internal.length() > 0 && !internal.equals(name)) {
                putTranslation(internal + ".name", name);
                putTranslation(internal, name);
            }
            if (!pi.registered) {
                registerItemNow(pi);
            } else if (!first) {
                                                                    
                updateTranslations(pi.modId, "item", pi.slug, name);
            }
            return;
        }
        PendingBlock pb = blockOf(shim);
        if (pb != null) {
            boolean first = pb.display == null;
            pb.display = name;
            String internalB = strField(pb.shimBlock, "blockName");
            if (internalB != null && internalB.length() > 0 && !internalB.equals(name)) {
                putTranslation(internalB + ".name", name);
                putTranslation(internalB, name);
            }
            if (!pb.registered) {
                registerBlockNow(pb);
            } else if (!first) {
                updateTranslations(pb.modId, "tile", pb.slug, name);
            }
        }
    }

                                                                               
    public static void blockNamed(Object shimBlock, String name) {
        if (shimBlock == null || name == null || name.length() == 0) return;
        PendingBlock pb = blockOf(shimBlock);
        if (pb != null && !pb.registered) {
            if (pb.display == null) pb.display = name;
            registerBlockNow(pb);
        }
    }

                                 
    public static void itemNamed(Object shimItem, String name) {
        if (shimItem == null || name == null || name.length() == 0) return;
        PendingItem pi = itemOf(shimItem);
        if (pi != null && !pi.registered) {
            if (pi.display == null) pi.display = name;
            registerItemNow(pi);
        }
    }

                                                                            

    public static synchronized void registerItemNow(PendingItem p) {
        if (p == null || p.registered) return;
        try {
            if (p.slug == null) p.slug = slugify(p.display != null ? p.display : fallbackName(p.shimItem));
            Class<?> itemClass = Class.forName("net.minecraft.core.item.Item");
            String key = p.modId + "." + p.slug;                                                 
            String nsid = p.modId + ":item/" + p.slug;
                                                                            
                                                                
            String localized = probeLegacyLocalization("item", p.display);
            if (localized != null) p.display = localized;
                                                                              
                                                                
            if (!usedNsids.add(nsid)) {
                String candidate=p.slug+"_"+p.legacyId;
                                                                       
                                                                              
                if(p.btaItem==null)candidate=uniqueSlug(p.modId,"item",p.slug,p.legacyId);
                nsid=p.modId+":item/"+candidate;
                key=p.modId+"."+candidate;
            }
            Object btaItem = p.btaItem;
            String actualKey = key;
            if (btaItem == null) {
                for (java.lang.reflect.Constructor<?> c : itemClass.getDeclaredConstructors()) {
                    Class<?>[] pt = c.getParameterTypes();
                    if (pt.length == 3 && pt[0] == String.class && pt[1] == String.class && pt[2] == int.class) {
                        c.setAccessible(true);
                        btaItem = c.newInstance(key, nsid, p.btaSlot);
                        break;
                    }
                }
                if (btaItem == null) {
                    Logger.warn("[content] Item ctor (String,String,int) not found; item skipped: " + nsid);
                    return;
                }
                p.btaItem = btaItem;
                copyItemProperties(p.shimItem, btaItem);
            } else {
                                                                             
                                                                           
                                                                              
                                                                              
                                                                             
                String uq = uniqueSlug(p.modId, "item", p.slug, p.legacyId);
                if (!uq.equals(p.slug)) p.slug = uq;
                String nsidValue = "item/" + p.slug;
                if (btaItem instanceof net.minecraft.core.item.Item) {
                    LegacyIdentity.renameItem((net.minecraft.core.item.Item) btaItem,
                            p.modId, p.slug, nsidValue);
                }
                try {
                    java.lang.reflect.Method getKey = itemClass.getMethod("getKey");
                    actualKey = (String) getKey.invoke(btaItem);
                } catch (Throwable ignored) {
                }
                                                                         
                                                                           
                                                                             
                copyItemProperties(p.shimItem,btaItem);
            }
            p.registered = true;
            registerNamespace(p.modId);                                           
            if (p.btaItem != null) registerNamespace("legacybridge");                        
            LegacyIdMap.registerItem(p.modId, p.legacyId, btaItem);
            LegacyDirtArmorCompat.registerLegacyAlias(p);
            LegacyEmeraldToolsCompat.registerLegacyAlias(p);
            try {
                                                                                  
                java.lang.reflect.Field il = net.minecraft.src.Item.class.getField("itemsList");
                Object[] arr = (Object[]) il.get(null);
                if (p.legacyId >= 0 && p.legacyId < arr.length) arr[p.legacyId] = p.shimItem;
            } catch (Throwable ignored) {
            }
                                                                                
                                                                               
            String itemKeyBase = actualKey.startsWith("item.") ? actualKey : "item." + actualKey;
            putTranslation(itemKeyBase + ".name", p.display != null ? p.display : p.slug);
            putTranslation(itemKeyBase + ".desc", descriptionOf(p.modId, "item", p.slug, p.shimItem, p.display));
            putTranslation("item." + p.modId + "." + p.slug + ".name", p.display != null ? p.display : p.slug);
            putTranslation("item." + p.modId + "." + p.slug + ".desc", descriptionOf(p.modId, "item", p.slug, p.shimItem, p.display));
                                                                                  
                                                                              
            String internalName = strField(p.shimItem, "itemName");
            if (internalName != null && internalName.length() > 0) {
                if (p.display != null && !p.display.equals(internalName)) {
                    putTranslation(internalName + ".name", p.display);
                    putTranslation(internalName, p.display);
                }
                noteLegacyName(internalName);
            }
            Logger.info("[content] item " + nsid + " (slot " + p.btaSlot + ") = \""
                    + (p.display != null ? p.display : p.slug) + "\"");
            BridgeRuntime.REGISTRY_LOG.add(new String[]{p.modId, "item",
                    nsid + " slot=" + p.btaSlot + " name=\"" + p.display + "\""});
        } catch (Throwable t) {
            Logger.error("[content] item registration failed: " + p.modId + ":" + p.legacyId, t);
        }
    }

    public static synchronized void registerBlockNow(PendingBlock p) {
        if (p == null || p.registered) return;
        try {
            if (p.slug == null) p.slug = slugify(p.display != null ? p.display : fallbackName(p.shimBlock));
            Class<?> blocksClass = Class.forName("net.minecraft.core.block.Blocks");
            String key = p.modId + "." + p.slug;                                                 
            String nsid = p.modId + ":block/" + p.slug;
                                                                          
            String localizedB = probeLegacyLocalization("tile", p.display);
            if (localizedB != null) p.display = localizedB;
            else if(p.display!=null&&p.display.equals(strField(p.shimBlock,"blockName"))
                    &&p.display.matches("[A-Za-z][A-Za-z0-9_]*"))
                p.display=prettify(p.display);                                                     
            if (!usedNsids.add(nsid)) {
                nsid = p.modId + ":block/" + p.slug + "_" + p.legacyId;
                key = p.modId + "." + p.slug + "_" + p.legacyId;
            }
            Object btaBlock = p.btaBlock;
            if (btaBlock == null) {
                for (Method m : blocksClass.getMethods()) {
                    if (!m.getName().equals("register")) continue;
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length == 4 && pt[0] == String.class && pt[1] == String.class
                            && pt[2] == int.class && !pt[3].isPrimitive()) {
                        Object supplier = blockLogicSupplier(p);
                        if (supplier == null) {
                            Logger.warn("[content] no BlockLogicSupplier for " + nsid + "; block skipped");
                            return;
                        }
                        btaBlock = m.invoke(null, key, nsid, p.btaId, supplier);
                        break;
                    }
                }
                if (btaBlock == null) {
                    Logger.warn("[content] Blocks.register(String,String,int,supplier) not found");
                    return;
                }
                p.btaBlock = btaBlock;
            }
                                                                             
                                                                       
                                                                           
            if (btaBlock instanceof net.minecraft.core.block.Block) {
                String uq = uniqueSlug(p.modId, "block", p.slug, p.legacyId);
                if (!uq.equals(p.slug)) p.slug = uq;
                LegacyIdentity.renameBlock((net.minecraft.core.block.Block<?>) btaBlock,
                        p.modId, p.slug, "block/" + p.slug);
                LegacyToolTags.apply(p.shimBlock,(net.minecraft.core.block.Block<?>)btaBlock);
                                                                         
                                                                 
                                                                       
                                                                             
                                                                            
                                                                        
                                                                    
                                                                            
                                                             
                try {
                    Object mat = btaBlock.getClass().getMethod("getMaterial").invoke(btaBlock);
                    int cond = (Integer) mat.getClass().getMethod("getConductivity").invoke(mat);
                    if (cond >= 5) {
                        java.lang.reflect.Field lb = blocksClass.getField("lightBlock");
                        int[] arr = (int[]) lb.get(null);
                        int eid = (Integer) btaBlock.getClass().getMethod("id").invoke(btaBlock);
                        if (eid >= 0 && eid < arr.length && arr[eid] == 0) {
                            arr[eid] = 255;
                            Logger.info("[content] lightning conductor " + nsid
                                            + " (conductivity " + cond + ") -> heightmap visible");
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            p.registered = true;
            registerNamespace(p.modId);                                           
            if (p.btaBlock != null) registerNamespace("legacybridge");                        
            String blockActualKey = key;
            try {
                java.lang.reflect.Method gk = btaBlock.getClass().getMethod("getKey");
                blockActualKey = (String) gk.invoke(btaBlock);
            } catch (Throwable ignored) {
            }
                                                                                    
            if (!(p.shimBlock instanceof net.minecraft.core.block.BlockLogic)) {
                setShimField(p.shimBlock, "handle", btaBlock);
            }
            try {
                                                                                  
                java.lang.reflect.Field bl = net.minecraft.src.Block.class.getField("blocksList");
                Object[] arr = (Object[]) bl.get(null);
                if (p.legacyId >= 0 && p.legacyId < arr.length) arr[p.legacyId] = p.shimBlock;
            } catch (Throwable ignored) {
            }
            try {
                                                                              
                                                                                
                                                                             
                                                                           
                                                               
                boolean isContainer = false;
                try {
                    Class<?> blockContainer = Class.forName("net.minecraft.src.BlockContainer");
                    isContainer = blockContainer.isInstance(p.shimBlock);
                } catch (ClassNotFoundException ignored) {
                }
                                                                        
                                                                         
                                                                          
                                                                         
                                                                          
                                                                          
                                                                           
                Method m = findModTileFactory(p.shimBlock.getClass());
                if (isContainer || m != null) {
                    setBtaField(btaBlock, "isEntityTile", true);
                    setBtaField(btaBlock, "shouldTick", true);
                    final Object shim = p.shimBlock;
                    if (m != null) {
                        final Method tm = m;
                                                                        
                        btaTileFactories.put(btaBlock, tm);
                        btaToShim.put(btaBlock, shim);
                        setBtaField(btaBlock, "entitySupplier", (java.util.function.Supplier<Object>) () -> {
                            try {
                                if (tm.getParameterCount() == 1) return tm.invoke(shim, 0);
                                return tm.invoke(shim);
                            } catch (Throwable t) {
                                return null;
                            }
                        });
                    }
                    Logger.info("[content] entity tile wired: " + nsid
                            + (isContainer ? " (container)" : " (te factory)")
                            + (m != null ? (" factory=" + m.getDeclaringClass().getSimpleName()
                                + "." + m.getName() + (m.getParameterCount() == 1 ? "(int)" : "()"))
                                : " (no mod factory - supplier left null)"));
                }
            } catch (Throwable t) {
                Logger.warn("[content] entity tile wiring failed for " + nsid + ": " + t);
            }
            copyBlockProperties(p.shimBlock, btaBlock);
            LegacyIdMap.registerBlock(p.modId, p.legacyId, btaBlock);
            if(p.shimBlock instanceof net.minecraft.src.Block source && p.legacyId>0 &&
                    p.legacyId<net.minecraft.src.Block.opaqueCubeLookup.length) {
                try { net.minecraft.src.Block.opaqueCubeLookup[p.legacyId]=source.isOpaqueCube(); }
                catch(RuntimeException|LinkageError incompatible) { Logger.warn("[content] opacity query failed "+p.modId+": "+incompatible); }
            }

                                                                                  
                                                                                    
                                                                                     
            try {
                Class<?> itemClass = Class.forName("net.minecraft.core.item.Item");
                java.lang.reflect.Field itemsField = itemClass.getField("itemsList");
                Object[] itemsList = (Object[]) itemsField.get(null);
                                                                                      
                Class<?> customClass = blockItemClasses.get(p.modId + "#" + p.legacyId);
                if (customClass != null) {
                    installCustomItemBlock(p, customClass);
                }
                Object supplier = null;
                for (Class<?> c = btaBlock.getClass(); c != null && supplier == null; c = c.getSuperclass()) {
                    try {
                        java.lang.reflect.Field sf = c.getDeclaredField("blockItemSupplier");
                        sf.setAccessible(true);
                        supplier = sf.get(btaBlock);
                    } catch (Throwable ignored) {
                    }
                }
                if (customClass == null && itemsList != null && itemsList.length > p.btaId) {
                    Object itemBlock = null;
                                                                      
                                                                            
                                                                           
                                                                              
                                                                             
                                                                            
                                                                     
                    PendingItem pi = itemBlockPendingFor(p);
                    if (pi != null) {
                        if (!pi.registered) registerItemNow(pi);
                        if (pi.btaItem instanceof net.minecraft.core.item.Item) {
                            itemBlock = pi.btaItem;
                        }
                    }
                    if (itemBlock == null && supplier != null && itemsList[p.btaId] == null) {
                        itemBlock = ((java.util.function.Supplier<?>) supplier).get();
                    }
                    if (itemBlock != null) {
                        itemsList[p.btaId] = itemBlock;
                        try {
                            Class<?> logicClass = Class.forName("net.minecraft.core.block.BlockLogic");
                            Object logic = btaBlock.getClass().getMethod("getLogic").invoke(btaBlock);
                            logicClass.getMethod("initializeBlock").invoke(logic);
                        } catch (Throwable ignored) {
                        }
                        Logger.info("[content] itemblock wired for id " + p.btaId
                                + (pi != null ? " (legacy " + pi.shimItem.getClass().getSimpleName() + ")" : ""));
                    }
                }
                                                                     
                try {
                    Class.forName("net.minecraft.core.block.Blocks")
                            .getMethod("cacheBlock", Class.forName("net.minecraft.core.block.Block"))
                            .invoke(null, btaBlock);
                } catch (Throwable ignored) {
                }
            } catch (Throwable t) {
                Logger.warn("[content] itemblock wiring incomplete for " + nsid + ": " + rootCause(t));
            }
                                                                     
            String blockKeyBase = blockActualKey.startsWith("tile.") ? blockActualKey : "tile." + blockActualKey;
            putTranslation(blockKeyBase + ".name", p.display != null ? p.display : p.slug);
            putTranslation(blockKeyBase + ".desc", descriptionOf(p.modId, "block", p.slug, p.shimBlock, p.display));
            putTranslation("tile." + p.modId + "." + p.slug + ".name", p.display != null ? p.display : p.slug);
            putTranslation("tile." + p.modId + "." + p.slug + ".desc", descriptionOf(p.modId, "block", p.slug, p.shimBlock, p.display));
                                                       
            String internalBlockName = strField(p.shimBlock, "blockName");
            if (internalBlockName != null && internalBlockName.length() > 0) {
                if (p.display != null && !p.display.equals(internalBlockName)) {
                    putTranslation(internalBlockName + ".name", p.display);
                    putTranslation(internalBlockName, p.display);
                }
                noteLegacyName(internalBlockName);
            }
            Logger.info("[content] block " + nsid + " (id " + p.btaId + ") = \""
                    + (p.display != null ? p.display : p.slug) + "\"");
            BridgeRuntime.REGISTRY_LOG.add(new String[]{p.modId, "block",
                    nsid + " id=" + p.btaId + " name=\"" + p.display + "\""});
        } catch (Throwable t) {
            Logger.error("[content] block registration failed: " + p.modId + ":" + p.legacyId, t);
        }
    }

                                                                              
                                                                         
                                                                             
                                                                               
    private static String uniqueSlug(String modId, String kind, String slug, int legacyId) {
        String base = modId + ":" + kind + "/" + slug;
        if (usedNsids.add(base)) return slug;
        String suffixed = slug + "_" + legacyId;
        String stem=suffixed;
        for(int ordinal=2;!usedNsids.add(modId+":"+kind+"/"+suffixed);ordinal++)
            suffixed=stem+"_"+ordinal;
        Logger.info("[content] slug collision: " + base + " -> " + suffixed);
        return suffixed;
    }

    private static String rootCause(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) c = c.getCause();
        return c.toString();
    }

                                                                         
    public static void updateTranslations(String modId, String prefix, String slug, String newName) {
        if (newName == null || newName.length() == 0) return;
        putTranslation(prefix + "." + modId + "." + slug + ".name", newName);
        if (finalized) applyTranslations();
        Logger.info("[content] renamed " + modId + ":" + slug + " -> \"" + newName + "\"");
    }

       
                                                                             
                                                                               
                                                                           
                                                 
      
                                                 
                                                              
                                                               
      
                                                                 
                                                            
       
    public static synchronized void addLocalization(String key, String value) {
        if (key == null || value == null || value.length() == 0) return;
        explicitLocalizationKeys.add(key);
        putTranslation(key, value);
        if (!key.endsWith(".name")) return;
        String internal = key.substring(0, key.length() - 5);
        if (internal.startsWith("item.")) internal = internal.substring(5);
        else if (internal.startsWith("tile.")) internal = internal.substring(5);
        if (internal.length() == 0) return;
        explicitLocalizationKeys.add(internal);
                                                                          
                                                                        
                                                              
        putTranslation(internal, value);
        putTranslation(internal+".name",value);
        legacyNames.put(internal, value);
        var owner=BridgeRuntime.owner(null);
        if(owner!=null){
            ownerLocalization.put(ownerName(owner.id,key.substring(0,key.length()-5)),value);
            ownerLocalization.put(ownerName(owner.id,internal),value);
        }
                                                               
        for (PendingItem p : pendingItems.values()) {
            if (internal.equals(p.display)) {
                localizeItem(p, internal, value, key);
                return;
            }
        }
        for (PendingBlock p : pendingBlocks.values()) {
            if (internal.equals(p.display)) {
                localizeBlock(p, internal, value, key);
                return;
            }
        }
                                                                              
                                                                         
                                                          
        for (PendingItem p : pendingItems.values()) {
            if (p.display == null && internal.equals(fieldNameOf(p.shimItem))) {
                localizeItem(p, internal, value, key);
                return;
            }
        }
        for (PendingBlock p : pendingBlocks.values()) {
            if (p.display == null && internal.equals(fieldNameOf(p.shimBlock))) {
                localizeBlock(p, internal, value, key);
                return;
            }
        }
                                                                                 
                                                                   
    }

    private static void localizeItem(PendingItem p, String internal, String value, String rawKey) {
        if (p.display == null) p.display = value;
        applyLocalized(p.modId, "item", p.slug, value, rawKey);
        if (p.registered && p.btaItem != null) {
            try {
                String engineKey = (String) p.btaItem.getClass().getMethod("getKey").invoke(p.btaItem);
                putTranslation(engineKey + ".name", value);
                putTranslation(engineKey + ".desc", descriptionOf(p.modId, "item", p.slug, p.shimItem));
            } catch (Throwable ignored) {
            }
        }
        applyTranslationsPublic();
        Logger.info("[content] localized " + rawKey + " -> \"" + value + "\"");
    }

    private static void localizeBlock(PendingBlock p, String internal, String value, String rawKey) {
        if (p.display == null) p.display = value;
        applyLocalized(p.modId, "block", p.slug, value, rawKey);
        if (p.registered && p.btaBlock != null) {
            try {
                String engineKey = (String) p.btaBlock.getClass().getMethod("getKey").invoke(p.btaBlock);
                putTranslation(engineKey + ".name", value);
                putTranslation(engineKey + ".desc", descriptionOf(p.modId, "block", p.slug, p.shimBlock));
            } catch (Throwable ignored) {
            }
        }
        applyTranslationsPublic();
        Logger.info("[content] localized " + rawKey + " -> \"" + value + "\"");
    }

       
                                                                            
                                                                          
       
    private static String fieldNameOf(Object obj) {
        if (obj == null) return null;
        for (Object mod : com.legacybridge.BridgeRuntime.REGISTERED_MODS) {
            for (Class<?> k = mod.getClass(); k != null && k != Object.class; k = k.getSuperclass()) {
                for (Field f : k.getDeclaredFields()) {
                    if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    try {
                        if (f.get(null) == obj) return f.getName();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return null;
    }

    private static void applyLocalized(String modId, String kind, String slug, String value, String rawKey) {
        String prefix = kind.equals("block") ? "tile" : "item";
        putTranslation(prefix + "." + modId + "." + slug + ".name", value);
        putTranslation(prefix + "." + modId + "." + slug + ".desc", descriptionOf(modId, kind, slug));
        putTranslation(rawKey, value);
    }

                                                                                     
    private static Object blockLogicSupplier(PendingBlock p) throws Exception {
        Class<?> supplierClass = Class.forName("net.minecraft.core.block.BlockLogicSupplier");
        final Object shim = p.shimBlock;
        final String modId = p.modId;
        final int legacyId = p.legacyId;
        final String display = p.display;
        return java.lang.reflect.Proxy.newProxyInstance(
                supplierClass.getClassLoader(),
                new Class<?>[]{supplierClass},
                new java.lang.reflect.InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if (method.getName().equals("get") && args != null && args.length == 1) {
                            Class<?> logicClass = Class.forName("net.minecraft.src.BlockLogicLegacy");
                            Object mat = null;
                            try {
                                mat = getShimField(shim, "blockMaterial");
                            } catch (Throwable ignored) {
                            }
                            if (mat == null) {
                                mat = Class.forName("net.minecraft.core.block.material.Material")
                                        .getField("stone").get(null);
                            }
                            for (java.lang.reflect.Constructor<?> c : logicClass.getDeclaredConstructors()) {
                                Class<?>[] pt = c.getParameterTypes();
                                if (pt.length == 4 && pt[1].isInstance(mat)) {
                                    c.setAccessible(true);
                                    return c.newInstance(args[0], mat, legacyId, shim);
                                }
                            }
                            Logger.warn("[content] BlockLogicLegacy ctor shape changed; " + modId);
                            return null;
                        }
                        return null;
                    }
                });
    }

    private static void copyItemProperties(Object shim, Object btaItem) {
        try {
            Class<?> ic = btaItem.getClass();
            Integer maxStackSize = intField(shim, "maxStackSize");
            if (maxStackSize != null && maxStackSize > 0) {
                invokeChain(ic, btaItem, "setMaxStackSize", maxStackSize);
            }
            Integer maxDamage = intField(shim, "maxDamage");
            if (maxDamage != null && maxDamage > 0) {
                invokeChain(ic, btaItem, "setMaxDamage", maxDamage);
            }
            Object hasSubtypes = boolField(shim, "hasSubtypes");
            if (hasSubtypes != null && (Boolean) hasSubtypes) {
                invokeChain(ic, btaItem, "setHasSubtypes", true);
            }
            Object container = getShimField(shim, "containerItem");
            if (container instanceof net.minecraft.src.Item) {
                PendingItem cp = itemOf(container);
                if (cp != null && cp.btaItem != null) {
                    invokeChain(ic, btaItem, "setContainerItem", cp.btaItem);
                }
            }
        } catch (Throwable t) {
            Logger.warn("[content] item property copy incomplete: " + t);
        }
    }

    private static void copyBlockProperties(Object shim, Object btaBlock) {
        try {
            Class<?> bc = btaBlock.getClass();
                                                                           
                                                                                 
            Float slipperiness=floatField(shim,"slipperiness");
            if(slipperiness!=null&&Float.isFinite(slipperiness)&&slipperiness!=.6f&&btaBlock instanceof net.minecraft.core.block.Block<?> actual)actual.friction=slipperiness;
            Float hardness = floatField(shim, "blockHardness");
            if (hardness != null) invokeChain(bc, btaBlock, "withHardness", hardness);
            Float resistance = floatField(shim, "blockResistance");
            if (resistance != null && resistance > 0) {
                invokeChain(bc, btaBlock, "withBlastResistance", (LegacyLettersCompat.originalBlock(shim)||LegacyLightPillarsCompat.exactBlock(shim)||LegacyIronFenceCompat.exactFence(shim)||LegacyIronCraftCompat.exactLamp(shim)||LegacyLiquidTankCompat.exactTank(shim)||LegacyLightModCompat.exactBlock(shim)||LegacyAdobeCompat.exactBrickBlock(shim)||LegacyZLKFoodCompat.exactCake(shim)||LegacyOneWayGlassCompat.exactBlock(shim))?resistance/3f:resistance);
            }
                                                                              
                                                                            
                                                            
            Boolean tickOnLoad = boolField(shim, "blockTickOnLoad");
            if (tickOnLoad != null && tickOnLoad.booleanValue()) {
                try {
                    net.minecraft.core.block.Block target = shim instanceof net.minecraft.src.Block
                                    ? ((net.minecraft.src.Block) shim).lb$handleBlock() : null;
                    if (target == null && btaBlock instanceof net.minecraft.core.block.Block) {
                        target = (net.minecraft.core.block.Block) btaBlock;
                    }
                    if (target != null) {
                        target.setTicking(true);
                    }
                } catch (Throwable t) {
                    Logger.warn("[content] setTicking failed for " + shim.getClass().getSimpleName() + ": " + t);
                }
            }
                                                                          
                                                                            
                                                                          
                                                                              
                                                                
            Float light = floatField(shim, "blockLightValue");
            if (light == null) light = floatField(shim, "lightValue");
            if (light != null && light > 0) {
                invokeChain(bc, btaBlock, "withLightEmission", light);
                Logger.info("[content] glow block registered: "
                        + shim.getClass().getSimpleName() + " lightValue=" + light
                        + " -> engine emission 0-" + (int) (light.floatValue() * 15));
            }
            Object mat = getShimField(shim, "blockMaterial");
                                                                               
            Object sound = getShimField(shim, "stepSound");
            if (sound != null) {
                try {
                    Object btaSound = convertStepSound(sound);
                    if (btaSound != null) invokeChain(bc, btaBlock, "withSound", btaSound);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            Logger.warn("[content] block property copy incomplete: " + t);
        }
    }

    private static Object convertStepSound(Object shimSound) throws Exception {
        Class<?> blockSound = Class.forName("net.minecraft.core.sound.BlockSound");
        for (java.lang.reflect.Constructor<?> c : blockSound.getDeclaredConstructors()) {
            Class<?>[] pt = c.getParameterTypes();
            if (pt.length >= 2 && pt[0] == String.class) {
                Object name = getShimField(shimSound, "name");
                Object vol = getShimField(shimSound, "volume");
                Object pitch = getShimField(shimSound, "pitch");
                c.setAccessible(true);
                if (pt.length == 2) return c.newInstance(name == null ? "stone" : name, vol == null ? 1.0f : vol);
                return c.newInstance(name == null ? "stone" : name,
                        vol == null ? 1.0f : vol, pitch == null ? 1.0f : pitch);
            }
        }
        return null;
    }

    public static PendingItem itemByLegacyId(int legacyId) {
        synchronized (LegacyContentRegistry.class) {
            for (PendingItem p : pendingItems.values()) {
                if (p.legacyId == legacyId) return p;
            }
        }
        return null;
    }

    public static PendingBlock blockByLegacyId(int legacyId) {
        synchronized (LegacyContentRegistry.class) {
            for (PendingBlock p : pendingBlocks.values()) {
                if (p.legacyId == legacyId) return p;
            }
        }
        return null;
    }

                                                                             
                                                                          
                                                                          
                                                                             
                                                                            
                                                                 
    public static PendingItem itemByLegacyId(String modId, int legacyId) {
        synchronized (LegacyContentRegistry.class) {
            if (modId != null) {
                PendingItem owner = pendingItems.get(keyOf(modId, legacyId));
                if (owner != null) return owner;
                PendingItem related = null;
                for (PendingItem p : pendingItems.values()) {
                    if (p.legacyId != legacyId || !LegacyRedPowerCompat.sameFamily(modId, p.modId)) continue;
                    if (related != null) return null;
                    related = p;
                }
                if (related != null) return related;
                                                                              
                                                                   
                for (PendingItem p : pendingItems.values()) {
                    if (p.legacyId == legacyId) {
                        Logger.warn("[content] item id " + legacyId + " of " + modId
                                + " resolves to " + p.modId + ":" + p.slug
                                + " (id not claimed by " + modId + " - cross-mod bleed guard)");
                        return null;
                    }
                }
                return null;
            }
            return itemByLegacyId(legacyId);
        }
    }

                                                                              
    public static PendingBlock blockByLegacyId(String modId, int legacyId) {
        synchronized (LegacyContentRegistry.class) {
            if (modId != null) {
                PendingBlock owner = pendingBlocks.get(keyOf(modId, legacyId));
                if (owner != null) return owner;
                PendingBlock related = null;
                for (PendingBlock p : pendingBlocks.values()) {
                    if (p.legacyId != legacyId || !LegacyRedPowerCompat.sameFamily(modId, p.modId)) continue;
                    if (related != null) return null;
                    related = p;
                }
                if (related != null) return related;
                for (PendingBlock p : pendingBlocks.values()) {
                    if (p.legacyId == legacyId) {
                        Logger.warn("[content] block id " + legacyId + " of " + modId
                                + " resolves to " + p.modId + ":" + p.slug
                                + " (id not claimed by " + modId + " - cross-mod bleed guard)");
                        return null;
                    }
                }
                return null;
            }
            return blockByLegacyId(legacyId);
        }
    }

                                                                             

                                                             
    public static void finalizeAll() {
        synchronized (LegacyContentRegistry.class) {
            if (finalized) return;
            finalized = true;
        }
                                                    
        for (PendingItem p : new ArrayList<PendingItem>(pendingItems.values())) {
            if (!p.registered) {
                if (p.display == null) p.display = fallbackName(p.shimItem);
                registerItemNow(p);
            }
        }
        for (PendingBlock p : new ArrayList<PendingBlock>(pendingBlocks.values())) {
            if (!p.registered) {
                if (p.display == null) p.display = fallbackName(p.shimBlock);
                registerBlockNow(p);
            }
        }
        for(PendingBlock p:pendingBlocks.values())if(p.registered)LegacyEmeraldToolsCompat.registerOreAlias(p);
                                                                                
                                                                             
                                                                            
                                                                                
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || p.btaBlock == null || customBlockNameProviders.containsKey(p.btaBlock)) continue;
            PendingItem pi = pendingItems.get(keyOf(p.modId, p.legacyId));
            if (!isItemBlockFor(pi, p.legacyId)) continue;
            net.minecraft.src.ItemBlock original = (net.minecraft.src.ItemBlock) pi.shimItem;
            if (original.getClass() == net.minecraft.src.ItemBlock.class) continue;
            customBlockNameProviders.put(p.btaBlock, original);
            nativeBlocksByCustomItem.put(original, p.btaBlock);
            Logger.info("[content] late custom itemblock bound: " + p.modId + ":" + p.legacyId + " -> " + original.getClass().getName());
        }
        com.legacybridge.bridge.LegacySapiWorldBridge.bind();
        registerBlockNamesByMeta();
        registerItemNamesByMeta();
        LegacyMoreOresCrownCompat.prepare();
        LegacyMakeshiftCompat.prepare();
        LegacyMineFactoryTextures.prepare();
        LegacyObsidianToolsCompat.prepare();
        extractTextures();
        LegacyOreHostCompat.prepare(blockTexture,blockTextureSides,blockTextureMetaSides);
        LegacyBookCompat.prepare(blockTextureSides,blockTextureMetaSides);
        writeAssets();
        LegacyMineFactoryTextures.write(FabricPaths.gameDir().resolve("legacybridge/assets").toFile());
        LegacyMoonTextures.write(FabricPaths.gameDir().resolve("legacybridge/assets").toFile());
        LegacyNamekCompat.writePortalArt(FabricPaths.gameDir().resolve("legacybridge/assets").toFile());
        LegacyOldStorageCompat.writeAssets(FabricPaths.gameDir().resolve("legacybridge/assets"));
        LegacySandCastlesCompat.writeAssets(FabricPaths.gameDir().resolve("legacybridge/assets"));
        LegacyParticleAssets.writeAssets(FabricPaths.gameDir().resolve("legacybridge/assets"));
        LegacyRecordBridge.writeAssets(FabricPaths.gameDir().resolve("legacybridge/assets"));
        LegacySoundAssets.writeAssets(FabricPaths.gameDir().resolve("legacybridge/assets"));
        com.legacybridge.bridge.LegacyDoggyGui.writeAssets(FabricPaths.gameDir().resolve("legacybridge/assets"));
        exposeAssets();
        registerItemGroups();
        injectTranslations();
                                                                              
                                                                 
        try {
            net.minecraft.src.Block.populateBtaBlocks();
        } catch (Throwable t) {
            Logger.warn("[content] populateBtaBlocks: " + t);
        }
        LegacyModMenuBridge.apply();
                                                                            
                                                                            
        try {
            com.legacybridge.bridge.Legacy73ContentSync.sweepGhostItems();
        } catch (Throwable t) {
            Logger.warn("[content] ghost item sweep failed: " + t);
        }
                                                                                
                                                                             
        Logger.info("[content] finalized: " + pendingItems.size() + " item(s), "
                + pendingBlocks.size() + " block(s), " + namespaces.size() + " namespace(s)");
                                                                             
                                                                             
                                                                           
        try {
            LegacyIdMap.savePersistence();
        } catch (Throwable t) {
            Logger.warn("[content] id-map persistence failed: " + t);
        }
                                                                          
                                                                            
                                                                             
        try {
            exportPatchData();
        } catch (Throwable t) {
            Logger.warn("[content] patchdata export failed: " + t);
        }
    }

                                                              
    private static void exportPatchData() {
        java.io.File dir = com.legacybridge.FabricPaths.gameDir()
                .resolve("config/legacybridge/patchdata").toFile();
        dir.mkdirs();
        java.util.Set<String> modIds = new java.util.TreeSet<String>();
        for (PendingItem p : pendingItems.values()) if (p.modId != null) modIds.add(p.modId);
        for (PendingBlock p : pendingBlocks.values()) if (p.modId != null) modIds.add(p.modId);
        for (String modId : modIds) {
            StringBuilder sb = new StringBuilder("{\n  \"items\": [\n");
            boolean firstI = true;
            for (PendingItem p : pendingItems.values()) {
                if (!modId.equals(p.modId) || p.shimItem == null) continue;
                String cls = p.shimItem.getClass().getName();
                String display = p.display == null ? "" : p.display;
                String nsid = p.btaItem == null ? "" : String.valueOf(
                                namespaceIdOf(p.btaItem, modId + ":item/" + p.slug));
                String armor = null;
                if (p.shimItem instanceof net.minecraft.src.ItemArmor) {
                    try {
                        net.minecraft.src.ItemArmor a = (net.minecraft.src.ItemArmor) p.shimItem;
                                                                                
                                                                              
                                                                           
                                                                              
                                                        
                        int pts = intFieldOr(a, "damageReduceAmount", a.armorPieceProtection());
                        int dur = intFieldOr(a, "maxDamage", a.getMaxDamage());
                                                                              
                                                                          
                                                                             
                                                                            
                                                              
                        String mat = "n/a";
                        try {
                            int ri;
                            try {
                                ri = a.getRenderIndex();
                            } catch (Throwable noGet) {
                                ri = java.lang.reflect.Modifier
                                                .isPublic(0) ? 0 : 0;
                                try {
                                    ri = ((Integer) a.getClass()
                                                    .getMethod("getRenderIndex").invoke(a)).intValue();
                                } catch (Throwable ignored2) {
                                    ri = 0;
                                }
                            }
                            String prefix = com.legacybridge.LegacyArmorBridge
                                            .prefixForIndexPublic(ri);
                            mat = prefix != null ? prefix : "iron";
                        } catch (Throwable ignored) {
                        }
                        armor = "{\"points\": " + pts + ", \"absorptionPercent\": " + (pts * 4)
                                        + ", \"durability\": " + dur + ", \"material\": \"" + mat + "\"}";
                    } catch (Throwable ignored) {
                    }
                }
                if (!firstI) sb.append(",\n");
                firstI = false;
                sb.append("    {\"legacyClass\": \"").append(esc(cls))
                                .append("\", \"display\": \"").append(esc(display))
                                .append("\", \"nsid\": \"").append(esc(nsid))
                                .append("\", \"slug\": \"").append(esc(p.slug == null ? "" : p.slug))
                                .append("\", \"armor\": ").append(armor == null ? "null" : armor)
                                .append("}");
            }
            sb.append("\n  ],\n  \"blocks\": [\n");
            boolean firstB = true;
            for (PendingBlock p : pendingBlocks.values()) {
                if (!modId.equals(p.modId) || p.shimBlock == null) continue;
                String cls = p.shimBlock.getClass().getName();
                String display = p.display == null ? "" : p.display;
                String nsid = p.btaBlock == null ? "" : String.valueOf(
                                namespaceIdOf(p.btaBlock, modId + ":block/" + p.slug));
                if (!firstB) sb.append(",\n");
                firstB = false;
                sb.append("    {\"legacyClass\": \"").append(esc(cls))
                                .append("\", \"display\": \"").append(esc(display))
                                .append("\", \"nsid\": \"").append(esc(nsid))
                                .append("\", \"slug\": \"").append(esc(p.slug == null ? "" : p.slug))
                                .append("\"}");
            }
            sb.append("\n  ]\n}\n");
            try {
                java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(
                                new java.io.File(dir, modId + ".json")));
                pw.print(sb.toString());
                pw.close();
            } catch (Throwable ignored) {
            }
        }
        Logger.info("[content] patchdata exported for " + modIds.size() + " mod(s)");
    }

                                                                            
                                                                  
    private static int intFieldOr(Object o, String name, int fallback) {
        try {
            for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField(name);
                    f.setAccessible(true);
                    Object v = f.get(o);
                    if (v instanceof Integer) return ((Integer) v).intValue();
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

                                                                              

                                                                                 
                                                                                  
                                                                
    private static void registerItemGroups() {
        try {
            Class<?> registriesCls = Class.forName("net.minecraft.core.data.registry.Registries");
            Object groups = registriesCls.getField("ITEM_GROUPS").get(null);
            int registered = 0;
            for (String modId : namespaces) {
                java.util.List<Object> stacks = new ArrayList<Object>();
                for (PendingBlock p : pendingBlocks.values()) {
                    if (p.registered && p.btaBlock != null && modId.equals(p.modId)) {
                        if("sunday_drive".equals(modId)&&p.shimBlock!=null&&"BlockHeadlightBlock".equals(p.shimBlock.getClass().getName()))continue;
                        if(LegacyWecraftCompat.hidden(p))continue;
                        try {
                            stacks.add(Class.forName("net.minecraft.core.block.Block")
                                    .getMethod("getDefaultStack").invoke(p.btaBlock));
                            if(LegacyUsefulTntCompat.cube(p)&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b){
                                stacks.add(new net.minecraft.core.item.ItemStack(b,1,1));
                                stacks.add(new net.minecraft.core.item.ItemStack(b,1,2));
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
                for (PendingItem p : pendingItems.values()) {
                    if (p.registered && p.btaItem != null && modId.equals(p.modId)) {
                        if("sunday_drive".equals(modId)&&p.shimItem instanceof net.minecraft.src.ItemBlock legacy&&legacy.getBlockID()==148)continue;
                        if("usefultnt".equals(modId)&&p.shimItem instanceof net.minecraft.src.ItemBlock)continue;
                        if(LegacySpongesBaseCompat.redundantAlias(p))continue;
                        if(LegacyObsidianToolsCompat.redundantAlias(p))continue;
                        if(LegacyXieCompat.hideAlias(p)||LegacyXieCompat.hiddenDebug(p)||LegacyWecraftCompat.hiddenItem(p))continue;
                        try {
                            stacks.add(Class.forName("net.minecraft.core.item.Item")
                                    .getMethod("getDefaultStack").invoke(p.btaItem));
                        } catch (Throwable ignored) {
                        }
                    }
                }
                if (stacks.isEmpty()) continue;
                boolean done = false;
                for (Method m : groups.getClass().getMethods()) {
                    if (m.getName().equals("register") && m.getParameterCount() == 2
                            && m.getParameterTypes()[0] == String.class) {
                        m.invoke(groups, modId + ":items", stacks);
                        done = true;
                        break;
                    }
                }
                if (done) {
                    registered++;
                    Logger.info("[content] item group registered: " + modId + ":items ("
                            + stacks.size() + " entries)");
                }
            }
            Logger.info("[content] item groups registered: " + registered);
        } catch (Throwable t) {
            Logger.warn("[content] item group registration failed: " + t);
        }
    }

    private static String fallbackName(Object shim) {
        if (shim == null) return "content";
        String cn = shim.getClass().getSimpleName();
        cn = cn.replaceFirst("^(Item|Block)", "");
        return cn.length() == 0 ? "content" : cn;
    }

       
                                                                             
                                                                          
                                                                   
       
    private static String probeLegacyLocalization(String prefix, String display) {
        if (display == null || display.length() == 0) return null;
        try {
            Class<?> ml = Class.forName("net.minecraft.src.ModLoader");
            Method m = ml.getMethod("getRawLocalization", String.class);
            Object r = m.invoke(null, display + ".name");                            
            if (r == null) r = m.invoke(null, prefix + "." + display + ".name");
            return (String) r;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String slugify(String s) {
        if (s == null) return "content";
        StringBuilder b = new StringBuilder();
        boolean lastUnderscore = true;
        for (char c : s.toCharArray()) {
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) {
                b.append(c);
                lastUnderscore = false;
            } else if (c >= 'A' && c <= 'Z') {
                if (!lastUnderscore) b.append('_');
                b.append(Character.toLowerCase(c));
                lastUnderscore = false;
            } else {
                if (!lastUnderscore && b.length() > 0) b.append('_');
                lastUnderscore = true;
            }
        }
        String out = b.toString();
        while (out.endsWith("_")) out = out.substring(0, out.length() - 1);
        return out.length() == 0 ? "content" : out;
    }

    private static String descriptionOf(String modId, String kind, String slug) {
        return descriptionOf(modId, kind, slug, null);
    }

                                                                            
                                                                        
                                            
                                                                        
    private static String descriptionOf(String modId, String kind, String slug, Object shim) {
        String cls = shim == null ? null : shim.getClass().getName();
        String custom = LegacyConfigManager.descriptionFor(modId, kind, slug, cls);
        return custom != null ? custom : "";
    }

    private static String descriptionOf(String modId, String kind, String slug, Object shim, String display) {
        String cls = shim == null ? null : shim.getClass().getName();
        String custom = LegacyConfigManager.descriptionFor(modId, kind, slug, cls, display);
        return custom != null ? custom : "";
    }

                                                                             

    public static void registerNamespace(String ns) {
        if (ns == null || namespaces.contains(ns)) return;
        try {
            Class<?> registries = Class.forName("net.minecraft.core.data.registry.Registries");
            Object namespacesRegistry = registries.getField("NAMESPACES").get(null);
            Class<?> registryClass = namespacesRegistry.getClass();
            for (Method m : registryClass.getMethods()) {
                if (m.getName().equals("register") && m.getParameterCount() == 2
                        && m.getParameterTypes()[0] == String.class) {
                    m.invoke(namespacesRegistry, ns + ":namespaces", ns);
                    namespaces.add(ns);
                    Logger.info("[content] namespace registered: " + ns);
                    return;
                }
            }
            Logger.warn("[content] Registry.register(String,Object) not found");
        } catch (Throwable t) {
            Logger.error("[content] namespace registration failed for " + ns, t);
        }
    }

                                                                             

                                                                                     
    private static void extractTextures() {
        Map<String, List<LegacyTextureBridge.OverrideEntry>> pending = BridgeRuntime.textures().getPending();
        int matched = 0;
        for (PendingItem p : pendingItems.values()) {
            if (!p.registered || p.shimItem == null) continue;
            if("sdkflasher".equals(p.modId)&&p.slug.startsWith("item_lightometer")){
                var art=BridgeRuntime.textures().loadImageForModStrict(p.modId,"/sdk/itemLightometer.png");
                if(art!=null){itemTexture.put(p.modId+":"+p.slug,art);matched++;continue;}
            }
            Integer iconIndex = defaultItemIconIndex(p.shimItem);
            String texFile = strField(p.shimItem, "textureFile");
            LegacyTextureBridge.OverrideEntry e = findOverride(pending, p.modId, "/gui/items.png", texFile, iconIndex);
            if (e != null && e.image != null) {
                itemTexture.put(p.modId + ":" + p.slug, e.image);
                matched++;
            }
        }
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || p.shimBlock == null) continue;
            if("sdkflasher".equals(p.modId)&&"SdkBlockPlaque".equals(p.shimBlock.getClass().getName())){
                try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                    if(in!=null){var art=cutSheetSprite(ImageIO.read(in),4);if(art!=null){blockTexture.put(p.modId+":"+p.slug,art);matched++;continue;}}
                }catch(java.io.IOException|RuntimeException ignored){}
            }
            Integer idx = intField(p.shimBlock, "blockIndexInTexture");
            String texFile = strField(p.shimBlock, "textureFile");
            if ("beer".equals(p.modId)&&"BlockVigne".equals(p.shimBlock.getClass().getName())&&idx!=null&&idx==20) {
                BufferedImage original=cutSpriteFromModSheets(p.modId,p.shimBlock,"/terrain.png",idx);
                if(original!=null){blockTexture.put(p.modId+":"+p.slug,original);matched++;}
                continue;
            }
            LegacyTextureBridge.OverrideEntry e = findOverride(pending, p.modId, "/terrain.png", texFile, idx);
            if (e != null && e.image != null && !LegacyEquivalentExchangeCompat.privateCube(p.modId,p.shimBlock) && !LegacyEquivalentExchangeCompat.farmland(p.modId,p.shimBlock)
                    && !("xiecooking".equals(p.modId)&&!p.shimBlock.getClass().getName().equals("XieBlockDeposit"))) {
                blockTexture.put(p.modId + ":" + p.slug, e.image);
                matched++;
            }
        }
        Logger.info("[content] textures matched from overrides: " + matched);

                                                                            
                                                                              
                                                                                 
                                                                           
        int sheetMatched = 0;
        for (PendingItem p : pendingItems.values()) {
            if (!p.registered || p.shimItem == null) continue;
            String key = p.modId + ":" + p.slug;
            if (itemTexture.containsKey(key)) continue;
            Integer idx = defaultItemIconIndex(p.shimItem);
            if (idx == null || idx < 0) continue;
            BufferedImage img = cutSpriteFromModSheets(p.modId, p.shimItem, "/gui/items.png", idx);
            if (img != null) {
                itemTexture.put(key, img);
                sheetMatched++;
            }
        }
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || p.shimBlock == null) continue;
            String key = p.modId + ":" + p.slug;
            if (blockTexture.containsKey(key)) continue;
                                                                             
                                                                            
                                                             
            boolean cross = isCrossShaped(p.shimBlock);
            Integer idx = cross ? Integer.valueOf(sideIndexOf(p.modId, p.shimBlock, 2, 0)) : intField(p.shimBlock, "blockIndexInTexture");
            if (idx == null || idx < 0) {
                idx = intField(p.shimBlock, "blockIndexInTexture");
            }
            if (idx == null || idx < 0) continue;
            BufferedImage img = cutSpriteFromModSheets(p.modId, p.shimBlock, "/terrain.png", idx, cross);
            if (img != null) {
                blockTexture.put(key, img);
                sheetMatched++;
            }
        }
        Logger.info("[content] textures matched from sprite sheets: " + sheetMatched);

                                                                  
                                                                              
                                                                             
                                      
        int itemMetaMatched = 0;
        for (PendingItem p : pendingItems.values()) {
            if (!p.registered || p.shimItem == null) continue;
            String key = p.modId + ":" + p.slug;
            if (!itemHasSubtypes(p)) continue;
            try {
                for (int meta = 0; meta < 16; meta++) {
                    Integer idx = iconIndexOf(p.shimItem, meta);
                    if (idx == null || idx < 0) continue;
                    BufferedImage img = null;
                                                                                
                    LegacyTextureBridge.OverrideEntry e = findOverride(pending, p.modId,
                            "/gui/items.png", textureFileOf(p.shimItem), idx);
                    if (e != null && e.image != null) {
                        img = e.image;
                    } else {
                        img = cutSpriteFromModSheets(p.modId, p.shimItem, "/gui/items.png", idx);
                    }
                    if (img == null) continue;
                                                                                                           
                                                                                                             
                    if ("ic2".equals(p.modId) && "ic2.ItemCable".equals(p.shimItem.getClass().getName())
                                    && meta == 10 && isOriginalTinPlaceholder(img)) {
                        BufferedImage tin = ic2TinCableIcon(p.modId, idx);
                        if (tin != null) img = tin;
                    }
                    String mkey = key + "#" + meta;
                    if (itemTextureMeta.put(mkey, img) == null) itemMetaMatched++;
                }
            } catch (Throwable ignored) {
            }
        }
                                                                          
                                                                        
                                                                           
        for (PendingItem p : pendingItems.values()) {
            if (!p.registered || p.shimItem == null) continue;
            String key = p.modId + ":" + p.slug;
            BufferedImage defaultMeta = itemTextureMeta.get(key + "#0");
            if (defaultMeta != null && !itemTexture.containsKey(key)) itemTexture.put(key, defaultMeta);
        }
                                                                               
                                                                                     
        for(PendingItem p:pendingItems.values()){
            if(!p.registered||!p.modId.equals("blockstorage"))continue;
            String key=p.modId+":"+p.slug;
            if(LegacyDeepStorageCompat.storage(p.shimItem)){
                for(int tier=0;tier<16;tier++){
                    BufferedImage art=LegacyDeepStorageCompat.atlasTile(33+tier);
                    if(art!=null){itemTextureMeta.put(key+"#"+tier,art);if(tier==0)itemTexture.put(key,art);}
                }
            }else if(LegacyDeepStorageCompat.piece(p.shimItem)){
                BufferedImage art=LegacyDeepStorageCompat.atlasTile(32);if(art!=null)itemTexture.put(key,art);
            }
        }
        if (itemMetaMatched > 0) {
            Logger.info("[content] per-damage item sprites extracted: " + itemMetaMatched);
        }

                                                                                
                                                                           
                                                                            
                                                                            
                                                                          
                                                                         
                                                              
        int sideMatched = 0;
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || p.shimBlock == null) continue;
            String key = p.modId + ":" + p.slug;
            Integer base = intField(p.shimBlock, "blockIndexInTexture");
            boolean differs = false;
            int[] sideIdx = new int[6];
            for (int side = 0; side < 6; side++) {
                sideIdx[side] = sideIndexOf(p.modId, p.shimBlock, side, 0);
                if (sideIdx[side] >= 0 && (base == null || sideIdx[side] != base.intValue())) {
                    differs = true;
                }
            }
            if (!differs && !(p.shimBlock instanceof net.minecraft.src.BlockDoor)) continue;
            BufferedImage[] faces = new BufferedImage[6];
            for (int side = 0; side < 6; side++) {
                if (sideIdx[side] < 0) continue;
                BufferedImage img = cutSpriteFromModSheets(p.modId, p.shimBlock, "/terrain.png", sideIdx[side]);
                if (img == null) {
                                                                                 
                    img = cutSpriteFromModSheets(p.modId, p.shimBlock, "/terrain.png",
                            base == null ? sideIdx[side] : base.intValue());
                }
                faces[side] = img;
            }
            blockTextureSides.put(key, faces);
                                                                            
                                                                               
                                                                              
            if(!blockTexture.containsKey(key)){
                BufferedImage representative=faces[2]!=null?faces[2]:faces[1];
                if(representative==null)for(BufferedImage face:faces)if(face!=null){representative=face;break;}
                if(representative!=null)blockTexture.put(key,representative);
            }
            if ("beer".equals(p.modId)&&isBeerMachine(p.shimBlock)&&faces[2]!=null) blockTexture.put(key,faces[2]);
            sideMatched++;
        }
        Logger.info("[content] blocks with per-side faces: " + sideMatched);

                                                                   
                                                                          
                                                                            
                                                                           
                                                                            
                                                                              
                                                          
        int metaMatched = 0, metaSprites = 0;
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || p.shimBlock == null) continue;
            String key = p.modId + ":" + p.slug;
            int[] baseIdx = new int[6];
            for (int side = 0; side < 6; side++) {
                baseIdx[side] = sideIndexOf(p.modId, p.shimBlock, side, 0);
            }
            BufferedImage[][] metaFaces = new BufferedImage[16][];
            boolean anyMeta = false;
            for (int meta = 1; meta < 16; meta++) {
                boolean differsFromBase = false;
                int[] idx = new int[6];
                for (int side = 0; side < 6; side++) {
                    idx[side] = sideIndexOf(p.modId, p.shimBlock, side, meta);
                    if (idx[side] >= 0 && idx[side] != baseIdx[side]) {
                        differsFromBase = true;
                    }
                }
                if (!differsFromBase && !LegacyPremiumWoodCompat.leaves(p.modId,p.shimBlock)) continue;
                BufferedImage[] faces = new BufferedImage[6];
                boolean anySprite = false;
                for (int side = 0; side < 6; side++) {
                    if (idx[side] < 0) {
                        faces[side] = null;
                        continue;
                    }
                    BufferedImage img = cutSpriteFromModSheets(p.modId, p.shimBlock, "/terrain.png", idx[side]);
                    if (img != null) {
                        faces[side] = img;
                        anySprite = true;
                    }
                }
                if (!anySprite) continue;
                metaFaces[meta] = faces;
                anyMeta = true;
                metaSprites++;
            }
            if (anyMeta) {
                                                                             
                                                                              
                                                                             
                                                                               
                                                                    
                                                                             
                                                                               
                                                                            
                                                          
                BufferedImage[] f0 = new BufferedImage[6];
                boolean any0 = false;
                for (int side = 0; side < 6; side++) {
                    if (baseIdx[side] < 0) continue;
                    BufferedImage img = cutSpriteFromModSheets(p.modId, p.shimBlock, "/terrain.png", baseIdx[side]);
                    if (img == null) {
                        LegacyTextureBridge.OverrideEntry e = findOverride(pending, p.modId,
                                        "/terrain.png", textureFileOf(p.shimBlock), baseIdx[side]);
                        if (e != null && e.image != null) img = e.image;
                    }
                    if (img != null) {
                        f0[side] = img;
                        any0 = true;
                    }
                }
                if (any0) {
                    metaFaces[0] = f0;
                    if(LegacyPremiumWoodCompat.leaves(p.modId,p.shimBlock)||LegacyPremiumWoodCompat.planks(p.modId,p.shimBlock)){
                        blockTexture.put(key,f0[2]);
                        blockTextureSides.put(key,f0);
                    }
                    metaSprites++;
                }
                blockTextureMetaSides.put(key, metaFaces);
                metaMatched++;
            }
        }
        Logger.info("[content] multi-meta blocks (per-metadata faces): " + metaMatched
                        + " (" + metaSprites + " meta variants)");

        for(PendingBlock p:pendingBlocks.values())if(p.registered&&LegacyWecraftCompat.block(p.modId,p.shimBlock)&&p.shimBlock instanceof net.minecraft.src.Block source){
            int index=source.getBlockTextureFromSideAndMetadata(1,0);
            var art=cutSpriteFromModSheets(p.modId,p.shimBlock,"/terrain.png",index);
            if(art!=null)blockTexture.put(p.modId+":"+p.slug,art);
        }
                                                                        
                                                                       
        for(PendingBlock p:pendingBlocks.values())if(p.registered&&LegacyWirelessCompat.block(p)){
            String n=p.shimBlock.getClass().getName();
            String front=n.endsWith("Clocker")?"clockerSide":n.endsWith("T")?"tx":"rx";
            var topOff=BridgeRuntime.textures().loadImageForModStrict("wirelessredstone","/WirelessSprites/topOff.png");
            var topOn=BridgeRuntime.textures().loadImageForModStrict("wirelessredstone","/WirelessSprites/topOn.png");
            var sideOff=BridgeRuntime.textures().loadImageForModStrict(p.modId,"/WirelessSprites/"+front+"Off.png");
            var sideOn=BridgeRuntime.textures().loadImageForModStrict(p.modId,"/WirelessSprites/"+front+"On.png");
            if(topOff==null||topOn==null||sideOff==null||sideOn==null)continue;
            String key=p.modId+":"+p.slug;
            BufferedImage[] off={topOff,topOff,sideOff,sideOff,sideOff,sideOff},on={topOn,topOn,sideOn,sideOn,sideOn,sideOn};
            BufferedImage[][] world=new BufferedImage[16][];
            for(int meta=0;meta<16;meta++)world[meta]=(meta&1)==0?off:on;
            blockTexture.put(key,sideOff);blockTextureSides.put(key,off);blockTextureMetaSides.put(key,world);
        }
                                                                          
                                                                              
        for(PendingBlock p:pendingBlocks.values())if(p.registered&&"washingmachine".equals(p.modId)&&LegacyWashingCompat.block(p.shimBlock)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                var atlas=in==null?null:ImageIO.read(in);
                var side=cutSheetSprite(atlas,45);var top=cutSheetSprite(atlas,62);
                var front=BridgeRuntime.textures().loadImageForModStrict(p.modId,"/Washingmachine/Front.png");
                if(side==null||top==null||front==null)continue;
                String key=p.modId+":"+p.slug;
                BufferedImage[] inventory={top,top,front,side,front,front};
                BufferedImage[][] world=new BufferedImage[16][];
                world[0]=inventory;
                for(int meta=1;meta<16;meta++){var faces=new BufferedImage[]{top,top,side,side,side,side};if(meta>=2&&meta<=5)faces[meta]=front;world[meta]=faces;}
                blockTexture.put(key,front);blockTextureSides.put(key,inventory);blockTextureMetaSides.put(key,world);
            }catch(java.io.IOException|RuntimeException ignored){}
        }

                                                                             
                                                                             
                                                                            
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || !AdvizeCurtainModels.supports(p)) continue;
            BufferedImage icon=AdvizeCurtainModels.closedSprite(p);
            if(icon==null) continue;
            String key=p.modId+":"+p.slug;
            blockTexture.put(key,icon);
            blockTextureSides.remove(key);                                                            
            blockTextureMetaSides.remove(key);
        }

        LegacyMoreOresCompat.restoreStockArt(itemTexture, blockTexture);

                                                                                            
                                                                                                    
        for (PendingItem item : pendingItems.values()) {
            if (!item.registered || !(item.shimItem instanceof net.minecraft.src.ItemBlock legacy)) continue;
            String key = item.modId + ":" + item.slug;
                                                                          
                                                                             
            if (itemTexture.containsKey(key)&&!LegacySpongesBaseCompat.redundantAlias(item)&&!"beer".equals(item.modId)&&!"curtains".equals(item.modId)&&!LegacyBirthstonesCompat.exactOwner(item.modId)&&!("ee".equals(item.modId)&&LegacyEquivalentExchangeCompat.original())) continue;
            for (PendingBlock block : pendingBlocks.values()) {
                if (!block.registered || !item.modId.equals(block.modId) || legacy.getBlockID() != block.legacyId) continue;
                String blockKey = block.modId + ":" + block.slug;
                BufferedImage[] sides = blockTextureSides.get(blockKey);
                int face="beer".equals(item.modId)&&isBeerMachine(block.shimBlock)?3:2;
                BufferedImage art = sides != null && sides.length > face ? sides[face] : null;
                if (art == null) art = blockTexture.get(blockKey);
                if (art != null) itemTexture.put(key, art);
                break;
            }
        }

                                                                         
                                                                              
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || !AdvizeGateModels.supports(p)) continue;
            BufferedImage art=AdvizeGateModels.sprite();
            if (art==null) continue;
            String key=p.modId+":"+p.slug;
            blockTexture.put(key,art); blockTextureSides.remove(key); blockTextureMetaSides.remove(key);
            for (PendingItem item : pendingItems.values()) {
                if (item.registered && p.modId.equals(item.modId)
                        && item.shimItem instanceof net.minecraft.src.ItemBlock legacy
                        && legacy.getBlockID()==p.legacyId) itemTexture.put(item.modId+":"+item.slug,art);
            }
        }

                                                                            
                                                                           
        for(PendingBlock block:pendingBlocks.values())if(block.registered&&"chestweb".equals(block.modId)&&LegacyChestWebCompat.block(block.shimBlock)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                var atlas=in==null?null:ImageIO.read(in);var top=cutSheetSprite(atlas,37);
                var side=BridgeRuntime.textures().loadImageForModStrict(block.modId,"/Shockah/ChestWeb/bChestWeb0.png");
                var front=BridgeRuntime.textures().loadImageForModStrict(block.modId,"/Shockah/ChestWeb/bChestWeb1.png");
                if(top==null||side==null||front==null)continue;String key=block.modId+":"+block.slug;
                BufferedImage[] inventory={top,top,side,front,side,side};
                BufferedImage[][] world=new BufferedImage[16][];
                world[0]=inventory;for(int meta=1;meta<16;meta++){var faces=new BufferedImage[]{top,top,side,side,side,side};if(meta>=2&&meta<=5)faces[meta]=front;world[meta]=faces;}
                blockTexture.put(key,front);blockTextureSides.put(key,inventory);blockTextureMetaSides.put(key,world);
                for(PendingItem item:pendingItems.values())if(item.registered&&item.modId.equals(block.modId)&&item.shimItem instanceof net.minecraft.src.ItemBlock legacy&&legacy.getBlockID()==block.legacyId)itemTexture.put(item.modId+":"+item.slug,front);
            }catch(java.io.IOException|RuntimeException ignored){}
        }

                                                                             
                                                                                 
        for(PendingBlock block:pendingBlocks.values())if(block.registered&&"oacore".equals(block.modId)&&LegacyOAReplicatorCompat.block(block.shimBlock)){
            String key=block.modId+":"+block.slug;boolean active=LegacyOAReplicatorCompat.active(block.shimBlock);
            BufferedImage[] world=new BufferedImage[6];BufferedImage[] inventory=new BufferedImage[6];boolean valid=true;
            for(int side=0;side<6;side++){int idx=side<=1?5:side==2||side==3?3:4;
                inventory[side]=cutSpriteFromModSheets(block.modId,block.shimBlock,"/terrain.png",idx);
                world[side]=cutSpriteFromModSheets(block.modId,block.shimBlock,"/terrain.png",idx-(active?3:0));valid&=inventory[side]!=null&&world[side]!=null;}
            if(!valid)continue;blockTexture.put(key,world[1]);blockTextureSides.put(key,world);
            for(PendingItem item:pendingItems.values())if(item.registered&&item.modId.equals(block.modId)&&item.shimItem instanceof net.minecraft.src.ItemBlock legacy&&legacy.getBlockID()==block.legacyId)itemTexture.put(item.modId+":"+item.slug,inventory[2]);
        }

                                                                           
                                                                             
        for(PendingBlock block:pendingBlocks.values())if(block.registered&&"conveyor".equals(block.modId)&&LegacyConveyorAutomationCompat.block(block.shimBlock)){
            String key=block.modId+":"+block.slug;var faces=blockTextureSides.get(key);
            if("BlockFlipFlop".equals(block.shimBlock.getClass().getName())){
                try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                    var sheet=in==null?null:ImageIO.read(in);var top=blockTexture.get(key);
                    var side=cutSheetSprite(sheet,5);var bottom=cutSheetSprite(sheet,block.legacyId==197?99:115);
                    if(top!=null&&side!=null&&bottom!=null){faces=new BufferedImage[]{bottom,top,side,side,side,side};blockTextureSides.put(key,faces);}
                }catch(java.io.IOException|RuntimeException ignored){}
            }
            var art=faces==null?blockTexture.get(key):faces["BlockConveyorACT".equals(block.shimBlock.getClass().getName())?3:1];
            if(art==null)art=blockTexture.get(key);if(art==null)continue;
            for(PendingItem item:pendingItems.values())if(item.registered&&item.modId.equals(block.modId)&&item.shimItem instanceof net.minecraft.src.ItemBlock legacy&&legacy.getBlockID()==block.legacyId)itemTexture.put(item.modId+":"+item.slug,art);
        }
                                                                                
                                                                                
        for(PendingBlock p:pendingBlocks.values())if(p.registered&&"steamcraft".equals(p.modId)){
            int index=switch(p.legacyId){case 50->80;case 55->164;case 145->1;default->-1;};
            if(index<0)continue;String key=p.modId+":"+p.slug;
            if(blockTexture.containsKey(key))continue;
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in==null)continue;var art=cutSheetSprite(ImageIO.read(in),index);if(art==null)continue;
                blockTexture.put(key,art);var faces=blockTextureSides.get(key);if(faces!=null)for(int i=0;i<faces.length;i++)if(faces[i]==null)faces[i]=art;
                for(PendingItem item:pendingItems.values())if(item.registered&&p.modId.equals(item.modId)&&item.shimItem instanceof net.minecraft.src.ItemBlock legacy&&legacy.getBlockID()==p.legacyId)itemTexture.put(item.modId+":"+item.slug,art);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        for(PendingItem p:pendingItems.values())if(p.registered&&"steamcraft".equals(p.modId)&&p.shimItem instanceof net.minecraft.src.ItemBlock legacy&&legacy.getBlockID()==28){
            var art=BridgeRuntime.textures().loadImageForModStrict(p.modId,"/sprites/Steamcraft/Default/terrain/detectorrail.png");if(art!=null)itemTexture.put(p.modId+":"+p.slug,art);
        }
                                                                            
                                                                              
                                                                                
                                                                             
                                                                              
        for(PendingItem p:pendingItems.values()){
            if(!p.registered||!(p.shimItem instanceof net.minecraft.src.Item shim))continue;
            String cls=shim.getClass().getName();
            boolean extendedWhistle="aetherextended".equals(p.modId)&&"ItemColoured".equals(cls);
            if(!extendedWhistle&&!java.util.Set.of("ItemColouredArmor","ItemMoreArmor","ItemSwordElemental","ItemAetherKey",
                    "ItemCloudParachute","ItemGummieSwet","ItemLoreBook","ItemMoaEgg").contains(cls))continue;
            if(BridgeRuntime.ownerOfClass("mod_Aether")==null)continue;
            String key=p.modId+":"+p.slug;
            BufferedImage art=itemTexture.get(key);
            if("ItemColouredArmor".equals(cls)){
                Integer idx=intField(shim,"iconIndex");
                if(idx==null)continue;
                try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){
                    if(in!=null)art=cutSheetSprite(ImageIO.read(in),idx);
                }catch(java.io.IOException|RuntimeException failure){Logger.warn("[aether] original armor tile "+failure);}
            }
            if(art!=null)itemTexture.put(key,aetherTint(art,shim.getColorFromDamage(0)));
            for(int meta=0;meta<16;meta++){String mk=key+"#"+meta;BufferedImage m=itemTextureMeta.get(mk);
                if(m!=null)itemTextureMeta.put(mk,aetherTint(m,shim.getColorFromDamage(meta)));}
        }
                                                                             
                                                                              
        int missItems = 0, missBlocks = 0;
        StringBuilder miss = new StringBuilder();
        for (PendingItem p : pendingItems.values()) {
            if (!p.registered) continue;
            if (!itemTexture.containsKey(p.modId + ":" + p.slug)) {
                missItems++;
                if (missItems <= 12) {
                    miss.append("\n  item ").append(p.modId).append(":").append(p.slug)
                        .append(" icon=").append(intField(p.shimItem, "iconIndex"))
                        .append(" texFile=").append(strField(p.shimItem, "textureFile"));
                }
            }
        }
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered) continue;
            if (!blockTexture.containsKey(p.modId + ":" + p.slug)) {
                missBlocks++;
                if (missBlocks <= 8) {
                    miss.append("\n  block ").append(p.modId).append(":").append(p.slug)
                        .append(" idx=").append(intField(p.shimBlock, "blockIndexInTexture"))
                        .append(" texFile=").append(strField(p.shimBlock, "textureFile"));
                }
            }
        }
        if (missItems + missBlocks > 0) {
            Logger.warn("[content] untextured content: " + missItems + " item(s), " + missBlocks
                    + " block(s)" + miss);
        }

                                                                       
                                                                              
                                                                          
                                                                            
                                                                            
                                                                               
                                                                              
                                                                           
        int placeholders = 0;
        for (PendingItem p : pendingItems.values()) {
            if (!p.registered || p.shimItem == null) continue;
            String key = p.modId + ":" + p.slug;
            if (itemTexture.containsKey(key)) continue;
            itemTexture.put(key, placeholderSprite());
            placeholders++;
        }
        for (PendingBlock p : pendingBlocks.values()) {
            if (!p.registered || p.shimBlock == null) continue;
            String key = p.modId + ":" + p.slug;
            if (blockTexture.containsKey(key)) continue;
            blockTexture.put(key, placeholderSprite());
            placeholders++;
                                                                               
            BufferedImage[] faces = blockTextureSides.get(key);
            if (faces != null) {
                for (int i = 0; i < faces.length; i++) {
                    if (faces[i] == null) faces[i] = placeholderSprite();
                }
            }
        }
        if (placeholders > 0) {
            Logger.info("[content] placeholder sprites written for " + placeholders
                    + " content item(s) without a findable icon source");
        }
        NetherCraftCompat.register(pendingBlocks, blockTexture, blockTextureSides, blockTextureMetaSides);
    }

                                                                              
                                                                                 
                                                                                
                                                                             
    private static boolean isCrossShaped(Object shim) {
        if (!(shim instanceof net.minecraft.src.Block)) return false;
        try {
            return ((net.minecraft.src.Block) shim).lb$isCrossBlock();
        } catch (Throwable t) {
            return false;
        }
    }

                                                                            
                                                                       
    private static boolean isCropsShaped(Object shim) {
        if (!(shim instanceof net.minecraft.src.Block)) return false;
        String shape = LegacyShapeRegistry.shapeOf(shim.getClass());
        String name = shim.getClass().getSimpleName();
        return name.contains("Crop") || name.contains("Stem") || "crops".equals(shape);
    }

    private static BufferedImage aetherTint(BufferedImage source,int color){
        BufferedImage out=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<source.getHeight();y++)for(int x=0;x<source.getWidth();x++){
            int p=source.getRGB(x,y);
            int r=Math.round(((p>>>16)&255)*((color>>>16)&255)/255f);
            int g=Math.round(((p>>>8)&255)*((color>>>8)&255)/255f);
            int b=Math.round((p&255)*(color&255)/255f);
            out.setRGB(x,y,(p&0xff000000)|(r<<16)|(g<<8)|b);
        }
        return out;
    }
    private static BufferedImage cutSpriteFromModSheets(String modId, Object shim, String defaultAtlas, int index) {
        return cutSpriteFromModSheets(modId, shim, defaultAtlas, index, false);
    }

       
                                                                             
                                                                            
                                                                           
                                                                             
                                                                       
                                      
       
    private static BufferedImage cutSpriteFromModSheets(String modId, Object shim, String defaultAtlas, int index, boolean cross) {
                                                                            
                                                                                
        String shimName = shim == null ? "" : shim.getClass().getName();
        if("/terrain.png".equals(defaultAtlas)&&LegacyWecraftCompat.stockArt(modId,shim,index)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                                            
        if("villagermob".equals(modId)&&"ItemVillagerEgg".equals(shimName)&&"/gui/items.png".equals(defaultAtlas)&&index==12){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),12);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        if("sdkflasher".equals(modId)&&"/gui/items.png".equals(defaultAtlas)&&"itemLightometer".equals(strField(shim,"itemName"))){
            var art=BridgeRuntime.textures().loadImageForModStrict(modId,"/sdk/itemLightometer.png");if(art!=null)return art;
        }
        if("wirelesstriangulator".equals(modId)&&"ItemRedstoneWirelessTriangulator".equals(shimName)&&"/gui/items.png".equals(defaultAtlas)){
            var art=BridgeRuntime.textures().loadImageForModStrict(modId,"/WirelessSprites/triang.png");
            if(art!=null)return art;
        }

                                                                            
                                                            
        if("xiecooking".equals(modId)){
            if("/terrain.png".equals(defaultAtlas)){
                if(java.util.Set.of("XieBlockLog","XieBlockStove").contains(shimName)||shimName.equals("XieBlockDeposit")&&index==18){
                    try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                        if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
                    }catch(java.io.IOException|RuntimeException ignored){}
                }
                if(shimName.startsWith("XieBlock")&&!shimName.equals("XieBlockDeposit")){
                    var sheet=BridgeRuntime.textures().loadImageForModStrict(modId,"/Xie/img/terrain/xie_terrain.png");
                    if(sheet!=null)return cutSheetSprite(sheet,index);
                }
            }else if("/gui/items.png".equals(defaultAtlas)&&
                    java.util.Set.of("XieItemAxe","XieItemHoe","XieItemFertiliser","net.minecraft.src.ItemSeeds").contains(shimName)){
                try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){
                    if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
                }catch(java.io.IOException|RuntimeException ignored){}
            }
        }

        if(index==1&&"/terrain.png".equals(defaultAtlas)&&LegacyArmorStandCompat.ownsBlock(shim)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),1);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        if("/terrain.png".equals(defaultAtlas)&&LegacyPremiumWoodCompat.privateArt(modId,shim)){
            var sheet=BridgeRuntime.textures().loadImageForModStrict(modId,"/wood/premwood.png");
            if(sheet!=null)return cutSheetSprite(sheet,Math.abs(index));
        }
                                                                                
                                                                           
        if("/terrain.png".equals(defaultAtlas)&&LegacyEquivalentExchangeCompat.privateCube(modId,shim)){
            var sheet=BridgeRuntime.textures().loadImageForModStrict(modId,"/eqex/terrain.png");
            if(sheet!=null)return cutSheetSprite(sheet,index);
        }
        if("/terrain.png".equals(defaultAtlas)&&LegacyAppleTreeCompat.stockArt(modId,shim,index)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        if(index==0&&"/terrain.png".equals(defaultAtlas)&&LegacyLiquidTankCompat.exactTank(shim)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),0);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        if(index==192&&"/terrain.png".equals(defaultAtlas)&&LegacyLightPillarsCompat.exactBase(modId,shim)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),192);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        if(index==74&&"/terrain.png".equals(defaultAtlas)&&LegacyCctvCompat.originalCamera(modId,shim)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),74);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        if("/terrain.png".equals(defaultAtlas)&&LegacyEquivalentExchangeCompat.farmland(modId,shim)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                           
                                                                               
        if("/terrain.png".equals(defaultAtlas)&&BridgeRuntime.ownerOfClass("mod_Aether")!=null&&(
                ((shimName.equals("BlockZanite")||shimName.equals("BlockEnchantedGravitite"))&&index==22)
                ||(shimName.equals("BlockChestMimic")&&java.util.Set.of(25,26,27,41,42,57,58).contains(index))
                ||(shimName.equals("BlockAetherBed")&&java.util.Set.of(4,134,135,149,150,151,152).contains(index)))){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException failure){Logger.warn("[aether] stock block atlas "+failure);}
        }
                                                                             
        if("sprintandhopblock".equals(modId)&&"BlockHop".equals(shimName)&&"/terrain.png".equals(defaultAtlas)&&index==4) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                         
                                                                             
        if("chimney".equals(modId)&&"BlockChimney".equals(shimName)&&"/terrain.png".equals(defaultAtlas)&&(index==7||index==16)) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                              
                                                                                
        if ("chewysmetalsandores".equals(modId)&&"BlockOreChewy".equals(shimName)&&"/terrain.png".equals(defaultAtlas)&&index==67) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                           
                                                                     
        if ("betterwood".equals(modId)&&"/terrain.png".equals(defaultAtlas)&&
                (java.util.Set.of("BlockDoorBirch","BlockDoorSpruce","BlockDoorMagic","BlockDoorMaple",
                    "BlockDoorSilver","BlockDoorPurple","BlockDoorTiger","BlockDoorWillow",
                    "BlockLeavesApple","BlockMoreLeaves","BlockMoreLeaves2","BlockNewStep","BlockPurplePlanks").contains(shimName))) {
            BufferedImage sheet=BridgeRuntime.textures().loadImageForModStrict(modId,"/wood/premwood.png");
            if(sheet!=null)return cutSheetSprite(sheet,index);
        }
                                                                              
                                                                  
        if ("coloredblock".equals(modId)&&"BlockColor".equals(shimName)&&"/terrain.png".equals(defaultAtlas)&&index==64) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                            
                                                                           
        if ("entmover".equals(modId)&&"ItemTornado".equals(shimName)&&"/gui/items.png".equals(defaultAtlas)&&(index==8||index==24)) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                            
        if ("craftingbook".equals(modId)&&"ItemBookCraft".equals(shimName)&&"/gui/items.png".equals(defaultAtlas)&&index==59) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                                                   
        if("machinecraft".equals(modId)&&"/terrain.png".equals(defaultAtlas)&&
            (("xBlockLightningFence".equals(shimName)&&index==22)||("xBlockFireFence".equals(shimName)&&index==103))&&LegacyMachineCraftCompat.original()){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                         
                                                                
        if("sunday_drive".equals(modId)&&"BlockHeadlightBlock".equals(shimName)&&"/terrain.png".equals(defaultAtlas)&&index==180){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                         
                                                                            
        if ("blackglass".equals(modId)&&"InvPP".equals(shimName)&&"/terrain.png".equals(defaultAtlas)&&index==181) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
        if ("beer".equals(modId) && "/terrain.png".equals(defaultAtlas)
                && (("BlockVigne".equals(shimName)&&index==20)
                ||("BlockChampRiz".equals(shimName)&&index==2))) {
            try (java.io.InputStream in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")) {
                if (in!=null) return cutSheetSprite(javax.imageio.ImageIO.read(in),index);
            } catch (java.io.IOException | RuntimeException ignored) {}
        }
        if ("pamfood".equals(modId) && "/terrain.png".equals(defaultAtlas)
                && ("BlockPamCrops".equals(shimName) || "BlockSaltOre".equals(shimName))) {
            return pamTerrainSprite(shimName, index);
        }
                                                                             
                                                                          
        if("deko".equals(modId)&&"BlockStepUp".equals(shimName)&&"/terrain.png".equals(defaultAtlas)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                         
                                                                                  
        if ("pamdesertcraft".equals(modId) && "/terrain.png".equals(defaultAtlas)
                && ("BlockPamDesertPlant".equals(shimName)||"BlockPamCactusFruitCrop".equals(shimName))) {
            return pamTerrainSprite(shimName,index);
        }
        if(("/terrain.png".equals(defaultAtlas))&&("ice".equals(modId)||"namek".equals(modId))&&java.util.Set.of("BlockPortalNamek","BlockPortalIce","BlockPortalSky").contains(shimName)){
            var art=LegacyNamekCompat.firstPortalFrame(shimName);if(art!=null)return art;
        }
        if("moondimension".equals(modId)&&"BlockMoonPortal".equals(shimName)&&index==205&&"/terrain.png".equals(defaultAtlas))return LegacyMoonTextures.firstFrame();
                                                                     
                                                                        
        if("icemod".equals(modId)&&"/terrain.png".equals(defaultAtlas)){
            String source="BlockBlueFire".equals(shimName)&&index==236?"IceMod/Blocks/BlueFire.png":
                    "BlockPortalIce".equals(shimName)&&index==226?"IceMod/Blocks/Portal.png":null;
            if(source!=null){
                var owner=BridgeRuntime.ownerOfClass(shim.getClass().getName());
                if(owner!=null){
                    var art=LegacyTextureBridge.loadImage(owner,null,source,false);
                    if(art!=null)return art;
                }
            }
        }
        if("door".equals(modId)&&"LegacyHiddenDoorBlock".equals(shimName)&&"/terrain.png".equals(defaultAtlas)){
                                                                              
                                                                    
            int tile=Math.abs(index);
            if(java.util.Set.of(49,1,18,2,19,7,35,37,22,23,24,17).contains(tile)){
                try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                    if(in!=null)return cutSheetSprite(ImageIO.read(in),tile);
                }catch(java.io.IOException|RuntimeException ignored){}
            }
        }
                                                                         
                                                                               
        if("/terrain.png".equals(defaultAtlas)&&java.util.Set.of("BlockUpStairs_Kaevator","BlockHedge_Kaevator","BlockCorners_Kaevator","BlockIntCorners_Kaevator","BlockSlopes_Kaevator").contains(shimName)&&modId.startsWith("kaevator_")){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){if(in!=null)return cutSheetSprite(ImageIO.read(in),index);}catch(java.io.IOException|RuntimeException ignored){}
        }
        if("freerun".equals(modId)&&"frun_BlockWoodBar".equals(shimName)&&"/terrain.png".equals(defaultAtlas)&&index==4){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){if(in!=null)return cutSheetSprite(ImageIO.read(in),4);}catch(java.io.IOException|RuntimeException ignored){}
        }
        if(("shelf".equals(modId)&&"BlockShelf".equals(shimName)||"floodgate".equals(modId)&&java.util.Set.of("BlockFloodgateControl","BlockFloodgate").contains(shimName))&&"/terrain.png".equals(defaultAtlas)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){if(in!=null)return cutSheetSprite(ImageIO.read(in),index);}catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                              
                                                                            
                                                     
        if("fancypack".equals(modId)&&"/terrain.png".equals(defaultAtlas)&&java.util.Set.of("BlockFurniture","BlockFurnitureRotate","BlockNewShelf","BlockFenceExtended","BlockFlag").contains(shimName)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                             
                                                                             
                                                                              
                                                                               
                                                                              
                                                                            
                                                                          
        try {
            java.util.Map<String, java.util.List<LegacyTextureBridge.OverrideEntry>> pending =
                            BridgeRuntime.textures().getPending();
            LegacyTextureBridge.OverrideEntry e = findOverride(pending, modId,
                            defaultAtlas, textureFileOf(shim), Integer.valueOf(index));
            if (e != null && e.image != null) return e.image;
        } catch (Throwable ignored) {
        }
                                                                       
                                                                                
        if("materialmaniacs".equals(modId)&&"/terrain.png".equals(defaultAtlas)
                &&java.util.Set.of(1,4,7,16,36,66,103,176,192,208).contains(index)){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                           
                                                                           
        if("/terrain.png".equals(defaultAtlas)){
            var sheet=LegacyPrivateBlockAtlas.sheet(modId,shim);
            if(sheet!=null){var sprite=cutSheetSprite(sheet,index);if(sprite!=null)return sprite;}
        }
        java.util.List<String> candidates = new ArrayList<String>();
        String texFile = textureFileOf(shim);
        if (texFile != null && texFile.length() > 0) candidates.add(texFile);
        if (!candidates.contains(defaultAtlas)) candidates.add(defaultAtlas);
        for (String path : candidates) {
            if (!path.startsWith("/")) path = "/" + path;
            boolean standard = path.equals("/terrain.png") || path.equals("/gui/items.png");
            BufferedImage sheet = standard
                            ? BridgeRuntime.textures().loadImageForModStrict(modId, path)
                            : BridgeRuntime.textures().loadImageForMod(modId, path);
            if (sheet == null) continue;
            BufferedImage sprite = cutSheetSprite(sheet, index);
            if (sprite != null) return sprite;
        }
                                                                           
                                                                         
                                                                         
                                                                   
        if("/terrain.png".equals(defaultAtlas)&&shim instanceof net.minecraft.src.Block block
                &&index>=0&&index<256&&LegacyTextureBridge.originalSlots(defaultAtlas)[index]
                &&(texFile==null||texFile.isBlank()||("/"+texFile.replaceFirst("^/", "")).equals(defaultAtlas))
                &&!LegacyShapeRegistry.isCustomModelId(block.getRenderType())){
            var attempted=findOverride(BridgeRuntime.textures().getPending(),modId,defaultAtlas,texFile,index);
            if(attempted==null&&BridgeRuntime.textures().loadImageForModStrict(modId,defaultAtlas)==null){
                try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                    if(in!=null){var sprite=cutSheetSprite(ImageIO.read(in),index);if(sprite!=null)return sprite;}
                }catch(java.io.IOException|RuntimeException ignored){}
            }
        }
                                                                         
                                                                            
                                                                         
        if("/gui/items.png".equals(defaultAtlas)&&shim instanceof net.minecraft.src.Item original
                &&!(shim instanceof net.minecraft.src.ItemBlock)&&index>=0&&index<256
                &&java.util.Objects.equals(EXPLICIT_ITEM_ATLAS_ICONS.get(original),index)
                &&LegacyTextureBridge.originalSlots(defaultAtlas)[index]
                &&(texFile==null||texFile.isBlank()||("/"+texFile.replaceFirst("^/", "")).equals(defaultAtlas))){
            var attempted=findOverride(BridgeRuntime.textures().getPending(),modId,defaultAtlas,texFile,index);
            if(attempted==null&&BridgeRuntime.textures().loadImageForModStrict(modId,defaultAtlas)==null)
                try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){
                    if(in!=null){var sprite=cutSheetSprite(ImageIO.read(in),index);if(sprite!=null)return sprite;}
                }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                          
                                                                        
                                                                            
                                                                        
                                                                                 
        if (index >= 0 && index < 256 && !(shim instanceof net.minecraft.src.ItemBlock)
                && ("/terrain.png".equals(defaultAtlas) || "/gui/items.png".equals(defaultAtlas))
                && (texFile == null || texFile.isEmpty() || ("/"+texFile.replaceFirst("^/", "")).equals(defaultAtlas))
                && (assetFreeLegacyMod(modId) || (("fcbetterthanwolves".equals(modId)||"betterblocks".equals(modId)) && "/terrain.png".equals(defaultAtlas)))) {
            String atlasPath="/terrain.png".equals(defaultAtlas)?"b173assets/terrain.png":"gui/items.png";
            try {
                URL owner=LegacyContentRegistry.class.getProtectionDomain().getCodeSource().getLocation();
                URL atlas=owner.toExternalForm().endsWith("/")?new URL(owner,atlasPath):new URL("jar:"+owner.toExternalForm()+"!/"+atlasPath);
                try (java.io.InputStream in=atlas.openStream()) {
                    BufferedImage sprite=cutSheetSprite(ImageIO.read(in),index);
                    if(sprite!=null)return sprite;
                }
            } catch(java.io.IOException|RuntimeException ignored) {}
        }
                                                                         
                                                                           
        if ("fcbetterthanwolves".equals(modId)&&"/gui/items.png".equals(defaultAtlas)&&
                ((index==87||index==88)&&shim instanceof net.minecraft.src.ItemFood||index==126&&"FCItemFoulFood".equals(shimName))) {
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){
                if(in!=null)return cutSheetSprite(ImageIO.read(in),index);
            }catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                           
                                                                         
                                                                    
        if (("aether".equals(modId) || "trivia".equals(modId)) && "ItemLoreBook".equals(shimName)
                && "/gui/items.png".equals(defaultAtlas) && index == 59) {
            try {
                URL owner = LegacyContentRegistry.class.getProtectionDomain().getCodeSource().getLocation();
                URL atlas = owner.toExternalForm().endsWith("/") ? new URL(owner,"gui/items.png")
                        : new URL("jar:" + owner.toExternalForm() + "!/gui/items.png");
                try (java.io.InputStream in = atlas.openStream()) {
                    BufferedImage sprite = cutSheetSprite(ImageIO.read(in),index);
                    if (sprite != null) return sprite;
                }
            } catch(java.io.IOException|RuntimeException ignored) {}
        }
                                                                            
                                                                            
        if("2by2".equals(modId)&&"/gui/items.png".equals(defaultAtlas)&&shim instanceof net.minecraft.src.Item original){
            int wanted=switch(shimName){case "E22_ItemArrow"->37;case "E22_ItemAmmo"->58;case "RC_ItemBrick"->22;case "RC_ItemSnowball"->14;case "RC_ItemEgg"->12;case "RC_ItemSlimeBall"->30;case "RC_ItemFlint"->6;case "RC_ItemClay"->57;default->-1;};
            if(index==wanted&&wanted>=0&&originalE22Armor())try(var in=LegacyContentRegistry.class.getResourceAsStream("/gui/items.png")){if(in!=null)return cutSheetSprite(ImageIO.read(in),index);}catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                            
                                                                            
        if("2by2".equals(modId)&&"/terrain.png".equals(defaultAtlas)&&java.util.Set.of("E22_BlockTopiary","E22_BlockBranch").contains(shimName)&&originalE22Armor()){
            try(var in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){if(in!=null)return cutSheetSprite(ImageIO.read(in),shimName.equals("E22_BlockTopiary")?52:20);}catch(java.io.IOException|RuntimeException ignored){}
        }
                                                                           
                                                                           
                                                                                
        if ("2by2".equals(modId) && "E22_ItemArmorHS".equals(shimName)
                && "/gui/items.png".equals(defaultAtlas) && shim instanceof net.minecraft.src.Item original
                && original.legacyId >= 298 && original.legacyId <= 317
                && index == ((original.legacyId-298)%4)*16+(original.legacyId-298)/4
                && originalE22Armor()) {
            try {
                URL owner = LegacyContentRegistry.class.getProtectionDomain().getCodeSource().getLocation();
                URL atlas = owner.toExternalForm().endsWith("/")
                        ? new URL(owner,"gui/items.png") : new URL("jar:"+owner.toExternalForm()+"!/gui/items.png");
                try (java.io.InputStream in = atlas.openStream()) {
                    BufferedImage sprite=cutSheetSprite(ImageIO.read(in),index);
                    if(sprite!=null)return sprite;
                }
            } catch(java.io.IOException|RuntimeException ignored) {}
        }
                                                                         
                                                                           
                                                                           
                                                                           
                                                            
        if ("doggytalents".equals(modId) && "DoggyCaddy".equals(shimName)
                && "/gui/items.png".equals(defaultAtlas) && index == 136) {
            try {
                URL owner = LegacyContentRegistry.class.getProtectionDomain().getCodeSource().getLocation();
                URL atlas = owner.toExternalForm().endsWith("/")
                        ? new URL(owner, "gui/items.png")
                        : new URL("jar:" + owner.toExternalForm() + "!/gui/items.png");
                try (java.io.InputStream in = atlas.openStream()) {
                    BufferedImage sprite = cutSheetSprite(ImageIO.read(in), index);
                    if (sprite != null) return sprite;
                }
            } catch (java.io.IOException | RuntimeException e) {
                Logger.warn("[content] could not read Doggy Carrier's stock Beta boat sprite: " + e);
            }
        }
                                                                                                                        
                                                                                             
        if ("ic2".equals(modId) && "ic2.BlockRubLeaves".equals(shimName)
                        && "/terrain.png".equals(defaultAtlas) && (index == 52 || index == 53)) {
            try (java.io.InputStream in = LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")) {
                if (in != null) {
                    BufferedImage sprite = cutSheetSprite(javax.imageio.ImageIO.read(in), index);
                    if (sprite != null) return sprite;
                }
            } catch (java.io.IOException | RuntimeException ignored) {}
        }
        if (!cross) {
            return null;
        }
        return modSheetSprite(modId, index);
    }

                                                                    
                                                                              
    private static final Map<Object,Integer> EXPLICIT_ITEM_ATLAS_ICONS = java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());
    public static void noteExplicitItemAtlasIcon(Object item,int icon){
        if(item!=null&&icon>=0&&icon<256)EXPLICIT_ITEM_ATLAS_ICONS.put(item,icon);
        else if(item!=null)EXPLICIT_ITEM_ATLAS_ICONS.remove(item);
    }

    private static final Map<File,Boolean> E22_ARMOR_CHECKED = new java.util.concurrent.ConcurrentHashMap<>();
    private static boolean originalE22Armor() {
        LegacyModContainer owner=BridgeRuntime.ownerOfClass("E22_ItemArmorHS");
        if(owner==null || owner.jar==null)return false;
        return E22_ARMOR_CHECKED.computeIfAbsent(owner.jar, file -> {
            try(java.util.zip.ZipFile zip=new java.util.zip.ZipFile(file)) {
                String root=owner.classRoot==null?"":owner.classRoot;
                if(!root.isEmpty()&&!root.endsWith("/"))root+="/";
                var entry=zip.getEntry(root+"E22_ItemArmorHS.class");
                if(entry==null)return false;
                try(var in=zip.getInputStream(entry)) {
                    return "ff80ca6c6117876d2e972695b599ade18f2c5f27c89035b6e162ffcd4aa64e94".equals(
                        java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));
                }
            }catch(java.io.IOException|java.security.NoSuchAlgorithmException ignored){return false;}
        });
    }

    private static boolean isOriginalTinPlaceholder(BufferedImage image) {
        if (image.getWidth() != 16 || image.getHeight() != 16) return false;
        int red = 0;
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            int color = image.getRGB(x, y);
            if (color == 0xffff0000) red++;
            else if (color != 0xff6b3f7f && color != 0xffd67fff) return false;
        }
        return red == 11;
    }

    private static BufferedImage ic2TinCableIcon(String modId, int tinIndex) {
        BufferedImage items = BridgeRuntime.textures().loadImageForModStrict(modId, "/IC2sprites/item_0.png");
        BufferedImage cables = BridgeRuntime.textures().loadImageForModStrict(modId, "/IC2sprites/block_cable.png");
        if (items == null || cables == null) return null;
        BufferedImage silhouette = cutSheetSprite(items, tinIndex - 9);                                
        BufferedImage metal = cutSheetSprite(cables, 160);                                         
        if (silhouette == null || metal == null) return null;
        BufferedImage out = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            int alpha = silhouette.getRGB(x, y) & 0xff000000;
            out.setRGB(x, y, alpha | (metal.getRGB(x, y) & 0x00ffffff));
        }
        return out;
    }

    private static final Map<String,Boolean> ASSET_FREE_LEGACY_MOD=new java.util.concurrent.ConcurrentHashMap<>();
    private static boolean assetFreeLegacyMod(String id) {
        if(id==null)return false;
        return ASSET_FREE_LEGACY_MOD.computeIfAbsent(id,key->{
                                                                                 
            for(var entries:BridgeRuntime.textures().getPending().values())for(var e:entries)if(key.equals(e.modId))return false;
            Set<File> files=new java.util.HashSet<>();
            for(LegacyModContainer c:LegacyModManager.loaded())if(key.equals(c.id)) {
                if(c.jar!=null)files.add(c.jar);if(c.parentJar!=null)files.add(c.parentJar);
            }
            if(files.isEmpty())return false;
            for(File f:files)try(java.util.zip.ZipFile z=new java.util.zip.ZipFile(f)) {
                var it=z.entries();while(it.hasMoreElements()) {
                    String n=it.nextElement().getName().toLowerCase(java.util.Locale.ROOT);
                    if(n.endsWith(".png")||n.endsWith(".jpg")||n.endsWith(".jpeg")||n.endsWith(".gif")||n.endsWith(".bmp")||n.endsWith(".zip")||n.endsWith(".jar")||n.endsWith(".rar"))return false;
                }
            } catch(java.io.IOException e){return false;}
            Logger.info("[content] asset-free legacy mod uses stock Beta atlas: "+key);
            return true;
        });
    }

    private static BufferedImage pamTerrainSprite(String ownerClass, int index) {
        if (index < 0 || index >= 256) return null;
        LegacyModContainer owner = BridgeRuntime.ownerOfClass(ownerClass);
        if (owner == null || !("pamfood".equals(owner.id)||"pamdesertcraft".equals(owner.id)) || owner.jar == null) return null;
        String root = owner.classRoot == null ? "" : owner.classRoot;
        if (!root.isEmpty() && !root.endsWith("/")) root += "/";
        String entryPath = root + "pam/pamterrain.png";
        String cacheKey = owner.jar.getAbsolutePath() + "|" + owner.jar.lastModified() + "|" + entryPath;
        BufferedImage sheet = MOD_SHEET_IMG.get(cacheKey);
        if (sheet == null) {
                                                                                
                                                                   
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(owner.jar)) {
                java.util.zip.ZipEntry entry = zip.getEntry(entryPath);
                if (entry == null) return null;
                try (java.io.InputStream stream = zip.getInputStream(entry)) {
                    sheet = javax.imageio.ImageIO.read(stream);
                }
                if (sheet == null || sheet.getWidth() != 256 || sheet.getHeight() != 256) return null;
                MOD_SHEET_IMG.putIfAbsent(cacheKey, sheet);
            } catch (java.io.IOException noOriginalSheet) {
                return null;
            }
        }
                                                                       
                                                                         
        int x = (index & 15) * 16;
        int y = (index >>> 4) * 16;
        BufferedImage sprite = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        sprite.setRGB(0, 0, 16, 16, sheet.getRGB(x, y, 16, 16, null, 0, 16), 0, 16);
        return sprite;
    }

                                                                                  
    private static java.util.List<String> sheetsOf(String modId) {
        java.util.List<String> cached = MOD_SHEETS.get(modId);
        if (cached != null) return cached;
        java.util.List<String> out = new ArrayList<String>();
        try {
            File jar = BridgeRuntime.textures().modJarOf(modId);
            if (jar != null && jar.isFile()) {
                java.util.List<String> terrainish = new ArrayList<String>();
                java.util.List<String> rest = new ArrayList<String>();
                java.util.zip.ZipFile zip = new java.util.zip.ZipFile(jar);
                try {
                    java.util.Enumeration<? extends java.util.zip.ZipEntry> e = zip.entries();
                    while (e.hasMoreElements()) {
                        java.util.zip.ZipEntry entry = e.nextElement();
                        String name = entry.getName();
                        if (entry.isDirectory()) continue;
                        String lower = name.toLowerCase(java.util.Locale.ROOT);
                        if (!lower.endsWith(".png")) continue;
                        if (lower.contains("font") || lower.contains("gui/")
                                        || lower.contains("/mob/") || lower.contains("/armor/")
                                        || lower.contains("/particle")) continue;
                        if (lower.contains("terrain") || lower.contains("blocks")
                                        || lower.contains("crop") || lower.contains("plant")) {
                            terrainish.add("/" + name);
                        } else {
                            rest.add("/" + name);
                        }
                    }
                } finally {
                    zip.close();
                }
                out.addAll(terrainish);
                out.addAll(rest);
            }
        } catch (Throwable ignored) {
        }
        MOD_SHEETS.put(modId, out);
        return out;
    }

                                                                       
                                                       
    private static BufferedImage modSheetSprite(String modId, int index) {
        if (index < 0) return null;
        int scanned = 0;
        for (String sheet : sheetsOf(modId)) {
            if (scanned++ >= 12) break;
            BufferedImage img = MOD_SHEET_IMG.get(modId + "|" + sheet);
            if (img == null) {
                img = BridgeRuntime.textures().loadImageForModStrict(modId, sheet);
                if (img == null) continue;
                MOD_SHEET_IMG.put(modId + "|" + sheet, img);
            }
            BufferedImage sprite = cutSheetSprite(img, index);
            if (sprite == null || !spriteIsUsable(sprite)) continue;
            return sprite;
        }
        return null;
    }

                                                                     
                                                 
    private static boolean spriteIsUsable(BufferedImage img) {
        try {
            int opaque = 0;
            java.util.Set<Integer> colors = new java.util.HashSet<Integer>();
            for (int y = 0; y < img.getHeight(); y += 2) {
                for (int x = 0; x < img.getWidth(); x += 2) {
                    int argb = img.getRGB(x, y);
                    if ((argb >>> 24) >= 32) {
                        colors.add(Integer.valueOf(argb & 0xFFFFFF));
                        if (++opaque > 12 && colors.size() >= 3) return true;
                    }
                }
            }
            return opaque > 12 && colors.size() >= 3;
        } catch (Throwable t) {
            return false;
        }
    }

                                                                          
                                                                            
                                                                           
                                                                              
                                                                            
                                                                          
                                                                     
                                                                    
    private static String textureFileOf(Object shim) {
                                                                 
                                                                          
                                 
        try {
            Method m = shim.getClass().getMethod("getTextureFile");
            if (m.getParameterTypes().length == 0
                            && m.getReturnType() == String.class) {
                Object r = m.invoke(shim);
                if (r instanceof String && ((String) r).length() > 0) return (String) r;
            }
        } catch (Throwable ignored) {
        }
        return strField(shim, "textureFile");
    }

                                                                       
                                                                         
                                                                         
                                                                            
    private static BufferedImage cutSheetSprite(BufferedImage sheet, int index) {
        try {
            int w = sheet.getWidth(), h = sheet.getHeight();
            if (w <= 0 || h <= 0 || w % 16 != 0 || h % 16 != 0) return null;
            int cols = w / 16;
            int rows = h / 16;
            if (index < 0 || index >= cols * rows) return null;
            int x = (index % cols) * 16, y = (index / cols) * 16;
            BufferedImage out = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                                                                                  
                                                                                   
            out.setRGB(0,0,16,16,sheet.getRGB(x,y,16,16,null,0,16),0,16);
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

                                                                               
                                                                          
                                                                             
                                                                             
                                                        
    private static BufferedImage placeholderSprite() {
        BufferedImage out = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                boolean border = x == 0 || y == 0 || x == 15 || y == 15;
                boolean cross = !border && (x == y || x + y == 15);
                out.setRGB(x, y, border ? 0xFFAAAAAA : (cross ? 0xFFDD3333 : 0xFF2A2A2A));
            }
        }
        return out;
    }

    private static final Map<String, BufferedImage> itemTexture = new LinkedHashMap<String, BufferedImage>();
    private static final Map<String, BufferedImage> blockTexture = new LinkedHashMap<String, BufferedImage>();
                                                                          
                                                                             
                                                              
                                                                          
                                                                    
    private static final Map<String, BufferedImage> itemTextureMeta = new LinkedHashMap<String, BufferedImage>();
                                                                            
                                                                          
    private static final Map<String, BufferedImage[]> blockTextureSides = new LinkedHashMap<String, BufferedImage[]>();
                                                                       
                                                                       
                                                                           
                                                                              
                                                                        
                                                         
    private static final Map<String, BufferedImage[][]> blockTextureMetaSides = new LinkedHashMap<String, BufferedImage[][]>();

    static boolean usesCustomBlockItem(PendingBlock p){return p!=null&&customBlockNameProviders.containsKey(p.btaBlock);}
                                                                 
    public static boolean isMultiMetaBlock(PendingBlock p) {
        return blockTextureMetaSides.containsKey(p.modId + ":" + p.slug);
    }

                                                                           
                                                   
    public static String[] metaModelIds(PendingBlock p, String nsid) {
        BufferedImage[][] faces = blockTextureMetaSides.get(p.modId + ":" + p.slug);
        if (faces == null) return null;
        String[] ids = new String[16];
        for (int meta = 0; meta < 16; meta++) {
            if (faces[meta] != null) ids[meta] = nsid + "_m" + meta;
        }
        return ids;
    }


                                               
    private static final String[] FACE_KEYS = {"down", "up", "north", "south", "west", "east"};

    private static boolean isBeerMachine(Object shim) {
        if (shim==null) return false;
        String name=shim.getClass().getName();
        return "BlockPompe".equals(name)||"BlockTonneau".equals(name);
    }

                                                                              
                                                                            
                                                                       
                                        
    private static int sideIndexOf(String modId, Object shim, int side, int meta) {
                                                                           
                                                                             
                                                                              
                                                                             
                                                                   
        if ("train".equals(modId) && shim!=null && "BlockDistil".equals(shim.getClass().getName())) {
            try {
                int[] sprites=(int[])shim.getClass().getField("sprites").get(null);
                Field state=shim.getClass().getDeclaredField("isActive");state.setAccessible(true);
                if(sprites!=null&&sprites.length==5){
                    if(meta==0)return sprites[side==0||side==1?1:side==3?2:0];
                    return sprites[side==0?4:side==1?1:side==meta?(state.getBoolean(shim)?3:2):0];
                }
            }catch(ReflectiveOperationException|RuntimeException ignored){}
        }
        if("xiecooking".equals(modId)&&shim!=null){
            String name=shim.getClass().getName();
            if("XieBlockStove".equals(name)){
                if(side==0)return 1;if(side==1)return 22;
                int facing=meta>=2&&meta<=5?meta:3;boolean active=false;
                try{var f=shim.getClass().getDeclaredField("isActive");f.setAccessible(true);active=f.getBoolean(shim);}catch(ReflectiveOperationException ignored){}
                return side==facing?(active?61:44):45;
            }
            if("XieBlockDeposit".equals(name)&&side!=1)return 18;                       
        }

        if(LegacyAppleTreeCompat.originalSapling(modId,shim)&&shim instanceof net.minecraft.src.Block source){
                                                                                                    
            return source.getBlockTextureFromSideAndMetadata(side,meta);
        }

        if("deko".equals(modId)&&shim!=null&&"BlockStepUp".equals(shim.getClass().getName())){
                                                                                            
            return switch(meta){
                case 0->side>1?5:6;
                case 1->side==0?208:side==1?176:192;
                case 2->4;case 3->16;case 4->2;case 5->49;case 6->18;case 7->7;
                case 8->22;case 9->23;case 10->24;case 11->side<=1?21:20;
                case 12->36;case 13->37;case 14->64;default->6;
            };
        }
        if ("pamdesertcraft".equals(modId)&&shim!=null) {
                                                                           
                                                                            
                                                                             
            try {
                String name=shim.getClass().getName();
                Class<?> mod=Class.forName("mod_Pamdesertcraft",false,shim.getClass().getClassLoader());
                if("BlockPamDesertPlant".equals(name)) {
                    int[] tex=(int[])mod.getField("desertplantTex").get(null);
                    return tex[meta>=0&&meta<14?meta:0];
                }
                if("BlockPamCactusFruitCrop".equals(name)) {
                    int[] tex=(int[])mod.getField("cactusfruitcropTex").get(null);
                    return tex[meta<=2?0:meta<=6?1:2];
                }
            } catch(ReflectiveOperationException|RuntimeException ignored){}
        }
                                                                         
                                                                        
                                                                        
        if ("beer".equals(modId) && shim != null && isBeerMachine(shim)) {
            try {
                int[] sprites=(int[])shim.getClass().getField("sprites").get(null);
                java.lang.reflect.Field state=shim.getClass().getDeclaredField("isActive");
                state.setAccessible(true);
                if (sprites!=null&&sprites.length==5) {
                    int facing=meta>=2&&meta<=5?meta:3;
                    return sprites[side==0?4:side==1?1:side==facing?(state.getBoolean(shim)?2:3):0];
                }
            } catch (ReflectiveOperationException ignored) {}
        }
                                                                              
                                                                            
                                                                             
        if(shim instanceof net.minecraft.src.BlockDoor){
            try{
                Method m=shim.getClass().getMethod("getBlockTextureFromSideAndMetadata",int.class,int.class);
                Object v=m.invoke(shim,side,meta);
                if(v instanceof Integer idx&&idx>=-255&&idx<=255)return Math.abs(idx);
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        }
                                                                             
                                                                           
                                                                          
        try {
            Method m=shim.getClass().getMethod("getBlockTextureFromSideAndMetadata",int.class,int.class);
            if(m.getDeclaringClass()!=net.minecraft.src.Block.class) {
                Object value=m.invoke(shim,side,meta),base=m.invoke(shim,side,0);
                if(value instanceof Integer idx&&idx>=0&&base instanceof Integer baseIdx){
                    if(idx!=baseIdx)return idx;
                    if(meta==0){for(int v=1;v<16;v++)try{Object r=m.invoke(shim,side,v);if(r instanceof Integer i&&i>=0&&i!=baseIdx)return idx;}catch(ReflectiveOperationException|RuntimeException ignored){}}
                }
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
                                                                         
                                                                           
                                                                         
                                                                             
        try {
            Method m=shim.getClass().getMethod("getBlockTexture",net.minecraft.src.IBlockAccess.class,int.class,int.class,int.class,int.class);
            if(m.getDeclaringClass()!=net.minecraft.src.Block.class) {
                Object value=m.invoke(shim,null,0,0,0,side);
                if(value instanceof Integer index&&index>=0)return index;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        try {
            Method m = shim.getClass().getMethod("getBlockTextureFromSideAndMetadata", int.class, int.class);
            Object r = m.invoke(shim, Integer.valueOf(side), Integer.valueOf(meta));
            if (r instanceof Integer) return ((Integer) r).intValue();
        } catch (Throwable ignored) {
        }
        if (meta == 0) {
            try {
                Method m = shim.getClass().getMethod("getBlockTextureFromSide", int.class);
                Object r = m.invoke(shim, Integer.valueOf(side));
                if (r instanceof Integer) return ((Integer) r).intValue();
            } catch (Throwable ignored) {
            }
        }
        return -1;
    }

    private static LegacyTextureBridge.OverrideEntry findOverride(
            Map<String, List<LegacyTextureBridge.OverrideEntry>> pending,
            String modId, String defaultFile, String textureFile, Integer index) {
                                                                               
                                              
        if (index == null || index < 0) return null;
        List<LegacyTextureBridge.OverrideEntry> list = pending.get(defaultFile);
        if (list == null) return null;
                                                                         
                                                                          
                                                                            
                                                                          
                                                 
                                  
                                                                            
                                                                              
                                                                            
                                                                        
        boolean ownSheet = textureFile != null && textureFile.length() > 0
                        && !textureFile.equals(defaultFile);
        LegacyTextureBridge.OverrideEntry sameModSameFile = null;
        LegacyTextureBridge.OverrideEntry sameModAnyFile = null;
        for (LegacyTextureBridge.OverrideEntry e : list) {
            if (e.index != index) continue;
            boolean sameMod = modId != null && modId.equals(e.modId);
            if (sameMod && textureFile != null && e.targetFile != null
                            && e.targetFile.equals(textureFile)) {
                return e;
            }
            if (sameMod && sameModSameFile == null) sameModSameFile = e;
            if (sameMod && sameModAnyFile == null) sameModAnyFile = e;
        }
        if (sameModSameFile != null) return sameModSameFile;
        if (sameModAnyFile != null) return sameModAnyFile;
        if (ownSheet) return null;                                     
        return null;
    }

                                                                      
                                                                             
                                                                            
                                                                           
                                                                          
    private static boolean overridesColorHooksLocal(Object shimBlock) {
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

                                                                           
                                                                          
                                                                           
    private static double[] blockBoundsOf(Object shimBlock) {
        try {
            java.lang.reflect.Field f = null;
            for (Class<?> c = shimBlock.getClass(); c != null && f == null; c = c.getSuperclass()) {
                try {
                    f = c.getDeclaredField("minX");
                    f.setAccessible(true);
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (f == null) return null;
            Object sb = shimBlock;
            double minX = f.getDouble(sb);
            double minY = cField(sb, "minY"), minZ = cField(sb, "minZ");
            double maxX = cField(sb, "maxX"), maxY = cField(sb, "maxY"), maxZ = cField(sb, "maxZ");
            boolean full = minX <= 0.001 && minY <= 0.001 && minZ <= 0.001
                            && maxX >= 0.999 && maxY >= 0.999 && maxZ >= 0.999;
            if (full) return null;
            return new double[]{minX, minY, minZ, maxX, maxY, maxZ};
        } catch (Throwable t) {
            return null;
        }
    }

    private static double cField(Object o, String name) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.getDouble(o);
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

                                                                              
                                                                              
                                                                
    private static void writeAssets() {
        try {
            File root = FabricPaths.gameDir().resolve("legacybridge/assets").toFile();
                                                                              
                                                                          
            deleteRecursive(root);
            int pngs = 0, models = 0;
            for(String rawNamespace:new String[]{"2by2","fcbetterthanwolves","betterblocks","fancypack","floodgate","freerun","kaevator_upstairs","kaevator_hedges","kaevator_corners","kaevator_intcorners","kaevator_slopes","materialmaniacs","minefactory","wecraft","conveyor","shelf","easychest","armor","zipline"})if(pendingBlocks.values().stream().anyMatch(p -> rawNamespace.equals(p.modId)&&p.registered&&(!"armor".equals(rawNamespace)||LegacyArmorStandCompat.ownsBlock(p.shimBlock))&&(!"conveyor".equals(rawNamespace)||LegacyConveyorAutomationCompat.block(p.shimBlock)))){
                try(java.io.InputStream in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                    if(in!=null){
                        BufferedImage atlas=ImageIO.read(in);
                        var sourceOverrides=BridgeRuntime.textures().getPending();
                        for(int index=0;index<256;index++){
                            var original=findOverride(sourceOverrides,rawNamespace,"/terrain.png",null,index);
                            BufferedImage sprite=original==null?cutSheetSprite(atlas,index):original.image;
                            if(sprite!=null)pngs+=writePng(new File(root,rawNamespace+"/textures/block/legacy_render_tile_"+index+".png"),sprite);
                        }
                    }
                }
            }
            if(pendingBlocks.values().stream().anyMatch(p->p.registered&&LegacyEquivalentExchangeCompat.privateCube(p.modId,p.shimBlock))){
                BufferedImage sheet=BridgeRuntime.textures().loadImageForModStrict("ee","/eqex/terrain.png");
                if(sheet!=null)for(int index=0;index<256;index++){
                    var tile=cutSheetSprite(sheet,index);if(tile!=null)pngs+=writePng(new File(root,"ee/textures/block/legacy_render_tile_"+index+".png"),tile);
                }
            }
                                                                                
                                                                          
                                                                                
                                                                              
            if(pendingBlocks.values().stream().anyMatch(p->"buildcrafttransport".equals(p.modId)&&p.registered)){
                BufferedImage sheet=BridgeRuntime.textures().loadImageForModStrict("buildcraftcore","/net/minecraft/src/buildcraft/core/gui/block_textures.png");
                if(sheet!=null){
                    registerNamespace("buildcraftcore");
                    for(int i=0;i<256;i++){var tile=cutSheetSprite(sheet,i);if(tile!=null)pngs+=writePng(new File(root,"buildcraftcore/textures/block/legacy_render_tile_"+i+".png"),tile);}
                }
            }
                                                                             
                                                                                
                                                           
            if(pendingBlocks.values().stream().anyMatch(p->"buildcraftenergy".equals(p.modId)&&p.registered)){
                for(String name:new String[]{"base_wood","base_stone","base_iron","chamber","trunk_blue","trunk_green","trunk_yellow","trunk_red"}){
                    var img=BridgeRuntime.textures().loadImageForModStrict("buildcraftenergy","/net/minecraft/src/buildcraft/energy/gui/"+name+".png");
                    if(img!=null)pngs+=writePng(new File(root,"buildcraftenergy/textures/block/engine_model_"+name+".png"),img);
                }
            }
                                                                               
                                                                              
            if(pendingBlocks.values().stream().anyMatch(p->"coloredsand".equals(p.modId)&&p.registered)){
                BufferedImage sheet=BridgeRuntime.textures().loadImageForModStrict("00-tmimmodspbase","/tmim/terrain.png");
                if(sheet!=null)for(int i=0;i<256;i++){var tile=cutSheetSprite(sheet,i);if(tile!=null)pngs+=writePng(new File(root,"coloredsand/textures/block/legacy_render_tile_"+i+".png"),tile);}
            }
                                                                                 
                                                                                
            if(pendingBlocks.values().stream().anyMatch(p -> p.modId.startsWith("redpower")&&p.registered)){
                registerNamespace("redpowercore");                                                              
                try(java.io.InputStream in=LegacyContentRegistry.class.getResourceAsStream("/b173assets/terrain.png")){
                    if(in!=null){BufferedImage atlas=ImageIO.read(in);
                        for(int index=0;index<256;index++){BufferedImage tile=cutSheetSprite(atlas,index);
                            if(tile!=null)pngs+=writePng(new File(root,"redpowercore/textures/block/legacy_render_tile_"+index+".png"),tile);}
                    }
                }
                for(String[] spec:LegacyRedPowerCompat.RAW_SHEETS){
                    BufferedImage sheet=BridgeRuntime.textures().loadImageForModStrict(spec[0],spec[1]);
                    if(sheet==null)continue;
                    for(int index=0;index<256;index++){BufferedImage tile=cutSheetSprite(sheet,index);
                        if(tile!=null)pngs+=writePng(new File(root,"redpowercore/textures/block/"+spec[2]+index+".png"),tile);}
                }
            }
            for (PendingItem p : pendingItems.values()) {
                if (!p.registered) continue;
                BufferedImage img = itemTexture.get(p.modId + ":" + p.slug);
                String nsid = namespaceIdOf(p.btaItem, "legacybridge:item/hook/" + p.legacyId + "/" + p.btaSlot);
                if (img == null) img = itemTexture.get(nsid);
                if (img != null) {
                    String texPath = texturePathOf(nsid, "item");
                    if (texPath != null) pngs += writePng(new File(root, texPath), img);
                }
                                                                                
                                                                           
                                                       
                for (Integer meta : itemMetasWithTextures(p.modId, p.slug)) {
                    BufferedImage mimg = itemTextureForMeta(p.modId, p.slug, meta.intValue());
                    if (mimg == null) continue;
                    String mpath = texturePathOf(nsid + "_" + meta, "item");
                    if (mpath != null) pngs += writePng(new File(root, mpath), mimg);
                }
            }
            for (PendingBlock p : pendingBlocks.values()) {
                if (!p.registered) continue;
                BufferedImage img = blockTexture.get(p.modId + ":" + p.slug);
                String nsid = namespaceIdOf(p.btaBlock, "legacybridge:block/hook/" + p.legacyId);
                String zipIcon=LegacyZiplineCompat.inventoryIcon(p);
                if(zipIcon!=null){BufferedImage art=LegacyZiplineCompat.inventoryArt(p);
                    if(art!=null)pngs+=writePng(new File(root,"zipline/textures/item/"+zipIcon+".png"),art);}

                if (AdvizeCurtainModels.write(root,p,nsid)) { models+=17; continue; }
                if (img == null) img = blockTexture.get(nsid);
                if (img != null) {
                    String texPath = texturePathOf(nsid, "block");
                    if (texPath != null) pngs += writePng(new File(root, texPath), img);
                }
                                                                    
                                                                             
                                                                          
                                                                       
                BufferedImage[] faces = blockTextureSides.get(p.modId + ":" + p.slug);
                BufferedImage[][] metaFaces = blockTextureMetaSides.get(p.modId + ":" + p.slug);
                String modelPath = modelPathOf(nsid);
                if (AdvizeGateModels.write(root,p,nsid)) { models+=82; continue; }
                                                                               
                                                                           
                boolean tintModel = overridesColorHooksLocal(p.shimBlock);
                double[] bounds = p.shimBlock instanceof net.minecraft.src.Block
                                ? blockBoundsOf(p.shimBlock) : null;
                                                                           
                                                  
                if(LegacyWecraftCompat.block(p.modId,p.shimBlock)&&p.shimBlock.getClass().getName().equals("BlockWtConveyorBelt"))bounds=new double[]{0,0,0,1,.5,1};
                boolean crossShape = isCrossShaped(p.shimBlock);
                boolean cropsShape = isCropsShaped(p.shimBlock);
                boolean torchShape = p.shimBlock instanceof net.minecraft.src.Block
                                && "torch".equals(((net.minecraft.src.Block) p.shimBlock).lb$shapeTag());
                boolean portalShape = p.shimBlock instanceof net.minecraft.src.Block
                                && "portal".equals(((net.minecraft.src.Block) p.shimBlock).lb$shapeTag());
                if (portalShape && modelPath != null) {
                    models += writePortalModel(new File(root, modelPath), nsid, true);
                    models += writePortalModel(new File(root, modelPathOf(nsid + "_portal_z")), nsid, false);
                } else if (torchShape && modelPath != null) {
                    models += writeTorchModel(new File(root, modelPath), nsid, false);
                    models += writeTorchModel(new File(root, modelPathOf(nsid + "_wall")), nsid, true);
                } else if (crossShape && modelPath != null) {
                    models += writeCrossModel(new File(root, modelPath), nsid, tintModel, cropsShape);
                } else if (faces != null && modelPath != null) {
                    for (int side = 0; side < 6; side++) {
                        BufferedImage face = faces[side] != null ? faces[side] : img;
                        if (face == null) continue;
                        String facePath = texturePathOf(nsid + "_" + FACE_KEYS[side], "block");
                        if (facePath != null) pngs += writePng(new File(root, facePath), face);
                    }
                    models += writeModelFaces(new File(root, modelPath), nsid, tintModel, bounds);
                } else if (modelPath != null) {
                    models += writeModel(new File(root, modelPath), nsid, tintModel, bounds);
                }
                if (isIc2MachineBlock(p.shimBlock)) {
                    models += writeIc2WorldModels(root, p, nsid, bounds);
                }
                                                                            
                                                                                   
                if(p.shimBlock.getClass().getName().equals("ic2.BlockCable")&&"/IC2sprites/block_cable.png".equals(textureFileOf(p.shimBlock))){
                    BufferedImage cableAtlas=BridgeRuntime.textures().loadImageForModStrict(p.modId,"/IC2sprites/block_cable.png");
                    if(cableAtlas!=null)for(int type=0;type<=10;type++)for(int color=0;color<=15;color++){
                        if(color>0&&(type==1||type==2||type==5||type==10))continue;
                        BufferedImage tile=cutSheetSprite(cableAtlas,type*16+color);String file=texturePathOf(nsid+"_m"+type+"_c"+color,"block");
                        if(tile!=null&&file!=null)pngs+=writePng(new File(root,file),tile);
                    }
                }
                                                                               
                                                                            
                                                                          
                if (metaFaces != null) {
                    for (int meta = 0; meta < 16; meta++) {
                        BufferedImage[] mf = metaFaces[meta];
                        if (mf == null) continue;
                        String metaNsid = nsid + "_m" + meta;
                        for (int side = 0; side < 6; side++) {
                            if (mf[side] == null) {
                                                                                           
                                BufferedImage bf = faces != null && faces[side] != null ? faces[side] : blockTexture.get(p.modId + ":" + p.slug);
                                if (bf == null) continue;
                                String facePath = texturePathOf(metaNsid + "_" + FACE_KEYS[side], "block");
                                if (facePath != null) pngs += writePng(new File(root, facePath), bf);
                            } else {
                                String facePath = texturePathOf(metaNsid + "_" + FACE_KEYS[side], "block");
                                if (facePath != null) pngs += writePng(new File(root, facePath), mf[side]);
                            }
                        }
                        String metaModelPath = modelPathOf(metaNsid);
                        if (metaModelPath != null) {
                            if (crossShape) {
                                                                                
                                                                              
                                BufferedImage metaImg = mf[2] != null ? mf[2]
                                                : (mf[1] != null ? mf[1] : mf[0]);
                                if (metaImg == null) {
                                    metaImg = blockTexture.get(p.modId + ":" + p.slug);
                                }
                                if (metaImg != null) {
                                    String metaTexPath = texturePathOf(metaNsid, "block");
                                    if (metaTexPath != null) {
                                        pngs += writePng(new File(root, metaTexPath), metaImg);
                                    }
                                }
                                models += writeCrossModel(new File(root, metaModelPath), metaNsid, tintModel, cropsShape);
                            } else {
                                models += writeModelFaces(new File(root, metaModelPath), metaNsid, tintModel, bounds);
                            }
                        }
                    }
                }
            }
                                                                            
            try {
                pngs += LegacyArmorBridge.exportArmorTextures(root);
            } catch (Throwable t) {
                Logger.warn("[content] armor texture export failed: " + t);
            }
            Logger.info("[content] assets written: " + pngs + " texture(s), " + models + " model(s) -> " + root);
        } catch (Throwable t) {
            Logger.error("[content] asset writing failed", t);
        }
    }

                                                                                
                                                                         
    public static String namespaceIdOf(Object btaObject, String fallback) {
        try {
            Object nsid = btaObject.getClass().getMethod("namespaceId").invoke(btaObject);
            return String.valueOf(nsid);
        } catch (Throwable ignored) {
        }
        try {
            java.lang.reflect.Field f = null;
            for (Class<?> c = btaObject.getClass(); c != null && f == null; c = c.getSuperclass()) {
                try {
                    f = c.getDeclaredField("namespaceID");
                    f.setAccessible(true);
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (f != null) return String.valueOf(f.get(btaObject));
        } catch (Throwable ignored) {
        }
        return fallback;
    }

                                                                           
                                                                                 
    private static String texturePathOf(String nsid, String folder) {
        int c = nsid.indexOf(':');
        if (c <= 0) return null;
        String ns = nsid.substring(0, c);
        String path = nsid.substring(c + 1);
        return ns + "/textures/" + path + ".png";
    }

                                                              
    private static String modelPathOf(String nsid) {
        int c = nsid.indexOf(':');
        if (c <= 0) return null;
        String ns = nsid.substring(0, c);
        String path = nsid.substring(c + 1);
        return ns + "/models/" + path + ".json";
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        File[] kids = f.listFiles();
        if (kids != null) {
            for (File k : kids) deleteRecursive(k);
        }
        if (!f.delete()) {
            Logger.warn("[content] could not delete stale asset: " + f);
        }
    }

    private static int writePng(File f, BufferedImage img) {
        try {
            f.getParentFile().mkdirs();
            ImageIO.write(img, "png", f);
            return 1;
        } catch (Throwable t) {
            Logger.warn("[content] png write failed: " + f + " (" + t + ")");
            return 0;
        }
    }

    private static int writeModel(File f, String textureId) {
        return writeModel(f, textureId, false, null);
    }

    private static int writeModel(File f, String textureId, boolean tint) {
        return writeModel(f, textureId, tint, null);
    }

                                                                      
                                                                 
                                                                           
                                                                            
                                                                             
                                                                       
                                                                             
                                                                              
    private static int writeCrossModel(File f, String textureId, boolean tint, boolean crops) {
        try {
            f.getParentFile().mkdirs();
            java.io.PrintWriter w = new java.io.PrintWriter(f, "UTF-8");
            if (!crops) {
                w.println("{");
                w.println("  \"parent\": \"minecraft:block/" + (tint ? "tinted_cross" : "cross") + "\",");
                w.println("  \"textures\": {");
                w.println("    \"cross\": \"" + textureId + "\",");
                writeParticleSymbols(w, "cross");
                w.println("  }");
                w.println("}");
            } else {
                String tintSpec = tint ? ", \"tintindex\": 0" : "";
                w.println("{");
                w.println("  \"ambientocclusion\": false,");
                w.println("  \"textures\": {");
                w.println("    \"crop\": \"" + textureId + "\",");
                writeParticleSymbols(w, "crop");
                w.println("  },");
                w.println("  \"elements\": [");
                w.println("    { \"from\": [ 4, -1, 0 ], \"to\": [ 4, 15, 16 ], \"shade\": false,");
                w.println("      \"faces\": {");
                w.println("        \"west\": { \"uv\": [ 0, 0, 16, 16 ], \"texture\": \"#crop\"" + tintSpec + " },");
                w.println("        \"east\": { \"uv\": [ 16, 0, 0, 16 ], \"texture\": \"#crop\"" + tintSpec + " }");
                w.println("      }");
                w.println("    },");
                w.println("    { \"from\": [ 12, -1, 0 ], \"to\": [ 12, 15, 16 ], \"shade\": false,");
                w.println("      \"faces\": {");
                w.println("        \"west\": { \"uv\": [ 16, 0, 0, 16 ], \"texture\": \"#crop\"" + tintSpec + " },");
                w.println("        \"east\": { \"uv\": [ 0, 0, 16, 16 ], \"texture\": \"#crop\"" + tintSpec + " }");
                w.println("      }");
                w.println("    },");
                w.println("    { \"from\": [ 0, -1, 4 ], \"to\": [ 16, 15, 4 ], \"shade\": false,");
                w.println("      \"faces\": {");
                w.println("        \"north\": { \"uv\": [ 0, 0, 16, 16 ], \"texture\": \"#crop\"" + tintSpec + " },");
                w.println("        \"south\": { \"uv\": [ 16, 0, 0, 16 ], \"texture\": \"#crop\"" + tintSpec + " }");
                w.println("      }");
                w.println("    },");
                w.println("    { \"from\": [ 0, -1, 12 ], \"to\": [ 16, 15, 12 ], \"shade\": false,");
                w.println("      \"faces\": {");
                w.println("        \"north\": { \"uv\": [ 16, 0, 0, 16 ], \"texture\": \"#crop\"" + tintSpec + " },");
                w.println("        \"south\": { \"uv\": [ 0, 0, 16, 16 ], \"texture\": \"#crop\"" + tintSpec + " }");
                w.println("      }");
                w.println("    }");
                w.println("  ]");
                w.println("}");
            }
            w.close();
            return 1;
        } catch (Throwable t) {
            Logger.warn("[content] cross model write failed: " + f + " (" + t + ")");
            return 0;
        }
    }

    private static int writeTorchModel(File f, String textureId, boolean wall) {
        try {
            f.getParentFile().mkdirs();
            try (java.io.PrintWriter w = new java.io.PrintWriter(f, "UTF-8")) {
                w.println("{\"parent\":\"minecraft:block/template_torch" + (wall ? "_wall" : "")
                        + "\",\"textures\":{\"torch\":\"" + textureId + "\"}}");
                if (!w.checkError()) return 1;
            }
        } catch (java.io.IOException e) {
            Logger.warn("[content] could not write torch model " + f.getName() + ": " + e);
        }
        return 0;
    }

                                                                                            
                                                                             
    private static int writePortalModel(File f, String textureId, boolean alongX) {
        try {
            f.getParentFile().mkdirs();
            try (java.io.PrintWriter w = new java.io.PrintWriter(f, "UTF-8")) {
                String from = alongX ? "0,0,6" : "6,0,0";
                String to = alongX ? "16,16,10" : "10,16,16";
                String a = alongX ? "north" : "west", b = alongX ? "south" : "east";
                w.println("{\"renderlayer\":1,\"ambientocclusion\":false,");
                w.println("\"textures\":{\"all\":\"" + textureId + "\",");
                writeParticleSymbols(w, "all");
                w.println("},\"elements\":[{\"from\":[" + from + "],\"to\":[" + to + "],\"faces\":{");
                for (String face : new String[]{a,b}) {
                    w.print("\"" + face + "\":{\"uv\":[0,0,16,16],\"texture\":\"#all\"}");
                    if (face.equals(a)) w.println(",");
                }
                w.println("}}]}");
            }
            return 1;
        } catch (Throwable t) {
            Logger.warn("[content] portal model write failed: " + f + " (" + t + ")");
            return 0;
        }
    }

    private static int writeModel(File f, String textureId, boolean tint, double[] bounds) {
        try {
            f.getParentFile().mkdirs();
            java.io.PrintWriter w = new java.io.PrintWriter(f, "UTF-8");
            if (!tint && bounds == null) {
                w.println("{");
                w.println("  \"parent\": \"minecraft:block/cube_all\",");
                w.println("  \"textures\": {");
                w.println("    \"all\": \"" + textureId + "\"");
                w.println("  }");
                w.println("}");
            } else {
                double[] b = bounds != null && bounds.length == 6 ? bounds
                                : new double[]{0, 0, 0, 1, 1, 1};
                int[] from = {(int) Math.round(b[0] * 16), (int) Math.round(b[1] * 16), (int) Math.round(b[2] * 16)};
                int[] to = {(int) Math.round(b[3] * 16), (int) Math.round(b[4] * 16), (int) Math.round(b[5] * 16)};
                for (int i = 0; i < 3; i++) {
                    if (to[i] <= from[i]) to[i] = from[i] + 1;
                }
                w.println("{");
                w.println("  \"parent\": \"block/block\",");
                w.println("  \"textures\": { \"all\": \"" + textureId + "\",");
                writeParticleSymbols(w, "all");
                w.println("  },");
                w.println("  \"elements\": [");
                w.println("    { \"from\": [" + from[0] + ", " + from[1] + ", " + from[2] + "],"
                        + " \"to\": [" + to[0] + ", " + to[1] + ", " + to[2] + "],");
                w.println("      \"faces\": {");
                for (int i = 0; i < FACE_KEYS.length; i++) {
                    w.println("        \"" + FACE_KEYS[i] + "\": { \"texture\": \"#all\", \"cullface\": \""
                            + FACE_KEYS[i] + "\", \"tintindex\": 0 }" + (i < FACE_KEYS.length - 1 ? "," : ""));
                }
                w.println("      }");
                w.println("    }");
                w.println("  ]");
                w.println("}");
            }
            w.close();
            return 1;
        } catch (Throwable t) {
            Logger.warn("[content] model write failed: " + f + " (" + t + ")");
            return 0;
        }
    }

                                                                       
                                                                             
                                                                           
                                                                        
                                                                    
                                                                                                                
    private static void writeParticleSymbols(java.io.PrintWriter w, String common) {
        for (String face : FACE_KEYS) w.println("    \"particle_" + face + "\": \"#" + (common == null ? face : common) + "\",");
        w.println("    \"overlay\": \"#" + (common == null ? "north" : common) + "\"");
    }

    private static int writeModelFaces(File f, String textureId) {
        return writeModelFaces(f, textureId, false, null);
    }

                                                                          
                                                                           
                                                                        
                                                                         
                                                                           
                          
    public static boolean isIc2MachineBlock(Object shim) {
        if (shim == null) return false;
        if ("BlockAdvMachine".equals(shim.getClass().getName()) && shim.getClass().getSuperclass()!=null && "ic2.BlockMultiID".equals(shim.getClass().getSuperclass().getName())) return true;
        return switch (shim.getClass().getName()) {
            case "ic2.BlockGenerator", "ic2.BlockMachine", "ic2.BlockMachine2",
                 "ic2.BlockElectric", "ic2.BlockPersonal" -> true;
            default -> false;
        };
    }

                                                                            
                                                                            
                                                                    
    private static int writeIc2WorldModels(File root, PendingBlock p, String nsid, double[] bounds) {
        int count = 0;
        try {
            int[][] sprites = (int[][]) p.shimBlock.getClass().getField("sprites").get(p.shimBlock);
            boolean electric = p.shimBlock.getClass().getName().equals("ic2.BlockElectric");
            boolean generator = p.shimBlock.getClass().getName().equals("ic2.BlockGenerator");
            java.util.Set<Integer> emitted = new java.util.HashSet<>();
            for (int meta=0; meta<sprites.length; meta++) {
                int[] row=sprites[meta];
                if (row==null || row.length<(electric ? 4 : 8)) continue;
                for (int facing=0; facing<6; facing++) for (int active=0; active<2; active++) {
                    String[] tex = new String[6];
                    for (int side=0; side<6; side++) {
                        int index;
                        if (electric) index = side==facing ? 3 : side<2 ? side : 2;
                        else if (generator && meta==4) index = side<2 ? side :
                            ((facing==2 || facing==3) && (side==2 || side==3)) ||
                            ((facing==4 || facing==5) && (side==4 || side==5)) ? 3 : 2;
                        else index=(active==1 ? 4 : 0)+(side<2 ? side : side==facing ? 3 : 2);
                        int sprite=row[index];
                        String texture=nsid+"_legacy_sprite_"+sprite;
                        if (!emitted.contains(sprite)) {
                            BufferedImage image=cutSpriteFromModSheets(p.modId,p.shimBlock,"/terrain.png",sprite);
                            if (image==null) continue;
                            String path=texturePathOf(texture,"block");
                            if(path==null || writePng(new File(root,path),image)==0) continue;
                            emitted.add(sprite);
                        }
                        tex[side]=texture;
                    }
                    if (java.util.Arrays.stream(tex).anyMatch(java.util.Objects::isNull)) continue;
                    String modelId=nsid+"_world_m"+meta+"_f"+facing+"_a"+active;
                    String path=modelPathOf(modelId);
                    if(path!=null) count+=writeModelFaces(new File(root,path),modelId,false,bounds,tex);
                }
            }
        } catch(Throwable t) { Logger.warn("[content] IC2 world models failed: "+ t); }
        return count;
    }

    private static int writeModelFaces(File f, String textureId, boolean tint, double[] bounds) {
        return writeModelFaces(f, textureId, tint, bounds, null);
    }

    private static int writeModelFaces(File f, String textureId, boolean tint, double[] bounds, String[] explicitTextures) {
        try {
            f.getParentFile().mkdirs();
            java.io.PrintWriter w = new java.io.PrintWriter(f, "UTF-8");
            double[] b = bounds != null && bounds.length == 6 ? bounds
                            : new double[]{0, 0, 0, 1, 1, 1};
            int[] from = {(int) Math.round(b[0] * 16), (int) Math.round(b[1] * 16), (int) Math.round(b[2] * 16)};
            int[] to = {(int) Math.round(b[3] * 16), (int) Math.round(b[4] * 16), (int) Math.round(b[5] * 16)};
                                                                             
            for (int i = 0; i < 3; i++) {
                if (to[i] <= from[i]) to[i] = from[i] + 1;
            }
            w.println("{");
            w.println("  \"parent\": \"block/block\",");
            w.println("  \"textures\": {");
            for (int i = 0; i < FACE_KEYS.length; i++) {
                w.println("    \"" + FACE_KEYS[i] + "\": \"" + (explicitTextures == null ? textureId + "_" + FACE_KEYS[i] : explicitTextures[i]) + "\",");
            }
            writeParticleSymbols(w, null);
            w.println("  },");
            w.println("  \"elements\": [");
            w.println("    { \"from\": [" + from[0] + ", " + from[1] + ", " + from[2] + "],"
                    + " \"to\": [" + to[0] + ", " + to[1] + ", " + to[2] + "],");
            w.println("      \"faces\": {");
            for (int i = 0; i < FACE_KEYS.length; i++) {
                w.println("        \"" + FACE_KEYS[i] + "\": { \"texture\": \"#" + FACE_KEYS[i]
                        + "\", \"cullface\": \"" + FACE_KEYS[i] + "\""
                        + (tint ? ", \"tintindex\": 0" : "") + " }" + (i < FACE_KEYS.length - 1 ? "," : ""));
            }
            w.println("      }");
            w.println("    }");
            w.println("  ]");
            w.println("}");
            w.close();
            return 1;
        } catch (Throwable t) {
            Logger.warn("[content] face model write failed: " + f + " (" + t + ")");
            return 0;
        }
    }

       
                                                             
      
                                                                               
                                                                               
                                                                             
                                                                 
                                                                           
                                                                               
                                                     
       
    private static void exposeAssets() {
        try {
            File dir = FabricPaths.gameDir().resolve("legacybridge").toFile();
            if (!dir.isDirectory()) dir.mkdirs();
            URL url = dir.toURI().toURL();
                                                                         
                                                                              
                                                                        
            File marker = new File(dir, "assets/.legacybridge_exposed");
            try {
                marker.getParentFile().mkdirs();
                java.io.FileWriter mw = new java.io.FileWriter(marker);
                mw.write(String.valueOf(System.currentTimeMillis()));
                mw.close();
            } catch (Throwable ignored) {
            }
            ClassLoader cl = LegacyBridge.class.getClassLoader();
                                                                       
            if (invokeAdder(cl, "addUrlFwd", url)) {
                Logger.info("[content] assets exposed via Knot addUrlFwd: " + url);
            } else {
                                                                                       
                boolean done = false;
                try {
                    java.lang.reflect.Field f = cl.getClass().getDeclaredField("urlLoader");
                    f.setAccessible(true);
                    Object inner = f.get(cl);
                    done = invokeAdder(inner, "addURL", url);
                } catch (Throwable ignored) {
                }
                if (done) {
                    Logger.info("[content] assets exposed via urlLoader.addURL: " + url);
                } else {
                                                                                        
                    done = false;
                    for (Class<?> c = cl.getClass(); c != null && !done; c = c.getSuperclass()) {
                        for (Method m : c.getMethods()) {
                            if (!m.getName().equals("addURL") && !m.getName().equals("addUrlFwd")) continue;
                            if (m.getParameterCount() != 1 || m.getParameterTypes()[0] != URL.class) continue;
                            try {
                                m.setAccessible(true);
                                m.invoke(cl, url);
                                done = true;
                                Logger.info("[content] assets exposed via " + c.getSimpleName()
                                        + "." + m.getName() + ": " + url);
                                break;
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    if (!done) {
                        Logger.error("[content] could not expose assets dir to the classloader; "
                                + "legacy textures and block models will be MISSING (game dir: " + dir + ")",
                                new IllegalStateException("no addURL/addUrlFwd entry point"));
                        return;
                    }
                }
            }
                                                                            
            try {
                Object res = cl.getResource("assets/.legacybridge_exposed");
                if (res == null) {
                    Logger.warn("[content] verification: marker resource NOT visible through the "
                            + "classloader - legacy assets may not load");
                } else {
                    Logger.info("[content] assets verified: " + res);
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Logger.error("[content] exposeAssets failed", t);
        }
    }

                                                                                     
    private static boolean invokeAdder(Object target, String name, URL url) {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getMethod(name, URL.class);                       
                m.setAccessible(true);                                             
                m.invoke(target, url);
                return true;
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable t) {
                Logger.warn("[content] " + name + " failed: " + rootCause(t));
                return false;
            }
        }
        return false;
    }

                                                                             

    public static String steelTranslation(String key) {
        if (key == null) return null;
        String value = translations.get(key + ".name");
        return value != null ? value : translations.get(key);
    }

    public static void putTranslation(String key, String value) {
        if (key == null || value == null) return;
        translations.put(key, normalizeLegacyColorCodes(value));
    }

                                                                                     
    private static void injectTranslations() {
        int n = applyTranslations();
        Logger.info("[content] translations injected: " + n);
    }

                                                                         
                                                                                   
    public static void applyTranslationsPublic() {
        applyTranslations();
    }

    private static int applyTranslations() {
        int count = 0;
        try {
            Class<?> i18n = Class.forName("net.minecraft.core.lang.I18n");
            Object instance = null;
            try {
                instance = i18n.getMethod("getInstance").invoke(null);
            } catch (Throwable ignored) {
            }
            List<Object> languages = new ArrayList<Object>();
            if (instance != null) {
                try {
                    languages.add(i18n.getField("currentLanguage").get(instance));
                } catch (Throwable ignored) {
                }
            }
            try {
                Class<?> def = Class.forName("net.minecraft.core.lang.Language$Default");
                Object d = def.getField("INSTANCE").get(null);
                if (d != null) languages.add(d);
            } catch (Throwable ignored) {
            }
            for (Object lang : languages) {
                if (lang == null) continue;
                Object entries = null;
                java.lang.reflect.Field entriesField = null;
                for (Class<?> c = lang.getClass(); c != null && entries == null; c = c.getSuperclass()) {
                    try {
                        entriesField = c.getDeclaredField("entries");
                        entriesField.setAccessible(true);
                        entries = entriesField.get(lang);
                    } catch (Throwable ignored) {
                    }
                }
                if (entries instanceof java.util.Properties) {
                    java.util.Properties props = (java.util.Properties) entries;
                    if (!(props instanceof InjectingProperties)) {
                        props = new InjectingProperties(props);
                        if (entriesField != null) entriesField.set(lang, props);
                    }
                    for (Map.Entry<String, String> e : translations.entrySet()) {
                        props.put(e.getKey(), e.getValue());
                        count++;
                    }
                }
            }
        } catch (Throwable t) {
            Logger.warn("[content] translation injection failed: " + t);
        }
        return count;
    }

       
                                                                              
                                                                            
                                          
       
    private static class InjectingProperties extends java.util.Properties {
        InjectingProperties(java.util.Properties baseline) {
            putAll(baseline);
        }

        @Override
        public synchronized String getProperty(String key) {
            if (super.get(key) == null) {
                String v = translations.get(key);
                if (v != null) super.put(key, v);
            }
            return super.getProperty(key);
        }
    }

    private static boolean translationsLive;

                                                                                 
    public static void refreshTranslations() {
        if (translationsLive || translations.isEmpty()) return;
        if (applyTranslations() > 0) {
            translationsLive = true;
            Logger.info("[content] translations live");
                                                                             
                                                                           
                                                                          
                                                                        
                                                                           
            int fixed = 0;
            for (PendingItem p : pendingItems.values()) {
                if (p.btaItem == null || p.registered) {
                    String key = itemDescKeyOf(p);
                    if (key == null) continue;
                    String desc = descriptionOf(p.modId, "item", p.slug, p.shimItem, p.display);
                    if (desc != null && desc.length() > 0) {
                        putTranslation(key, desc);
                        fixed++;
                    }
                }
            }
            for (PendingBlock p : pendingBlocks.values()) {
                if (p.btaBlock == null || !p.registered) continue;
                String desc = descriptionOf(p.modId, "block", p.slug, p.shimBlock, p.display);
                if (desc != null && desc.length() > 0) {
                    putTranslation("tile." + p.modId + "." + p.slug + ".desc", desc);
                    fixed++;
                }
            }
            if (fixed > 0) {
                Logger.info("[content] desc translations refreshed: " + fixed);
                                                                        
                                                                           
                                                         
                applyTranslations();
            }
        }
    }

                                                                              
    private static String itemDescKeyOf(PendingItem p) {
        try {
            Object k = p.btaItem.getClass().getMethod("getKey").invoke(p.btaItem);
            String s = String.valueOf(k);
            return (s.startsWith("item.") ? s : "item." + s) + ".desc";
        } catch (Throwable t) {
            return "item." + p.modId + "." + p.slug + ".desc";
        }
    }

                                                                            
                                                                         
                                                                           
                                                                      
    public static String nativeDescription(net.minecraft.core.item.Item item,net.minecraft.core.item.ItemStack stack){
        if(!finalized||item==null||stack==null||item.namespaceID==null||"minecraft".equals(item.namespaceID.namespace()))return null;
        PendingItem pi=null;PendingBlock pb=null;
        for(PendingItem p:pendingItems.values())if(p.registered&&(p.btaItem==item||p.shimItem==item)){pi=p;break;}
        Object block=item instanceof net.minecraft.core.item.block.ItemBlock<?> ib?ib.getBlock():null;
        if(block==null&&item instanceof net.minecraft.src.ItemBlock old)block=nativeBlockForOriginalItem(old);
        if(block!=null)for(PendingBlock p:pendingBlocks.values())if(p.registered&&p.btaBlock==block){pb=p;break;}
                                                                           
                                                                           
                                                                           
        if(pb==null)for(PendingBlock p:pendingBlocks.values())if(p.registered&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b){
            try{if(b.asItem()==item){pb=p;break;}}catch(RuntimeException|LinkageError noInventoryRepresentation){                 }
        }
        if(pb==null&&pi!=null){
            PendingBlock p=pendingBlocks.get(keyOf(pi.modId,pi.legacyId));
            if(p!=null&&isItemBlockFor(pi,p.legacyId))pb=p;
        }
        if(pi==null&&pb==null)return null;
        String display=item.getTranslatedName(stack);
        int meta=stack.getMetadata();
        String desc=null;
        if(pi!=null)desc=LegacyConfigManager.descriptionFor(pi.modId,"item",pi.slug,pi.shimItem.getClass().getName(),display,meta,pi.display);
        if(desc==null&&pb!=null)desc=LegacyConfigManager.descriptionFor(pb.modId,"block",pb.slug,pb.shimBlock.getClass().getName(),display,meta,pb.display);
                                                                            
                                                                              
                                      
        if(desc==null&&pb!=null)desc=LegacyConfigManager.descriptionFor(pb.modId,"item",pb.slug,
            item instanceof net.minecraft.src.ItemBlock?item.getClass().getName():"net.minecraft.src.ItemBlock",display,meta,pb.display);
        return desc;
    }

                                                                             

                                                                              
                                                                              
                                                                                       
    public static String ownerOfItem(Object coreItem) {
        if (!(coreItem instanceof net.minecraft.core.item.Item item) || item.namespaceID == null) return null;
        String namespace = item.namespaceID.namespace();
        if (namespace == null || namespace.equals("minecraft")) return null;
        synchronized (LegacyContentRegistry.class) {
            for (PendingItem pi : pendingItems.values()) {
                if (pi.registered && pi.btaItem == item && namespace.equals(pi.modId)) return pi.modId;
            }
            for (PendingBlock pb : pendingBlocks.values()) {
                if (!pb.registered || !namespace.equals(pb.modId)
                        || !(pb.btaBlock instanceof net.minecraft.core.block.Block<?> block)) continue;
                try {
                    if (block.asItem() == item) return pb.modId;
                } catch (RuntimeException | LinkageError ignored) { }
            }
            return null;
        }
    }

    public static List<PendingItem> items() {
        synchronized (LegacyContentRegistry.class) {
            return new ArrayList<PendingItem>(pendingItems.values());
        }
    }

                                                                          
                                                                            
                                                                            
                                                                  
    private static final Map<String,int[]> ANIMATION_SHEET_SIZE=new java.util.HashMap<>();
    private static String animationSheet(Object object,String fallback){
        String sheet=LegacyResources.normalize(textureFileOf(object));
        return sheet==null?fallback:"/"+sheet;
    }
    private static boolean ownerSheetIndex(LegacyModContainer owner,String sheet,int index){
        if(owner==null||sheet==null||index<0)return false;
        int[] shape=ANIMATION_SHEET_SIZE.computeIfAbsent(owner.id+"\0"+sheet,k->{
            var image=BridgeRuntime.textures().loadImageForModStrict(owner.id,sheet);
            return image==null||image.getWidth()%16!=0||image.getHeight()%16!=0?new int[]{0,0}:new int[]{image.getWidth()/16,image.getHeight()/16};
        });
        return index<(long)shape[0]*shape[1];
    }
    public static java.util.List<String> terrainAnimationTargets(LegacyModContainer owner,int index){
        return animationTargets(owner,"/terrain.png",index,1);
    }
    public static java.util.List<String> animationTargets(LegacyModContainer owner,String sheet,int start,int tileSize){
        if(owner==null||sheet==null||start<0||tileSize<1||tileSize>4)return java.util.List.of();
        boolean defaultTerrain=sheet.equals("/terrain.png"),defaultItems=sheet.equals("/gui/items.png");
        java.util.Set<String> targets=new java.util.LinkedHashSet<>();
        for(int dy=0;dy<tileSize;dy++)for(int dx=0;dx<tileSize;dx++){
                                                                              
            if(tileSize>1&&(start>=256||start%16+dx>=16||start/16+dy>=16))continue;
            int index=start+dy*16+dx;
            boolean ownerArt=ownerSheetIndex(owner,sheet,index);
            boolean reserved=BridgeRuntime.textures().ownsAnimationSlot(owner,sheet,index);
            if(!ownerArt&&!reserved&&!(defaultItems&&dx==0&&dy==0))continue;
            if(!defaultItems)collectTerrainAnimationTargets(owner,sheet,index,targets);
            if(!defaultTerrain)for(PendingItem p:pendingItems.values()){
                if(!p.registered||!owner.id.equals(p.modId)||p.shimItem==null)continue;
                if(!sheet.equals(animationSheet(p.shimItem,"/gui/items.png")))continue;
                String nsid=namespaceIdOf(p.btaItem,p.modId+":item/"+p.slug);
                Integer base=defaultItemIconIndex(p.shimItem);
                if(base!=null&&base==index)targets.add(nsid);
                for(Integer m:itemMetasWithTextures(p.modId,p.slug)){
                    Integer meta=iconIndexOf(p.shimItem,m);
                    if(meta!=null&&meta==index)targets.add(nsid+"_"+m);
                }
            }
        }
        return java.util.List.copyOf(targets);
    }
    private static void collectTerrainAnimationTargets(LegacyModContainer owner,String sheet,int index,java.util.Set<String> targets){
        for(PendingBlock p:pendingBlocks.values()){
            if(!p.registered||!owner.id.equals(p.modId)||p.shimBlock==null)continue;
            if(!sheet.equals(animationSheet(p.shimBlock,"/terrain.png")))continue;
            String key=p.modId+":"+p.slug;
            String nsid=namespaceIdOf(p.btaBlock,p.modId+":block/"+p.slug);
            Integer base=intField(p.shimBlock,"blockIndexInTexture");
            boolean cross=isCrossShaped(p.shimBlock);
            if(base!=null&&base==index||cross&&sideIndexOf(p.modId,p.shimBlock,2,0)==index)
                targets.add(nsid);
            BufferedImage[] sides=blockTextureSides.get(key);
            if(sides!=null&&!cross)for(int side=0;side<6;side++){
                if(sides[side]!=null&&sideIndexOf(p.modId,p.shimBlock,side,0)==index)targets.add(nsid+"_"+FACE_KEYS[side]);
            }
            BufferedImage[][] metas=blockTextureMetaSides.get(key);
            if(metas!=null)for(int m=0;m<metas.length;m++){
                BufferedImage[] faces=metas[m];if(faces==null)continue;
                if(cross){
                    int representative=faces[2]!=null?2:faces[1]!=null?1:faces[0]!=null?0:-1;
                    if(representative>=0&&sideIndexOf(p.modId,p.shimBlock,representative,m)==index)targets.add(nsid+"_m"+m);
                }else for(int side=0;side<6;side++){
                    if(faces[side]!=null&&sideIndexOf(p.modId,p.shimBlock,side,m)==index)targets.add(nsid+"_m"+m+"_"+FACE_KEYS[side]);
                }
            }
        }
                                                                             
                                                                               
        if(sheet.equals("/terrain.png"))targets.add(owner.id+":block/legacy_render_tile_"+index);
    }

    public static List<PendingBlock> blocks() {
        synchronized (LegacyContentRegistry.class) {
            return new ArrayList<PendingBlock>(pendingBlocks.values());
        }
    }

                                                                             

    static void setShimField(Object target, String name, Object value) {
        if (target == null) return;
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (Throwable ignored) {
            }
        }
    }

    static Object getShimField(Object target, String name) {
        if (target == null) return null;
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static void setBtaField(Object target, String name, Object value) {
        setShimField(target, name, value);
    }

                                                                             
                                                                              
                                                                             
                                                                        
    private static boolean itemHasSubtypes(PendingItem p) {
        if (p.shimItem instanceof net.minecraft.src.Item) {
            try {
                Object core = ((net.minecraft.src.Item) p.shimItem).toCore();
                if (core != null) {
                    Object r = core.getClass().getMethod("getHasSubtypes").invoke(core);
                    if (Boolean.TRUE.equals(r)) return true;
                }
            } catch (Throwable ignored) {
            }
            try {
                return ((net.minecraft.src.Item) p.shimItem).hasSubtypes;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

                                                                           
                                                                          
                                                                         
                                                                           
                                                                            
    private static Integer defaultItemIconIndex(Object shimItem) {
        Integer index=iconIndexOf(shimItem,0);
        return index!=null&&index>=0?index:intField(shimItem,"iconIndex");
    }

                                                                   
                                                                         
                                          
    private static Integer iconIndexOf(Object shimItem, int damage) {
        try {
            for (Method m : shimItem.getClass().getMethods()) {
                if (!m.getName().equals("getIconFromDamage")) continue;
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length == 1 && pt[0] == int.class && m.getReturnType() == int.class) {
                    Object r = m.invoke(shimItem, Integer.valueOf(damage));
                    return r instanceof Integer ? (Integer) r : null;
                }
            }
            Method m = shimItem.getClass().getMethod("getItemIconFromDamage", int.class);
            Object r = m.invoke(shimItem, Integer.valueOf(damage));
            return r instanceof Integer ? (Integer) r : null;
        } catch (Throwable t) {
            return intField(shimItem, "iconIndex");
        }
    }

                                                                        
    public static BufferedImage itemTextureForMeta(String modId, String slug, int meta) {
        return itemTextureMeta.get(modId + ":" + slug + "#" + meta);
    }

                                                                            
    public static java.util.List<Integer> itemMetasWithTextures(String modId, String slug) {
        java.util.List<Integer> out = new ArrayList<Integer>();
        String prefix = modId + ":" + slug + "#";
        for (String k : itemTextureMeta.keySet()) {
            if (k.startsWith(prefix)) {
                try {
                    out.add(Integer.parseInt(k.substring(prefix.length())));
                } catch (Throwable ignored) {
                }
            }
        }
        return out;
    }

    private static Integer intField(Object o, String name) {
        Object v = getShimField(o, name);
        return v instanceof Integer ? (Integer) v : null;
    }

    private static Float floatField(Object o, String name) {
        Object v = getShimField(o, name);
        return v instanceof Float ? (Float) v : null;
    }

    private static Boolean boolField(Object o, String name) {
        Object v = getShimField(o, name);
        return v instanceof Boolean ? (Boolean) v : null;
    }

    private static String strField(Object o, String name) {
        Object v = getShimField(o, name);
        return v instanceof String ? (String) v : null;
    }

    private static void invokeChain(Class<?> clazz, Object target, String method, Object arg) throws Exception {
        for (Method m : clazz.getMethods()) {
            if (!m.getName().equals(method)) continue;
            Class<?>[] pt = m.getParameterTypes();
            if (pt.length == 1 && (pt[0].isInstance(arg) || isWrapCompatible(pt[0], arg))) {
                m.setAccessible(true);
                m.invoke(target, arg);
                return;
            }
        }
    }

    private static boolean isWrapCompatible(Class<?> param, Object arg) {
        if (arg == null) return true;
        if (param == int.class) return arg instanceof Integer;
        if (param == float.class) return arg instanceof Float;
        if (param == boolean.class) return arg instanceof Boolean;
        if (param == double.class) return arg instanceof Double;
        if (param == long.class) return arg instanceof Long;
        return false;
    }
}
