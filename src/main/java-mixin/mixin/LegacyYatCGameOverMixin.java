package com.legacybridge.mixin;
import net.minecraft.client.gui.ScreenGameOver;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(ScreenGameOver.class)
public abstract class LegacyYatCGameOverMixin {
 @Redirect(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/client/entity/player/PlayerLocal;getScore()I"),require=0)
 private int lb$yatcScore(net.minecraft.client.entity.player.PlayerLocal p){return com.legacybridge.LegacyYatCCompat.active(p)?com.legacybridge.LegacyYatCCompat.score():p.getScore();}
}
