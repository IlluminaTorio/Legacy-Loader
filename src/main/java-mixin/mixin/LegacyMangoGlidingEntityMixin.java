package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoAnimalCompat;
import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=Entity.class,remap=false)public abstract class LegacyMangoGlidingEntityMixin {
 @Inject(method="getRidingHeight()D",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$mangoGliderHeight(CallbackInfoReturnable<Double> ci){

  if(LegacyMangoAnimalCompat.held((Entity)(Object)this))ci.setReturnValue(0.22);
 }
}
