package com.legacybridge;

import net.minecraft.core.enums.MobCategory;
import net.minecraft.src.EnumCreatureType;
import java.util.EnumMap;
import java.util.Map;

                                                                                                   
public final class LegacyMobCaps {
    private static final Map<MobCategory,Integer> CAPS = new EnumMap<MobCategory,Integer>(MobCategory.class);
    private LegacyMobCaps() {}

    public static synchronized boolean captureLegacyFieldWrite(Class<?> owner, Object instance, String name, Object value) {
        if (owner != EnumCreatureType.class || !(instance instanceof EnumCreatureType)
                || !("e".equals(name) || "maxNumberOfCreature".equals(name)) || !(value instanceof Integer))
            return false;
        MobCategory category = LegacySpawnOverlay.category(instance);
        if (category == null) return false;
        int cap = (Integer) value;
                                                                                      
                                                                                  
        if (cap < 0 || cap > 1000) {
            Logger.warn("Ignoring unsafe legacy spawn category limit " + cap + " for " + category);
            return true;
        }
        CAPS.put(category, cap);
        Logger.info("Legacy ModLoader spawn category limit " + category + " = " + cap);
        return true;
    }

                                                                                                              
    public static synchronized int effective(MobCategory category, int vanilla) {
        Integer selected = CAPS.get(category);
        return selected == null ? vanilla : selected;
    }
}
