package com.legacybridge.mixin;
import com.legacybridge.LegacyPlayerAPIMovement;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Player.class,remap=false)
public abstract class LegacyPlayerAPIMovementMixin {
    @Inject(method="moveEntityWithHeading",at=@At("HEAD"),cancellable=true,require=1)
    private void legacy$heading(float strafe,float forward,CallbackInfo ci){if(LegacyPlayerAPIMovement.heading((Player)(Object)this,strafe,forward))ci.cancel();}
    @Inject(method="tick",at=@At("HEAD"),require=1)
    private void legacy$beforeTick(CallbackInfo ci){LegacyPlayerAPIMovement.beforeUpdate((Player)(Object)this);}
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void legacy$afterTick(CallbackInfo ci){LegacyPlayerAPIMovement.afterUpdate((Player)(Object)this);}
    @Inject(method="setupScale",at=@At("TAIL"),require=1)
    private void legacy$sourceHeight(CallbackInfo ci){LegacyPlayerAPIMovement.applySourceHeight((Player)(Object)this);}
    @Inject(method="isSneaking",at=@At("RETURN"),cancellable=true,require=1)
    private void legacy$sneaking(CallbackInfoReturnable<Boolean> cir){cir.setReturnValue(LegacyPlayerAPIMovement.isSneaking((Player)(Object)this,cir.getReturnValue()));}
}
