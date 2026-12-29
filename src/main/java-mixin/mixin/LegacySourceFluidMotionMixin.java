package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyNyaFluidPairs;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=Entity.class,remap=false)
public abstract class LegacySourceFluidMotionMixin {
    @Inject(method="checkAndHandleWater",at=@At("RETURN"),cancellable=true,require=1)
    private void ll$swim(boolean addVelocity,CallbackInfoReturnable<Boolean> ci){
        if(!ci.getReturnValueZ()&&LegacyNyaFluidPairs.swim((Entity)(Object)this,addVelocity))ci.setReturnValue(true);
    }
    @Inject(method="isUnderAcidOrWater",at=@At("RETURN"),cancellable=true,require=1)
    private void ll$drown(CallbackInfoReturnable<Boolean> ci){
        if(!ci.getReturnValueZ()&&((Object)this) instanceof Mob mob&&LegacyNyaFluidPairs.drowning(mob))ci.setReturnValue(true);
    }
}
