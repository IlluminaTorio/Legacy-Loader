package com.legacybridge.bridge;

   
                                                                
                                                                    
                                                                       
                                                       
  
                                                                         
                                                                           
                           
   
public final class LegacyDropBridge {

    private LegacyDropBridge() {
    }

                                                                       
                                                                           
                                                                            
                                                            
    public static int translateCallerScoped(int legacyId) {
        if (legacyId < 0) legacyId += 256;
        if (legacyId <= 0) return -1;
        try {
            String modId = callerModId();
            if (modId == null) return -1;
            Object own = com.legacybridge.LegacyIdMap.itemById(modId, legacyId);
            return slotOf(own);
        } catch (Throwable t) {
            return -1;
        }
    }

                                                                     
    public static int translate(int legacyId) {
        if (legacyId < 0) legacyId += 256;                             
        if (legacyId <= 0) return -1;
        try {
                                                                            
                                                                         
                                                                         
                                                                            
                                                                           
                                                                         
                                          
            String modId = callerModId();
            if (modId != null) {
                Object own = com.legacybridge.LegacyIdMap.itemById(modId, legacyId);
                int os = slotOf(own);
                if (os > 0) return os;
            }
                                                                        
            Object vanilla = com.legacybridge.VanillaItems.resolve(legacyId);
            int vs = slotOf(vanilla);
            if (vs > 0) return vs;
                                                                          
                                                               
            Object mod = com.legacybridge.LegacyIdMap.itemById(legacyId);
            int ms = slotOf(mod);
            if (ms > 0) return ms;
                                                                           
            if (live(legacyId)) return legacyId;
        } catch (Throwable ignored) {
        }
        return -1;
    }

                                                                           
                                                                               
    private static String callerModId() {
        try {
            StackTraceElement[] st = new Throwable().getStackTrace();
            for (StackTraceElement e : st) {
                String cn = e.getClassName();
                if (cn.startsWith("com.legacybridge.") || cn.startsWith("net.minecraft.")
                                || cn.startsWith("java.") || cn.startsWith("sun.")
                                || cn.startsWith("javax.") || cn.startsWith("jdk.")) continue;
                for (com.legacybridge.LegacyModContainer lc : com.legacybridge.LegacyBridge.get()
                                .getModManager().getLoaded()) {
                    ClassLoader cl = lc.classLoader;
                    if (cl == null) continue;
                    try {
                                                                              
                                                                            
                        Class<?> c = Class.forName(cn, false, cl);
                        if (c.getClassLoader() == cl) return lc.id;
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static int slotOf(Object item) {
        if (!(item instanceof net.minecraft.core.item.Item)) return -1;
        try {
            net.minecraft.core.item.Item[] arr = net.minecraft.core.item.Item.itemsList;
            if (arr == null) return -1;
            for (int i = 0; i < arr.length; i++) {
                if (arr[i] == item) return i;
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    private static boolean live(int id) {
        try {
            net.minecraft.core.item.Item[] arr = net.minecraft.core.item.Item.itemsList;
            return arr != null && id >= 0 && id < arr.length && arr[id] != null;
        } catch (Throwable t) {
            return false;
        }
    }
}
