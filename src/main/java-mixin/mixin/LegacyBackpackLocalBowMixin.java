package com.legacybridge.mixin;
import com.legacybridge.client.LegacyBackpackLocalCompat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ItemBow.class,remap=false)public class LegacyBackpackLocalBowMixin {
 @Inject(method="onUse",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$localQuiver(ItemStack self,World w,Player p,CallbackInfoReturnable<ItemStack> cir){
  if(LegacyBackpackLocalCompat.fire(p,w,self))cir.setReturnValue(self);
 }
}
