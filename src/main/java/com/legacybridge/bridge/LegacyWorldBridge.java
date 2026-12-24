package com.legacybridge.bridge;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.block.Block;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.Explosion;
import net.minecraft.core.world.World;
import org.joml.primitives.AABBd;
import net.minecraft.core.world.chunk.provider.ChunkProvider;
import net.minecraft.core.world.save.LevelData;
import net.minecraft.core.world.save.LevelStorage;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.chunk.ChunkCoordinates;
import org.joml.Vector3d;
import org.joml.Vector3dc;

   
                                                                          
                                                                             
                                                                          
   
public final class LegacyWorldBridge {

        private LegacyWorldBridge() {}

                                                                             
        public static boolean setBlockMetadata(World w, int x, int y, int z, int meta) {
                return w.setBlockData(new TilePos(x, y, z), meta);
        }

                                                                                     
        public static void scheduleBlockUpdate(World w, int x, int y, int z, int blockId, int delay) {
                w.scheduleBlockUpdate(x, y, z, com.legacybridge.LegacyIdMap.blockBta(blockId), (long) delay);
        }

                                                                         
        public static void removeTileEntity(World w, int x, int y, int z) {
                w.removeTileEntity(new TilePos(x, y, z));
        }

                                                                                                   
        public static Explosion createExplosion(World w, Entity src, double x, double y, double z, float power, boolean flame) {
                                                                                             
                return w.createExplosion(src, x, y, z, power, flame, false);
        }

                                                                               
        public static void spawnParticle(World w, String name, double x, double y, double z, double vx, double vy, double vz) {
                w.spawnParticle(name, x, y, z, vx, vy, vz, 0, false);
        }

                                                                     
        public static void playRecord(World w, String record, int x, int y, int z) {
                w.playRecord(record, null, x, y, z);
        }

                                                                 
        public static void unloadEntities(World w, List<Entity> list) {
                try {
                        java.lang.reflect.Field f = World.class.getDeclaredField("entitiesToRemove");
                        f.setAccessible(true);
                        List<Entity> l = (List<Entity>) f.get(w);
                        if (l != null) l.addAll(list);
                } catch (Throwable ignored) {
                }
        }

                                                                                          
        public static void noopVoid(World w) {
        }

                                                                         
        public static boolean isBlockProvidingPowerTo(World w,int x,int y,int z,int side) {
                return w!=null && side>=0 && side<=5 && w.hasDirectSignal(new TilePos(x,y,z),net.minecraft.core.util.helper.Side.fromId(side));
        }

                                                                                   
        public static boolean isBlockIndirectlyGettingPowered(World w, int x, int y, int z) {
                return w.hasNeighborSignal(new TilePos(x, y, z));
        }

                                                                
                                                                                                 
        static ChunkProvider coreChunkProvider(World w) {
                return w.getChunkProvider();
        }

                                                                                                            
                                                                                                     
        public static net.minecraft.src.MovingObjectPosition rayTraceBlocks(World w, net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to) {
                return toMop(hit(w, from, to, false));
        }

                                                                                     
                                                                                
                                                                      
                                                       
        public static float getBlockDensity(World w, net.minecraft.src.Vec3D vec, AABBd box) {
                if (w == null || vec == null || box == null) return 1.0F;
                try {
                        return w.getSeenPercent(
                                        new Vector3d(vec.xCoord, vec.yCoord, vec.zCoord), box);
                } catch (Throwable t) {
                        return 1.0F;
                }
        }

        public static net.minecraft.src.MovingObjectPosition rayTraceBlocks2(World w, net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to, boolean stopOnLiquid) {
                return toMop(hit(w, from, to, stopOnLiquid));
        }

        public static net.minecraft.src.MovingObjectPosition rayTraceBlocks3(World w, net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to, boolean stopOnLiquid, boolean ignoreBlocks) {
                return toMop(hit(w, from, to, stopOnLiquid));
        }

        private static Object hit(World w, net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to, boolean stopOnLiquid) {
                if (w == null || from == null || to == null) return null;
                try {
                        return w.checkBlockCollisionBetweenPoints(
                                new org.joml.Vector3d(from.xCoord, from.yCoord, from.zCoord),
                                new org.joml.Vector3d(to.xCoord, to.yCoord, to.zCoord), stopOnLiquid);
                } catch (Throwable t) {
                        return null;
                }
        }

                                                                             
                                                                                    
