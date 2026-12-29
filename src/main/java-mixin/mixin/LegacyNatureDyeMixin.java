package com.legacybridge.mixin;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.*;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemDye.class)
public abstract class LegacyNatureDyeMixin{
 @Inject(method="onUseOnBlock",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceBoneMeal(ItemStack stack,World w,Player p,TilePosc pos,Side side,double x,double y,CallbackInfoReturnable<Boolean> ci){if(com.legacybridge.LegacyStationFertilizer.apply(stack,w,p,pos,side)){ci.setReturnValue(true);return;}if(com.legacybridge.LegacyXieCompat.fertilize(stack,w,p,pos)){ci.setReturnValue(true);return;}if(com.legacybridge.LegacyNatureOverhaul.boneMeal(w,pos,p,stack))ci.setReturnValue(true);}
}
