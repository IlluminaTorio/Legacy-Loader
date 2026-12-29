package com.legacybridge.mixin;

import com.legacybridge.LegacyFluidBoundary;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=BlockLogicFluid.class,remap=false)
public abstract class LegacyFluidHeightBoundaryMixin {
    @Redirect(method="getFluidHeight",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/WorldSource;getBlockMaterial(Lnet/minecraft/core/world/pos/TilePosc;)Lnet/minecraft/core/block/material/Material;"),require=2)
    private Material ll$heightMaterial(WorldSource world,TilePosc pos){return LegacyFluidBoundary.visualMaterial(((BlockLogicFluid)(Object)this).block,world,pos);}
}
