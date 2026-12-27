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
    @Inject(method="populate(Lnet/minecraft/core/world/pos/ChunkPosc;)V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/generate/chunk/ChunkGenerator;decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",shift=At.Shift.AFTER),locals=LocalCapture.CAPTURE_FAILSOFT,require=0,expect=1)
    private void lb$stationDecoration(ChunkPosc requested,CallbackInfo ci,Chunk chunk){LegacyStationWorldGen.decorate(chunk);}
}