        public static net.minecraft.src.MovingObjectPosition toMop(Object hit) {
                if (!(hit instanceof HitResult result)) return null;
                net.minecraft.src.MovingObjectPosition mop;
                if (hit instanceof HitResult.Entity entity) {
                        mop = new net.minecraft.src.MovingObjectPosition(entity.entity);
                } else if (hit instanceof HitResult.Tile tile && tile.tilePos != null) {
                        mop = new net.minecraft.src.MovingObjectPosition(
                                tile.tilePos.x(), tile.tilePos.y(), tile.tilePos.z(),
                                tile.side == null ? -1 : tile.side.id, null);
                } else return null;
                Vector3dc pos = result.location;
                if (pos != null) mop.hitVec = new net.minecraft.src.Vec3D(pos.x(), pos.y(), pos.z());
                return mop;
        }

                                                                                   
        private static ChunkCoordinates legacy(TilePos p) {
                return p == null ? null : new ChunkCoordinates(p.x, p.y, p.z);
        }

        private static TilePos nativePos(ChunkCoordinates p) {
                return p == null ? null : new TilePos(p.x, p.y, p.z);
        }

        public static ChunkCoordinates getSpawnCoordinate(World w) {
                return legacy(w.getSpawnPoint());
        }

        public static ChunkCoordinates getPlayerSpawnCoordinate(Player p) {
                return legacy(p.getPlayerSpawnPoint());
        }

        public static void setPlayerSpawnCoordinate(Player p, ChunkCoordinates coord) {
                p.setPlayerSpawnPoint(nativePos(coord));
        }

        public static ChunkCoordinates getBedCoordinate(Player p) {
                return legacy(p.bedTilePos);
        }

        public static void setBedCoordinate(Player p, ChunkCoordinates coord) {
                p.bedTilePos = nativePos(coord);
        }

        public static ChunkCoordinates getValidBedSpawnCoordinates(World world, ChunkCoordinates coord) {
                return coord == null ? null : legacy(Player.getValidBedSpawnCoordinates(world, nativePos(coord)));
        }

        public static boolean isBlockIndirectlyProvidingPowerTo(World w, int x, int y, int z, int side) {
                return side >= 0 && side < 6 && w.getSignal(x, y, z, Side.fromId(side));
        }

        public static boolean handleMaterialAcceleration(World w, AABBd box,
                        net.minecraft.src.Material material, Entity e) {
                return material != null && w.handleMaterialAcceleration(box, net.minecraft.src.Material.engineMaterial(material), e, true);
        }

        public static net.minecraft.src.Vec3D getSkyColor(World w, Entity e, float partialTick) {
                return LegacyWeatherBridge.sky(w,e,partialTick);
        }

        public static boolean canPlayerEdit(World w, Player p, int x, int y, int z) {
                return w!=null&&p!=null&&w.canMineBlock(p,new TilePos(x,y,z));
        }

                                                                                       
        private static final java.util.Map<World, net.minecraft.src.WorldInfo> WORLD_INFO_CACHE =
                        new java.util.WeakHashMap<World, net.minecraft.src.WorldInfo>();

        public static net.minecraft.src.WorldInfo getWorldInfo(World w) {
                if (w == null) return null;
                synchronized (WORLD_INFO_CACHE) {
                        net.minecraft.src.WorldInfo info = WORLD_INFO_CACHE.get(w);
                        if (info == null) {
                                info = new net.minecraft.src.WorldInfo();
                                try {
                                        info.bindWorld(w);
                                } catch (Throwable ignored) {
                                }
                                WORLD_INFO_CACHE.put(w, info);
                        }
                        return info;
                }
        }

                                                                              
                                                                            
                                                         
        private static final java.util.Map<World, java.lang.ref.WeakReference<net.minecraft.src.WorldProvider>>
                PROVIDERS = new java.util.WeakHashMap<>();

        public static synchronized net.minecraft.src.WorldProvider getWorldProvider(World w) {
                if (w == null) return null;
                var cached = PROVIDERS.get(w);
                var provider = cached == null ? null : cached.get();
                if (provider == null) {
                        var dim = w.getDimension();
                        provider = net.minecraft.src.WorldProvider.getProviderForDimension(dim == null ? 0 : com.legacybridge.LegacyNamekDimension.logicalDimension(com.legacybridge.LegacyMoonDimension.logicalDimension(dim.id)));
                        provider.worldObj = w;
                        provider.worldChunkMgr = new net.minecraft.src.WorldChunkManager(w);
                        PROVIDERS.put(w, new java.lang.ref.WeakReference<>(provider));
                }
                return provider;
        }

