package com.legacybridge.mixin;
import com.legacybridge.bridge.Legacy73HudSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.gui.hud.component.HudComponentHealthBar;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HudComponentHealthBar.class)
public abstract class Legacy73HealthSkinMixin {
    @Unique private String lb$healthSkin;
    @Inject(method="render",at=@At("HEAD"),require=1)
    private void lb$chooseOriginalSkin(HudIngame hud,int width,int height,float partial,CallbackInfo ci){
        Minecraft mc=Minecraft.getMinecraft();
        lb$healthSkin=mc==null?null:Legacy73HudSkin.activeNamespace(mc.thePlayer);
    }
    @ModifyArg(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/texture/stitcher/TextureRegistry;getTexture(Ljava/lang/String;)Lnet/minecraft/client/render/texture/stitcher/IconCoordinate;"),index=0,require=9)
    private String lb$preserveNativeLayout(String original){
        String replacement=Legacy73HudSkin.replacement(original,lb$healthSkin);
        return !replacement.equals(original)&&TextureRegistry.hasTexture(replacement)?replacement:original;
    }
}
