package com.legacybridge.mixin;
import com.legacybridge.LegacyZiplineCompat;
import net.minecraft.client.render.WorldRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=WorldRenderer.class,remap=false)public abstract class LegacyZiplineCameraMixin{
 @Inject(method="orientCamera",at=@At("HEAD"),require=1)
 private void lb$sourceCamera(Matrix4f matrix,float partialTick,CallbackInfoReturnable<Matrix4f> cir){LegacyZiplineCompat.camera(matrix,partialTick);}
}
