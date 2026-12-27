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
    @Inject(method="decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/generate/chunk/ChunkGenerator;decorate(Lnet/minecraft/core/world/chunk/Chunk;)V",shift=At.Shift.AFTER),require=0,expect=1)
    private void lb$stationDecoration(Chunk chunk,CallbackInfo ci){LegacyStationWorldGen.decorate(chunk);}
}
