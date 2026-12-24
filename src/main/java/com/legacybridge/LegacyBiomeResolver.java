package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.src.BiomeGenBase;

   
                                                                             
                                                                   
                                                                        
   
public final class LegacyBiomeResolver {

                                                                  
    private static final Map<String, String> LEGACY_TO_BTA = new ConcurrentHashMap<String, String>();
                                                                    
    private static final Map<Object, BiomeGenBase> SHIM_CACHE = new ConcurrentHashMap<Object, BiomeGenBase>();
                                                                    
    private static final Map<String, Object> RESOLVED = new ConcurrentHashMap<String, Object>();

    static {
        LEGACY_TO_BTA.put("rainforest", "OVERWORLD_RAINFOREST");
        LEGACY_TO_BTA.put("swamp", "OVERWORLD_SWAMPLAND");
        LEGACY_TO_BTA.put("swampland", "OVERWORLD_SWAMPLAND");
        LEGACY_TO_BTA.put("seasonalForest", "OVERWORLD_SEASONAL_FOREST");
        LEGACY_TO_BTA.put("forest", "OVERWORLD_FOREST");
        LEGACY_TO_BTA.put("taiga", "OVERWORLD_TAIGA");
        LEGACY_TO_BTA.put("desert", "OVERWORLD_DESERT");
        LEGACY_TO_BTA.put("plains", "OVERWORLD_PLAINS");
        LEGACY_TO_BTA.put("shrubland", "OVERWORLD_SHRUBLAND");
        LEGACY_TO_BTA.put("iceDesert", "OVERWORLD_TUNDRA");
        LEGACY_TO_BTA.put("tundra", "OVERWORLD_TUNDRA");
        LEGACY_TO_BTA.put("hell", "OVERWORLD_HELL");
        LEGACY_TO_BTA.put("extremeHills", "OVERWORLD_OUTBACK");
        LEGACY_TO_BTA.put("savanna", "OVERWORLD_OUTBACK_GRASSY");
        LEGACY_TO_BTA.put("frozenOcean", "OVERWORLD_GLACIER");
        LEGACY_TO_BTA.put("frozenRiver", "OVERWORLD_GLACIER");
        LEGACY_TO_BTA.put("icePlains", "OVERWORLD_GLACIER");
        LEGACY_TO_BTA.put("iceMountains", "OVERWORLD_GLACIER");
        LEGACY_TO_BTA.put("desertHills", "OVERWORLD_DESERT");
        LEGACY_TO_BTA.put("forestHills", "OVERWORLD_FOREST");
        LEGACY_TO_BTA.put("taigaHills", "OVERWORLD_TAIGA");
        LEGACY_TO_BTA.put("extremeHillsEdge", "OVERWORLD_OUTBACK");
        LEGACY_TO_BTA.put("jungle", "OVERWORLD_RAINFOREST");
        LEGACY_TO_BTA.put("jungleHills", "OVERWORLD_RAINFOREST");
    }

    private LegacyBiomeResolver() {
    }

    public static void resolve() {
        try {
            Class<?> biomes = ReflectionHelper.classForName("net.minecraft.core.world.biome.Biomes");
            Class<?> biomeCls = ReflectionHelper.classForName("net.minecraft.core.world.biome.Biome");
            if (biomes == null || biomeCls == null) {
                Logger.warn("BTA biome registry not found - legacy biome constants stay null");
                return;
            }
            Class<?> shim = Class.forName("net.minecraft.src.BiomeGenBase");
            int resolvedCount = 0;
            for (Field shimField : shim.getDeclaredFields()) {
                if (!Modifier.isStatic(shimField.getModifiers())) continue;
                if (shimField.getType() != BiomeGenBase.class) continue;
                String btaFieldName = LEGACY_TO_BTA.get(shimField.getName());
                if (btaFieldName == null && LEGACY_TO_BTA.containsKey(shimField.getName())) {
                    continue;                                                                   
                }
                Object btaBiome = btaFieldName == null ? null : findByName(biomes, biomeCls, btaFieldName);
                if (btaBiome == null) {
                                                   
                    btaBiome = scanFor(biomes, biomeCls, shimField.getName());
                }
                if (btaBiome == null) {
                    Logger.debug("BiomeGenBase." + shimField.getName() + " -> no BTA match (null)");
                    continue;
                }
                BiomeGenBase shimBiome = shimFor(btaBiome, shimField.getName());
                ReflectionHelper.accessible(shimField).set(null, shimBiome);
                RESOLVED.put(shimField.getName(), btaBiome);
                resolvedCount++;
            }
            Logger.info("Legacy biome constants resolved: " + resolvedCount);
        } catch (Throwable t) {
            Logger.warn("biome resolution failed: " + t);
        }
    }

                                                                            
                                                                        
                                                                       
                                                                
                                                                           
                                                                             
                                                                          
                                                                        
                                                                      
                                                                 
