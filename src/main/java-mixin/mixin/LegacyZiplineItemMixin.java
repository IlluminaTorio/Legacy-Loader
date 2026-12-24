package com.legacybridge.mixin;
import com.legacybridge.LegacyZiplineCompat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Item.class,remap=false)public abstract class LegacyZiplineItemMixin{
 @Inject(method="onUseOnBlock",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceLeather(ItemStack stack,World world,Player player,TilePosc pos,Side side,double x,double y,CallbackInfoReturnable<Boolean> cir){
  if(LegacyZiplineCompat.leather(stack,world,player,pos,side))cir.setReturnValue(true);
 }
}
