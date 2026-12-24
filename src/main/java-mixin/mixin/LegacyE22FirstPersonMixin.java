package com.legacybridge.mixin;
import com.legacybridge.client.LegacyE22Visuals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.ItemRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ItemRenderer.class,remap=false)
public abstract class LegacyE22FirstPersonMixin {
 @Shadow @Final private Minecraft mc;
 @Shadow public abstract float getEquippedProgress(float pt);
 @Inject(method="renderItemInFirstPerson",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Lighting;disable()V"),require=1)
 private void lb$offhand(float pt,CallbackInfo ci){if(mc.thePlayer!=null)LegacyE22Visuals.firstPerson(GLRenderer.getTessellator(),mc.thePlayer,pt,getEquippedProgress(pt));}
}
