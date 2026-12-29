package com.legacybridge.bridge;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.legacybridge.LegacyCompat;
import com.legacybridge.FutureContent;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;








public final class LegacyEngineBridge {




    private static volatile boolean serverInstanceSeen = false;


    public static void markServerInstance() {
        serverInstanceSeen = true;
    }

    private static enum NativeWorldKind {REMOTE_CLIENT, LOCAL_CLIENT, OTHER}
    private static final ClassValue<NativeWorldKind> WORLD_KIND=new ClassValue<>(){
        @Override protected NativeWorldKind computeValue(Class<?> type){


            for(Class<?> c=type;c!=null;c=c.getSuperclass()){
                String name=c.getName();
                if(name.equals("net.minecraft.client.world.WorldClientMP"))return NativeWorldKind.REMOTE_CLIENT;
                if(name.equals("net.minecraft.client.world.WorldClient"))return NativeWorldKind.LOCAL_CLIENT;
            }
            return NativeWorldKind.OTHER;
        }
    };



    public static boolean spIsRemote(net.minecraft.core.world.World w){
        if(w==null||!w.isClientSide)return false;
        return switch(WORLD_KIND.get(w.getClass())){
            case REMOTE_CLIENT -> true;
            case LOCAL_CLIENT -> false;
            case OTHER -> serverInstanceSeen;
        };
    }
        private static final Map<World, WeakReference<net.minecraft.src.WorldChunkManager>> WCM_CACHE =
                        new WeakHashMap<World, WeakReference<net.minecraft.src.WorldChunkManager>>();

        private LegacyEngineBridge() {}








        private static final class ScratchPositions {
                private TilePos[] frames=new TilePos[4];
                private int depth;
                TilePos acquire(int x,int y,int z){
                        int slot=depth;
                        if(slot==frames.length)frames=java.util.Arrays.copyOf(frames,slot*2);
                        TilePos p=frames[slot];
                        if(p==null)frames[slot]=p=new TilePos(0,0,0);
                        p.x=x;p.y=y;p.z=z;
                        depth=slot+1;
                        return p;
                }
                void release(){depth--;}
        }
        private static final ThreadLocal<ScratchPositions> SCRATCH_POS=ThreadLocal.withInitial(ScratchPositions::new);




        private record ClientFields(java.lang.reflect.Field world,
                                    java.lang.reflect.Field legacyWorld,
                                    java.lang.reflect.Field player) {}
        private static java.lang.reflect.Field publicClientField(Class<?> type,String name) {
                try { return type.getField(name); }
                catch (NoSuchFieldException | SecurityException ignored) { return null; }
        }
        private static final ClassValue<ClientFields> CLIENT_FIELDS=new ClassValue<>() {
                @Override protected ClientFields computeValue(Class<?> type) {
                        return new ClientFields(publicClientField(type,"currentWorld"),
                                                publicClientField(type,"theWorld"),
                                                publicClientField(type,"thePlayer"));
                }
        };


        public static net.minecraft.core.world.World getClientWorld(net.minecraft.client.Minecraft mc) {
                if (mc == null) return null;
                try {
                        ClientFields fields=CLIENT_FIELDS.get(mc.getClass());
                        if(fields.world()==null)return null;
                        Object world=fields.world().get(mc);
                        if(world==null&&fields.legacyWorld()!=null)world=fields.legacyWorld().get(mc);
                        return (net.minecraft.core.world.World)world;
                } catch (Throwable ignored) { return null; }
        }


        public static net.minecraft.core.entity.player.Player getClientPlayer(net.minecraft.client.Minecraft mc) {
                if (mc == null) return null;
                try {
                        java.lang.reflect.Field player=CLIENT_FIELDS.get(mc.getClass()).player();
                        return player==null?null:(net.minecraft.core.entity.player.Player)player.get(mc);
                } catch (Throwable ignored) { return null; }
        }




        public static net.minecraft.src.GuiScreen getClientGuiNull(net.minecraft.client.Minecraft mc) {
                return null;
        }

        public static int getBlockId(World w, int x, int y, int z) {
                return futureId(w,x,y,z,0);
        }

