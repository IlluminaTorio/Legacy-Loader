package com.legacybridge.mixin;


import com.legacybridge.LegacyIdMap;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                                  
                                                                          
                                                                      
   
@Mixin(World.class)
public class WorldMixin {
        @org.spongepowered.asm.mixin.injection.ModifyVariable(method="tick",at=@At("STORE"),name="autosaveTimeInTicks",require=1)
        private int lb$legacyAutosavePeriod(int nativeTicks){
                return com.legacybridge.bridge.LegacyWorldBridge.effectiveAutosavePeriod((World)(Object)this,nativeTicks);
        }

                                                                          
                                                                              
                                                                            
        @Inject(method="getBlockBiome",at=@At("HEAD"),cancellable=true)
        private void aetherBiome(TilePosc pos,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<net.minecraft.core.world.biome.Biome> cir){
            if(com.legacybridge.LegacyAetherDimension.isAether(((World)(Object)this).getDimension()))
                cir.setReturnValue(com.legacybridge.LegacyAetherDimension.nativeBiome());
        }
        @Inject(method="getBlockTemperature",at=@At("HEAD"),cancellable=true)
        private void aetherTemperature(TilePosc pos,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Double> cir){
            if(com.legacybridge.LegacyAetherDimension.isAether(((World)(Object)this).getDimension()))cir.setReturnValue(1d);
        }
        @Inject(method="getBlockHumidity",at=@At("HEAD"),cancellable=true)
        private void aetherHumidity(TilePosc pos,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Double> cir){
            if(com.legacybridge.LegacyAetherDimension.isAether(((World)(Object)this).getDimension()))cir.setReturnValue(0d);
        }
                                                                                  
        @org.spongepowered.asm.mixin.Unique
        public boolean doChunksNearChunkExist(int x,int y,int z,int range){
            World w=(World)(Object)this;
            if(y+range<0||y-range>=w.getHeightBlocks())return false;
            return w.areBlocksLoaded(x,y,z,range);
        }

                                                                                    
        @Unique
        public void playAuxSFX(int event,int x,int y,int z,int data){((World)(Object)this).playBlockEvent(new TilePos(x,y,z),event,data);}


           
                                                                        
                                                                          
                                                                             
                                                                         
                                                                        
                                                                         
                                                                             
                                                                          
                                                                           
                                                                      
                                                                        
                              
           
        @Inject(method = "setTileEntity", at = @At("HEAD"), cancellable = true)
        private void lb$guardNullTileEntity(TilePosc pos, TileEntity tileEntity, CallbackInfo ci) {
                if (tileEntity == null) {
                        ci.cancel();
                }
        }

                                                                             
        @org.spongepowered.asm.mixin.injection.ModifyVariable(method={"setBlockType","setBlockTypeRaw"},at=@At("HEAD"),index=2,argsOnly=true,require=2)
        private net.minecraft.core.block.Block<?> lb$sapiSetBlock(net.minecraft.core.block.Block<?> input, TilePosc pos, net.minecraft.core.block.Block<?> block) {
                return com.legacybridge.bridge.LegacySapiWorldBridge.beforeSet((World)(Object)this,pos,input);
        }
        @org.spongepowered.asm.mixin.injection.ModifyVariable(method={"setBlockTypeData","setBlockTypeDataRaw"},at=@At("HEAD"),index=2,argsOnly=true,require=2)
        private net.minecraft.core.block.Block<?> lb$sapiSetBlockData(net.minecraft.core.block.Block<?> input,TilePosc pos,net.minecraft.core.block.Block<?> block,int data) {
                return com.legacybridge.bridge.LegacySapiWorldBridge.beforeSet((World)(Object)this,pos,input);
        }

                                                                            
                                                                            
