package com.legacybridge.bridge;

import java.lang.reflect.Method;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.Block;

public final class LegacyStationWorldState {
    private static final String API="net.modificationstation.stationapi.api.";
    private record Hooks(ClassLoader source,Method stateBlock,Method builder,Method post,Object bus,Method canceled,java.lang.reflect.Field override,Method build,Method world,Method chunk,Method x,Method y,Method z,Method old,Method requested,Method replacement){}
    private static volatile Hooks hooks;
    private LegacyStationWorldState(){}
    static void release(ClassLoader source){var existing=hooks;if(existing!=null&&existing.source==source)hooks=null;}
    public static int bottomY(World world){return world.getWorldType().getMinY(world);}
    public static int topY(World world){return world.getWorldType().getMaxY(world)+1;}
    public static int bottomSection(World world){return Math.floorDiv(bottomY(world),16);}
    public static int topSection(World world){return Math.floorDiv(topY(world)-1,16)+1;}
    private static final java.util.Map<Object,java.util.Map<Class<?>,java.lang.ref.WeakReference<Object>>> VIEW_ADAPTERS=new java.util.WeakHashMap<>();
    public static boolean isView(Object value,Class<?> viewType){
        if(value==null)return false;if(viewType.isInstance(value))return true;
        if(!viewType.getName().equals("net.modificationstation.stationapi.api.world.BlockStateView")||!viewType.isInterface())return false;
        Object actual=value instanceof com.legacybridge.LegacyWorldSourceAccess access?access.nativeSource():value;
        return actual instanceof World||actual instanceof net.minecraft.core.world.chunk.ChunkCache;
    }
    public static Object asView(Object value,Class<?> viewType){
        if(value==null||viewType.isInstance(value))return value;
        if(!viewType.getName().equals("net.modificationstation.stationapi.api.world.BlockStateView")||!viewType.isInterface())return value;
        Object actual=value instanceof com.legacybridge.LegacyWorldSourceAccess access?access.nativeSource():value;
        if(!(actual instanceof World)&&!(actual instanceof net.minecraft.core.world.chunk.ChunkCache))return value;
        synchronized(VIEW_ADAPTERS){
            var byType=VIEW_ADAPTERS.computeIfAbsent(actual,ignored->new java.util.WeakHashMap<>());var old=byType.get(viewType);
            Object cached=old==null?null:old.get();if(cached!=null)return cached;
            Object proxy=java.lang.reflect.Proxy.newProxyInstance(viewType.getClassLoader(),new Class<?>[]{viewType},(instance,method,args)->{
                if(method.getDeclaringClass()==Object.class)return switch(method.getName()){case "toString"->"Native Station state view";case "hashCode"->System.identityHashCode(instance);case "equals"->instance==args[0];default->throw new UnsupportedOperationException(method.getName());};
                if(method.getName().equals("getBlockState")&&args!=null){
                    if(args.length==3)return getView(actual,(Integer)args[0],(Integer)args[1],(Integer)args[2]);
                    if(args.length==1&&args[0] instanceof net.minecraft.core.world.chunk.ChunkPosition pos)return getViewPosition(actual,pos);
                }
                throw new UnsupportedOperationException("Original Station view "+method.getName());
            });
            byType.put(viewType,new java.lang.ref.WeakReference<>(proxy));return proxy;
        }
    }
    public static Object getViewPosition(Object view,net.minecraft.core.world.chunk.ChunkPosition pos){return getView(view,pos.x,pos.y,pos.z);}
    public static Object getView(Object view,int x,int y,int z){
        if(view instanceof World world)return get(world,x,y,z);
        if(view instanceof com.legacybridge.LegacyWorldSourceAccess source)view=source.nativeSource();
        if(view instanceof World world)return get(world,x,y,z);
        if(view instanceof net.minecraft.core.world.chunk.ChunkCache cache){
            try{int cx=Math.floorDiv(x,16),cz=Math.floorDiv(z,16);var chunk=cache.getChunk(new net.minecraft.core.world.pos.ChunkPos(cx,cz));if(chunk==null||chunk.pos.x!=cx||chunk.pos.z!=cz)return LegacyStationNativeStates.air();return getChunkState(chunk,x&15,y,z&15);}
            catch(IndexOutOfBoundsException outside){return LegacyStationNativeStates.air();}
        }
        if(view==null)throw new NullPointerException("Original Station BlockStateView");
        try{
            var method=view.getClass().getMethod("getBlockState",int.class,int.class,int.class);if(!method.canAccess(view))method.setAccessible(true);
            return method.invoke(view,x,y,z);
        }catch(java.lang.reflect.InvocationTargetException failure){
            Throwable cause=failure.getCause();if(cause instanceof RuntimeException r)throw r;if(cause instanceof Error e)throw e;throw new IllegalStateException("Original Station BlockStateView",cause);
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Original Station BlockStateView unavailable",failure);}
    }
    public static Object setChunkState(Chunk chunk,int x,int y,int z,Object requested){
        if(chunk==null||chunk.world==null||x<0||x>15||z<0||z>15||y<bottomY(chunk.world)||y>=topY(chunk.world))return null;
        if(!chunk.world.isChunkLoaded(chunk.pos.x,chunk.pos.z)||chunk.world.getChunkFromChunkCoords(chunk.pos.x,chunk.pos.z)!=chunk)return null;
        return set(chunk.world,(chunk.pos.x<<4)|x,y,(chunk.pos.z<<4)|z,requested,false);
    }
    public static Object setChunkStateMeta(Chunk chunk,int x,int y,int z,Object requested,int meta){
        if(chunk==null||chunk.world==null||x<0||x>15||z<0||z>15||y<bottomY(chunk.world)||y>=topY(chunk.world))return null;
        if(!chunk.world.isChunkLoaded(chunk.pos.x,chunk.pos.z)||chunk.world.getChunkFromChunkCoords(chunk.pos.x,chunk.pos.z)!=chunk)return null;
        return setWithMeta(chunk.world,(chunk.pos.x<<4)|x,y,(chunk.pos.z<<4)|z,requested,meta,false);
    }
    public static Object getChunkState(Chunk chunk,int x,int y,int z){
        if(chunk==null||chunk.world==null||x<0||x>15||z<0||z>15||y<bottomY(chunk.world)||y>=topY(chunk.world))return LegacyStationNativeStates.air();
        var local=new net.minecraft.core.world.pos.ChunkTilePos(x,y,z);
        var actual=chunk.getBlock(local);if(actual==null||actual==net.minecraft.core.block.Blocks.AIR)return LegacyStationNativeStates.air();
        Object shim=actual.getLogic();if(!(shim instanceof Block))shim=com.legacybridge.LegacyContentRegistry.shimOf(actual);
        if(shim instanceof Block source&&LegacyStationContent.namedBlock(source)&&LegacyStationState.wideBlock(source))
            return LegacyStationState.stateAtOrdinal(source,LegacyWideStationState.ordinalInChunk(chunk,local,actual));
        return LegacyStationNativeStates.state(chunk.world,new TilePos(chunk.pos,local),actual,chunk.getBlockData(local));
    }
    public static Object getPosition(World world,net.minecraft.core.world.chunk.ChunkPosition pos){return get(world,pos.x,pos.y,pos.z);}
    public static Object setPosition(World world,net.minecraft.core.world.chunk.ChunkPosition pos,Object requested){return set(world,pos.x,pos.y,pos.z,requested,true);}
    public static Object setPositionRaw(World world,net.minecraft.core.world.chunk.ChunkPosition pos,Object requested){return set(world,pos.x,pos.y,pos.z,requested,false);}
    private static boolean accessible(World world,TilePos pos){
        if(world==null||!pos.inBounds(world))return false;
        if(LegacyStationWorldGen.decorating(world))return world.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16));
        return LegacyFarChunkAccess.ensure(world,pos,false);
    }
    public static Object get(World world,int x,int y,int z){
        TilePos pos=new TilePos(x,y,z);
        if(!accessible(world,pos))return LegacyStationNativeStates.air();
        return LegacyStationNativeStates.state(world,pos,world.getBlockType(pos),world.getBlockData(pos));
    }
    private static synchronized Hooks hooks(ClassLoader source)throws ReflectiveOperationException{
        Hooks current=hooks;if(current!=null&&current.source==source)return current;
        Class<?> event=Class.forName(API+"event.world.BlockSetEvent",true,source);
        Class<?> station=Class.forName(API+"StationAPI",true,source);
        Class<?> state=Class.forName(API+"block.BlockState",true,source);
        Class<?> base=Class.forName("net.mine_diver.unsafeevents.Event",true,source);
        Class<?> busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
        Object bus=station.getField("EVENT_BUS").get(null);Method builder=event.getMethod("builder");
        Class<?> b=builder.getReturnType();
        return hooks=new Hooks(source,state.getMethod("getBlock"),builder,busType.getMethod("post",base),bus,event.getMethod("isCanceled"),event.getField("overrideState"),b.getMethod("build"),b.getMethod("world",World.class),b.getMethod("chunk",Chunk.class),b.getMethod("x",int.class),b.getMethod("y",int.class),b.getMethod("z",int.class),b.getMethod("oldState",state),b.getMethod("blockState",state),b.getMethod("overrideState",state));
    }
    public static Object set(World world,int x,int y,int z,Object requested,boolean notify){
        if(world==null||LegacyWorldBridge.isRemote(world))return null;
        TilePos pos=new TilePos(x,y,z);if(!accessible(world,pos))return null;
        var actual=world.getBlockType(pos);int raw=world.getBlockData(pos);
        Object old=LegacyStationNativeStates.state(world,pos,actual,raw);
        try{
            if(requested==null)throw new IllegalArgumentException("Missing original Station block state");
            ClassLoader source=requested.getClass().getClassLoader();Hooks h=hooks;if(h==null||h.source!=source)h=hooks(source);
            Object replacement=post(h,world,pos,old,requested);
            if(replacement==null||replacement==old)return null;
            if(!(h.stateBlock.invoke(replacement) instanceof Block block))throw new UnsupportedOperationException("Original Station event requested unsupported replacement");
            boolean named=LegacyStationContent.namedBlock(block);
            var destination=named?block.handle():LegacyStationNativeStates.nativeOf(block);
            if(destination==null)throw new UnsupportedOperationException("Original Station event requested an unregistered replacement");
            int data;
            if(named)data=LegacyStationState.dataForState(block,replacement,destination==actual?raw&15:0);
            else {if(replacement!=LegacyStationState.defaultState(block))throw new UnsupportedOperationException("Original Station stock properties are not projected");data=destination==actual?raw:0;}
            if(named&&LegacyStationState.wideBlock(block)){int ordinal=LegacyStationState.ordinalOf(block,replacement);return LegacyWideStationState.set(world,pos,destination,ordinal,data,notify)?old:null;}
            if(destination==actual&&data==0&&com.legacybridge.LegacyOreHostCompat.marked(destination,raw))data=raw;
            if(destination==actual&&data==raw)return null;
            boolean changed=destination==actual?(notify?world.setBlockDataNotify(pos,data):world.setBlockData(pos,data)):(notify?world.setBlockTypeDataNotify(pos,destination,data):world.setBlockTypeData(pos,destination,data));
            if(changed&&destination==actual){
                int fallback=destination.lightEmission();
                if(LegacyStationState.emission(block,raw,fallback)!=LegacyStationState.emission(block,data,fallback))
                    world.scheduleLightingUpdate(net.minecraft.core.enums.LightLayer.Block,pos);
            }
            return changed?old:null;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Station BlockSetEvent unavailable",e.getCause()==null?e:e.getCause());}
    }

    public static Object setWithMeta(World world,int x,int y,int z,Object requested,int meta){return setWithMeta(world,x,y,z,requested,meta,true);}
    private static Object setWithMeta(World world,int x,int y,int z,Object requested,int meta,boolean notify){
        if(world==null||LegacyWorldBridge.isRemote(world)||requested==null||meta<0||meta>15)return null;
        TilePos pos=new TilePos(x,y,z);if(!accessible(world,pos))return null;
        var actual=world.getBlockType(pos);int raw=world.getBlockData(pos);
        Object old=LegacyStationNativeStates.state(world,pos,actual,raw);
        try{
            ClassLoader source=requested.getClass().getClassLoader();Hooks h=hooks;if(h==null||h.source!=source)h=hooks(source);
            Object builder=h.builder.invoke(null);
            h.world.invoke(builder,world);h.chunk.invoke(builder,world.getChunk(pos));h.x.invoke(builder,x);h.y.invoke(builder,y);h.z.invoke(builder,z);
            h.old.invoke(builder,old);h.requested.invoke(builder,requested);h.replacement.invoke(builder,requested);
            Class<?> builderType=h.builder.getReturnType();
            builderType.getMethod("blockMeta",int.class).invoke(builder,meta);builderType.getMethod("overrideMeta",int.class).invoke(builder,meta);
            Object event=h.build.invoke(builder);
            if(h.post.invoke(h.bus,event)!=event)throw new IllegalStateException("Unexpected source BlockSetEvent dispatch");
            if(Boolean.TRUE.equals(h.canceled.invoke(event)))return null;
            Object replacement=h.override.get(event);
            int resultMeta=h.override.getDeclaringClass().getField("overrideMeta").getInt(event);
            if(replacement==null||resultMeta<0||resultMeta>15)return null;
            if(!(h.stateBlock.invoke(replacement) instanceof Block block))throw new UnsupportedOperationException("Original Station event requested unsupported replacement");
            boolean named=LegacyStationContent.namedBlock(block);
            net.minecraft.core.block.Block<?> destination=named?block.handle():LegacyStationNativeStates.nativeOf(block);
            if(destination==null)throw new UnsupportedOperationException("Original Station event requested unregistered replacement");
            int data;
            if(named)data=LegacyStationState.dataForState(block,replacement,resultMeta);
            else {
                if(replacement!=LegacyStationState.defaultState(block))throw new UnsupportedOperationException("Original Station stock properties are not projected");
                int legacyId=block.legacyId;
                if(legacyId==0){if(resultMeta!=0)return null;data=0;}
                else {
                    var variant=com.legacybridge.LegacyVanillaVariants.target(legacyId,resultMeta);
                    if(variant==null&&(com.legacybridge.LegacyVanillaVariants.family(destination)>0||legacyId==64||legacyId==71))return null;
                    if(variant!=null){destination=variant;data=com.legacybridge.LegacyVanillaVariants.nativeData(legacyId,resultMeta,0);}else data=resultMeta;
                }
            }
            if(named&&LegacyStationState.wideBlock(block)){int ordinal=LegacyStationState.ordinalOf(block,replacement);return LegacyWideStationState.set(world,pos,destination,ordinal,data,notify)?old:null;}
            if(destination==actual&&data==0&&com.legacybridge.LegacyOreHostCompat.marked(destination,raw))data=raw;
            if(destination==actual&&data==raw)return null;
            boolean changed=destination==actual?(notify?world.setBlockDataNotify(pos,data):world.setBlockData(pos,data)):(notify?world.setBlockTypeDataNotify(pos,destination,data):world.setBlockTypeData(pos,destination,data));
            if(changed&&destination==actual){int fallback=destination.lightEmission();if(LegacyStationState.emission(block,raw,fallback)!=LegacyStationState.emission(block,data,fallback))world.scheduleLightingUpdate(net.minecraft.core.enums.LightLayer.Block,pos);}
            return changed?old:null;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Station explicit-metadata BlockSetEvent unavailable",e.getCause()==null?e:e.getCause());}
    }
    private static Object post(Hooks h,World world,TilePos pos,Object old,Object requested)throws ReflectiveOperationException{
        Object builder=h.builder.invoke(null);
        h.world.invoke(builder,world);h.chunk.invoke(builder,world.getChunk(pos));h.x.invoke(builder,pos.x());h.y.invoke(builder,pos.y());h.z.invoke(builder,pos.z());
        h.old.invoke(builder,old);h.requested.invoke(builder,requested);h.replacement.invoke(builder,requested);
        Object e=h.build.invoke(builder);
        if(h.post.invoke(h.bus,e)!=e)throw new IllegalStateException("Unexpected original BlockSetEvent dispatch");
        return Boolean.TRUE.equals(h.canceled.invoke(e))?null:h.override.get(e);
    }
}
