package com.legacybridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.save.*;
import net.minecraft.core.world.settings.WorldConfiguration;
import net.minecraft.core.world.chunk.provider.ChunkProvider;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.src.ISaveHandler;
import net.minecraft.src.WorldProvider;



public abstract class LegacyIsolatedGridWorld extends World {
    public java.util.Random rand;
    protected LegacyIsolatedGridWorld(ISaveHandler handler, String name, WorldProvider provider, long seed) {
        this(name, seed, provider);
        if(handler != null) throw new IllegalArgumentException("Isolated legacy world must not use a save handler");
    }
    private LegacyIsolatedGridWorld(String name, long seed, WorldProvider provider) {
        super(Dimension.OVERWORLD, new LevelStorageDummy(), configuration(name,seed), new LevelData(seed,name),
              new DimensionData(Dimension.OVERWORLD,configuration(name,seed)));
        if(provider != null) provider.worldObj=this;
    }
    public static boolean isLegacyFlower(Object obj){
        if(obj instanceof net.minecraft.src.BlockFlower)return true;
        if(!(obj instanceof net.minecraft.src.Block b))return false;


        return b==net.minecraft.src.Block.sapling || b==net.minecraft.src.Block.tallGrass ||
               b==net.minecraft.src.Block.deadBush || b==net.minecraft.src.Block.plantYellow ||
               b==net.minecraft.src.Block.plantRed || b==net.minecraft.src.Block.mushroomBrown ||
               b==net.minecraft.src.Block.mushroomRed || b==net.minecraft.src.Block.crops;
    }
    public static long gridTime(World real){return real!=null?real.getWorldTime():0L;}
    private static WorldConfiguration configuration(String name,long seed) {
        var config=new WorldConfiguration(); config.setWorldName(name); config.setNumericSeed(seed); return config;
    }
    @Override protected ChunkProvider createChunkProvider(LevelStorage ignored) {return null;}
    @Override public void setLightningFlicker(int ignored) {}
    @Override public Block<?> getBlockType(TilePosc p) {
        int raw=getBlockId(p.x(),p.y(),p.z());
        if(raw<=0)return Blocks.AIR;
        Block<?> b=Blocks.getBlock(LegacyIdMap.blockBta(raw));
        return b==null?Blocks.AIR:b;
    }
    @Override public int getBlockData(TilePosc p){ return getBlockMetadata(p.x(),p.y(),p.z());}
    @Override public boolean isBlockLoaded(TilePosc p){return true;}
    @Override public TileEntity getTileEntity(TilePosc p){return getBlockTileEntity(p.x(),p.y(),p.z());}
    @Override public void setTileEntity(TilePosc p,TileEntity tile){setBlockTileEntity(p.x(),p.y(),p.z(),tile==null?null:(net.minecraft.src.TileEntity)tile);}
    @Override public void removeTileEntity(TilePosc p){removeBlockTileEntity(p.x(),p.y(),p.z());}


    @Override public boolean setBlockData(TilePosc p,int meta){return setBlockMetadata(p.x(),p.y(),p.z(),meta);}
    @Override public boolean setBlockDataNotify(TilePosc p,int meta){return setBlockMetadata(p.x(),p.y(),p.z(),meta);}
    @Override public boolean setBlockTypeDataRaw(TilePosc p,Block<?> b,int meta) {
        return setBlockAndMetadata(p.x(),p.y(),p.z(),b==null||b==Blocks.AIR?0:LegacyIdMap.blockLegacy(b.id()),meta);
    }
    @Override public boolean setBlockTypeRaw(TilePosc p,Block<?> b){return setBlock(p.x(),p.y(),p.z(),b==null||b==Blocks.AIR?0:LegacyIdMap.blockLegacy(b.id()));}

    public abstract boolean setBlockMetadata(int x,int y,int z,int meta);
    public abstract boolean setBlock(int x,int y,int z,int id);
    public abstract boolean setBlockAndMetadata(int x,int y,int z,int id,int meta);
    public abstract int getBlockId(int x,int y,int z);
    public abstract int getBlockMetadata(int x,int y,int z);
    public abstract TileEntity getBlockTileEntity(int x,int y,int z);
    public abstract void setBlockTileEntity(int x,int y,int z,net.minecraft.src.TileEntity tile);
    public abstract void removeBlockTileEntity(int x,int y,int z);
}
