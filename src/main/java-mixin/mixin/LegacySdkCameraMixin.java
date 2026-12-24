package com.legacybridge.mixin;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=WorldRenderer.class,remap=false) public class LegacySdkCameraMixin{
 @Inject(method="getFOVModifier",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$sdkTelescope(float tick,boolean modified,CallbackInfoReturnable<Float> cir){
  if(modified)cir.setReturnValue(com.legacybridge.client.LegacySdkClient.telescopeFov(cir.getReturnValue()));
 }
}