        public static Dimension getDimension(World w) {
                return w.getDimension();
        }

           
                                                                  
                                                                                
                                                                                
                                                                             
                                                              
           
        public static boolean isHellWorld(Dimension dim) {
                return dim != null && (dim == Dimension.NETHER || dim.id == -1);
        }

                                                                                   
        public static boolean isNether(Dimension dim) {
                return isHellWorld(dim);
        }

           
                                                                              
                                                                                   
                                                                                
                                                            
           
        public static boolean isNether(Object provider) {
                if (provider instanceof Dimension) return isNether((Dimension) provider);
                if (provider instanceof net.minecraft.src.WorldProvider) {
                        return ((net.minecraft.src.WorldProvider) provider).isNether;
                }
                return false;
        }

                                                                        
        public static boolean isHellWorld(Object provider) {
                if (provider instanceof Dimension) return isHellWorld((Dimension) provider);
                if (provider instanceof net.minecraft.src.WorldProvider) {
                        return ((net.minecraft.src.WorldProvider) provider).isHellWorld;
                }
                return false;
        }

           
                                                                               
                                                                               
                                                                           
                                         
           
        public static boolean canRespawnHere(Dimension dim) {
                if (dim == null) return true;
                return dim == Dimension.OVERWORLD || dim.homeDim == dim;
        }

           
                                                                            
                                                                             
                                                                          
                                                                              
                                                                           
           
        public static boolean canRespawnHere(Object provider) {
                if (provider instanceof Dimension) return canRespawnHere((Dimension) provider);
                return !(provider instanceof net.minecraft.src.WorldProvider shim) || shim.canRespawnHere();
        }

        public static List<Player> getPlayerEntities(World w) {
                return new ArrayList<Player>(w.players);
        }

                                                                        
                                                                              
                                                                            
        private static final java.util.Map<World,Integer> LEGACY_AUTOSAVE=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
        private static volatile Integer LEGACY_AUTOSAVE_DEFAULT;
        private static Integer legacyAutosave(World w){
                Integer specific=w==null?null:LEGACY_AUTOSAVE.get(w);
                return specific==null?LEGACY_AUTOSAVE_DEFAULT:specific;
        }
        public static int getAutosavePeriod(World w) {
                Integer legacy=legacyAutosave(w);if(legacy!=null)return legacy;
                if(net.minecraft.core.Global.accessor==null)return 40;
                int seconds=net.minecraft.core.Global.accessor.getAutosaveTimer();
                return seconds<=0?Integer.MAX_VALUE:(int)Math.min(Integer.MAX_VALUE,20L*seconds);
        }
        public static void setAutosavePeriod(World w,int ticks){
                int value=Math.max(0,ticks);
                                                                             
                                                                           
                                                                      
                if(w==null)LEGACY_AUTOSAVE_DEFAULT=value;else LEGACY_AUTOSAVE.put(w,value);
        }
        public static int effectiveAutosavePeriod(World w,int nativeTicks){
                Integer legacy=legacyAutosave(w);return legacy==null?nativeTicks:legacy;
        }

        public static int getDifficulty(World w) {
                return w.getDifficulty().ordinal();
        }

           
                                                                         
                                                                    
                                                                             
                                                                            
                                                                           
           
        public static boolean isRemote(World w) {
                return false;
        }

        public static int getSkylightSubtracted(World w) {
                try {
                        java.lang.reflect.Field f = World.class.getDeclaredField("skyDarken");
                        f.setAccessible(true);
                        return f.getInt(w);
                } catch (Throwable ignored) {
                        return 0;
                }
        }

        public static LevelStorage getLevelStorage(World w) {
                return w.getLevelStorage();
        }

                                                                             
        public static int tickEntryX(net.minecraft.core.NextTickListEntry e) {
                return e.tilePos.x;
        }

        public static int tickEntryY(net.minecraft.core.NextTickListEntry e) {
                return e.tilePos.y;
        }

        public static int tickEntryZ(net.minecraft.core.NextTickListEntry e) {
                return e.tilePos.z;
        }

