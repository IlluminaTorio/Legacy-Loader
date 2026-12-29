package com.legacybridge.mixin;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;


















@Mixin(Chunk.class)
public class ChunkMixin implements com.legacybridge.bridge.LegacyBnbStructures.ChunkStage {
        @Unique private volatile int ll$bnbStage;
        @Override public int ll$bnbStage(){return ll$bnbStage;}
        @Override public void ll$bnbStage(int value){ll$bnbStage=value;}








        @Unique
        public int lb$chunkX() {
                return ((Chunk) (Object) this).pos.x;
        }

        @Unique
        public int lb$chunkZ() {
                return ((Chunk) (Object) this).pos.z;
        }

        @Unique
        private final List<TileEntity> legacybridge$deferredInvalidates = new ArrayList<TileEntity>();

        @Unique
        private boolean legacybridge$unloadingTiles;

        @Inject(method = "onUnload", at = @At("HEAD"))
        private void legacybridge$beginTileUnload(CallbackInfo ci) {
                this.legacybridge$unloadingTiles = true;
        }

        @Inject(method = "onLoad", at = @At("HEAD"))
        private void legacybridge$beginTileLoad(CallbackInfo ci) {
                this.legacybridge$unloadingTiles = false;
        }

        @Redirect(method = "getTileEntity(Lnet/minecraft/core/world/pos/ChunkTilePosc;)Lnet/minecraft/core/block/entity/TileEntity;",
                        at = @At(value = "INVOKE",
                                        target = "Lnet/minecraft/core/block/Block;onBlockPlacedByWorld(Lnet/minecraft/core/world/World;III)V"))
        private void legacybridge$guardLazyTileCreation(net.minecraft.core.block.Block<?> block,
                        net.minecraft.core.world.World world, int x, int y, int z) {
                if (!this.legacybridge$unloadingTiles)
                        block.onBlockPlacedByWorld(world, x, y, z);
        }


        @Redirect(method = "onUnload",
                        at = @At(value = "INVOKE",
                                        target = "Lnet/minecraft/core/block/entity/TileEntity;invalidate()V"))
        private void legacybridge$deferInvalidate(TileEntity te) {
                this.legacybridge$deferredInvalidates.add(te);
        }

        @Inject(method = "onUnload", at = @At("RETURN"))
        private void legacybridge$runDeferredInvalidates(CallbackInfo ci) {
                try {
                        for (TileEntity te : this.legacybridge$deferredInvalidates) {
                                try {
                                        te.invalidate();
                                } catch (Throwable t) {
                                        com.legacybridge.Logger.debug("[chunk] deferred invalidate failed for "
                                                        + (te == null ? "?" : te.getClass().getName()) + ": " + t);
                                }
                        }
                } finally {
                        this.legacybridge$deferredInvalidates.clear();
                        this.legacybridge$unloadingTiles = false;
                }
        }
    @Inject(method="setBlockIdData(Lnet/minecraft/core/world/pos/ChunkTilePosc;IIZ)Z",at=@At("RETURN"),require=1)
    private void lb$stationWidePhysical(net.minecraft.core.world.pos.ChunkTilePosc pos,int id,int data,boolean raw,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir){
        if(Boolean.TRUE.equals(cir.getReturnValue()))com.legacybridge.bridge.LegacyWideStationState.physicalChanged((Chunk)(Object)this,pos,((Chunk)(Object)this).getBlockId(pos));
    }
}
