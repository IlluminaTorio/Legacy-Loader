package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyEarlySwimServer;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PlayerServer.class)
public abstract class LegacyEarlySwimServerPlayerMixin {
    @Inject(method="tick()V",at=@At("TAIL"),require=1)
    private void lb$swimAuthority(CallbackInfo ci){LegacyEarlySwimServer.tick((PlayerServer)(Object)this);}
}