        @Inject(method={"setBlockType","setBlockTypeRaw"},at=@At("RETURN"),cancellable=true,require=2)
        private void lb$sapiReturn(TilePosc pos,net.minecraft.core.block.Block<?> b,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
                if(com.legacybridge.bridge.LegacySapiWorldBridge.afterSet((World)(Object)this,pos,cir.getReturnValue()))cir.setReturnValue(true);
        }
        @Inject(method={"setBlockTypeData","setBlockTypeDataRaw"},at=@At("RETURN"),cancellable=true,require=2)
        private void lb$sapiReturnData(TilePosc pos,net.minecraft.core.block.Block<?> b,int data,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
                if(com.legacybridge.bridge.LegacySapiWorldBridge.afterSet((World)(Object)this,pos,cir.getReturnValue()))cir.setReturnValue(true);
        }

        @Unique
        public boolean isBlockGettingPowered(int x, int y, int z) {
                                                                                
                return ((World)(Object)this).hasDirectSignal(new net.minecraft.core.world.pos.TilePos(x,y,z));
        }

        @Unique
        public void playSoundEffect(double x, double y, double z, String sound, float volume, float pitch) {
                                                                                  
                                                                          
                ((World) (Object) this).playSoundEffect(null,
                        net.minecraft.core.sound.SoundCategory.WORLD_SOUNDS, x, y, z, sound, volume, pitch);
        }

        @Unique
        public net.minecraft.src.TileEntity lb$getBlockTileEntity(int x, int y, int z) {
                                                                                    
                                                                                  
                return (net.minecraft.src.TileEntity) (Object) ((World) (Object) this).getTileEntity(new TilePos(x, y, z));
        }

        @Unique
        public void lb$registerTileEntity(int x, int y, int z, net.minecraft.src.TileEntity te) {
                com.legacybridge.LegacyTicker.track(this, te);
                                                                                     
                                                                                      
                                                                               
                                                                                             
        }

        public void lb$setBlockTileEntity(int x, int y, int z, net.minecraft.src.TileEntity te) {
                net.minecraft.core.block.Block b = ((World) (Object) this).getBlockType(new TilePos(x, y, z));
                if (b != null) {
                        ((World) (Object) this).setBlockTypeEntity(new TilePos(x, y, z), b,
                                (TileEntity) (Object) te);
                }
        }

        @Unique
        public boolean lb$isBlockNormalCube(int x, int y, int z) {
                net.minecraft.core.block.material.Material m = ((World) (Object) this).getBlockMaterial(new TilePos(x, y, z));
                return m != null && m.isSolid();
        }

        @Unique
        public boolean lb$isAirBlock(int x, int y, int z) {
                return ((World) (Object) this).isAirBlock(new TilePos(x, y, z));
        }

        @Unique
        public void lb$markBlockNeedsUpdate(int x, int y, int z) {
                ((World) (Object) this).markBlockNeedsUpdate(new TilePos(x, y, z));
        }

        @Unique
        public void lb$markBlockDirty(int x, int y, int z) {
                ((World) (Object) this).markBlockDirty(new TilePos(x, y, z));
        }

        @Unique
        private boolean lb$placeWithTileEntity(boolean ok, int x, int y, int z) {
                if (!ok) return false;
                                                                                    
                                                                                  
                                                                                    
                                                                           
                net.minecraft.core.block.entity.TileEntity te =
                        ((World) (Object) this).getTileEntity(new TilePos(x, y, z));
                if (te != null) {
                        ((World) (Object) this).setTileEntity(new TilePos(x, y, z), te);
                }
                return ok;
        }

                                                                           
                                                                           
        @Unique
        public void func_698_b(int x,int y,int z,net.minecraft.src.TileEntity te){
                ((World)(Object)this).updateTileEntityChunkAndSendToPlayer(new TilePos(x,y,z),te);
        }

        @Unique
        public boolean lb$setBlockWithNotify(int x, int y, int z, int legacyId) {
                boolean ok = ((World) (Object) this).setBlockWithNotify(x, y, z, LegacyIdMap.blockBta(legacyId));
                return lb$placeWithTileEntity(ok, x, y, z);
        }

        @Unique
        public boolean lb$setBlockAndMetadataWithNotify(int x, int y, int z, int legacyId, int meta) {
                boolean ok = ((World) (Object) this).setBlockAndMetadataWithNotify(x, y, z, LegacyIdMap.blockBta(legacyId), meta);
                return lb$placeWithTileEntity(ok, x, y, z);
        }

