package com.legacybridge.mixin;
import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import net.minecraft.core.world.type.overworld.WorldTypeOverworldB173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(WorldTypeOverworldB173.class)
public abstract class LegacyNoBiomesWorldTypeMixin{
 @Inject(method="createChunkGenerator",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceGenerator(World w,CallbackInfoReturnable<ChunkGenerator> ci){var gen=com.legacybridge.LegacyNoBiomesCompat.generator(w);if(gen!=null)ci.setReturnValue(gen);}
}