        public static int futureId(World w,int x,int y,int z,int lastStock) {
                if (w == null || !LegacyStationBiomeFeatures.loaded(w,x,z)) return 0;
                ScratchPositions scratch=SCRATCH_POS.get();TilePos p=scratch.acquire(x,y,z);
                try {
                        Block b = w.getBlockType(p);



                        if (b == Blocks.AIR && LegacyFarChunkAccess.restoreExisting(w,p))
                                b = w.getBlockType(p);
                        if (b == null) return 0;



                        if(lastStock>0) {
                                int extra=FutureContent.additionalBlockId(b);
                                if(extra>0)return extra<=lastStock?extra:0;
                        }
                        int bta = b.id();
                        int legacy = com.legacybridge.LegacyVanillaVariants.worldFamily(w,p,b);
                        if (legacy < 0) legacy = com.legacybridge.LegacyIdMap.blockLegacy(bta);





                        if (legacy > 0) {
                                Object[] arr = net.minecraft.src.Block.blocksList;
                                if (arr == null || legacy >= arr.length || arr[legacy] == null) {
                                        return 0;
                                }
                        }
                        return legacy;
                } catch (Throwable t) {
                        return 0;
                } finally { scratch.release(); }
        }










        public static int getBlockIdViaIBlockAccess(net.minecraft.src.IBlockAccess iba, int x, int y, int z) {
                if (iba == null) return 0;
                if (iba instanceof World) {
                        return getBlockId((World) iba, x, y, z);
                }



                try {
                    return iba.getBlockId(x, y, z);
                } catch (Throwable t) {
                    return 0;
                }
        }

        public static int futureAccessId(net.minecraft.src.IBlockAccess source,int x,int y,int z,int lastStock){
                return source instanceof World w?futureId(w,x,y,z,lastStock):getBlockIdViaIBlockAccess(source,x,y,z);
        }

        public static int futureAccessData(net.minecraft.src.IBlockAccess source,int x,int y,int z){
                return source instanceof World w?futureData(w,x,y,z):getBlockMetadataViaIBlockAccess(source,x,y,z);
        }

        public static int getBlockMetadata(World w, int x, int y, int z) {
                return readMetadata(w,x,y,z,false);
        }

        public static int futureData(World w,int x,int y,int z) {
                return readMetadata(w,x,y,z,true);
        }

        private static int readMetadata(World w,int x,int y,int z,boolean later) {
                if (w == null) return 0;
                ScratchPositions scratch=SCRATCH_POS.get();TilePos p=scratch.acquire(x,y,z);
                try {
                        if (!LegacyFarChunkAccess.ensure(w,p,false)) return 0;
                        return com.legacybridge.LegacyVanillaVariants.worldMetadata(w,p,later);
                } catch (Throwable t) {
                        return 0;
                } finally { scratch.release(); }
        }


        public static int getBlockMetadataViaIBlockAccess(net.minecraft.src.IBlockAccess iba, int x, int y, int z) {
                if (iba instanceof World) return getBlockMetadata((World) iba,x,y,z);
                return iba == null ? 0 : iba.getBlockMetadata(x,y,z);
        }

        public static boolean futureSetData(World w,int x,int y,int z,int meta){
                return futureChangeData(w,x,y,z,meta,false);
        }

        public static void futureNotifyData(World w,int x,int y,int z,int meta){
                futureChangeData(w,x,y,z,meta,true);
        }

        private static boolean futureChangeData(World w,int x,int y,int z,int meta,boolean notify){
                if(w==null || meta<0 || meta>15)return false;
                TilePos p=new TilePos(x,y,z);
                return LegacyFarChunkAccess.ensure(w,p,false) &&
                       com.legacybridge.LegacyVanillaVariants.setMetadata(w,p,meta,notify,true);
        }

        public static boolean setBetaBlockMetadata(World w,int x,int y,int z,int meta) {
                if(w==null)return false;
                TilePos p=new TilePos(x,y,z);
                return LegacyFarChunkAccess.ensure(w,p,false) && com.legacybridge.LegacyVanillaVariants.setMetadata(w,p,meta,false);
        }

        public static void setBetaBlockMetadataNotify(World w,int x,int y,int z,int meta) {
                if(w==null)return;
                TilePos p=new TilePos(x,y,z);
                if(LegacyFarChunkAccess.ensure(w,p,false)) com.legacybridge.LegacyVanillaVariants.setMetadata(w,p,meta,true);
        }




        public static net.minecraft.src.TileEntity getBlockTileEntity(World w, int x, int y, int z) {
                if (w == null) return null;
                ScratchPositions scratch=SCRATCH_POS.get();TilePos p=scratch.acquire(x,y,z);
                try {
                        if (!LegacyFarChunkAccess.ensure(w,p,false)) return null;
                        TileEntity te = w.getTileEntity(p);
                        if (te instanceof net.minecraft.src.TileEntity) {
                                return (net.minecraft.src.TileEntity) te;
                        }
                        return null;
                } catch (Throwable t) {
                        return null;
                } finally { scratch.release(); }
        }

        public static boolean setBlock(World w, int x, int y, int z, int id) {
                if (w == null) return false;
                try {
















                        return placeLegacy(w, x, y, z, id, -1, false);
                } catch (Throwable t) {
                        return false;
                }
        }

