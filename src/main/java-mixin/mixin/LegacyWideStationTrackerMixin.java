package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyWideStationState;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.server.entity.player.PlayerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(targets="net.minecraft.server.player.PlayerManager$PlayerInstance")
public abstract class LegacyWideStationTrackerMixin{
    @Shadow @Final private List<PlayerServer> players;
    @Shadow @Final private int chunkX;
    @Shadow @Final private int chunkZ;
    @Shadow public abstract void sendPacketToPlayersInInstance(Packet packet);
    @Inject(method="tick",at=@At("TAIL"),require=1)
    private void lb$stationWideUpdates(CallbackInfo ci){
        if(!LegacyWideStationState.present()||players.isEmpty())return;
        var world=players.get(0).world;if(world==null||!world.isChunkLoaded(chunkX,chunkZ))return;
        for(var extension:LegacyWideStationState.takeChanges(world.getChunk(new ChunkPos(chunkX,chunkZ),false)))sendPacketToPlayersInInstance(extension);
    }
}
