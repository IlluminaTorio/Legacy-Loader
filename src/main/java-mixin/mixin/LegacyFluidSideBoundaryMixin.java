package com.legacybridge.mixin;

import com.legacybridge.LegacyFluidBoundary;
import net.minecraft.client.render.block.model.BlockModelFluid;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value=BlockModelFluid.class,remap=false)
public abstract class LegacyFluidSideBoundaryMixin {
    @Redirect(method="shouldSideBeRendered",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/WorldSource;getBlockMaterial(Lnet/minecraft/core/world/pos/TilePosc;)Lnet/minecraft/core/block/material/Material;"),require=1)
    private Material ll$sideMaterial(WorldSource world,TilePosc pos){return LegacyFluidBoundary.visualMaterial(((BlockModelFluid)(Object)this).block,world,pos);}
}
