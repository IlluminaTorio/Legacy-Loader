package com.legacybridge.mixin;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(WorldRenderer.class)
public abstract class LegacyCCTVRenderMixin{
 @Inject(method="renderWorld",at=@At("HEAD"),require=1)
 private void lb$cameraFeed(float delta,long cutoff,CallbackInfo ci){
  com.legacybridge.client.LegacyCCTVFeed.beforeWorld((WorldRenderer)(Object)this,delta);
 }
}
