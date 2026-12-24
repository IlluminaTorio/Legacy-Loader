package com.legacybridge.mixin;

import com.legacybridge.LegacyForgeHighlightRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.RenderGlobal;
import net.minecraft.client.render.camera.ICamera;
import net.minecraft.core.util.phys.HitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderGlobal.class, remap = false)
public abstract class ForgeHighlightMixin {
    @Shadow @Final private Minecraft mc;

    @Inject(method = "drawSelectionBox(Lnet/minecraft/client/render/camera/ICamera;Lnet/minecraft/core/util/phys/HitResult;F)V",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void legacybridge$dispatch(ICamera camera, HitResult hit, float partialTick, CallbackInfo ci) {
        if (!GameSettings.IMMERSIVE_MODE.drawOutline() || GameSettings.BLOCK_OUTLINE_WIDTH.get() <= 0.01f) return;
        if (!forge.ForgeHooksClient.hasHighlightHandlers()) return;
        if (LegacyForgeHighlightRenderer.dispatch(mc, (RenderGlobal)(Object)this, camera, hit, 0, partialTick)) ci.cancel();
    }
}
