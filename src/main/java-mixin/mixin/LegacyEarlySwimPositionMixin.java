package com.legacybridge.mixin;
import com.legacybridge.client.LegacyEarlySwimClient;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerLocalMultiplayer.class)
public abstract class LegacyEarlySwimPositionMixin {
    @Inject(method="sendPosition()V",at=@At("HEAD"),require=1)
    private void lb$swimBeforeMotion(CallbackInfo ci){LegacyEarlySwimClient.beforePosition((PlayerLocalMultiplayer)(Object)this);com.legacybridge.client.LegacyMountedInputClient.beforePosition((PlayerLocalMultiplayer)(Object)this);}
}
