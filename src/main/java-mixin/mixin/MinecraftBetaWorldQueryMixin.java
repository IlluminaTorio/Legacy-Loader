package com.legacybridge.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value=Minecraft.class, remap=false)
public abstract class MinecraftBetaWorldQueryMixin {
    @Shadow
    public abstract boolean isMultiplayerWorld();

                                                                               
    public boolean l() {
        return this.isMultiplayerWorld();
    }
}
