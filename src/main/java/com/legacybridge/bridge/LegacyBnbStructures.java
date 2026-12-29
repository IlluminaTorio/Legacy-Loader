package com.legacybridge.bridge;
import com.legacybridge.*;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.Block;
import net.minecraft.src.WorldGenerator;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.Dimension;
import java.lang.reflect.Method;
import java.util.*;

public final class LegacyBnbStructures {
    private static final String TAG="LLBnbStage", VERSION="LLBnbStageVersion";
    public interface ChunkStage {int ll$bnbStage();void ll$bnbStage(int value);}
    private static final Map<World,Set<String>> REPORTED=new WeakHashMap<>();
    private LegacyBnbStructures(){}
    public static int stage(Chunk chunk){return chunk instanceof ChunkStage state?state.ll$bnbStage():0;}
    private static void stage(Chunk chunk,int status){if(chunk instanceof ChunkStage state){state.ll$bnbStage(status);chunk.isModified=true;}}
    public static void terrain(Chunk chunk){if(chunk!=null&&chunk.world.getDimension()==Dimension.NETHER)stage(chunk,1);}
    public static void save(Chunk chunk,CompoundTag level){int value=stage(chunk);if(value!=0&&chunk.world.getDimension()==Dimension.NETHER){level.putByte(TAG,(byte)value);level.putByte(VERSION,(byte)2);}}
    public static void load(Chunk chunk,CompoundTag level){
        if(chunk instanceof ChunkStage state&&chunk.world.getDimension()==Dimension.NETHER&&level.containsKey(TAG)){
            int value=level.getByte(TAG);


            if(value==2&&!level.containsKey(VERSION))value=3;
            if(value>=1&&value<=4)state.ll$bnbStage(value);
        }
    }
    static void afterSurface(Chunk chunk,LegacyModContainer owner,BiomeGenBase original){
        if(stage(chunk)!=1||original==null)return;
        World world=chunk.world;int cx=chunk.pos.x,cz=chunk.pos.z;
        if(!world.isChunkLoaded(cx,cz)||!world.isChunkLoaded(cx+1,cz)||!world.isChunkLoaded(cx,cz+1)||!world.isChunkLoaded(cx+1,cz+1))return;
        int[] counts={0,0,0};boolean prior=Block.fallInstantly;
        Block.fallInstantly=false;
        try{
            Class<?> biomes=Class.forName("paulevs.bnb.world.biome.BNBBiomes",true,owner.classLoader);
            Class<?> stageType=Class.forName("paulevs.bnb.world.structure.BNBStructureStage",true,owner.classLoader);
            Method getStatus=stageType.getMethod("bnb_getTargetStatus");
            var structures=List.copyOf(LegacyStationBiomeFeatures.get(original,biomes));
            var random=new Random(world.getRandomSeed());long dx=(random.nextLong()>>1<<1)|1L,dz=(random.nextLong()>>1<<1)|1L;
            random.setSeed((long)cx*dx+(long)cz*dz^world.getRandomSeed());
            LegacyStationWorldGen.withSourcePlacement(world,()->{
                for(WorldGenerator source:structures)try{
                    if(stageType.isInstance(source)&&!"TERRAIN".equals(String.valueOf(getStatus.invoke(source))))continue;
                    counts[0]++;if(source.generate(world,random,(cx<<4)|8,0,(cz<<4)|8))counts[1]++;
                }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                    counts[2]++;report(world,"failure:"+source.getClass().getName()+":"+failure,"Original BNB structure failed "+source.getClass().getName()+" at "+cx+","+cz+": "+failure);
                }
            });
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            counts[2]++;report(world,"initialization:"+failure,"Original BNB structure stage unavailable: "+failure);
        }finally{Block.fallInstantly=prior;}
        stage(chunk,counts[2]==0?2:4);
        report(world,"stage1:"+original.biomeName,"Original BNB terrain structures "+original.biomeName+" attempted="+counts[0]+" successful="+counts[1]+" failures="+counts[2]);
    }
    public static boolean ownsDecoration(Chunk chunk){
        return chunk!=null&&stage(chunk)!=0&&LegacyBnbTerrain.owner()!=null&&chunk.world.getDimension()==Dimension.NETHER;
    }
    public static void afterDecoration(Chunk chunk){
        if(!ownsDecoration(chunk))return;
        finishNeighbors(chunk);
    }


    public static void afterLoad(Chunk chunk){
        if(chunk==null||chunk.world.getDimension()!=Dimension.NETHER||LegacyBnbTerrain.owner()==null)return;
        finishNeighbors(chunk);
    }
    private static void finishNeighbors(Chunk trigger){
        World world=trigger.world;
        if(LegacyWorldBridge.isRemote(world)||LegacyStationWorldGen.decorating(world))return;
        var owner=LegacyBnbTerrain.owner();if(owner==null)return;
        int tx=trigger.pos.x,tz=trigger.pos.z;
        for(int dx=-1;dx<=0;dx++)for(int dz=-1;dz<=0;dz++){
            int cx=tx+dx,cz=tz+dz;
            if(!world.isChunkLoaded(cx,cz))continue;
            var target=world.getChunkFromChunkCoords(cx,cz);
            if(stage(target)!=2||!target.isTerrainPopulated)continue;
            boolean ready=true;
            for(int x=0;x<=1&&ready;x++)for(int z=0;z<=1;z++){
                if(!world.isChunkLoaded(cx+x,cz+z)){ready=false;break;}
                var side=world.getChunkFromChunkCoords(cx+x,cz+z);
                if(!side.isTerrainPopulated||stage(side)==1){ready=false;break;}
            }
            if(!ready)continue;
            synchronized(LegacyBnbTerrain.class){
                if(stage(target)!=2)continue;
                BridgeRuntime.pushOwner(owner);
                try{finishBig(target,owner);}finally{BridgeRuntime.popOwner();}
            }
        }
    }
    private static void finishBig(Chunk chunk,LegacyModContainer owner){
        World world=chunk.world;int cx=chunk.pos.x,cz=chunk.pos.z;
        int[] counts={0,0,0};boolean prior=Block.fallInstantly;Block.fallInstantly=false;
        try{
            var grid=LegacyBnbBiomes.originalGrid(world,(cx<<4)+16,(cz<<4)+16,1,1);
            if(grid==null||grid.length!=1||grid[0]==null)throw new IllegalStateException("Source BNB stage2 biome unavailable");
            var original=grid[0];
            Class<?> biomes=Class.forName("paulevs.bnb.world.biome.BNBBiomes",true,owner.classLoader);
            Class<?> stageType=Class.forName("paulevs.bnb.world.structure.BNBStructureStage",true,owner.classLoader);
            Method getStatus=stageType.getMethod("bnb_getTargetStatus");
            var structures=List.copyOf(LegacyStationBiomeFeatures.get(original,biomes));
            var random=new Random(world.getRandomSeed());long dx=(random.nextLong()>>1<<1)|1L,dz=(random.nextLong()>>1<<1)|1L;
            random.setSeed((long)cx*dx+(long)cz*dz^world.getRandomSeed());
            LegacyStationWorldGen.withSourcePlacement(world,()->{
                for(WorldGenerator source:structures)try{
                    if(!stageType.isInstance(source)||!"POPULATION_BIG".equals(String.valueOf(getStatus.invoke(source))))continue;
                    counts[0]++;if(source.generate(world,random,(cx<<4)|8,0,(cz<<4)|8))counts[1]++;
                }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                    counts[2]++;report(world,"big-failure:"+source.getClass().getName()+":"+failure,"Original BNB large structure failed at "+cx+","+cz+": "+failure);
                }
                if(!LegacyStationWorldGen.postBnbDecoration(chunk,original))counts[2]++;
            });
            report(world,"stage2:"+original.biomeName,"Original BNB large structures and event "+original.biomeName+" attempted="+counts[0]+" successful="+counts[1]+" failures="+counts[2]);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            counts[2]++;report(world,"big-initialization:"+failure,"Original BNB large structure stage unavailable: "+failure);
        }finally{Block.fallInstantly=prior;}
        stage(chunk,counts[2]==0?3:4);
    }
    private static void report(World world,String key,String message){
        synchronized(REPORTED){if(REPORTED.computeIfAbsent(world,ignored->new HashSet<>()).add(key))Logger.info("[BNB] "+message);}
    }
}
