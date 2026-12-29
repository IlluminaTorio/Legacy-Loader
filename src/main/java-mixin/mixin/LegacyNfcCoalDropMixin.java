package com.legacybridge.mixin;

import net.minecraft.core.block.BlockLogicOreCoal;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=BlockLogicOreCoal.class,remap=false)
public abstract class LegacyNfcCoalDropMixin {
    @Inject(method="getBreakResult",at=@At("RETURN"),cancellable=true,require=1)
    private void lb$nfcCoal(World world,EnumDropCause cause,int data,TileEntity tile,CallbackInfoReturnable<ItemStack[]> ci){
        var old=ci.getReturnValue();var result=com.legacybridge.bridge.LegacyNfcOreProgression.replaceCoal(old);
        if(result!=old)ci.setReturnValue(result);
    }
}