        public static boolean setBlockAndMetadata(World w, int x, int y, int z, int id, int meta) {
                if (w == null) return false;
                try {
                        return placeLegacy(w, x, y, z, id, meta, false);
                } catch (Throwable t) {
                        return false;
                }
        }



        public static boolean setBlockWithNotify(World w, int x, int y, int z, int id) {
                if (w == null) return false;
                try {
                        return placeLegacy(w, x, y, z, id, -1, true);
                } catch (Throwable t) {
                        return false;
                }
        }







        public static boolean setBlockAndMetadataWithNotify(World w, int x, int y, int z, int id, int meta) {
                if (w == null) return false;
                try {
                        return placeLegacy(w, x, y, z, id, meta, true);
                } catch (Throwable t) {
                        return false;
                }
        }





        public static boolean setBucketBlockAndMetadataWithNotify(World w,int x,int y,int z,int id,int meta,Object bucket) {
                if(w==null)return false;
                try {
                        var pending=com.legacybridge.LegacyContentRegistry.itemOf(bucket);
                        String owner=pending!=null&&pending.registered?pending.modId:null;
                        return placeLegacy(w,x,y,z,id,meta,true,owner);
                }catch(Throwable ignored){return false;}
        }








        private static boolean placeLegacy(World w, int x, int y, int z, int legacyId, int meta, boolean notify) {
                return placeLegacy(w,x,y,z,legacyId,meta,notify,null);
        }

        public static boolean futurePlace(World w,int x,int y,int z,int id,int data,boolean notify,int lastStock){
                if(w==null)return false;
                try {
                        return placeLegacy(w,x,y,z,id,data,notify,null,lastStock);
                }catch(Throwable ignored){return false;}
        }

        private static boolean placeLegacy(World w, int x, int y, int z, int legacyId, int meta, boolean notify, String receiverOwner) {
                return placeLegacy(w,x,y,z,legacyId,meta,notify,receiverOwner,0);
        }

        private static boolean placeLegacy(World w,int x,int y,int z,int legacyId,int meta,boolean notify,String receiverOwner,int lastStock) {
                if(!LegacyStationBiomeFeatures.loaded(w,x,z))return false;





                if (legacyId == 0) {
                        try {
                                Block<?> air = Blocks.AIR;
                                TilePos apos = new TilePos(x, y, z);
                                if (!LegacyFarChunkAccess.ensure(w,apos,false)) return false;
                                if (notify) return w.setBlockTypeDataNotify(apos, air, 0);
                                return w.setBlockTypeData(apos, air, 0);
                        } catch (Throwable t) {
                                return false;
                        }
                }
                Block<?> block;
                if(legacyId>96 && legacyId<=lastStock && FutureContent.hasNativeBlock(legacyId)){
                        var owner=com.legacybridge.BridgeRuntime.owner(null);
                        Object own=owner==null?null:com.legacybridge.LegacyIdMap.blockHandleById(owner.id,legacyId);
                        if(own instanceof Block<?> b)block=b;
                        else {
                                if(meta<0 || meta>15)return false;
                                block=FutureContent.nativeBlock(legacyId,meta);
                                if(block==null)return false;
                                if(legacyId==98)meta=0;
                        }
                } else {
                        int engineId = com.legacybridge.LegacyIdMap.blockBta(legacyId);
                        if(engineId==0)return false;
                        block=Blocks.getBlock(engineId);
                }




                if (com.legacybridge.LegacyIdMap.blockIdConflicted(legacyId)) {
                        var owner = receiverOwner==null?com.legacybridge.BridgeRuntime.owner(null):null;
                        String scope=receiverOwner!=null?receiverOwner:owner!=null?owner.id:null;
                        Object owned = scope == null ? null : com.legacybridge.LegacyIdMap.blockHandleById(scope, legacyId);
                        if (owned instanceof Block<?> b) block = b;
                }
                if (block == null) return false;
                int data = meta < 0 ? 0 : meta;
                TilePos pos = new TilePos(x, y, z);


                if (block == com.legacybridge.VanillaBlocks.byLegacyId(legacyId)) {
                        Block<?> variant = com.legacybridge.LegacyVanillaVariants.target(legacyId,data);
                        if (variant == null && (com.legacybridge.LegacyVanillaVariants.family(block)>0||legacyId==64||legacyId==71)) return false;
                        if (variant != null) {
                                block = variant;
                                data = com.legacybridge.LegacyVanillaVariants.nativeData(legacyId,data,0);
                        }
                }



                if (!LegacyFarChunkAccess.ensure(w,pos,
                        com.legacybridge.LegacyContentRegistry.hasLegacyTileFactory(block))) return false;
                try {




                        if (block.getLogic() instanceof com.legacybridge.FutureGameplay.Machine) {
                                return com.legacybridge.FutureGameplay.place(w,pos,block,data,notify);
                        }
                        if (com.legacybridge.LegacyContentRegistry.hasLegacyTileFactory(block)) {
                                Object te = com.legacybridge.LegacyContentRegistry.createTileEntity(block, data);
                                if (te instanceof TileEntity) {
                                        if (notify) {
                                                return w.setBlockTypeDataEntityNotify(pos, block, data, (TileEntity) te);
                                        }
                                        return w.setBlockTypeDataEntity(pos, block, data, (TileEntity) te);
                                }
                        }
                } catch (Throwable ignored) {
                }
                if (notify) {
                        boolean placed=w.setBlockTypeDataNotify(pos, block, data);
                        if(placed)LegacyStationBiomeFeatures.recordPlacement(w,pos,block);
                        return placed;
                }



                boolean r = w.setBlockTypeData(pos, block, data);
                if (r) {
                        LegacyStationBiomeFeatures.recordPlacement(w,pos,block);
                        try {
                                w.markBlockNeedsUpdate(pos);
                        } catch (Throwable ignored) {
                        }
                }
                return r;
        }


