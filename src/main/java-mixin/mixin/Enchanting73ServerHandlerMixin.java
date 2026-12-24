package com.legacybridge.mixin;

import com.legacybridge.bridge.Enchanting73Network;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PacketHandlerServer.class)
public abstract class Enchanting73ServerHandlerMixin {
    @Shadow private PlayerServer playerEntity;
    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void legacybridge$enchanting(PacketCustomPayload payload, CallbackInfo ci) {
        if (com.legacybridge.bridge.TrainControlNetwork.receive(playerEntity, payload) || Enchanting73Network.receive(playerEntity, payload)) ci.cancel();
    }
}
