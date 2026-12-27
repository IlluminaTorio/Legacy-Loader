package com.legacybridge.mixin;

import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;


@Mixin(MobPathfinder.class)
public abstract class LegacyPathfinderCompatMixin {
    @Shadow(remap = false)
    protected abstract float getBlockPathWeight(TilePosc position);

    @Shadow(remap = false)
    protected abstract void roamRandomPath();





    public void updateWanderPath() {
        roamRandomPath();
    }

    public float getBlockPathWeight(int x, int y, int z) {
        return getBlockPathWeight(new TilePos(x, y, z));
    }
}
