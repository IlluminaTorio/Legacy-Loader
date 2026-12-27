package com.legacybridge.mixin;

import java.awt.image.BufferedImage;
import com.legacybridge.BridgeRuntime;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.texture.stitcher.AtlasStitcher;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=AtlasStitcher.class,remap=false)
public abstract class LegacyAtlasAlignmentMixin {
    @Unique private int legacybridge$alignment = 1;

    @Inject(method="init",at=@At("HEAD"),require=1)
    private void legacybridge$chooseAlignment(CallbackInfo ci) {
        legacybridge$alignment = 1;
        if ((Object)this != TextureRegistry.worldAtlas || BridgeRuntime.REGISTERED_MODS.isEmpty()) return;
        int levels = Math.max(0, Math.min(5, (Integer)GameSettings.MIPMAP_LEVELS.value));
        legacybridge$alignment = 1 << levels;
    }

    @Unique private int legacybridge$align(int size) {
        int align=legacybridge$alignment;
        return size <= 0 ? size : ((size+align-1)/align)*align;
    }

    @Redirect(method="init",at=@At(value="FIELD",target="Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;width:I",opcode=180),
        slice=@Slice(to=@At(value="INVOKE",target="Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;setPosition(II)V")),require=1)
    private int legacybridge$packedWidth(IconCoordinate coordinate) {
        return legacybridge$align(coordinate.width);
    }

    @Redirect(method="init",at=@At(value="FIELD",target="Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;height:I",opcode=180),
        slice=@Slice(to=@At(value="INVOKE",target="Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;setPosition(II)V")),require=1)
    private int legacybridge$packedHeight(IconCoordinate coordinate) {
        return legacybridge$align(coordinate.height);
    }


    @ModifyArgs(method="init",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/texture/Texture;setupTexture(Ljava/awt/image/BufferedImage;ZZZ)V"),require=1)
    private void legacybridge$extrudePadding(Args args) {
        BufferedImage image=args.get(0);
        boolean mipmap=args.get(3);
        if (legacybridge$alignment > 1 && mipmap) {
            AtlasStitcher atlas = (AtlasStitcher)(Object)this;
            for (IconCoordinate c : atlas.iconMap.values()) {
                if (c.width <= 0 || c.height <= 0) continue;
                int paddedWidth = legacybridge$align(c.width);
                int paddedHeight = legacybridge$align(c.height);
                if (c.iconX < 0 || c.iconY < 0 || c.iconX+paddedWidth > image.getWidth() || c.iconY+paddedHeight > image.getHeight()) continue;
                for (int dy=0;dy<paddedHeight;dy++) {
                    int start=dy<c.height?c.width:0;
                    for (int dx=start;dx<paddedWidth;dx++) {
                        int sx=c.iconX+Math.min(dx,c.width-1);
                        int sy=c.iconY+Math.min(dy,c.height-1);
                        image.setRGB(c.iconX+dx,c.iconY+dy,image.getRGB(sx,sy));
                    }
                }
            }
        }
    }
}
