package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyBnbTerrain;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.ChunkGeneratorResult;
import net.minecraft.core.world.generate.chunk.perlin.ChunkGeneratorPerlin;
import net.minecraft.core.world.generate.chunk.perlin.nether.ChunkGeneratorNether;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ChunkGeneratorPerlin.class,remap=false)
public abstract class LegacyBnbTerrainMixin {
    @Inject(method="doBlockGeneration",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$bnbOriginalTerrain(Chunk chunk,CallbackInfoReturnable<ChunkGeneratorResult> cir){
        if(((Object)this).getClass()!=ChunkGeneratorNether.class)return;
        var result=LegacyBnbTerrain.generateIfActive(chunk.world,chunk.pos.x,chunk.pos.z);
        if(result!=null){com.legacybridge.bridge.LegacyBnbStructures.terrain(chunk);cir.setReturnValue(result);}
    }
}
