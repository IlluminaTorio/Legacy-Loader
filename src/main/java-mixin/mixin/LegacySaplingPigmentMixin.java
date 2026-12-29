package com.legacybridge.mixin;

import com.legacybridge.client.LegacySaplingPigments;
import java.awt.image.BufferedImage;
import net.minecraft.client.render.texture.stitcher.AtlasStitcher;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AtlasStitcher.class)
public abstract class LegacySaplingPigmentMixin {
    @Inject(method="getImage", at=@At("RETURN"), cancellable=true)
    private void legacybridge$restoreSaplingPigment(String layer, IconCoordinate icon, CallbackInfoReturnable<BufferedImage> cir) {
        if ((Object)this != TextureRegistry.worldAtlas || !"color".equals(layer)) return;
        BufferedImage source=cir.getReturnValue();
        BufferedImage restored=LegacySaplingPigments.repair(icon.namespaceId.toString(),source);
        if (restored!=source) cir.setReturnValue(restored);
    }
}
