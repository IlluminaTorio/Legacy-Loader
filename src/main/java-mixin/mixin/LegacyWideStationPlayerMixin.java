package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyWideStationState;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketBlockRegionUpdate;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerServer.class)
public abstract class LegacyWideStationPlayerMixin{
    @Redirect(method="tickSendChunks",at=@At(value="INVOKE",target="Lnet/minecraft/server/net/handler/PacketHandlerServer;sendPacket(Lnet/minecraft/core/net/packet/Packet;)V"),require=1)
    private void lb$sendWideChunk(PacketHandlerServer handler,Packet packet){
        handler.sendPacket(packet);
        if(!LegacyWideStationState.present()||!(packet instanceof PacketBlockRegionUpdate region)||region.yPosition!=0||region.xSize!=16||region.ySize!=256||region.zSize!=16)return;
        var world=((PlayerServer)(Object)this).world;
        if(world==null||!world.isChunkLoaded(Math.floorDiv(region.xPosition,16),Math.floorDiv(region.zPosition,16)))return;
        var chunk=world.getChunk(new ChunkPos(Math.floorDiv(region.xPosition,16),Math.floorDiv(region.zPosition,16)),false);
        for(var extension:LegacyWideStationState.snapshot(chunk))handler.sendPacket(extension);
    }
}
