package com.legacybridge.bridge;
import net.minecraft.core.entity.*;
import net.minecraft.core.world.biome.Biome;
public final class LegacyEarlyEntityApi {
    private LegacyEarlyEntityApi(){}
    @SuppressWarnings({"rawtypes","unchecked"}) public static int getEntityID(Class type){var e=EntityDispatcher.getInstance().entryForClass(type);if(e==null)throw new IllegalStateException("Unregistered entity "+type);return e.numericID;}
    public static boolean biomeMatches(Biome biome,String legacy){
        if(biome==null)return false;
        String key=biome.translationKey;
        return switch(legacy){
            case "NETHER_NETHER" -> key.startsWith("nether.")||key.startsWith("biome.nether.");
            case "OVERWORLD_SWAMPLAND" -> key.equals("overworld.swampland")||key.equals("biome.overworld.swampland");
            case "OVERWORLD_SWAMPLAND_MUDDY" -> key.equals("overworld.swampland.muddy")||key.equals("biome.overworld.swampland.muddy");
            case "OVERWORLD_RAINFOREST" -> key.equals("overworld.rainforest")||key.equals("biome.overworld.rainforest");
            default -> throw new IllegalArgumentException(legacy);
        };
    }
}
