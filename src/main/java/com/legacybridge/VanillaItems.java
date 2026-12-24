package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

   
                                                                   
                                                                      
   
public final class VanillaItems {

    private static final Map<Integer, String> ID_TO_FIELD = new HashMap<Integer, String>();
    private static final Map<Integer, Object> RESOLVED = new HashMap<Integer, Object>();
    private static boolean initialized;

    static {
        ID_TO_FIELD.put(256, "TOOL_SHOVEL_IRON");
        ID_TO_FIELD.put(257, "TOOL_PICKAXE_IRON");
        ID_TO_FIELD.put(258, "TOOL_AXE_IRON");
        ID_TO_FIELD.put(259, "TOOL_FIRESTRIKER_IRON");
        ID_TO_FIELD.put(260, "FOOD_APPLE");
        ID_TO_FIELD.put(261, "TOOL_BOW");
        ID_TO_FIELD.put(262, "AMMO_ARROW");
        ID_TO_FIELD.put(263, "COAL");
        ID_TO_FIELD.put(264, "DIAMOND");
        ID_TO_FIELD.put(265, "INGOT_IRON");
        ID_TO_FIELD.put(266, "INGOT_GOLD");
        ID_TO_FIELD.put(267, "TOOL_SWORD_IRON");
        ID_TO_FIELD.put(268, "TOOL_SWORD_WOOD");
        ID_TO_FIELD.put(269, "TOOL_SHOVEL_WOOD");
        ID_TO_FIELD.put(270, "TOOL_PICKAXE_WOOD");
        ID_TO_FIELD.put(271, "TOOL_AXE_WOOD");
        ID_TO_FIELD.put(272, "TOOL_SWORD_STONE");
        ID_TO_FIELD.put(273, "TOOL_SHOVEL_STONE");
        ID_TO_FIELD.put(274, "TOOL_PICKAXE_STONE");
        ID_TO_FIELD.put(275, "TOOL_AXE_STONE");
        ID_TO_FIELD.put(276, "TOOL_SWORD_DIAMOND");
        ID_TO_FIELD.put(277, "TOOL_SHOVEL_DIAMOND");
        ID_TO_FIELD.put(278, "TOOL_PICKAXE_DIAMOND");
        ID_TO_FIELD.put(279, "TOOL_AXE_DIAMOND");
        ID_TO_FIELD.put(280, "STICK");
        ID_TO_FIELD.put(281, "BOWL");
        ID_TO_FIELD.put(282, "FOOD_STEW_MUSHROOM");
        ID_TO_FIELD.put(283, "TOOL_SWORD_GOLD");
        ID_TO_FIELD.put(284, "TOOL_SHOVEL_GOLD");
        ID_TO_FIELD.put(285, "TOOL_PICKAXE_GOLD");
        ID_TO_FIELD.put(286, "TOOL_AXE_GOLD");
        ID_TO_FIELD.put(287, "STRING");
        ID_TO_FIELD.put(288, "FEATHER_CHICKEN");
        ID_TO_FIELD.put(289, "GUNPOWDER");
        ID_TO_FIELD.put(290, "TOOL_HOE_WOOD");
        ID_TO_FIELD.put(291, "TOOL_HOE_STONE");
        ID_TO_FIELD.put(292, "TOOL_HOE_IRON");
        ID_TO_FIELD.put(293, "TOOL_HOE_DIAMOND");
        ID_TO_FIELD.put(294, "TOOL_HOE_GOLD");
        ID_TO_FIELD.put(295, "SEEDS_WHEAT");
        ID_TO_FIELD.put(296, "WHEAT");
        ID_TO_FIELD.put(297, "FOOD_BREAD");
        ID_TO_FIELD.put(298, "ARMOR_HELMET_LEATHER");
        ID_TO_FIELD.put(299, "ARMOR_CHESTPLATE_LEATHER");
        ID_TO_FIELD.put(300, "ARMOR_LEGGINGS_LEATHER");
        ID_TO_FIELD.put(301, "ARMOR_BOOTS_LEATHER");
        ID_TO_FIELD.put(302, "ARMOR_HELMET_CHAINMAIL");
        ID_TO_FIELD.put(303, "ARMOR_CHESTPLATE_CHAINMAIL");
        ID_TO_FIELD.put(304, "ARMOR_LEGGINGS_CHAINMAIL");
        ID_TO_FIELD.put(305, "ARMOR_BOOTS_CHAINMAIL");
        ID_TO_FIELD.put(306, "ARMOR_HELMET_IRON");
        ID_TO_FIELD.put(307, "ARMOR_CHESTPLATE_IRON");
        ID_TO_FIELD.put(308, "ARMOR_LEGGINGS_IRON");
        ID_TO_FIELD.put(309, "ARMOR_BOOTS_IRON");
        ID_TO_FIELD.put(310, "ARMOR_HELMET_DIAMOND");
        ID_TO_FIELD.put(311, "ARMOR_CHESTPLATE_DIAMOND");
        ID_TO_FIELD.put(312, "ARMOR_LEGGINGS_DIAMOND");
        ID_TO_FIELD.put(313, "ARMOR_BOOTS_DIAMOND");
        ID_TO_FIELD.put(314, "ARMOR_HELMET_GOLD");
        ID_TO_FIELD.put(315, "ARMOR_CHESTPLATE_GOLD");
        ID_TO_FIELD.put(316, "ARMOR_LEGGINGS_GOLD");
        ID_TO_FIELD.put(317, "ARMOR_BOOTS_GOLD");
        ID_TO_FIELD.put(318, "FLINT");
        ID_TO_FIELD.put(319, "FOOD_PORKCHOP_RAW");
        ID_TO_FIELD.put(320, "FOOD_PORKCHOP_COOKED");
        ID_TO_FIELD.put(321, "PAINTING");
        ID_TO_FIELD.put(322, "FOOD_APPLE_GOLD");
        ID_TO_FIELD.put(323, "SIGN");
        ID_TO_FIELD.put(324, "DOOR_OAK");
        ID_TO_FIELD.put(325, "BUCKET_IRON");
                                                                                       
        ID_TO_FIELD.put(326, "BUCKET_IRON");
        ID_TO_FIELD.put(327, "BUCKET_IRON");
        ID_TO_FIELD.put(328, "MINECART");
        ID_TO_FIELD.put(329, "SADDLE");
        ID_TO_FIELD.put(330, "DOOR_IRON");
        ID_TO_FIELD.put(331, "DUST_REDSTONE");
        ID_TO_FIELD.put(332, "AMMO_SNOWBALL");
        ID_TO_FIELD.put(333, "BOAT");
        ID_TO_FIELD.put(334, "LEATHER");
        ID_TO_FIELD.put(335, "BUCKET_IRON");
        ID_TO_FIELD.put(336, "BRICK_CLAY");
        ID_TO_FIELD.put(337, "CLAY");
        ID_TO_FIELD.put(338, "SUGARCANE");
        ID_TO_FIELD.put(339, "PAPER");
        ID_TO_FIELD.put(340, "BOOK");
        ID_TO_FIELD.put(341, "SLIMEBALL");
        ID_TO_FIELD.put(342, "MINECART_CHEST");
        ID_TO_FIELD.put(343, "MINECART_FURNACE");
        ID_TO_FIELD.put(344, "EGG_CHICKEN");
        ID_TO_FIELD.put(345, "TOOL_COMPASS");
        ID_TO_FIELD.put(346, "TOOL_FISHINGROD");
        ID_TO_FIELD.put(347, "TOOL_CLOCK");
        ID_TO_FIELD.put(348, "DUST_GLOWSTONE");
        ID_TO_FIELD.put(349, "FOOD_FISH_RAW");
        ID_TO_FIELD.put(350, "FOOD_FISH_COOKED");
        ID_TO_FIELD.put(351, "DYE");
        ID_TO_FIELD.put(352, "BONE");
        ID_TO_FIELD.put(353, "DUST_SUGAR");
        ID_TO_FIELD.put(354, "FOOD_CAKE");
        ID_TO_FIELD.put(355, "BED");
        ID_TO_FIELD.put(356, "REPEATER");
        ID_TO_FIELD.put(357, "FOOD_COOKIE");
        ID_TO_FIELD.put(358, "MAP");
        ID_TO_FIELD.put(359, "TOOL_SHEARS");
                                                    
        ID_TO_FIELD.put(2258, "RECORD_BLOCKS");
        ID_TO_FIELD.put(2259, "RECORD_CHIRP");
        ID_TO_FIELD.put(2260, "RECORD_FAR");
        ID_TO_FIELD.put(2261, "RECORD_MALL");
        ID_TO_FIELD.put(2262, "RECORD_MELLOHI");
        ID_TO_FIELD.put(2263, "RECORD_STAL");
        ID_TO_FIELD.put(2264, "RECORD_STRAD");
        ID_TO_FIELD.put(2265, "RECORD_WARD");
        ID_TO_FIELD.put(2266, "RECORD_11");
        ID_TO_FIELD.put(2267, "RECORD_WAIT");
        ID_TO_FIELD.put(2256, "RECORD_13");
        ID_TO_FIELD.put(2257, "RECORD_CAT");
    }

