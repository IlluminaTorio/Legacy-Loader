package com.legacybridge.mixin;
import com.legacybridge.client.LegacyStationRefineryClient;
import com.legacybridge.client.LegacyStationPipeClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.net.packet.PacketLogin;
import net.minecraft.core.net.packet.PacketChunkVisibility;
import net.minecraft.core.net.packet.PacketBlockRegionUpdate;
import net.minecraft.core.net.packet.Packet;
import com.legacybridge.bridge.LegacyStationRefineryProtocol;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=PacketHandlerClient.class,remap=false)
public abstract class LegacyStationRefineryClientHandlerMixin {
    @Shadow @Final private Minecraft mc;
    @Inject(method="handleLogin",at=@At("RETURN"),require=1)
    private void ll$sourceRefineryLogin(PacketLogin packet,CallbackInfo ci){LegacyStationRefineryClient.login((PacketHandlerClient)(Object)this,mc);LegacyStationPipeClient.login((PacketHandlerClient)(Object)this,mc);}
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void ll$sourceRefineryTick(CallbackInfo ci){LegacyStationRefineryClient.tick((PacketHandlerClient)(Object)this,mc);LegacyStationPipeClient.tick((PacketHandlerClient)(Object)this,mc);}
    @Inject(method="disconnect",at=@At("HEAD"),require=1)
    private void ll$sourceRefineryDisconnect(CallbackInfo ci){LegacyStationRefineryClient.disconnect((PacketHandlerClient)(Object)this);LegacyStationPipeClient.disconnect((PacketHandlerClient)(Object)this);}
    @Inject(method="addToSendQueue(Lnet/minecraft/core/net/packet/Packet;)V",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$refuseUnwrappedOriginalBC(Packet packet,CallbackInfo ci){if(LegacyStationRefineryProtocol.unwrapped(packet))ci.cancel();}
    @Inject(method="handleChunkVisibility",at=@At("RETURN"),require=1)
    private void ll$pipeChunk(PacketChunkVisibility p,CallbackInfo ci){LegacyStationPipeClient.chunkVisibility((PacketHandlerClient)(Object)this,mc,p);}
    @Inject(method="handleBlockRegionUpdate",at=@At("RETURN"),require=1)
    private void ll$pipeRegion(PacketBlockRegionUpdate p,CallbackInfo ci){LegacyStationPipeClient.regionApplied((PacketHandlerClient)(Object)this,mc,p);}
    @Inject(method="handleCustomPayload",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$sourceRefineryState(PacketCustomPayload packet,CallbackInfo ci){if(LegacyStationPipeClient.receive((PacketHandlerClient)(Object)this,mc,packet)||LegacyStationRefineryClient.receive((PacketHandlerClient)(Object)this,mc,packet))ci.cancel();}
}
