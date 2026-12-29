package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyStationWorldGen;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.chunk.provider.ChunkProviderThreaded;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ChunkProviderThreaded.class,remap=false)
public class LegacyStationDecorationThreadedMixin {
    @org.spongepowered.asm.mixin.Shadow private java.util.Map<net.minecraft.core.world.pos.ChunkPos,Chunk> loadedChunks;
    @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final protected net.minecraft.core.world.World world;
    @Inject(method="handleDecoration",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$preventRecursiveSourceDecoration(Chunk chunk,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir){
        if(LegacyStationWorldGen.decorating(world))cir.setReturnValue(false);
    }
    @Inject(method="addChunk",at=@At("TAIL"),require=1)
    private void ll$bnbLoaded(Chunk chunk,CallbackInfo ci){
        synchronized(loadedChunks){com.legacybridge.bridge.LegacyBnbStructures.afterLoad(chunk);}
    }
    @Inject(method="decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/generate/chunk/ChunkGenerator;decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",shift=At.Shift.BEFORE),require=0,expect=1)
    private void lb$stationBiomeFeatures(Chunk chunk,CallbackInfo ci){LegacyStationWorldGen.decorateBiomeFeatures(chunk);}
    @Inject(method="decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/generate/chunk/ChunkGenerator;decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",shift=At.Shift.AFTER),require=0,expect=1)
    private void lb$stationDecoration(Chunk chunk,CallbackInfo ci){LegacyStationWorldGen.decorate(chunk);}
}