        public static boolean setBlockRaw(World w, int x, int y, int z, int id) {
                if (w == null) return false;
                try {
                        TilePos p=new TilePos(x,y,z);
                        if (!LegacyFarChunkAccess.ensure(w,p,false)) return false;
                        int engineId=com.legacybridge.LegacyIdMap.blockBta(id);
                        if(id==43 && !com.legacybridge.LegacyIdMap.blockIdConflicted(id)
                                && Blocks.getBlock(engineId)==com.legacybridge.VanillaBlocks.byLegacyId(id)){
                                return w.setBlockTypeDataRaw(p,Blocks.SLAB_STONE_POLISHED,
                                        net.minecraft.core.block.BlockLogicSlab.STATE_DOUBLE);
                        }
                        return w.setBlockRaw(x, y, z, engineId);
                } catch (Throwable t) {
                        return false;
                }
        }


        public static void notifyBlocksOfNeighborChange(World w, int x, int y, int z, int id) {
                if (w == null) return;
                try {
                        w.notifyBlocksOfNeighborChange(x, y, z, com.legacybridge.LegacyIdMap.blockBta(id));
                } catch (Throwable t) {

                }
        }

        private static forge.IBlockSecondaryProperties forgeSecondary(World w,int x,int y,int z) {
                ScratchPositions scratch=SCRATCH_POS.get();TilePos p=scratch.acquire(x,y,z);
                try {
                        var b=w.getBlockType(p);
                        if(b!=null && b.getLogic() instanceof net.minecraft.src.BlockLogicLegacy l && l.legacyBlock instanceof forge.IBlockSecondaryProperties custom)return custom;
                        if(b!=null && b.getLogic() instanceof forge.IBlockSecondaryProperties custom)return custom;
                        return null;
                } finally { scratch.release(); }
        }
        public static boolean isAirBlock(World w,int x,int y,int z){
                if(w==null)return true;if(!LegacyStationBiomeFeatures.loaded(w,x,z))return false;
                var custom=forgeSecondary(w,x,y,z);
                if(custom!=null)return custom.isAirBlock(w,x,y,z);
                ScratchPositions scratch=SCRATCH_POS.get();TilePos p=scratch.acquire(x,y,z);
                try{return w.isAirBlock(p);}finally{scratch.release();}
        }
        public static boolean isBlockNormalCube(World w, int x, int y, int z) {
                if (w == null) return false;
                try {
                        var custom=forgeSecondary(w,x,y,z);
                        if(custom!=null)return custom.isBlockNormalCube(w,x,y,z);
                        ScratchPositions scratch=SCRATCH_POS.get();TilePos p=scratch.acquire(x,y,z);
                        try{return w.isBlockNormalCube(p);}finally{scratch.release();}
                } catch (Throwable t) { return false; }
        }

        public static boolean isBlockGettingPowered(World w, int x, int y, int z) {
                if (w == null) return false;
                ScratchPositions scratch=SCRATCH_POS.get();TilePos p=scratch.acquire(x,y,z);
                try {
                        return w.hasDirectSignal(p);
                } catch (Throwable t) {
                        return false;
                } finally { scratch.release(); }
        }

        public static boolean isBlockIndirectlyGettingPowered(World w, int x, int y, int z) {
                if (w == null) return false;
                try {
                        return w.hasNeighborSignal(new TilePos(x, y, z));
                } catch (Throwable t) {
                        return false;
                }
        }








