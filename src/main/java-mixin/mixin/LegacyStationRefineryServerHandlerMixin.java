package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyStationRefineryServer;
import com.legacybridge.bridge.LegacyStationPipeServer;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.net.packet.Packet;
import com.legacybridge.bridge.LegacyStationRefineryProtocol;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PacketHandlerServer.class,remap=false)
public abstract class LegacyStationRefineryServerHandlerMixin {
    @Shadow private PlayerServer playerEntity;
    @Inject(method="sendPacket(Lnet/minecraft/core/net/packet/Packet;)V",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$refuseUnwrappedOriginalBC(Packet packet,CallbackInfo ci){if(LegacyStationPipeServer.initial(playerEntity,packet)||LegacyStationRefineryProtocol.unwrapped(packet))ci.cancel();}
    @Inject(method="handlePackets",at=@At("TAIL"),require=1)
    private void ll$pipePending(CallbackInfo ci){LegacyStationPipeServer.tick(playerEntity,(PacketHandlerServer)(Object)this);}
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$sourceRefineryHandshake(PacketCustomPayload payload,CallbackInfo ci){if(LegacyStationPipeServer.receive(playerEntity,(PacketHandlerServer)(Object)this,payload)||LegacyStationRefineryServer.receive(playerEntity,(PacketHandlerServer)(Object)this,payload))ci.cancel();}
}
