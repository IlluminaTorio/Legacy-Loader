package com.legacybridge.mixin;
import com.legacybridge.client.LegacyLightnikRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.LightmapHelper;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=LightmapHelper.class,remap=false)
public abstract class LegacyLightnikLightmapMixin {
 @Shadow @Final private Minecraft mc;
 @Shadow @Final private int[] lightmapData;
 @Inject(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/LightmapHelper;setLightmapTextureData([I)V",shift=At.Shift.BEFORE),require=1)
 private void legacybridge$applyOriginalLightnik(float partialTick,CallbackInfo ci){if(!mc.fullbright)LegacyLightnikRender.adjust(mc.currentWorld,lightmapData);}
}