        public static void setBlockTileEntity(World w, int x, int y, int z,
                        net.minecraft.core.block.entity.TileEntity te) {
                if (w == null) return;
                try {
                        var position=new TilePos(x,y,z);
                        if (!LegacyFarChunkAccess.ensure(w,position,false)) return;
                        if(te==null){LegacyWorldBridge.removeTileEntity(w,x,y,z);return;}




                        if(w.getTileEntity(position)!=te) {
                            var block=w.getBlockType(position);
                            if(block==null||!block.isEntityTile)return;
                            if(te.isInvalid())te.validate();
                            w.setTileEntity(position,te);
                        }


                        w.markBlockNeedsUpdate(position);
                } catch (Throwable ignored) {
                }
        }



        public static void playSoundEffect(World w, double x, double y, double z, String name, float vol, float pitch) {
                if (w == null) return;
                try {
                        w.playSoundEffect(null, SoundCategory.WORLD_SOUNDS, x, y, z, name, vol, pitch);
                } catch (Throwable ignored) {
                }
        }

        public static void playSoundAtEntity(World w, Entity e, String name, float vol, float pitch) {
                if (w == null) return;
                try {
                        w.playSoundAtEntity(null, e, name, vol, pitch);
                } catch (Throwable ignored) {
                }
        }



        private static AABBd toJoml(net.minecraft.src.AxisAlignedBB bb) {
                if (bb == null) return null;
                return new AABBd(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ);
        }


