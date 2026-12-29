package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyStationPacketQuarantine;
import net.minecraft.core.net.NetworkManager;
import net.minecraft.core.net.packet.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=NetworkManager.class,remap=false)
public abstract class LegacyStationPacketQuarantineMixin {
    @Inject(method="addToSendQueue(Lnet/minecraft/core/net/packet/Packet;)V",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$quarantineOriginalSourcePacket(Packet packet,CallbackInfo ci){if(LegacyStationPacketQuarantine.refuse(packet))ci.cancel();}
}
