package com.legacybridge;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

   
                                                                             
                                                                
                                                                         
                                             
                                                                            
                                      
                                                               
  
                                                                          
                                                         
   
public final class VanillaBlocks {

    private static final Map<Integer, String> ID_TO_FIELD = new HashMap<Integer, String>();
                                                                     
                                                                              
                                                                             
                                                                             
                                                                       
                                                                    
                                                                     
                                                                       
                                                                             
    private static final Map<Integer, Object> RESOLVED = new java.util.concurrent.ConcurrentHashMap<Integer, Object>();
    private static final Map<Object, Integer> REVERSE = new java.util.concurrent.ConcurrentHashMap<Object, Integer>();
    private static final Map<Integer, Integer> BTA_TO_LEGACY = new java.util.concurrent.ConcurrentHashMap<Integer, Integer>();
    private static final Map<Integer, Integer> LEGACY_TO_BTA = new java.util.concurrent.ConcurrentHashMap<Integer, Integer>();
    private static volatile boolean initialized;

    static {
                       
        put(1, "STONE");            put(2, "GRASS");            put(3, "DIRT");
        put(4, "COBBLE_STONE");     put(5, "PLANKS_OAK");       put(6, "SAPLING_OAK");
        put(7, "BEDROCK");          put(8, "FLUID_WATER_FLOWING"); put(9, "FLUID_WATER_STILL");
        put(10, "FLUID_LAVA_FLOWING"); put(11, "FLUID_LAVA_STILL");
        put(12, "SAND");            put(13, "GRAVEL");          put(17, "LOG_OAK");
        put(18, "LEAVES_OAK");      put(19, "SPONGE_DRY");      put(20, "GLASS");
        put(24, "SANDSTONE");       put(48, "COBBLE_STONE_MOSSY"); put(49, "OBSIDIAN");
        put(79, "ICE");             put(80, "BLOCK_SNOW");      put(78, "LAYER_SNOW");
        put(87, "NETHERRACK");      put(88, "SOULSAND");        put(89, "GLOWSTONE");
        put(82, "BLOCK_CLAY");
                                
        put(14, "ORE_GOLD_STONE");  put(15, "ORE_IRON_STONE");  put(16, "ORE_COAL_STONE");
        put(21, "ORE_LAPIS_STONE"); put(56, "ORE_DIAMOND_STONE");
        put(73, "ORE_REDSTONE_STONE"); put(74, "ORE_REDSTONE_STONE");
                                                                         
                                                                         
                                                                               
                                                                          
        put(22, "BLOCK_LAPIS");     put(41, "BLOCK_GOLD");      put(42, "BLOCK_IRON");
        put(57, "BLOCK_DIAMOND");
                 
        put(31, "TALLGRASS");       put(32, "DEADBUSH");
        put(37, "FLOWER_YELLOW");   put(38, "FLOWER_RED");
        put(39, "MUSHROOM_BROWN");  put(40, "MUSHROOM_RED");
        put(59, "CROPS_WHEAT");     put(60, "FARMLAND_DIRT");
        put(81, "CACTUS");          put(83, "SUGARCANE");       put(35, "WOOL");
        put(86, "PUMPKIN");         put(91, "PUMPKIN_CARVED_ACTIVE");
                     
        put(23, "DISPENSER_COBBLE_STONE"); put(25, "NOTEBLOCK");
        put(26, "BED");             put(27, "RAIL_POWERED");    put(28, "RAIL_DETECTOR");
        put(29, "PISTON_BASE_STICKY"); put(33, "PISTON_BASE");
        put(34, "PISTON_MOVING");   put(30, "COBWEB");
        put(45, "BRICK_CLAY");      put(46, "TNT");             put(47, "BOOKSHELF_PLANKS_OAK");
        put(50, "TORCH_COAL");      put(51, "FIRE");            put(52, "MOBSPAWNER");
        put(53, "STAIRS_PLANKS_OAK"); put(54, "CHEST_LEGACY");  put(55, "WIRE_REDSTONE");
        put(58, "WORKBENCH");       put(61, "FURNACE_STONE_IDLE"); put(62, "FURNACE_STONE_ACTIVE");
        put(63, "SIGN_POST_PLANKS_OAK"); put(64, "DOOR_PLANKS_OAK_BOTTOM");
        put(65, "LADDER_OAK");      put(66, "RAIL");            put(67, "STAIRS_COBBLE_STONE");
        put(68, "SIGN_WALL_PLANKS_OAK"); put(69, "LEVER_COBBLE_STONE");
        put(70, "PRESSURE_PLATE_STONE"); put(71, "DOOR_IRON_BOTTOM");
        put(72, "PRESSURE_PLATE_PLANKS_OAK");
        put(75, "TORCH_REDSTONE_IDLE"); put(76, "TORCH_REDSTONE_ACTIVE");
        put(77, "BUTTON_STONE");    put(84, "JUKEBOX");         put(85, "FENCE_PLANKS_OAK");
        put(90, "PORTAL_NETHER");          put(92, "CAKE");
        put(93, "REPEATER_IDLE"); put(94, "REPEATER_ACTIVE");
        put(96, "TRAPDOOR_PLANKS_OAK");
                                
        put(43, "SLAB_STONE_POLISHED"); put(44, "SLAB_STONE_POLISHED");
    }

                                                                              
    private static final String[][] PREFIX_FALLBACKS = {
            {"NOTE_BLOCK_", "NOTE_BLOCK", "NOTEBLOCK", "BLOCK_NOTE"},
            {"REPEATER_", "REPEATER", "REDSTONE_REPEATER"},
            {"TRAPDOOR_", "TRAPDOOR", "TRAPDOOR_PLANKS_OAK", "DOOR_TRAP"},
    };