    public static BiomeGenBase shimFor(Object btaBiome) {
        return shimFor(btaBiome, null);
    }

                                                                          
    private static final String[][] BIOME_FAMILY = {
        {"swamp", "swampland"},
        {"rainforest", "rainforest"},
        {"seasonal", "seasonalForest"},
        {"taiga", "taiga"},
        {"boreal", "taiga"},
        {"forest", "forest"},                                                  
        {"savanna", "savanna"},
        {"outback", "savanna"},
        {"caatinga", "savanna"},
        {"shrubland", "shrubland"},
        {"meadow", "plains"},
        {"grassland", "plains"},
        {"plains", "plains"},
        {"desert", "desert"},
        {"tundra", "tundra"},
        {"glacier", "tundra"},
        {"snow", "tundra"},
        {"hell", "hell"},
        {"nether", "hell"},
    };

    private static BiomeGenBase shimFor(Object btaBiome, String preferredName) {
        if (btaBiome == null) return null;
        BiomeGenBase cached = SHIM_CACHE.get(btaBiome);
        if (cached != null) return cached;
                                                       
        if (preferredName != null) {
            BiomeGenBase shim = new BiomeGenBase(preferredName, btaBiome);
            SHIM_CACHE.put(btaBiome, shim);
            return shim;
        }
                                                                         
                                                                           
        String key = registryKeyOf(btaBiome).toLowerCase();
        for (String[] fam : BIOME_FAMILY) {
            if (!key.contains(fam[0])) continue;
            try {
                java.lang.reflect.Field f = BiomeGenBase.class.getField(fam[1]);
                BiomeGenBase shared = (BiomeGenBase) f.get(null);
                if (shared != null) {
                    SHIM_CACHE.put(btaBiome, shared);
                    return shared;
                }
            } catch (Throwable ignored) {
            }
        }
                                                                           
        BiomeGenBase shim = new BiomeGenBase(registryKeyOf(btaBiome), btaBiome);
        SHIM_CACHE.put(btaBiome, shim);
        return shim;
    }

    private static String registryKeyOf(Object biome) {
        try {
            Object key = biome.getClass().getMethod("getRegistryKey").invoke(biome);
            if (key != null) {
                String s = key.toString();
                int colon = s.indexOf(':');
                return colon >= 0 ? s.substring(colon + 1) : s;
            }
        } catch (Throwable ignored) {
        }
        return "biome";
    }

    private static Object findByName(Class<?> biomes, Class<?> biomeCls, String fieldName) {
        try {
            Field f = biomes.getField(fieldName);
            if (biomeCls.isAssignableFrom(f.getType())) {
                return ReflectionHelper.accessible(f).get(null);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object scanFor(Class<?> biomes, Class<?> biomeCls, String legacyName) {
        String norm = legacyName.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
        for (Field f : biomes.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers())) continue;
            if (!biomeCls.isAssignableFrom(f.getType())) continue;
            if (f.getName().equalsIgnoreCase(norm) || f.getName().equalsIgnoreCase(legacyName)) {
                try {
                    return ReflectionHelper.accessible(f).get(null);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }
}
