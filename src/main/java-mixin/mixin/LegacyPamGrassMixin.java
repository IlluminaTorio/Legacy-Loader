package com.legacybridge.mixin;

import com.legacybridge.LegacyPamHarvestCompat;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicTallGrass;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

                                                                                                           
@Mixin(value=BlockLogicTallGrass.class,remap=false)
public abstract class LegacyPamGrassMixin {
    @Inject(method="getBreakResult(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;ILnet/minecraft/core/block/entity/TileEntity;)[Lnet/minecraft/core/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$pamGrass(World world,EnumDropCause cause,int meta,TileEntity te,CallbackInfoReturnable<ItemStack[]> ci) {
        ItemStack[] result=LegacyPamHarvestCompat.grassDrops((BlockLogic)(Object)this,world,cause);
        if(result!=null)ci.setReturnValue(result);
    }
}