    private static void put(int id, String field) {
        ID_TO_FIELD.put(id, field);
    }

    private VanillaBlocks() {}

    private static synchronized void init() {
        if (initialized) return;
        try {
            Class<?> blocks = ReflectionHelper.classForName("net.minecraft.core.block.Blocks");
            if (blocks == null) return;
                                 
            int mapped = 0;
            java.lang.reflect.Method idOf = null;
            for (Map.Entry<Integer, String> e : ID_TO_FIELD.entrySet()) {
                Object v = fieldOrNull(blocks, e.getValue());
                if (v == null) v = prefixMatch(blocks, e.getValue());
                if (v != null) {
                    RESOLVED.put(e.getKey(), v);
                    REVERSE.put(v, e.getKey());
                    if (idOf == null) {
                        try { idOf = v.getClass().getMethod("id"); } catch (Throwable ignored) {}
                    }
                    if (idOf != null) {
                        try {
                            int btaId = ((Number) idOf.invoke(v)).intValue();
                            BTA_TO_LEGACY.put(Integer.valueOf(btaId), Integer.valueOf(e.getKey()));
                            LEGACY_TO_BTA.put(Integer.valueOf(e.getKey()), Integer.valueOf(btaId));
                        } catch (Throwable ignored) {
                        }
                    }
                    mapped++;
                }
            }
            if (mapped > 0) initialized = true;
            Logger.info("VanillaBlocks: " + mapped + "/" + ID_TO_FIELD.size()
                    + " b1.7.3 vanilla blocks mapped to BTA");
        } catch (Throwable t) {
            Logger.warn("VanillaBlocks init failed: " + t);
        }
    }

    private static Object fieldOrNull(Class<?> c, String name) {
        try {
            Field f = c.getField(name);
            return f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object prefixMatch(Class<?> c, String name) {
        if (!name.endsWith("_")) return null;
        String prefix = name.substring(0, name.length() - 1);
        for (String[] row : PREFIX_FALLBACKS) {
            if (!row[0].equals(name)) continue;
            for (int i = 1; i < row.length; i++) {
                Object v = fieldOrNull(c, row[i]);
                if (v != null) return v;
            }
        }
        try {
            for (Field f : c.getFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.getName().startsWith(prefix)) {
                    return f.get(null);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static boolean ready() {
        if (!initialized) init();
        return initialized;
    }

                                                                     
    public static Object byLegacyId(int legacyId) {
        if (!initialized) init();
        return RESOLVED.get(legacyId);
    }

                                                                   
    public static int legacyIdOf(Object btaBlock) {
        if (!initialized) init();
        if (btaBlock == null) return -1;
        Integer i = REVERSE.get(btaBlock);
        return i == null ? -1 : i.intValue();
    }

                                                                 
                                                                      
    public static int btaIdOf(int legacyId) {
        if (!initialized) init();
        Integer i = LEGACY_TO_BTA.get(legacyId);
        return i == null ? -1 : i.intValue();
    }

                                                                     
    public static int legacyIdByBtaId(int btaId) {
        if (!initialized) init();
        Integer i = BTA_TO_LEGACY.get(btaId);
        return i == null ? -1 : i.intValue();
    }

    public static boolean isVanillaBlock(int legacyId) {
        return ID_TO_FIELD.containsKey(legacyId);
    }
}
