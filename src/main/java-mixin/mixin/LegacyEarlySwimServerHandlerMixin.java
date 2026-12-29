package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyEarlySwimServer;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PacketHandlerServer.class)
public abstract class LegacyEarlySwimServerHandlerMixin {
    @Shadow private PlayerServer playerEntity;
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$swimIntent(PacketCustomPayload payload,CallbackInfo ci){if(com.legacybridge.LegacyRedPowerSettingsServer.receive(playerEntity,payload)||com.legacybridge.LegacyMountedInputServer.receive(playerEntity,payload)||LegacyEarlySwimServer.receive(playerEntity,payload))ci.cancel();}
}
