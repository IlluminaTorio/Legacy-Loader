package com.legacybridge.mixin;
import com.legacybridge.LegacyWorldGen;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.perlin.nether.ChunkDecoratorNether;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ChunkDecoratorNether.class,remap=false)
public class NetherFeatureDecoratorMixin {
    @Inject(method="postDecorate(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/chunk/Chunk;)V",at=@At("TAIL"),require=1)
    private void lb$legacyGen(World world, Chunk chunk, CallbackInfo ci) {
        com.legacybridge.NetherCraftCompat.decorate(world, chunk);
        LegacyWorldGen.onDecorateNether(chunk);
    }
}
