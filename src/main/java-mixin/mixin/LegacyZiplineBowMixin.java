package com.legacybridge.mixin;
import com.legacybridge.LegacyZiplineCompat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ItemBow.class,remap=false)public abstract class LegacyZiplineBowMixin{
 @Inject(method="onUse",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$originalRopeArrow(ItemStack stack,World world,Player player,CallbackInfoReturnable<ItemStack> cir){
  if(LegacyZiplineCompat.bow(stack,world,player))cir.setReturnValue(stack);
 }
}
