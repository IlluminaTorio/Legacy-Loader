package com.legacybridge;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

   
                                                                             
                                                                          
                                                                         
                                                                            
                                                                       
                                                                           
                                                                           
                                                                             
                                                                        
                                                        
  
                                                                            
                                                                          
                                                                         
                                                                            
                                                         
   
public final class LegacyShapeRegistry {

    private LegacyShapeRegistry() {
    }

                                                                               
    private static final Map<String, String> SUPER_BY_CLASS = new ConcurrentHashMap<String, String>();

                                                                                 
    private static final Map<String, String> OBF_PARENT;
                                          
    private static final Map<String, String> OBF_SHAPE;

    public static final String CROSS = "cross";
    public static final String RAIL = "rail";
    public static final String TORCH = "torch";
    public static final String PORTAL = "portal";
    public static final String LEAVES = "leaves";
    public static final String CROPS = "crops";
                                                                            
                                                                         
                                                                             
                                                                          
                                                                       
                                                                           
                                        
    public static final String NON_OPAQUE = "non_opaque";

    static {
        OBF_PARENT = new ConcurrentHashMap<String, String>();
                                                                             
                                                                           
        OBF_PARENT.put("he", "wb");
        OBF_PARENT.put("bk", "nr");                             
        OBF_PARENT.put("wb", "uu");
        OBF_PARENT.put("pc", "uu");                                
        OBF_PARENT.put("ni", "wb");                                      
        OBF_PARENT.put("jb", "wb");                                        
        OBF_PARENT.put("ru", "wb");                                                 
        OBF_PARENT.put("tl", "wb");                      

        OBF_SHAPE = new ConcurrentHashMap<String, String>();
        OBF_SHAPE.put("wb", CROSS);                                                    
        OBF_SHAPE.put("he", CROSS);                 
        OBF_SHAPE.put("pc", RAIL);                                                                    
        OBF_SHAPE.put("ak", PORTAL);                                                                              
        OBF_SHAPE.put("vm", TORCH);                
        OBF_SHAPE.put("db", TORCH);                        
        OBF_SHAPE.put("nr", LEAVES);                                             
        OBF_SHAPE.put("ni", CROPS);                                         
        OBF_SHAPE.put("jb", CROSS);                  
        OBF_SHAPE.put("ru", CROSS);
        OBF_SHAPE.put("tl", CROSS);

                                                                           
                                
        OBF_PARENT.put("fk", "jp");                                  
        OBF_PARENT.put("bk", "nr");                                     
        OBF_PARENT.put("ph", "pc");                           

                                                                     
                                                                       
                                                                           
                                                                      
                                                                        
                                                                        
                                                                         
                                                                           
                                                                         
                                
                                                                        
                                                                                      
                                                                            
                                                                               
                                                                                
                                                                                 
                      
                                                                     
                                                         
                                                                       
                                                                     
        NON_OPAQUE_OBF = new java.util.HashSet<String>(java.util.Arrays.asList(
                        "ak", "bv", "dp", "h", "jq", "jr", "jw", "le",
                        "oi", "oq", "or", "ri", "rn", "sm", "ss",
                        "um", "ve", "vl", "wo", "xr", "yq",
                        "fk", "jp", "nk", "nr", "bk",
                                                                             
                                                                              
                        "he", "jb", "ru", "tl", "wb", "ni", "pc", "ph",
                        "db", "vm"));
                                                                           
                                                                          
                                                               
                                                           
        NON_CUBE_RENDER_OBF = new java.util.HashSet<String>(java.util.Arrays.asList(
                        "ak", "bv", "dp", "h", "jq", "jr", "jw", "le",
                        "oi", "oq", "or", "ri", "rn", "sm", "ss",
                        "um", "ve", "vl", "wo", "xr", "yq",
                        "he", "jb", "ru", "tl", "wb", "ni", "pc", "ph",
                        "db", "vm"));
    }

                                                                     
    private static final java.util.Set<String> NON_OPAQUE_OBF;
                                                                            
    private static final java.util.Set<String> NON_CUBE_RENDER_OBF;

                                                                         
                                                    
    public static void noteSuper(String modClassInternal, String obfSuperInternal) {
        if (modClassInternal == null || obfSuperInternal == null) return;
        SUPER_BY_CLASS.put(modClassInternal, obfSuperInternal);
    }

                                                                            
                                                                               
                                                                          
    public static String shapeOf(Class<?> clazz) {
        int depth = 0;
        for (Class<?> c = clazz; c != null && c != Object.class && depth < 24; c = c.getSuperclass(), depth++) {
            String obf = SUPER_BY_CLASS.get(c.getName().replace('.', '/'));
            if (obf != null) {
                String shape = resolveObf(obf);
                if (shape != null) return shape;
            }
        }
        return null;
    }

                                                                            
                                                                           
                                                                           
                                                                            
                                                               
    public static boolean isNonOpaque(Class<?> clazz) {
        int depth = 0;
        for (Class<?> c = clazz; c != null && c != Object.class && depth < 24; c = c.getSuperclass(), depth++) {
            String obf = SUPER_BY_CLASS.get(c.getName().replace('.', '/'));
            if (obf != null && resolvesNonOpaque(obf)) return true;
        }
        return false;
    }

                                                                           
                                                                         
                                                                          
                                               
    public static boolean isNonCubeRender(Class<?> clazz) {
        int depth = 0;
        for (Class<?> c = clazz; c != null && c != Object.class && depth < 24; c = c.getSuperclass(), depth++) {
            String obf = SUPER_BY_CLASS.get(c.getName().replace('.', '/'));
            if (obf != null) {
                int d2 = 0;
                for (String cur = obf; cur != null && d2 < 10; cur = OBF_PARENT.get(cur), d2++) {
                    if (NON_CUBE_RENDER_OBF.contains(cur)) return true;
                }
            }
        }
        return false;
    }

                                                                        
                                
    private static boolean resolvesNonOpaque(String obf) {
        int depth = 0;
        for (String cur = obf; cur != null && depth < 10; cur = OBF_PARENT.get(cur), depth++) {
            if (NON_OPAQUE_OBF.contains(cur)) return true;
            String shape = OBF_SHAPE.get(cur);
            if (CROSS.equals(shape) || RAIL.equals(shape) || TORCH.equals(shape)
                            || LEAVES.equals(shape) || CROPS.equals(shape)) return true;
        }
        return false;
    }

                                                                          
    private static String resolveObf(String obf) {
        int depth = 0;
        for (String cur = obf; cur != null && depth < 8; cur = OBF_PARENT.get(cur), depth++) {
            String shape = OBF_SHAPE.get(cur);
            if (shape != null) return shape;
        }
        return null;
    }

                                                   
    public static int recorded() {
        return SUPER_BY_CLASS.size();
    }

                                                                                 
                                                                          
                                                                             
                                                                        
                                                                           
                                                                             
                                                                      

    private static final java.util.Map<Integer, Object> CUSTOM_MODELS =
                    new java.util.HashMap<Integer, Object>();

    public static void noteCustomModel(int id, Object mod) {
        if (id > 0 && mod != null) CUSTOM_MODELS.put(Integer.valueOf(id), mod);
    }

    public static Object customModelMod(int id) {
        return CUSTOM_MODELS.get(Integer.valueOf(id));
    }

    public static boolean isCustomModelId(int id) {
        return CUSTOM_MODELS.containsKey(Integer.valueOf(id));
    }
}
