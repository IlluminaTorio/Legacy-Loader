package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyBnbSurface;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import net.minecraft.core.world.generate.chunk.perlin.nether.ChunkGeneratorNether;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ChunkGenerator.class,remap=false)public abstract class LegacyBnbSurfaceMixin{
    @Inject(method="decorate",at=@At("HEAD"),require=1)
    private void ll$bnbOriginalSurface(Chunk chunk,CallbackInfo ci){
        if(((Object)this).getClass()==ChunkGeneratorNether.class)LegacyBnbSurface.decorate(chunk);
    }
}
