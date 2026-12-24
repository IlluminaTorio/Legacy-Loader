package com.legacybridge.mixin;
import net.minecraft.core.crafting.LookupFuelFurnace;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
                                                                          
                                                                               
@Mixin(LookupFuelFurnace.class)
public abstract class LegacyNativeFuelMixin{
 @Inject(method="getFuelYield(Lnet/minecraft/core/item/ItemStack;)I",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$sourceFuel(ItemStack stack,CallbackInfoReturnable<Integer> ci){if(!((Object)this instanceof net.minecraft.core.crafting.LookupFuelFurnaceBlast)&&ci.getReturnValue()==0&&stack!=null){int time=com.legacybridge.LegacyFuelCallbacks.burnTimeNative(stack);if(time>0)ci.setReturnValue(time);}}
}
