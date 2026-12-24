package com.legacybridge.mixin;
import net.minecraft.core.item.*;
import net.minecraft.core.world.World;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemFood.class)
public abstract class LegacyStackablesFoodMixin{
 @Inject(method="onUse",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceStackedFood(ItemStack stack,World world,Player player,CallbackInfoReturnable<ItemStack> cir){
  if(com.legacybridge.LegacyXieCompat.feedNative(stack,world,player,((ItemFood)(Object)this).getHealAmount(stack))){cir.setReturnValue(stack);return;}
  if(com.legacybridge.LegacyBetterFoodCompat.blocked(stack,player)||com.legacybridge.LegacyStackablesCompat.blockedFood(stack))cir.setReturnValue(stack);
 }
}
