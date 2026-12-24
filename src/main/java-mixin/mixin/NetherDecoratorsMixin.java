package com.legacybridge.mixin;

import com.legacybridge.LegacyWorldGen;
import net.minecraft.core.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({
	net.minecraft.core.world.generate.chunk.perlin.nether.ChunkDecoratorNether.class,
	net.minecraft.core.world.generate.chunk.perlin.nether.b173.ChunkDecoratorNetherB173.class
})
public class NetherDecoratorsMixin {

	@Inject(method = "decorate(Lnet/minecraft/core/world/chunk/Chunk;)V", at = @At("TAIL"))
	private void lb$legacyGen(Chunk chunk, CallbackInfo ci) {
		LegacyWorldGen.onDecorateNether(chunk);
	}
}
