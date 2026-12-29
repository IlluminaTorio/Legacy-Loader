package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicSlab;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.core.world.pos.ChunkTilePos;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IChunkProvider;
import net.minecraft.src.IProgressUpdate;
import net.minecraft.src.TileEntity;




public final class FutureChunks {
    private FutureChunks(){}



    public static final class Decoration implements IChunkProvider {
        private final World world;
        private final Chunk current;
        public Decoration(World world,Chunk current){
            this.world=world;this.current=current;
        }
        private boolean here(int x,int z){return current!=null && current.pos.x==x && current.pos.z==z;}
        public boolean chunkExists(int x,int z){return here(x,z)||world.isChunkLoaded(x,z);}
        public Chunk provideChunk(int x,int z){
            if(here(x,z))return current;
            if(!world.isChunkLoaded(x,z))return null;
            var neighbor=world.getChunk(new ChunkPos(x,z));
            return neighbor!=null && neighbor.pos.x==x && neighbor.pos.z==z?neighbor:null;
        }
        public void populate(IChunkProvider source,int x,int z){
            throw new UnsupportedOperationException("Nested decoration in a source generator");
        }
        public boolean unload100OldestChunks(){return false;}
        public boolean saveChunks(boolean all,IProgressUpdate progress){return false;}
        public boolean canSave(){return false;}
        public String makeString(){return world.getChunkProvider().getInfoString();}
    }

    public static int x(Chunk c){return c.pos.x;}
    public static int z(Chunk c){return c.pos.z;}
    public static World world(Chunk c){return c.world;}
    private static boolean inside(Chunk c,int x,int y,int z){
        return x>=0 && x<16 && z>=0 && z<16 && y>=0 && y<c.world.getHeightBlocks();
    }
    private static TilePos absolute(Chunk c,int x,int y,int z){
        return new TilePos((c.pos.x<<4)+x,y,(c.pos.z<<4)+z);
    }
    public static int id(Chunk c,int x,int y,int z){
        return sourceId(c,x,y,z,124);
    }
    public static int sourceId(Chunk c,int x,int y,int z,int lastStock){
        if(!inside(c,x,y,z))return 0;
        var p=new ChunkTilePos(x,y,z);
        var b=c.getBlock(p);
        if(b==null || b==Blocks.AIR)return 0;
        int family=LegacyVanillaVariants.family(b);
        if(family==44 && (c.getBlockData(p)&BlockLogicSlab.MASK_STATE)==BlockLogicSlab.STATE_DOUBLE)return 43;
        if(family>0)return family;
        int extra=FutureContent.additionalBlockId(b);
        if(extra>0)return extra<=lastStock?extra:0;
        return Math.max(0,LegacyIdMap.exactLegacyBlockId(b));
    }
    public static int data(Chunk c,int x,int y,int z){
        if(!inside(c,x,y,z))return 0;
        var p=new ChunkTilePos(x,y,z);
        Block<?> b=c.getBlock(p);
        if(b==null || b==Blocks.AIR)return 0;
        if(b==Blocks.BRICK_STONE_POLISHED_MOSSY)return 1;
        return LegacyVanillaVariants.worldMetadata(b,c.getBlockData(p));
    }
    public static boolean setBlock(Chunk c,int x,int y,int z,int id){
        return setBlock(c,x,y,z,id,0);
    }
    public static boolean setBlock(Chunk c,int x,int y,int z,int id,int meta){
        return sourceSet(c,x,y,z,id,meta,124);
    }
    public static boolean sourceSet(Chunk c,int x,int y,int z,int id,int meta,int lastStock){
        if(!inside(c,x,y,z)||id<0||meta<0||meta>15)return false;
        var p=new ChunkTilePos(x,y,z);
        if(id==0)return c.setBlockIdData(p,Blocks.AIR.id(),0);
        Block<?> target=null;
        if(LegacyIdMap.blockIdConflicted(id) || id>96 && id<=124){
            var owner=BridgeRuntime.owner(null);
            if(owner!=null && LegacyIdMap.blockHandleById(owner.id,id) instanceof Block<?> own)target=own;
        }
        if(target==null && id>96 && id<=lastStock && FutureContent.hasNativeBlock(id)){
            target=FutureContent.nativeBlock(id,meta);
            if(target==null)return false;
            if(id==98)meta=0;
        }
        if(target==null && LegacyIdMap.blockHandleById(id) instanceof Block<?> mapped)target=mapped;
        if(target==null && VanillaBlocks.byLegacyId(id) instanceof Block<?> stock)target=stock;
        if(target==null || target==Blocks.AIR || Blocks.getBlock(target.id())!=target)return false;
        if(target==VanillaBlocks.byLegacyId(id)){
            Block<?> variant=LegacyVanillaVariants.target(id,meta);
            if(variant!=null){
                target=variant;
                meta=LegacyVanillaVariants.nativeData(id,meta,0);
            }else if(LegacyVanillaVariants.family(target)>0||id==64||id==71)return false;
        }
        if(target.getLogic() instanceof FutureGameplay.Machine){
            if(!c.world.isChunkLoaded(c.pos) || c.world.getChunk(c.pos)!=c)return false;
            return FutureGameplay.place(c.world,absolute(c,x,y,z),target,meta,false);
        }
        return c.setBlockIdData(p,target.id(),meta);
    }
    public static boolean setData(Chunk c,int x,int y,int z,int meta){
        if(!inside(c,x,y,z)||meta<0||meta>15)return false;
        var p=new ChunkTilePos(x,y,z);
        var block=c.getBlock(p);
        if(block==null || block==Blocks.AIR)return false;
        int family=LegacyVanillaVariants.family(block);
        if(family>0){
            Block<?> variant=LegacyVanillaVariants.target(family,meta);
            if(variant==null)return false;
            int nativeData=family==44?c.getBlockData(p):LegacyVanillaVariants.nativeData(family,meta,c.getBlockData(p));
            if(variant!=block)return c.setBlockIdData(p,variant.id(),nativeData);
            return c.setBlockData(p,nativeData);
        }
        if(block==Blocks.BRICK_STONE_POLISHED || block==Blocks.BRICK_STONE_POLISHED_MOSSY)
            return meta<2 && c.setBlockIdData(p,FutureContent.nativeBlock(98,meta).id(),0);
        return c.setBlockData(p,meta);
    }
    public static void setBetaData(Chunk c,int x,int y,int z,int meta){setData(c,x,y,z,meta);}
    public static TileEntity getTile(Chunk c,int x,int y,int z){
        return inside(c,x,y,z)?FutureInventoryTiles.adapt(c.getTileEntity(x,y,z)):null;
    }
    public static void putTile(Chunk c,int x,int y,int z,TileEntity tile){
        if(tile!=null && inside(c,x,y,z) && !FutureInventoryTiles.isNativeView(tile))c.setTileEntity(x,y,z,tile);
    }
    public static void removeTile(Chunk c,int x,int y,int z){
        if(inside(c,x,y,z))c.removeTileEntity(x,y,z);
    }
}
