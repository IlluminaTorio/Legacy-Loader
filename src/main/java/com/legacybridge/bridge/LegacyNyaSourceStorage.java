package com.legacybridge.bridge;
import net.minecraft.core.world.save.LevelStorage;
import net.minecraft.core.world.save.LevelStorageBase;
import net.minecraft.core.world.chunk.ChunkLoader;
import net.minecraft.src.WorldProvider;

public final class LegacyNyaSourceStorage {
    private LegacyNyaSourceStorage(){}

    public static ChunkLoader chunkStorage(LevelStorage storage,WorldProvider provider){
        if(!(storage instanceof LevelStorageBase)||provider==null||provider.worldObj==null||provider.worldObj.getLevelStorage()!=storage||provider.worldObj.getDimension()==null||LegacyWorldBridge.isRemote(provider.worldObj))return null;
        return storage.getChunkLoader(provider.worldObj.getDimension());
    }
}