        public static int tickEntryBlockId(net.minecraft.core.NextTickListEntry e) {
                Block b = e.block;
                return b == null ? 0 : b.id();
        }

                                                                            
                                   
                                                                            

                                                                           
        public static int getFirstUncoveredBlock(World w, int x, int z) {
                try {
                        return w.findTopSolidBlock(x, z);
                } catch (Throwable t) {
                        return 0;
                }
        }

                                                                         
        public static int getSavedLightValue(World w, Object layer, int x, int y, int z) {
                try {
                    net.minecraft.core.enums.LightLayer ll;
                    if (layer instanceof net.minecraft.core.enums.LightLayer) {
                        ll = (net.minecraft.core.enums.LightLayer) layer;
                    } else if (layer instanceof net.minecraft.src.EnumSkyBlock) {
                        net.minecraft.src.EnumSkyBlock legacy = (net.minecraft.src.EnumSkyBlock) layer;
                        ll = legacy == net.minecraft.src.EnumSkyBlock.Sky
                                        ? net.minecraft.core.enums.LightLayer.Sky
                                        : net.minecraft.core.enums.LightLayer.Block;
                    } else {
                        return 0;
                    }
                    return w.getSavedLightValue(ll, new net.minecraft.core.world.pos.TilePos(x, y, z));
                } catch (Throwable t) {
                    return 0;
                }
        }

                                                           
        public static float getLightBrightness(World w, int x, int y, int z) {
                try {
                        return w.getLightBrightness(new net.minecraft.core.world.pos.TilePos(x, y, z));
                } catch (Throwable t) {
                        return 1.0f;
                }
        }

                                                                                     
        public static net.minecraft.src.Material getBlockMaterial(World w, int x, int y, int z) {
                try {
                                                                                
                                                                              
                        net.minecraft.core.block.material.Material m =
                                        w.getBlockMaterial(new net.minecraft.core.world.pos.TilePos(x, y, z));
                                                                               
                                                                                   
                        var actual=w.getBlockType(new net.minecraft.core.world.pos.TilePos(x,y,z));
                        if(actual!=null) {
                            var logic=actual.getLogic();
                            if(logic instanceof net.minecraft.src.Block b && b.blockMaterial!=null)return b.blockMaterial;
                            if(logic instanceof net.minecraft.src.BlockLogicLegacy l && l.legacyBlock instanceof net.minecraft.src.Block b && b.blockMaterial!=null)return b.blockMaterial;
                        }
                        int legacy=com.legacybridge.VanillaBlocks.legacyIdOf(actual);
                        if(legacy>0&&legacy<net.minecraft.src.Block.blocksList.length){
                            var b=net.minecraft.src.Block.blocksList[legacy];
                            if(b!=null&&b.vanillaStatic&&b.blockMaterial!=null)return b.blockMaterial;
                        }
                                                                               
                                                                                       
                                                                                     
                        if (m instanceof net.minecraft.src.Material) return (net.minecraft.src.Material)m;
                        if (m == net.minecraft.core.block.material.Materials.AIR) return net.minecraft.src.Material.air;
                        if (m == net.minecraft.core.block.material.Materials.GRASS) return net.minecraft.src.Material.grass;
                        if (m == net.minecraft.core.block.material.Materials.DIRT) return net.minecraft.src.Material.ground;
                        if (m == net.minecraft.core.block.material.Materials.WOOD) return net.minecraft.src.Material.wood;
                        if (m == net.minecraft.core.block.material.Materials.STONE) return net.minecraft.src.Material.rock;
                        if (m == net.minecraft.core.block.material.Materials.WATER) return net.minecraft.src.Material.water;
                        if (m == net.minecraft.core.block.material.Materials.LAVA) return net.minecraft.src.Material.lava;
                        if (m == net.minecraft.core.block.material.Materials.LEAVES) return net.minecraft.src.Material.leaves;
                        if (m == net.minecraft.core.block.material.Materials.PLANT) return net.minecraft.src.Material.plant;
                        if (m == net.minecraft.core.block.material.Materials.SPONGE) return net.minecraft.src.Material.sponge;
                        if (m == net.minecraft.core.block.material.Materials.CLOTH) return net.minecraft.src.Material.cloth;
                        if (m == net.minecraft.core.block.material.Materials.FIRE) return net.minecraft.src.Material.fire;
                        if (m == net.minecraft.core.block.material.Materials.SAND) return net.minecraft.src.Material.sand;
                        if (m == net.minecraft.core.block.material.Materials.DECORATION) return net.minecraft.src.Material.circuits;
                        if (m == net.minecraft.core.block.material.Materials.GLASS) return net.minecraft.src.Material.glass;
                        if (m == net.minecraft.core.block.material.Materials.EXPLOSIVE) return net.minecraft.src.Material.tnt;
                        if (m == net.minecraft.core.block.material.Materials.SNOW) return net.minecraft.src.Material.snow;
                        if (m == net.minecraft.core.block.material.Materials.ICE) return net.minecraft.src.Material.ice;
                        if (m == net.minecraft.core.block.material.Materials.TOP_SNOW) return net.minecraft.src.Material.snowLayer;
                        if (m == net.minecraft.core.block.material.Materials.CACTUS) return net.minecraft.src.Material.cactus;
                        if (m == net.minecraft.core.block.material.Materials.CLAY) return net.minecraft.src.Material.clay;
                        if (m == net.minecraft.core.block.material.Materials.PORTAL) return net.minecraft.src.Material.portal;
                        if (m == net.minecraft.core.block.material.Materials.IRON) return net.minecraft.src.Material.iron;
                        if (m == net.minecraft.core.block.material.Materials.WEB) return net.minecraft.src.Material.web;
                        if (m == net.minecraft.core.block.material.Materials.CAKE) return net.minecraft.src.Material.cake;
                        if (m == net.minecraft.core.block.material.Materials.VEGETABLE) return net.minecraft.src.Material.vegetable;
                        String n = String.valueOf(m).toLowerCase();
                        if (n.contains("liquid")) return net.minecraft.src.Material.water;
                        if (n.contains("wood")) return net.minecraft.src.Material.wood;
                        if (n.contains("plant")) return net.minecraft.src.Material.plant;
                        if (n.contains("iron")) return net.minecraft.src.Material.iron;
                        if (n.contains("web")) return net.minecraft.src.Material.web;
                        return net.minecraft.src.Material.rock;
                } catch (Throwable t) {
                        return net.minecraft.src.Material.rock;
                }
        }

                                                                                                 
        public static net.minecraft.src.MovingObjectPosition rayTraceServer(World w,
                        net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to) {
                return rayTraceBlocks(w, from, to);
        }

                                             
        public static boolean editingBlocks(World w) {
                try {
                        return w.noNeighborUpdate;
                } catch (Throwable t) {
                        return false;
                }
        }

