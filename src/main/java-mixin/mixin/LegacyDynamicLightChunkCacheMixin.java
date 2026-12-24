package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyDynamicLightCompat;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.ChunkCache;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ChunkCache.class)
public abstract class LegacyDynamicLightChunkCacheMixin {
 @Shadow @Final private World world;
 @Inject(method="getLightIndex(Lnet/minecraft/core/world/pos/TilePosc;I)B",at=@At("RETURN"),cancellable=true,require=1)
 private void legacy$index(TilePosc pos,int emission,CallbackInfoReturnable<Byte> ci){ci.setReturnValue(LegacyDynamicLightCompat.applyIndex(world,pos,ci.getReturnValue()));}
 @Inject(method="getBrightness(Lnet/minecraft/core/world/pos/TilePosc;I)F",at=@At("RETURN"),cancellable=true,require=1)
 private void legacy$brightness(TilePosc pos,int emission,CallbackInfoReturnable<Float> ci){ci.setReturnValue(LegacyDynamicLightCompat.applyBrightness(world,pos,ci.getReturnValue()));}
 @Inject(method="getLightBrightness(Lnet/minecraft/core/world/pos/TilePosc;)F",at=@At("RETURN"),cancellable=true,require=1)
 private void legacy$light(TilePosc pos,CallbackInfoReturnable<Float> ci){ci.setReturnValue(LegacyDynamicLightCompat.applyBrightness(world,pos,ci.getReturnValue()));}
}