        @Unique
        public boolean lb$setBlock(int x, int y, int z, int legacyId) {
                boolean ok = ((World) (Object) this).setBlockRaw(x, y, z, LegacyIdMap.blockBta(legacyId));
                return lb$placeWithTileEntity(ok, x, y, z);
        }

        @Unique
        public boolean lb$setBlockAndMetadata(int x, int y, int z, int legacyId, int meta) {
                boolean ok = ((World) (Object) this).setBlockAndMetadataRaw(x, y, z, LegacyIdMap.blockBta(legacyId), meta);
                return lb$placeWithTileEntity(ok, x, y, z);
        }

        @Unique
        public void lb$notifyBlocksOfNeighborChange(int x, int y, int z, int legacyId) {
                ((World) (Object) this).notifyBlocksOfNeighborChange(x, y, z, LegacyIdMap.blockBta(legacyId));
        }

           
                                                                             
                                                                                  
                                                                    
           
        @Unique
        public net.minecraft.src.WorldChunkManager lb$getWorldChunkManager() {
                return com.legacybridge.bridge.LegacyEngineBridge.getWorldChunkManager((World)(Object)this);
        }

                                                                                  

                                                                          
        @Unique
        public void playSoundAtEntity(net.minecraft.core.entity.Entity entity, String sound, float volume, float pitch) {
                World self = (World) (Object) this;
                if (entity != null) {
                        self.playSoundEffect(null, net.minecraft.core.sound.SoundCategory.WORLD_SOUNDS,
                                        entity.x, entity.y, entity.z, sound, volume, pitch);
                }
        }

                                                                              
                                                                           
                                                                             
                                                 
