package com.legacybridge.bridge;
import com.legacybridge.*;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import java.util.*;
public final class LegacyBnbSurface {
    private static final Set<String> TERRAIN=Set.of("bnb:block/ametrine_ore","bnb:block/hardened_netherrack","bnb:block/mossy_netherrack","bnb:block/mossy_hardened_netherrack","bnb:block/netherrack_mycorrum","bnb:block/deep_mycorrum","bnb:block/orichalcum_ore","bnb:block/sulphuric_netherrack","bnb:block/sulphurified_netherrack");
    private static final Set<World> REPORTED=Collections.newSetFromMap(new WeakHashMap<>());
    private LegacyBnbSurface(){}
    private static boolean eligible(Block<?> block){return block==Blocks.NETHERRACK||block!=null&&TERRAIN.contains(block.namespaceId().toString());}
    public static void decorate(Chunk chunk){
        World world=chunk.world;
        var owner=LegacyBnbTerrain.owner();if(owner==null||LegacyWorldBridge.isRemote(world))return;
        int cx=chunk.pos.x,cz=chunk.pos.z;
        if(!world.isChunkLoaded(cx,cz)||!world.isChunkLoaded(cx+1,cz)||!world.isChunkLoaded(cx,cz+1)||!world.isChunkLoaded(cx+1,cz+1))return;
        int x0=(cx<<4)|8,z0=(cz<<4)|8;
        synchronized(LegacyBnbTerrain.class){
            BridgeRuntime.pushOwner(owner);
            try{
                BiomeGenBase[] grid=LegacyBnbBiomes.originalGrid(world,x0,z0,16,16);if(grid==null)return;
                Map<BiomeGenBase,List<Object>> available=new IdentityHashMap<>();
                for(var b:grid)if(b!=null)available.computeIfAbsent(b,LegacyStationBiomeRules::rules);
                int[] changes={0};var pos=new TilePos();
                LegacyStationWorldGen.withSourcePlacement(world,()->{
                    for(int dx=0;dx<16;dx++)for(int dz=0;dz<16;dz++){
                        var rules=available.get(grid[dx*16+dz]);if(rules==null||rules.isEmpty())continue;
                        int x=x0+dx,z=z0+dz;
                        for(int y=0;y<world.getHeightBlocks();y++){
                            pos.set(x,y,z);
                            Block<?> before=world.getBlockType(pos);if(!eligible(before))continue;
                            Object state=LegacyStationWorldState.get(world,x,y,z);
                            LegacyStationBiomeRules.applyRules(rules,world,x,y,z,state);
                            if(world.getBlockType(pos)!=before)changes[0]++;
                        }
                    }
                });
                if(LegacyBnbStructures.stage(chunk)==1)LegacyBnbNaturalDecoration.decorate(chunk,owner,grid);
                LegacyBnbStructures.afterSurface(chunk,owner,grid[136]);
                synchronized(REPORTED){if(REPORTED.add(world))Logger.info("[BNB] Original authored biome surface rules executed on native chunk "+cx+","+cz+" changed="+changes[0]);}
            }finally{BridgeRuntime.popOwner();}
        }
    }
}
