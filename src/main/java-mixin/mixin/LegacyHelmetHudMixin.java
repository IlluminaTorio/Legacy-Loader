package com.legacybridge.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.hud.HudIngame;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HudIngame.class)
public abstract class LegacyHelmetHudMixin {
    @Shadow protected Minecraft mc;
    @Inject(method="renderGameOverlay(FZII)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/hud/HudIngame;updateAcidOverlayForFrame(IIF)V"),require=1)
    private void legacy$forgePre(float partialTicks,boolean flag,int mouseX,int mouseY,CallbackInfo ci){com.legacybridge.client.LegacyForgeHud.render(mc,partialTicks,flag,mouseX,mouseY,true);}
    @Inject(method="renderGameOverlay(FZII)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Lighting;disable()V",ordinal=0),require=1)
    private void legacy$aetherOverlay(float partialTicks,boolean flag,int mouseX,int mouseY,CallbackInfo ci){com.legacybridge.client.LegacyAetherHud.overlay(mc);}
    @Inject(method="renderGameOverlay(FZII)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Lighting;disable()V",ordinal=0),require=1)
    private void legacy$forgePost(float partialTicks,boolean flag,int mouseX,int mouseY,CallbackInfo ci){com.legacybridge.client.LegacyForgeHud.render(mc,partialTicks,flag,mouseX,mouseY,false);com.legacybridge.client.LegacyMinecartRecorderHud.render(mc);}
    @Inject(method="renderGameOverlay(FZII)V",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/hud/HudIngame;updateAcidOverlayForFrame(IIF)V"),require=1)
    private void legacy$helmet(float partialTicks,boolean flag,int mouseX,int mouseY,CallbackInfo ci){
        com.legacybridge.client.LegacyAetherHud.effects(mc);
        com.legacybridge.client.LegacyHelmetHud.render(mc);
        com.legacybridge.client.LegacyMinerHelmetHud.render(mc);
        com.legacybridge.client.LegacyMoonHud.render(mc);
        com.legacybridge.client.LegacyPainHud.render(mc);
        com.legacybridge.client.LegacyScoreHud.render(mc);
        com.legacybridge.client.LegacyYatCClient.hud(mc);
        com.legacybridge.client.LegacyXieHud.render(mc);
        com.legacybridge.client.LegacyScubaHud.render(mc);
        com.legacybridge.client.LegacyReiMinimapClient.render(mc);
    }
}
