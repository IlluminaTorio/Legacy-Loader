package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyChunkSaveGuard;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.chunk.ChunkLoaderLegacy;
import com.mojang.nbt.tags.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;












@Mixin(ChunkLoaderLegacy.class)
public class ChunkLoaderLegacyMixin {

	@Redirect(method = "storeChunkInCompound",
			at = @At(value = "INVOKE",
				target = "Lnet/minecraft/core/block/entity/TileEntity;writeToNBT(Lcom/mojang/nbt/tags/CompoundTag;)V"))
	private static void lb$guardTeWrite(TileEntity te, CompoundTag tag) {
		try {
			te.writeToNBT(tag);
		} catch (Throwable t) {
			LegacyChunkSaveGuard.teWriteFailed(t, te, tag);
		}
	}
    @org.spongepowered.asm.mixin.injection.Inject(method="storeChunkInCompound",at=@At("TAIL"),require=1)
    private static void lb$saveWide(net.minecraft.core.world.chunk.Chunk chunk,net.minecraft.core.world.World world,CompoundTag level,org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        com.legacybridge.bridge.LegacyWideStationState.save(chunk,level);
        com.legacybridge.bridge.LegacyBnbStructures.save(chunk,level);
    }
    @org.spongepowered.asm.mixin.injection.Inject(method="loadChunkIntoWorldFromCompound",at=@At("RETURN"),require=1)
    private static void lb$loadWide(net.minecraft.core.world.World world,CompoundTag level,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.core.world.chunk.Chunk> cir){
        com.legacybridge.bridge.LegacyWideStationState.load(cir.getReturnValue(),level);
        com.legacybridge.bridge.LegacyBnbStructures.load(cir.getReturnValue(),level);
    }
}
