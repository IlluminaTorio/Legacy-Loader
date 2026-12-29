package com.legacybridge.mixin;
import com.legacybridge.compat.catalyst1.TileGuiServer;
import net.minecraft.core.net.packet.PacketContainerClick;
import net.minecraft.core.net.packet.PacketContainerClose;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PacketHandlerServer.class)
public abstract class Catalyst1TileGuiServerHandlerMixin {
    @Shadow private PlayerServer playerEntity;
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$catalystHello(PacketCustomPayload payload,CallbackInfo ci){if(com.legacybridge.bridge.LegacyMachineBridgeServer.receive(playerEntity,payload)||com.legacybridge.LegacyBetaGuiServer.receive(playerEntity,payload)||TileGuiServer.receive(playerEntity,payload))ci.cancel();}
    @Inject(method="handleContainerClick",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$catalystClick(PacketContainerClick packet,CallbackInfo ci){if(playerEntity.containerMenu instanceof com.legacybridge.LegacyBetaMenu||TileGuiServer.rejectClick(playerEntity))ci.cancel();}
    @Inject(method="handleContainerClose",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$catalystClose(PacketContainerClose packet,CallbackInfo ci){if(com.legacybridge.LegacyBetaGuiServer.staleClose(playerEntity,packet.windowId)||TileGuiServer.staleClose(playerEntity,packet.windowId))ci.cancel();}
}