        @Unique
        public java.util.List<net.minecraft.core.entity.Entity> getEntitiesWithinAABBExcludingEntity(
                        net.minecraft.core.entity.Entity excluding, org.joml.primitives.AABBd bb) {
                return com.legacybridge.bridge.LegacyEngineBridge
                                .getEntitiesWithinAABBExcludingEntity((World) (Object) this, excluding, bb);
        }

                                                                              
        @Unique
        public java.util.List<net.minecraft.core.entity.Entity> getEntitiesWithinAABB(
                        java.lang.Class<?> type, org.joml.primitives.AABBd bb) {
                return com.legacybridge.bridge.LegacyEngineBridge
                                .getEntitiesWithinAABB((World) (Object) this, type, bb);
        }

                                                                            
                                                                          
                                                             
        @Unique
        public java.util.List getCubes(
                        net.minecraft.core.entity.Entity entity, org.joml.primitives.AABBd bb) {
                return com.legacybridge.bridge.LegacyEngineBridge.getCubes((World) (Object) this, entity, bb);
        }

                                                       
        @Unique
        public boolean checkIfAABBIsClear(org.joml.primitives.AABBd bb) {
                return getCubes(null, bb).isEmpty();
        }

                                                   
        @Unique
        public boolean getIsAnyLiquid(org.joml.primitives.AABBd bb) {
                World self = (World) (Object) this;
                try {
                        int x0 = (int) Math.floor(bb.minX), x1 = (int) Math.floor(bb.maxX);
                        int y0 = (int) Math.floor(bb.minY), y1 = (int) Math.floor(bb.maxY);
                        int z0 = (int) Math.floor(bb.minZ), z1 = (int) Math.floor(bb.maxZ);
                        for (int x = x0; x <= x1; x++)
                                for (int y = y0; y <= y1; y++)
                                        for (int z = z0; z <= z1; z++) {
                                                if (self.isAirBlock(x, y, z)) continue;
                                                net.minecraft.core.block.Block b =
                                                                self.getBlockType(new net.minecraft.core.world.pos.TilePos(x, y, z));
                                                if (b != null && b.getLogic() != null && b.getLogic().getMaterial().isLiquid()) return true;
                                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                         
        @Unique
        public boolean isAABBInMaterial(org.joml.primitives.AABBd bb, net.minecraft.src.Material material) {
                return getIsAnyLiquid(bb);                                           
        }

                                                                     
                                                                           
                                                                            
                                                                    
                                                                            
                                                                         
                                                                          
                                                                             
                                                                          
                              
        @Unique
        public boolean handleMaterialAcceleration(org.joml.primitives.AABBd bb,
                        net.minecraft.src.Material material, net.minecraft.core.entity.Entity entity) {
                World self = (World) (Object) this;
                try {
                        net.minecraft.core.block.material.Material core = material == null ? null
                                        : material.coreMaterial();
                        if (core == null && material != null && material.isLiquid()) {
                                                                                    
                                return self.isMaterialInBB(bb, net.minecraft.core.block.material.Materials.WATER)
                                                || self.isMaterialInBB(bb, net.minecraft.core.block.material.Materials.LAVA);
                        }
                        if (core != null) {
                                return self.isMaterialInBB(bb, core);
                        }
                } catch (Throwable ignored) {
                }
                return false;
        }

                                                                               
                                                                     
                                                                              
                                                                             
                                                                                
        @Unique
        public float getSeenPercent(net.minecraft.src.Vec3D from, org.joml.primitives.AABBd bb) {
                return lb$blockDensity(from, bb);
        }

           
                                                                               
                                                                               
                                                                       
          
                                                                              
                                                                      
                                                                                
                                                                                
                                                                            
                                                                           
                                                                                
                                                
           
        @Unique
        public float getBlockDensity(net.minecraft.src.Vec3D vec, org.joml.primitives.AABBd bb) {
                return lb$blockDensity(vec, bb);
        }

                                                                            
        @Unique
        public float getBlockDensity(net.minecraft.src.Vec3D vec, org.joml.primitives.AABBdc bb) {
                return lb$blockDensity(vec, bb);
        }

        @Unique
        private float lb$blockDensity(net.minecraft.src.Vec3D vec, org.joml.primitives.AABBdc bb) {
                if (vec == null || bb == null) {
                        return 1.0F;
                }
                try {
                        return ((World) (Object) this).getSeenPercent(
                                        new org.joml.Vector3d(vec.xCoord, vec.yCoord, vec.zCoord), bb);
                } catch (Throwable t) {
                                                                                 
                                                                       
                        return 1.0F;
                }
        }

                                                         
        @Unique
        public boolean canBlockBePlacedAt(int legacyId, int x, int y, int z, boolean collideCheck, int side) {
                return com.legacybridge.bridge.LegacyEngineBridge
                                .canBlockBePlacedAt((World) (Object) this, legacyId, x, y, z, collideCheck);
        }

           
                                                                          
                                                  
                                                                           
                                                                          
                                                                         
                                                                            
                                                                           
                                                                        
           
        @Unique
        public net.minecraft.src.PathEntity getEntityPathToXYZ(net.minecraft.core.entity.Entity entity, int x, int y, int z, float range) {
                try {
                        World self = (World) (Object) this;
                        net.minecraft.core.world.pathfinder.PathFinder finder =
                                        new net.minecraft.core.world.pathfinder.PathFinder(
                                                        (net.minecraft.core.world.WorldSource) self);
                        net.minecraft.core.world.pathfinder.Path path = finder.findPath(entity, x, y, z, range);
                        return path == null ? null : new net.minecraft.src.PathEntity(path);
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                                      
        @Unique
        public net.minecraft.src.PathEntity getPathToEntity(net.minecraft.core.entity.Entity from, net.minecraft.core.entity.Entity to, float range) {
                try {
                        World self = (World) (Object) this;
                        net.minecraft.core.world.pathfinder.PathFinder finder =
                                        new net.minecraft.core.world.pathfinder.PathFinder(
                                                        (net.minecraft.core.world.WorldSource) self);
                        net.minecraft.core.world.pathfinder.Path path = finder.findPath(from, to, range);
                        return path == null ? null : new net.minecraft.src.PathEntity(path);
                } catch (Throwable t) {
                        return null;
                }
        }
}
