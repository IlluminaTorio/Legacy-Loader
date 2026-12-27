package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyFarChunkAccess;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.provider.ChunkProviderThreaded;
import net.minecraft.core.world.pos.ChunkPosc;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkProviderThreaded.class)
public abstract class LegacyFarChunkProviderMixin {
    @Shadow @Final protected World world;
    @Shadow protected abstract boolean isChunkValid(ChunkPosc pos);


    @Redirect(method="provideChunk", at=@At(value="FIELD",
            target="Lnet/minecraft/core/world/World;findingSpawnPoint:Z",
            opcode=Opcodes.GETFIELD), require=2)
    private boolean legacybridge$explicitFarStorageSync(World queriedWorld, ChunkPosc requested, boolean priority) {
        return queriedWorld.findingSpawnPoint || LegacyFarChunkAccess.forceExact(queriedWorld,requested);
    }




    @Redirect(method="tick", at=@At(value="INVOKE",
            target="Lnet/minecraft/core/world/chunk/provider/ChunkProviderThreaded;isChunkValid(Lnet/minecraft/core/world/pos/ChunkPosc;)Z"))
    private boolean legacybridge$keepActiveTileMenu(ChunkProviderThreaded provider, ChunkPosc pos) {
        return isChunkValid(pos) || LegacyFarChunkAccess.isPinned(world,pos.x(),pos.z());
    }
}
