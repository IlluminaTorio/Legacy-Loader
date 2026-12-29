package com.legacybridge.bridge;

import java.lang.reflect.Method;
import java.util.Random;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.ChunkPos;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.IChunkProvider;
import net.minecraft.src.IProgressUpdate;

public final class LegacyStationWorldGen {
    private static final String API="net.modificationstation.stationapi.api.";
    private record Hooks(ClassLoader source,Object bus,Method builder,Method post,Method build,Method world,Method provider,Method biome,Method x,Method z,Method random){}
    private static volatile Hooks hooks;
    private static final ThreadLocal<World> ACTIVE=new ThreadLocal<>();
    private static final java.util.Set<World> FAILED_DECORATION=java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private LegacyStationWorldGen(){}
    public static boolean decorating(World world){return world!=null&&ACTIVE.get()==world;}
    static void withSourcePlacement(World world,Runnable work){
        World previous=ACTIVE.get();if(previous!=null&&previous!=world)throw new IllegalStateException("Nested source decoration across worlds");
        ACTIVE.set(world);try{work.run();}finally{if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);}
    }
    static boolean sourceDecorationAvailable(World world){
        if(hooks==null||world==null||LegacyWorldBridge.isRemote(world)||LegacyStationWorldInit.blocked(world))return false;
        synchronized(FAILED_DECORATION){return !FAILED_DECORATION.contains(world);}
    }

    static void release(ClassLoader source){var current=hooks;if(current!=null&&current.source==source){hooks=null;synchronized(FAILED_DECORATION){FAILED_DECORATION.clear();}}LegacyStationWorldInit.release(source);LegacyStationBiomeFeatures.release(source);LegacyNfcOreProgression.release(source);}
    static synchronized void prepare(ClassLoader source)throws ReflectiveOperationException {
        try{LegacyStationBiomeFeatures.prepare(source);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){com.legacybridge.Logger.error("[stationapi] Original biome feature API unavailable: "+failure,failure);}
        if(hooks!=null)return;
        String eventName=API+"event.world.gen.WorldGenEvent$ChunkDecoration";
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass(eventName);
        if(owner==null||!owner.id.equals("station-world-events-v0"))return;
        Class<?> event=Class.forName(eventName,true,source);
        Class<?> station=Class.forName(API+"StationAPI",true,source);
        Class<?> base=Class.forName("net.mine_diver.unsafeevents.Event",true,source);
        Class<?> busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
        Method builder=event.getMethod("builder");Class<?> b=builder.getReturnType();
        hooks=new Hooks(source,station.getField("EVENT_BUS").get(null),builder,busType.getMethod("post",base),b.getMethod("build"),b.getMethod("world",World.class),b.getMethod("worldSource",IChunkProvider.class),b.getMethod("biome",BiomeGenBase.class),b.getMethod("x",int.class),b.getMethod("z",int.class),b.getMethod("random",Random.class));
        com.legacybridge.Logger.info("[stationapi] Original ChunkDecoration event ready");
        LegacyNfcOreProgression.prepare(source);
    }


    public static void decorateBiomeFeatures(Chunk chunk){
        if(!LegacyStationBiomeFeatures.ready()||chunk==null||ACTIVE.get()!=null)return;
        World world=chunk.world;if(world==null||LegacyWorldBridge.isRemote(world))return;
        Hooks h=hooks;if(h==null)return;
        ACTIVE.set(world);ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(h.source);
        try{LegacyStationBiomeFeatures.decorate(chunk);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){com.legacybridge.Logger.error("[stationapi] Original biome decoration failed: "+failure,failure);}
        finally{Thread.currentThread().setContextClassLoader(previous);ACTIVE.remove();}
    }
    public static void decorate(Chunk chunk){
        LegacyStationBiomeFeatures.finish(chunk);
        if(LegacyBnbStructures.ownsDecoration(chunk)){LegacyBnbStructures.afterDecoration(chunk);return;}
        Hooks h=hooks;if(h==null||chunk==null||!chunk.isTerrainPopulated||ACTIVE.get()!=null)return;
        World world=chunk.world;if(world==null||LegacyWorldBridge.isRemote(world)||LegacyStationWorldInit.blocked(world))return;
        synchronized(FAILED_DECORATION){if(FAILED_DECORATION.contains(world))return;}
        ACTIVE.set(world);ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(h.source);
        try{
            int cx=chunk.pos.x,cz=chunk.pos.z,x=cx<<4,z=cz<<4;
            long seed=world.getRandomSeed();Random random=new Random(seed);long a=random.nextLong()/2*2+1,b=random.nextLong()/2*2+1;random.setSeed((cx*a+cz*b)^seed);




            var climate=LegacyEngineBridge.getWorldChunkManager(world);
            var samples=climate.getBiomesForCoords(x+16,z+16,1,1);
            BiomeGenBase biome=samples[0];
            Object builder=h.builder.invoke(null);
            h.world.invoke(builder,world);h.provider.invoke(builder,new DecorationSource(world));h.biome.invoke(builder,biome);h.x.invoke(builder,x);h.z.invoke(builder,z);h.random.invoke(builder,random);
            Object event=h.build.invoke(builder);
            try{if(h.post.invoke(h.bus,event)!=event)throw new IllegalStateException("Unexpected original ChunkDecoration result");}
            finally{java.lang.ref.Reference.reachabilityFence(climate);}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable reason=failure;while(reason instanceof java.lang.reflect.InvocationTargetException&&reason.getCause()!=null)reason=reason.getCause();
            if(reason instanceof VirtualMachineError fatal)throw fatal;if(reason instanceof ThreadDeath fatal)throw fatal;
            synchronized(FAILED_DECORATION){if(FAILED_DECORATION.add(world))com.legacybridge.Logger.error("[stationapi] Original ChunkDecoration disabled only for native dimension "+world.getDimension().id+" world@"+Integer.toHexString(System.identityHashCode(world))+" after source failure: "+reason,reason);}
        }finally{Thread.currentThread().setContextClassLoader(previous);ACTIVE.remove();}
    }
    static boolean postBnbDecoration(Chunk chunk,BiomeGenBase biome){
        Hooks h=hooks;World world=chunk.world;
        if(h==null||!decorating(world)||LegacyStationWorldInit.blocked(world))return false;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(h.source);
        try{
            int cx=chunk.pos.x,cz=chunk.pos.z,x=cx<<4,z=cz<<4;
            long seed=world.getRandomSeed();Random random=new Random(seed);long a=random.nextLong()/2*2+1,b=random.nextLong()/2*2+1;random.setSeed((cx*a+cz*b)^seed);
            Object builder=h.builder.invoke(null);
            h.world.invoke(builder,world);h.provider.invoke(builder,new DecorationSource(world));h.biome.invoke(builder,biome);h.x.invoke(builder,x);h.z.invoke(builder,z);h.random.invoke(builder,random);
            Object event=h.build.invoke(builder);
            if(h.post.invoke(h.bus,event)!=event)throw new IllegalStateException("Unexpected original BNB ChunkDecoration result");
            return true;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            com.legacybridge.Logger.error("[BNB] Original big-stage ChunkDecoration failed: "+failure,failure);return false;
        }finally{Thread.currentThread().setContextClassLoader(previous);}
    }
    private static final class DecorationSource implements IChunkProvider {
        private final World world;
        DecorationSource(World world){this.world=world;}
        public boolean chunkExists(int x,int z){return world.isChunkLoaded(x,z);}
        public Chunk provideChunk(int x,int z){return chunkExists(x,z)?world.getChunk(new ChunkPos(x,z)):null;}
        public void populate(IChunkProvider source,int x,int z){throw new UnsupportedOperationException("Recursive Station chunk decoration is unavailable");}
        public boolean unload100OldestChunks(){return false;}
        public boolean saveChunks(boolean all,IProgressUpdate progress){throw new UnsupportedOperationException("Saving during Station decoration is unavailable");}
        public boolean canSave(){return false;}
        public String makeString(){return world.getChunkProvider().getInfoString();}
    }
}