        public static List getEntitiesWithinAABB(World w, Class c, AABBd bb) {
                return getEntitiesWithinAABB(w, c, net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ));
        }

        public static List getEntitiesWithinAABBExcludingEntity(World w, Entity e, AABBd bb) {
                return getEntitiesWithinAABBExcludingEntity(w, e, net.minecraft.src.AxisAlignedBB.getBoundingBox(
                                bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ));
        }

        public static List getCubes(World w, Entity e, AABBd bb) {
                java.util.ArrayList<AABBd> out=new java.util.ArrayList<>();
                if(w==null||e==null||bb==null)return out;
                try{for(org.joml.primitives.AABBdc box:w.getCubes(e,(org.joml.primitives.AABBdc)bb))out.add(new AABBd(box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()));}
                catch(Throwable bad){out.clear();}
                return out;
        }






        public static List getEntitiesWithinAABB(World w, Class c, net.minecraft.src.AxisAlignedBB bb) {
                if (w == null) return new java.util.ArrayList();
                try { return new java.util.ArrayList(w.getEntitiesWithinAABB(c, toJoml(bb))); }
                catch (Throwable t) { return new java.util.ArrayList(); }
        }

        public static List getEntitiesWithinAABBExcludingEntity(World w, Entity e, net.minecraft.src.AxisAlignedBB bb) {
                if (w == null) return new java.util.ArrayList();
                try { return new java.util.ArrayList(w.getEntitiesWithinAABBExcludingEntity(e, toJoml(bb))); }
                catch (Throwable t) { return new java.util.ArrayList(); }
        }

        public static List getCubes(World w, Entity e, net.minecraft.src.AxisAlignedBB bb) {
                java.util.ArrayList<net.minecraft.src.AxisAlignedBB> out=new java.util.ArrayList<>();
                if(w==null||e==null||bb==null)return out;
                try{
                    for(org.joml.primitives.AABBdc box:w.getCubes(e,toJoml(bb)))
                        out.add(net.minecraft.src.AxisAlignedBB.getBoundingBox(box.minX(),box.minY(),box.minZ(),box.maxX(),box.maxY(),box.maxZ()));
                }catch(Throwable bad){out.clear();}
                return out;
        }




        private static final java.util.Map<World,java.util.Map<String,java.lang.ref.WeakReference<LegacyArrayListView<?>>>> WORLD_LISTS=new java.util.WeakHashMap<>();
        @SuppressWarnings({"rawtypes","unchecked"})
        private static synchronized List liveList(World w,String kind,List backing){
                if(w==null||backing==null)return new java.util.ArrayList();
                if(backing instanceof java.util.ArrayList)return backing;
                var lists=WORLD_LISTS.computeIfAbsent(w,k->new java.util.HashMap<>());
                var ref=lists.get(kind);LegacyArrayListView view=ref==null?null:ref.get();
                if(view==null||!view.wraps(backing)){view=new LegacyArrayListView(backing);lists.put(kind,new java.lang.ref.WeakReference<>(view));}
                return view;
        }
        public static List getLoadedEntityList(World w){return liveList(w,"entities",w==null?null:w.getLoadedEntityList());}
        public static List getLoadedTileEntityList(World w){return liveList(w,"tiles",w==null?null:w.getLoadedTileEntityList());}
        public static List getWeatherEffects(World w){return liveList(w,"weather",w==null?null:w.weatherEffects);}


        public static boolean canBlockBePlacedAt(World w, int legacyId, int x, int y, int z, boolean collideCheck) {
                if (w == null) return false;
                try {
                        var custom=forgeSecondary(w,x,y,z);
                        if(custom!=null)return custom.isAirBlock(w,x,y,z)||custom.isBlockReplaceable(w,x,y,z);
                        if (w.isAirBlock(x, y, z)) return true;
                        net.minecraft.core.block.Block existing = w.getBlockType(new net.minecraft.core.world.pos.TilePos(x, y, z));
                        if (existing == null || existing.getLogic() == null) return true;
                        return existing.getLogic().getMaterial().isReplaceable();
                } catch (Throwable t) {
                        return false;
                }
        }

        public static net.minecraft.src.WorldChunkManager getWorldChunkManager(World w) {
                if (w == null) return null;
                net.minecraft.src.WorldChunkManager aether = com.legacybridge.LegacyAetherDimension.originalBiomes(w);
                if(aether!=null)return aether;
                var twilight=com.legacybridge.LegacyMangoTwilightDimension.originalBiomes(w);if(twilight!=null)return twilight;
                var namek=com.legacybridge.LegacyNamekDimension.originalBiomes(w);if(namek!=null)return namek;
                net.minecraft.src.WorldChunkManager biosphere=com.legacybridge.LegacyBiosphereDimension.originalBiomes(w);
                if(biosphere!=null)return biosphere;
                net.minecraft.src.WorldChunkManager moon=com.legacybridge.LegacyMoonDimension.originalBiomes(w);if(moon!=null)return moon;
                net.minecraft.src.WorldChunkManager pagamos=com.legacybridge.LegacyPagamosDimension.originalBiomes(w);
                if(pagamos!=null)return pagamos;
                synchronized (WCM_CACHE) {
                        WeakReference<net.minecraft.src.WorldChunkManager> ref = WCM_CACHE.get(w);
                        net.minecraft.src.WorldChunkManager wcm = ref == null ? null : ref.get();
                        if (wcm == null) {
                                wcm = new net.minecraft.src.WorldChunkManager(w.getBiomeProvider());
                                WCM_CACHE.put(w, new WeakReference<>(wcm));
                        }
                        return wcm;
                }
        }



        public static void spawnParticle(World w, String name, double x, double y, double z,
                                         double dx, double dy, double dz) {
                if (w == null) return;
                try {
                        w.spawnParticle(name, x, y, z, dx, dy, dz, 0, true);
                } catch (Throwable ignored) {
                }
        }











        public static net.minecraft.src.ItemStack getEntityItemStack(net.minecraft.core.entity.EntityItem e) {
                if (e == null) return null;
                try {
                        return net.minecraft.src.ItemStack.of(e.item);
                } catch (Throwable t) {
                        return null;
                }
        }






        public static void setEntityItemStack(net.minecraft.core.entity.EntityItem e,
                        net.minecraft.src.ItemStack stack) {
                if (e == null) return;
                try {
                        java.lang.reflect.Field f = net.minecraft.core.entity.EntityItem.class
                                        .getDeclaredField("item");
                        f.setAccessible(true);
                        f.set(e, itemStackToCore(stack));
                } catch (Throwable ignored) {
                }
        }







        public static net.minecraft.core.item.ItemStack itemStackToCore(net.minecraft.src.ItemStack stack) {
                if (stack == null) return null;
                net.minecraft.core.item.ItemStack core = stack.toCore();
                if (core != null) return core;
                try {
                        Object stone = net.minecraft.core.item.Items.class.getField("STONE").get(null);
                        if (stone instanceof net.minecraft.core.item.Item) {
                                return new net.minecraft.core.item.ItemStack(
                                                (net.minecraft.core.item.Item) stone, stack.stackSize, 0);
                        }
                } catch (Throwable ignored) {
                }
                try {
                        Object[] itemsList = (Object[]) net.minecraft.core.item.Item.class
                                        .getField("itemsList").get(null);
                        for (int i = 1; i < itemsList.length && i < 512; i++) {
                                if (itemsList[i] instanceof net.minecraft.core.item.Item) {
                                        return new net.minecraft.core.item.ItemStack(
                                                        (net.minecraft.core.item.Item) itemsList[i],
                                                        stack.stackSize, 0);
                                }
                        }
                } catch (Throwable ignored) {
                }
                return null;
        }




        public record HeldInteraction(Player player,net.minecraft.core.item.ItemStack core,net.minecraft.src.ItemStack view,int count,int meta){}
        private static final ThreadLocal<HeldInteraction> HELD_INTERACTION=new ThreadLocal<>();
        public static HeldInteraction beginHeldInteraction(Player player){
            HeldInteraction old=HELD_INTERACTION.get();
            if(player!=null&&player.getCurrentEquippedItem()!=null){
                var core=player.getCurrentEquippedItem();var view=net.minecraft.src.ItemStack.of(core);
                HELD_INTERACTION.set(new HeldInteraction(player,core,view,view.stackSize,view.itemDamage));
            }else HELD_INTERACTION.remove();
            return old;
        }
        public static void endHeldInteraction(HeldInteraction previous){
            HeldInteraction current=HELD_INTERACTION.get();
            try{
                if(current!=null&&current.player().getCurrentEquippedItem()==current.core()){
                    var v=current.view();
                    if(v.stackSize!=current.count()||v.itemDamage!=current.meta()){
                        if(!current.player().getGamemode().hasBlockConsumption()&&v.stackSize<current.count())v.stackSize=current.count();
                        if(v.stackSize!=current.count())current.core().stackSize=v.stackSize;
                        if(v.itemDamage!=current.meta())current.core().setMetadata(v.itemDamage);
                    }
                }
            }finally{if(previous==null)HELD_INTERACTION.remove();else HELD_INTERACTION.set(previous);}
        }

        public static net.minecraft.src.ItemStack getCurrentEquippedItemView(Player p) {
                if (p == null) return null;
                try {
                        HeldInteraction current=HELD_INTERACTION.get();
                        if(current!=null&&current.player()==p&&current.core()==p.getCurrentEquippedItem())return current.view();
                        return net.minecraft.src.ItemStack.of(p.getCurrentEquippedItem());
                } catch (Throwable t) {
                        return null;
                }
        }




        public static net.minecraft.core.entity.EntityItem dropLegacyId(Player p,int id,int count){
                if(p==null||count<=0)return null;
                var core=new net.minecraft.src.ItemStack(id,count,0).toCore();
                return core==null?null:p.dropItem(core,0f);
        }


        public static void dropPlayerItemLegacy(Player p, net.minecraft.src.ItemStack stack) {
                if (p == null || stack == null) return;
                try {
                        net.minecraft.core.item.ItemStack core = stack.toCore();
                        if (core != null) p.dropPlayerItem(core);
                } catch (Throwable ignored) {
                }
        }


        public static net.minecraft.src.ItemStack getHeldItemView(Mob m) {
                return null;
        }









        public static net.minecraft.src.ItemStack[] getMainInventory(net.minecraft.src.InventoryPlayer inv) {
                if (inv == null) return new net.minecraft.src.ItemStack[36];
                inv.syncFromCore();
                return inv.mainInventory;
        }











        public static net.minecraft.src.ItemStack[] getArmorInventory(net.minecraft.src.InventoryPlayer inv) {
                if (inv == null) return new net.minecraft.src.ItemStack[4];
                inv.syncFromCore();
                return inv.armorInventory;
        }




        private static net.minecraft.src.ItemStack liveView(net.minecraft.core.item.ItemStack core) {
                if (core == null) return null;
                net.minecraft.src.ItemStack v = net.minecraft.src.ItemStack.of(core);
                if (v != null) v.backing = core;
                return v;
        }


        public static net.minecraft.src.ItemStack getCurrentItemView(net.minecraft.src.InventoryPlayer inv) {
                return inv == null ? null : inv.getCurrentItem();
        }

        private static final Map<Player, WeakReference<net.minecraft.src.InventoryPlayer>> INV_CACHE =
                        new WeakHashMap<Player, WeakReference<net.minecraft.src.InventoryPlayer>>();


        public static net.minecraft.src.InventoryPlayer getInventoryPlayer(Player p) {
                if (p == null) return null;
                synchronized (INV_CACHE) {
                        WeakReference<net.minecraft.src.InventoryPlayer> ref = INV_CACHE.get(p);
                        net.minecraft.src.InventoryPlayer inv = ref == null ? null : ref.get();
                        if (inv == null) {
                                inv = new net.minecraft.src.InventoryPlayer();
                                inv.player = p;
                                if (com.legacybridge.LegacyE22Compat.active() && p instanceof com.legacybridge.LegacyE22Compat.Access a) {
                                    if(a.lb$e22Inventory()!=null)inv=a.lb$e22Inventory();
                                    else a.lb$e22Inventory(inv);
                                }
                                INV_CACHE.put(p, new WeakReference<>(inv));
                        }
                        return inv;
                }
        }


        public static void registerLegacyInventory(Player p, net.minecraft.src.InventoryPlayer inventory) {
                if (inventory == null || p == null || inventory.player != p)
                        throw new IllegalArgumentException("Invalid legacy inventory owner");
                synchronized (INV_CACHE) { INV_CACHE.put(p,new WeakReference<>(inventory)); }
        }




        public static void registerDetachedMaidInventory(Player avatar,net.minecraft.src.InventoryPlayer inventory){
            if(avatar==null||inventory==null||inventory.player!=null||
                    !avatar.getClass().getName().equals("EntityLittleMaidAvatar")||
                    !inventory.getClass().getName().equals("InventoryLittleMaid")||
                    avatar.getClass().getClassLoader()!=inventory.getClass().getClassLoader()||
                    inventory.mainInventory.length!=18||inventory.armorInventory.length!=4)
                throw new IllegalArgumentException("Invalid exact original Maid avatar inventory");
            synchronized(INV_CACHE){INV_CACHE.put(avatar,new WeakReference<>(inventory));}
        }






        public static void syncAllInventories() {
                java.util.List<net.minecraft.src.InventoryPlayer> views;
                synchronized (INV_CACHE) {
                        views = new java.util.ArrayList<net.minecraft.src.InventoryPlayer>(INV_CACHE.size());
                        for (WeakReference<net.minecraft.src.InventoryPlayer> ref : INV_CACHE.values()) {
                                net.minecraft.src.InventoryPlayer inv = ref == null ? null : ref.get();
                                if (inv != null) views.add(inv);
                        }
                }
                for (net.minecraft.src.InventoryPlayer inv : views) {
                        try {
                                inv.syncFromCore();
                        } catch (Throwable ignored) {
                        }
                }
        }

        public static void damageEntity(Mob m, int amount) {
                if (m == null) return;
                try {
                        m.hurt(null, amount, DamageType.GENERIC);
                } catch (Throwable ignored) {
                }
        }

        private static Block<?> playerBlock(net.minecraft.src.Block block) {
                if (block == null) return null;
                if (block.block != null) return block.block;
                Object actual = block.vanillaStatic
                        ? com.legacybridge.VanillaBlocks.byLegacyId(block.legacyId)
                        : com.legacybridge.LegacyIdMap.blockHandleById(block.legacyId);
                return actual instanceof Block<?> b ? b : null;
        }

        public static boolean canHarvestBlock(Player p, net.minecraft.src.Block block) {
                Block<?> b = playerBlock(block);
                return p != null && b != null && p.canHarvestBlock(b);
        }

        public static float getCurrentPlayerStrVsBlock(Player p, net.minecraft.src.Block block) {
                if (p == null || block == null) return 1.0F;
                try {
                        Block<?> b = playerBlock(block);
                        return b == null ? 1.0F : p.getCurrentPlayerStrVsBlock(b);
                } catch (Throwable t) {
                        return 1.0F;
                }
        }







        public static int getTEX(net.minecraft.core.block.entity.TileEntity te) {
                if (te == null || te.tilePos == null) return 0;
                return te.tilePos.x;
        }

        public static int getTEY(net.minecraft.core.block.entity.TileEntity te) {
                if (te == null || te.tilePos == null) return 0;
                return te.tilePos.y;
        }

        public static int getTEZ(net.minecraft.core.block.entity.TileEntity te) {
                if (te == null || te.tilePos == null) return 0;
                return te.tilePos.z;
        }








        public static net.minecraft.core.world.World getTEWorld(net.minecraft.core.block.entity.TileEntity te) {
                return te == null ? null : te.worldObj;
        }










        public static int jetpackCeilingFuel() {
                return scaledCeiling(1.0f);
        }

        public static int jetpackCeilingElectric() {
                return scaledCeiling(0.78125f);
        }

        private static int scaledCeiling(float ratio) {
                try {
                        Object mc = Class.forName("net.minecraft.client.Minecraft")
                                        .getMethod("getMinecraft").invoke(null);
                        java.lang.reflect.Field wf = null;
                        for (java.lang.reflect.Field f : mc.getClass().getFields()) {
                                if (net.minecraft.core.world.World.class.isAssignableFrom(f.getType())) {
                                        wf = f;
                                        break;
                                }
                        }
                        if (wf != null) {
                                net.minecraft.core.world.World w = (net.minecraft.core.world.World) wf.get(mc);
                                if (w != null) {
                                        int h = w.getHeightBlocks();
                                        if (h > 128) return Math.max(128, (int) (h * ratio));
                                }
                        }
                } catch (Throwable ignored) {
                }
                return (int) (128 * ratio);
        }
}
