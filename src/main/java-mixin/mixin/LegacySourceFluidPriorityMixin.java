package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyNyaFluidPairs;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.block.FluidWater;
import net.minecraft.core.block.FluidLava;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={FluidWater.class,FluidLava.class},remap=false)
public abstract class LegacySourceFluidPriorityMixin {
    @Inject(method="canSpreadTo",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$stockSpread(BlockLogicFluid logic,World world,TilePos pos,Material material,CallbackInfoReturnable<Boolean> ci){
        Boolean result=LegacyNyaFluidPairs.stockSpreads(logic,world,pos);if(result!=null)ci.setReturnValue(result);
    }
}
