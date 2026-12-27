package com.legacybridge.mixin;
import com.legacybridge.LegacyPlayerAPIMovement;
import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Entity.class,remap=false)
public abstract class LegacyPlayerAPIEntityMotionMixin {
    @Inject(method="move",at=@At("HEAD"),cancellable=true,require=1)
    private void legacy$beforeMove(double x,double y,double z,CallbackInfo ci){if(LegacyPlayerAPIMovement.beforeMove((Entity)(Object)this,x,y,z))ci.cancel();}
    @Inject(method="move",at=@At("RETURN"),require=1)
    private void legacy$afterMove(double x,double y,double z,CallbackInfo ci){LegacyPlayerAPIMovement.afterMove((Entity)(Object)this,x,y,z);}
}
