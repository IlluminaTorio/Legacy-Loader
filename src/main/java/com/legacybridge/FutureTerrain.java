package com.legacybridge;
import net.minecraft.core.world.World;
import net.minecraft.core.world.type.overworld.WorldTypeFlat;


public final class FutureTerrain {
    public static boolean isFlatWorld(World world){return world!=null&&world.getWorldType() instanceof WorldTypeFlat;}
}
