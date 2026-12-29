package com.legacybridge;

import com.legacybridge.bridge.LegacyWorldBridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.chunk.ChunkLoader;
import net.minecraft.src.ISaveHandler;
import net.minecraft.src.IChunkLoader;
import net.minecraft.src.WorldInfo;
import net.minecraft.src.WorldProvider;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;



public final class FutureSaveHandler implements ISaveHandler {
    private final World world;
    private IChunkLoader chunks;
    public FutureSaveHandler(World world){this.world=world;}

    @Override public File getMapFile(String name){
        if(name==null || name.isBlank() || name.contains("/") || name.contains("\\") || name.contains(":"))
            throw new IllegalArgumentException("Invalid world data file name");
        return world.getLevelStorage().getDataFile(name);
    }
    @Override public void checkSessionLock(){world.getLevelStorage().checkSessionLock();}
    @Override public WorldInfo loadWorldInfo(){return LegacyWorldBridge.getWorldInfo(world);}
    private void checkInfo(WorldInfo info){
        if(info!=loadWorldInfo())throw new IllegalArgumentException("Unbound world info");
        checkSessionLock();
    }
    @Override public void saveWorldInfo(WorldInfo info){
        checkInfo(info);
        world.getLevelStorage().saveLevelData(world.getLevelData());
    }
    @Override public void saveWorldInfoAndPlayer(WorldInfo info,List players){
        checkInfo(info);
        var nativePlayers=new ArrayList<Player>();
        for(Object value:players){
            if(!(value instanceof Player player) || player.world!=world)throw new IllegalArgumentException("Foreign player");
            nativePlayers.add(player);
        }
        world.getLevelStorage().saveLevelDataAndPlayerData(world.getLevelData(),nativePlayers);
    }
    @Override public synchronized IChunkLoader getChunkLoader(WorldProvider provider){
        if(provider!=null && provider.worldObj!=null && provider.worldObj!=world)
            throw new IllegalArgumentException("Foreign world provider");
        if(chunks==null){
            ChunkLoader nativeLoader=world.getLevelStorage().getChunkLoader(world.getDimension());
            if(nativeLoader==null)return null;
            chunks=new IChunkLoader(){
                private void requireWorld(World w){if(w!=world)throw new IllegalArgumentException("Foreign world");}
                public Chunk loadChunk(World w,int x,int z){
                    requireWorld(w);
                    try{return nativeLoader.loadChunk(w,x,z);}catch(IOException ex){throw new UncheckedIOException(ex);}
                }
                public void saveChunk(World w,Chunk chunk){
                    requireWorld(w);checkSessionLock();
                    try{nativeLoader.saveChunk(w,chunk);}catch(IOException ex){throw new UncheckedIOException(ex);}
                }

                public void saveExtraChunkData(World w,Chunk chunk){requireWorld(w);}
                public void chunkTick(){}
                public void saveExtraData(){}
            };
        }
        return chunks;
    }
}
