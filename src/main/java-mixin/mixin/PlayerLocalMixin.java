package com.legacybridge.mixin;

import com.legacybridge.client.BlockRenderCommand;
import com.legacybridge.Logger;
import net.minecraft.client.entity.player.PlayerLocal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;







@Mixin(PlayerLocal.class)
public class PlayerLocalMixin {

    @Inject(method = "sendChatMessage", at = @At("HEAD"), cancellable = true)
    private void lb$blockRender(String s, CallbackInfo ci) {
        try {
            if (s != null && s.trim().toLowerCase().startsWith("/blockrender")) {
                if (BlockRenderCommand.tryHandle(s, (PlayerLocal) (Object) this)) {
                    ci.cancel();
                }
            }
        } catch (Throwable t) {
            Logger.warn("[blockrender] chat intercept failed: " + t);
        }
    }
    @Inject(method="addStat",at=@At("HEAD"),cancellable=true)
    private void lb$legacyAetherAchievement(net.minecraft.core.achievement.stat.Stat stat,int amount,CallbackInfo ci){
        var player=(PlayerLocal)(Object)this;
        var mc=net.minecraft.client.Minecraft.getMinecraft();
        if(amount<=0||mc==null||!mc.isMultiplayerWorld()||!com.legacybridge.LegacyAetherAchievementCompat.isOriginal(stat))return;
        var achievement=(net.minecraft.core.achievement.Achievement)stat;
        if(mc.statsCounter.isUnlocked(achievement)){ci.cancel();return;}
        if(achievement.parent==null||mc.statsCounter.isUnlocked(achievement.parent))
            com.legacybridge.BridgeRuntime.shimPlaySoundFX("aether.sound.other.achievement.achievementGen",1f,1f);
    }
}
