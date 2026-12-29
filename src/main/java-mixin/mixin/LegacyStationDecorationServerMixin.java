package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyStationWorldGen;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.server.world.chunk.provider.ChunkProviderServer;
import net.minecraft.core.world.pos.ChunkPosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value=ChunkProviderServer.class,remap=false)
public class LegacyStationDecorationServerMixin {
    @Inject(method="prepareChunk(Lnet/minecraft/core/world/pos/ChunkPosc;Z)Lnet/minecraft/core/world/chunk/Chunk;",at=@At("RETURN"),require=1)
    private void ll$bnbLoaded(ChunkPosc pos,boolean priority,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Chunk> cir){
        com.legacybridge.bridge.LegacyBnbStructures.afterLoad(cir.getReturnValue());
    }
    @Inject(method="populate(Lnet/minecraft/core/world/pos/ChunkPosc;)V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/generate/chunk/ChunkGenerator;decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",shift=At.Shift.BEFORE),locals=LocalCapture.CAPTURE_FAILSOFT,require=0,expect=1)
    private void lb$stationBiomeFeatures(ChunkPosc requested,CallbackInfo ci,Chunk chunk){LegacyStationWorldGen.decorateBiomeFeatures(chunk);}
    @Inject(method="populate(Lnet/minecraft/core/world/pos/ChunkPosc;)V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/generate/chunk/ChunkGenerator;decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",shift=At.Shift.AFTER),locals=LocalCapture.CAPTURE_FAILSOFT,require=0,expect=1)
    private void lb$stationDecoration(ChunkPosc requested,CallbackInfo ci,Chunk chunk){LegacyStationWorldGen.decorate(chunk);}
}
