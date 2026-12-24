package com.legacybridge.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(WorldRenderer.class)
public abstract class LegacyMultiMineRenderMixin{
 @Inject(method="renderWorld",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/RenderGlobal;renderEntities(Lnet/minecraft/client/render/camera/ICamera;F)V",shift=At.Shift.AFTER),require=1)
 private void lb$drawSavedCracks(float delta,long cutoff,CallbackInfo ci){
  if(!com.legacybridge.client.LegacyCCTVFeed.rendering())com.legacybridge.client.LegacyMultiMineClient.render(Minecraft.getMinecraft(),delta);
 }
}
