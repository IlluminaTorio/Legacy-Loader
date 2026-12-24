package com.legacybridge.mixin;
import com.legacybridge.LegacyZiplineCompat;
import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Entity.class,remap=false)public abstract class LegacyZiplineMovementMixin {
 @Inject(method="move(DDD)V",at=@At("HEAD"),require=1)private void lb$zipMoveStart(double x,double y,double z,CallbackInfo ci){LegacyZiplineCompat.enterMove((Entity)(Object)this);}
 @Inject(method="move(DDD)V",at=@At("RETURN"),require=1)private void lb$zipMoveEnd(double x,double y,double z,CallbackInfo ci){LegacyZiplineCompat.leaveMove();}
}
