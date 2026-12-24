package com.legacybridge.mixin;
import com.legacybridge.LegacyAdvancedSurvivalCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScreenGameOver;
import net.minecraft.core.player.gamemode.Gamemodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(value=ScreenGameOver.class,remap=false)
public abstract class LegacyAdvancedSurvivalDeathMixin {
 @ModifyArg(method="init",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/ButtonElement;<init>(IIILjava/lang/String;)V",ordinal=0),index=3,require=1)
 private String lb$originalRespawn(String label){
   var p=Minecraft.getMinecraft().thePlayer;
   return LegacyAdvancedSurvivalCompat.active()&&p!=null&&p.getGamemode()!=Gamemodes.HARDCORE&&p.getGamemode()!=Gamemodes.SPECTATOR?"Survive Again":label;
 }
}