        public static void setEditingBlocks(World w, boolean value) {
                try {
                        w.noNeighborUpdate = value;
                } catch (Throwable ignored) {
                }
        }

                                                            
        public static Object worldProvider(World w) {
                try {
                        return w.getDimension();
                } catch (Throwable t) {
                        return null;
                }
        }

                                        
        public static boolean isStatic(World w) {
                try {
                        return w.isClientSide;
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                           
        public static int spawnMonsters(World w) {
                try {
                        return w.getDifficulty().ordinal();
                } catch (Throwable t) {
                        return 1;
                }
        }

                                               
        public static boolean suppressPhysics(World w) {
                try {
                        return w.noNeighborUpdate;
                } catch (Throwable t) {
                        return false;
                }
        }

        public static void setSuppressPhysics(World w, boolean value) {
                try {
                        w.noNeighborUpdate = value;
                } catch (Throwable ignored) {
                }
        }

                                                   
        public static boolean addEntity(World w, Entity e) {
                try {
                        return w.entityJoinedWorld(e);
                } catch (Throwable t) {
                        return false;
                }
        }

                                                                       
        public static java.util.List<Entity> getEntities(World w, Entity exclude, AABBd box) {
                return getEntities(w, exclude, net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
        }

        public static boolean containsEntity(World w, AABBd box) {
                return containsEntity(w, net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
        }

        public static boolean isBoxColliding(World w, AABBd box) {
                return isBoxColliding(w, net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
        }

        public static List<Entity> getEntities(World w, Entity exclude, net.minecraft.src.AxisAlignedBB box) {
                try {
                        org.joml.primitives.AABBd joml = new org.joml.primitives.AABBd(
                                        box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
                        List<Entity> out = new ArrayList<Entity>();
                        for (Entity e : w.getEntitiesWithinAABB(Entity.class, joml)) {
                                if (e != exclude) out.add(e);
                        }
                        return out;
                } catch (Throwable t) {
                        return new ArrayList<Entity>();
                }
        }

                                                               
        public static boolean containsEntity(World w, net.minecraft.src.AxisAlignedBB box) {
                return !getEntities(w, null, box).isEmpty();
        }

                                                                           
        public static boolean isBoxColliding(World w, net.minecraft.src.AxisAlignedBB box) {
                try {
                        org.joml.primitives.AABBd joml = new org.joml.primitives.AABBd(
                                        box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
                        return !w.getCollidingSolidBlockBoundingBoxes(null, joml).isEmpty();
                } catch (Throwable t) {
                        return false;
                }
        }

                                                
        public static boolean isEmpty(World w, int x, int y, int z) {
                try {
                        return w.isAirBlock(x, y, z);
                } catch (Throwable t) {
                        return true;
                }
        }

                                              
        public static int getTypeId(World w, int x, int y, int z) {
                try {
                        net.minecraft.core.block.Block b = w.getBlockType(new net.minecraft.core.world.pos.TilePos(x, y, z));
                        return b == null ? 0 : b.id();
                } catch (Throwable t) {
                        return 0;
                }
        }

                                            
        public static int getData(World w, int x, int y, int z) {
                try {
                        return w.getBlockData(new net.minecraft.core.world.pos.TilePos(x, y, z));
                } catch (Throwable t) {
                        return 0;
                }
        }

                                                                  
        public static void setData(World w, int x, int y, int z, int data) {
                try {
                        w.setBlockData(new net.minecraft.core.world.pos.TilePos(x, y, z), data);
                } catch (Throwable ignored) {
                }
        }

                                                                      
        public static boolean setTypeId(World w, int x, int y, int z, int id) {
                try {
                        return w.setBlockRaw(x, y, z, id);
                } catch (Throwable t) {
                        return false;
                }
        }

                                                      
        public static int getHighestBlockYAt(World w, int x, int z) {
                try {
                        return w.getTopBlock(x, z);
                } catch (Throwable t) {
                        return 64;
                }
        }

                                                  
        public static int getLightLevel(World w, int x, int y, int z) {
                try {
                        return w.getBlockLightValue(x, y, z);
                } catch (Throwable t) {
                        return 15;
                }
        }

                                                   
        public static boolean isBlockPowered(World w, int x, int y, int z) {
                try {
                        return w.hasNeighborSignal(x, y, z);
                } catch (Throwable t) {
                        return false;
                }
        }

                                                     
        public static boolean areChunksLoaded(World w, int x, int y, int z, int radius) {
                try {
                        return w.areBlocksLoaded(x, y, z, radius);
                } catch (Throwable t) {
                        return true;
                }
        }

                                                  
        public static boolean isChunkLoaded(World w, int x, int y, int z) {
                try {
                        return w.isBlockLoaded(x, y, z);
                } catch (Throwable t) {
                        return true;
                }
        }

                                                                     
        public static void applyPhysics(World w, int x, int y, int z, int blockId) {
                try {
                        w.notifyBlocksOfNeighborChange(x, y, z, blockId);
                } catch (Throwable ignored) {
                }
        }

                                                         
        public static boolean strikeLightning(World w, Entity at) {
                try {
                        net.minecraft.core.entity.EntityLightning bolt =
                                        new net.minecraft.core.entity.EntityLightning(w, at.x, at.y, at.z);
                        return w.addWeatherEffect(bolt);
                } catch (Throwable t) {
                        return false;
                }
        }

                                                              
        public static void setTileEntity(World w, int x, int y, int z, net.minecraft.src.TileEntity te) {
                try {
                        if (te instanceof net.minecraft.core.block.entity.TileEntity) {
                                w.setTileEntity(new net.minecraft.core.world.pos.TilePos(x, y, z),
                                                (net.minecraft.core.block.entity.TileEntity) te);
                        }
                } catch (Throwable ignored) {
                }
        }

                                                                                  
        public static Object getServer(World w) { return null; }

        public static Object getBukkitWorld(World w) { return null; }

                                   
        public static boolean isRaining(World w) {
                var weather = w.getCurrentWeather();
                return weather != null && weather.isDamp();
        }

        public static boolean getIsThundering(World w) {
                var weather = w.getCurrentWeather();
                return weather instanceof net.minecraft.core.world.weather.WeatherStorm;
        }

                                                                                  
        public static void setLightValue(World w, int layer, int x, int y, int z, int value) {
                                                                         
        }

        public static int getLightValue(World w, int layer, int x, int y, int z) {
                return getLightLevel(w, x, y, z);
        }

                                                      
        public static int serverSkylightSubtracted(World w) {
                try {
                        return w.skyDarken;
                } catch (Throwable t) {
                        return 0;
                }
        }

                                         
        public static long getSeed(World w) {
                try {
                        return w.getRandomSeed();
                } catch (Throwable t) {
                        return 0L;
                }
        }

                                         
        public static long getTime(World w) {
                try {
                        return w.getWorldTime();
                } catch (Throwable t) {
                        return 0L;
                }
        }

                                                
        public static boolean setRawDataZ(World w, int x, int y, int z, int data) {
                setData(w, x, y, z, data);
                return true;
        }

                                                  
        public static boolean setRawTypeIdZ(World w, int x, int y, int z, int id) {
                return setTypeId(w, x, y, z, id);
        }

                                                                                   

                                                                                                  
        public static void noopVoid(World w, net.minecraft.core.entity.player.Player p,
                        int a, int b, int c, int d, int e) {
        }

        public static void noopVoid(World w, net.minecraft.core.entity.Entity e, byte b) {
        }

        public static void noopVoid(World w, net.minecraft.src.EnumSkyBlock layer,
                        int a, int b, int c, int d, int e, int f) {
        }

        public static void noopVoid(World w, int a, int b, int c, int d) {
        }

                                                                                      
        public static net.minecraft.src.IChunkProvider getChunkProvider(World w) {
                return ChunkProviderAdapter.of(w.getChunkProvider());
        }

                                                                             
        public static int getSavedLightValue(World w, net.minecraft.src.EnumSkyBlock layer, int x, int y, int z) {
                return getSavedLightValue(w, (Object) layer, x, y, z);
        }

                                                                              
        public static net.minecraft.src.MovingObjectPosition rayTraceBlocks(World w,
                        net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to, boolean stopOnLiquid) {
                return rayTraceBlocks2(w, from, to, stopOnLiquid);
        }

        public static net.minecraft.src.MovingObjectPosition rayTraceBlocks2(World w,
                        net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to,
                        boolean stopOnLiquid, boolean ignoreBlockWithoutBoundingBox) {
                return rayTraceBlocks3(w, from, to, stopOnLiquid, ignoreBlockWithoutBoundingBox);
        }

                                                                 
        public static int getLightValue(World w, int x, int y, int z) {
                return getLightLevel(w, x, y, z);
        }

                                                                            
        public static final class ChunkProviderAdapter implements net.minecraft.src.IChunkProvider {
                private final net.minecraft.core.world.chunk.provider.ChunkProvider core;

                private ChunkProviderAdapter(net.minecraft.core.world.chunk.provider.ChunkProvider core) {
                        this.core = core;
                }

                public static ChunkProviderAdapter of(net.minecraft.core.world.chunk.provider.ChunkProvider core) {
                        return core == null ? null : new ChunkProviderAdapter(core);
                }

                public boolean chunkExists(int x, int z) {
                        try {
                                return core.isChunkLoaded(new net.minecraft.core.world.pos.ChunkPos(x, z));
                        } catch (Throwable t) {
                                return false;
                        }
                }

                public net.minecraft.core.world.chunk.Chunk provideChunk(int x, int z) {
                        try {
                                return core.provideChunk(x, z);
                        } catch (Throwable t) {
                                return null;
                        }
                }

                public void populateChunk(int x, int z) {
                        try {
                                core.populate(new net.minecraft.core.world.pos.ChunkPos(x, z));
                        } catch (Throwable ignored) {
                        }
                }

                public net.minecraft.core.world.chunk.Chunk prepareChunk(int x, int z) {
                        return core.prepareChunk(x, z);
                }

                public void populate(net.minecraft.src.IChunkProvider source, int x, int z) {
                        populateChunk(x, z);
                }

                public boolean unload100OldestChunks() { return core.tick(); }

                public boolean saveChunks(boolean all, net.minecraft.src.IProgressUpdate progress) {
                        return core.saveChunks(all, progress);
                }

                public boolean canSave() {
                        try {
                                return core.canSave();
                        } catch (Throwable t) {
                                return false;
                        }
                }

                public String makeString() {
                        try {
                                return core.getInfoString();
                        } catch (Throwable t) {
                                return "legacy";
                        }
                }
        }
}
