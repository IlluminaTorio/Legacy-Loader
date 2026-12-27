package com.legacybridge.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenPhotoMode;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;



@Mixin(value=WorldRenderer.class, remap=false)
public abstract class LegacyBetaCameraMixin {
    @Shadow public Minecraft mc;


    @Unique public double cameraZoom = 1.0;
    @Unique public double cameraYaw = 0.0;
    @Unique public double cameraPitch = 0.0;

    @Unique private boolean lb$legacyCameraActive() {
        return mc != null && mc.currentWorld != null
                && !(mc.currentScreen instanceof ScreenPhotoMode)
                && Double.isFinite(cameraZoom) && Float.isFinite((float)cameraZoom)
                && cameraZoom > 0.0 && cameraZoom != 1.0;
    }

    @Unique private void lb$legacyProjection(Matrix4f projection) {
        if (!lb$legacyCameraActive()) return;

        double x = Double.isFinite(cameraYaw) && Float.isFinite((float)cameraYaw) ? cameraYaw : 0.0;
        double y = Double.isFinite(cameraPitch) && Float.isFinite((float)cameraPitch) ? cameraPitch : 0.0;
        projection.scaleLocal((float)cameraZoom, (float)cameraZoom, 1.0f);
        projection.translateLocal((float)x, (float)-y, 0.0f);
    }

    @Inject(method="getProjectionMatrix", at=@At("RETURN"), require=1)
    private void lb$legacyWorldProjection(Matrix4f matrix, float partialTick,
                                          CallbackInfoReturnable<Matrix4f> cir) {
        lb$legacyProjection(cir.getReturnValue());
    }



    @Inject(method="renderWorld", at=@At(value="INVOKE",
            target="Lnet/minecraft/client/render/RenderGlobal;renderClouds(F)V"), require=1)
    private void lb$legacyCloudProjection(float partialTicks, long deadline, CallbackInfo ci) {
        lb$legacyProjection(GLRenderer.projectionM4f());
    }


    @Inject(method="renderHand", at=@At("HEAD"), cancellable=true, require=1)
    private void lb$legacyHandVisibility(float partialTick, CallbackInfo ci) {
        if (lb$legacyCameraActive()) ci.cancel();
    }
}
