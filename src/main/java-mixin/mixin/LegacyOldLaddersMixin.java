package com.legacybridge.mixin;
import com.legacybridge.LegacyOldLaddersCompat;
import net.minecraft.core.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Mob.class,remap=false)
public abstract class LegacyOldLaddersMixin {
 @Inject(method="canClimb()Z",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$sourceOneBlockGap(CallbackInfoReturnable<Boolean> ci){
  if(!ci.getReturnValue()&&LegacyOldLaddersCompat.above((Mob)(Object)this))ci.setReturnValue(true);
 }
}