    private VanillaItems() {}

    private static synchronized void init() {
        if (initialized) return;
        try {
            Class<?> itemCls = ReflectionHelper.classForName("net.minecraft.core.item.Item");
            if (itemCls == null) return;
                                                                               
                                                                               
                                                                              
                                                                               
                                                                          
                                                                            
                                                                               
                                                                             
                                                       
                                                                              
                                                                           
            int mapped = 0;
            Class<?> items = ReflectionHelper.classForName("net.minecraft.core.item.Items");
            if (items != null) {
                for (Map.Entry<Integer, String> e : ID_TO_FIELD.entrySet()) {
                    try {
                        Field f = items.getField(e.getValue());
                        Object v = ReflectionHelper.accessible(f).get(null);
                        if (v != null) {
                            RESOLVED.put(e.getKey(), v);
                            mapped++;
                        }
                    } catch (Throwable missed) {
                                                                               
                    }
                }
            }
            if (mapped > 0) initialized = true;
            Logger.info("VanillaItems: " + mapped + "/" + ID_TO_FIELD.size()
                    + " b1.7.3 vanilla items mapped to BTA registry fields");
        } catch (Throwable t) {
            Logger.warn("VanillaItems init failed: " + t);
        }
    }

                                                                                  
    public static synchronized boolean ready() {
        if (!initialized) init();
        return initialized;
    }

                                                                      
    public static synchronized Object byLegacyId(int legacyId) {
        if (!initialized) init();
        return RESOLVED.get(legacyId);
    }

                                                    
    public static synchronized Object resolve(int legacyId) {
        return byLegacyId(legacyId);
    }

                                                              
    public static synchronized boolean isVanillaItem(int legacyId) {
        return ID_TO_FIELD.containsKey(legacyId);
    }

                                                                              
        public static synchronized int legacyIdOf(Object btaItem) {
                if (!initialized) init();
                if (btaItem == null) return -1;
                for (Map.Entry<Integer, Object> e : RESOLVED.entrySet()) {
                        if (e.getValue() == btaItem) return e.getKey();
                }
                return -1;
        }
}
