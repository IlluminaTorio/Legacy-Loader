package com.legacybridge.mixin;

import com.legacybridge.LegacyWorldGen;
import net.minecraft.core.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                                
   
@Mixin({
        net.minecraft.core.world.generate.chunk.perlin.overworld.ChunkDecoratorOverworld.class,
        net.minecraft.core.world.generate.chunk.perlin.overworld.b173.ChunkDecoratorOverworldB173.class,
        net.minecraft.core.world.generate.chunk.perlin.overworld.woods.ChunkDecoratorOverworldWoods.class,
        net.minecraft.core.world.generate.chunk.perlin.overworld.retro.ChunkDecoratorOverworldRetro.class,
        net.minecraft.core.world.generate.chunk.perlin.overworld.hell.ChunkDecoratorOverworldHell.class,
        net.minecraft.core.world.generate.chunk.flat.ChunkDecoratorFlat.class,
                                                                                 
                                                                         
        net.minecraft.core.world.generate.chunk.skyblock.ChunkDecoratorSkyblock.class
})
public class OverworldDecoratorsMixin {

        @Inject(method = "decorate(Lnet/minecraft/core/world/chunk/Chunk;)V", at = @At("TAIL"))
        private void lb$legacyGen(Chunk chunk, CallbackInfo ci) {
                                                                        
                                                                            
                                                                         
                                                                            
                                                   
                try {
                        com.legacybridge.bridge.Legacy73Compat.resetFlowerGen();
                } catch (Throwable ignored) {
                }
                LegacyWorldGen.onDecorateOverworld(chunk);
        }
}
