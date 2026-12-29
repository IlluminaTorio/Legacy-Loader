package com.legacybridge.bridge;

import com.legacybridge.LegacyWorldSourceAccess;
import com.legacybridge.Logger;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Block;
import net.minecraft.src.IBlockAccess;
import java.lang.reflect.*;
import java.util.*;




public final class LegacyStationBlockColors {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String CLIENT=API+"client.";
    private record Context(ClassLoader source,Object colors,Object providers,Object registry,Method rawId,Method providerGet,Method color,Constructor<?> position){}
    private static final Map<ClassLoader,Context> tables=new IdentityHashMap<>();
    private static final Set<ClassLoader> attempted=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Set<Block> warned=Collections.newSetFromMap(new IdentityHashMap<>());
    private LegacyStationBlockColors(){}
    public static synchronized void release(ClassLoader source){tables.remove(source);attempted.remove(source);warned.removeIf(b->b.getClass().getClassLoader()==source);}
    private static Class<?> type(ClassLoader loader,String name)throws ClassNotFoundException{return Class.forName(name,true,loader);}
    private static synchronized Context table(Block block){
        var source=block.getClass().getClassLoader();if(tables.containsKey(source))return tables.get(source);if(!attempted.add(source))return null;
        var before=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(source);
        try{
            Class<?> colorType=type(source,CLIENT+"color.block.BlockColors"),stateType=type(source,API+"block.BlockState");
            Object colors=colorType.getConstructor().newInstance();Class<?> eventType=type(source,CLIENT+"event.color.block.BlockColorsRegisterEvent");Object builder=eventType.getMethod("builder").invoke(null);
            var setter=builder.getClass().getMethod("blockColors",colorType);if(!setter.canAccess(builder))setter.setAccessible(true);setter.invoke(builder,colors);
            var build=builder.getClass().getMethod("build");if(!build.canAccess(builder))build.setAccessible(true);Object event=build.invoke(builder);
            Object bus=type(source,API+"StationAPI").getField("EVENT_BUS").get(null);
            if(type(source,"net.mine_diver.unsafeevents.EventBus").getMethod("post",type(source,"net.mine_diver.unsafeevents.Event")).invoke(bus,event)!=event)return null;
            var providersField=colorType.getDeclaredField("providers");providersField.setAccessible(true);Object providers=providersField.get(colors);
            Object registry=type(source,API+"registry.BlockRegistry").getField("INSTANCE").get(null);
            Method rawId=registry.getClass().getMethod("getRawId",Object.class),providerGet=providers.getClass().getMethod("get",int.class);
            Method get=Arrays.stream(colorType.getMethods()).filter(m->m.getName().equals("getColor")&&m.getParameterCount()==4&&m.getParameterTypes()[0]==stateType&&m.getParameterTypes()[1]==IBlockAccess.class&&m.getParameterTypes()[3]==int.class).findFirst().orElseThrow();
            Constructor<?> position=get.getParameterTypes()[2].getConstructor(int.class,int.class,int.class);
            var result=new Context(source,colors,providers,registry,rawId,providerGet,get,position);tables.put(source,result);
            Logger.info("[stationapi] Original block color event dispatched");return result;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[stationapi] Original block colors unavailable: "+failure);return null;}
        finally{Thread.currentThread().setContextClassLoader(before);}
    }
    public static boolean owns(Block block){
        if(!LegacyStationContent.namedBlock(block))return false;
        Context c=table(block);if(c==null)return false;
        try{return c.providerGet.invoke(c.providers,((Number)c.rawId.invoke(c.registry,block)).intValue())!=null;}
        catch(ReflectiveOperationException|RuntimeException failure){return false;}
    }
    public static int color(Block block,WorldSource world,TilePosc pos,int index,int meta){
        Context c=table(block);if(c==null)return 0xffffff;
        try{
            Object state;IBlockAccess access=null;Object coordinate=null;
            boolean bnb=LegacyStationContent.namedIdentifier(block).startsWith("bnb:")&&LegacyBnbTerrain.owner()!=null;
            if(world!=null&&pos!=null){


                if(bnb)state=LegacyStationWorldState.getView(world,pos.x(),pos.y(),pos.z());
                else if(world instanceof World w)state=LegacyStationState.stateAt(block,w,pos,world.getBlockData(pos));
                else if(!LegacyStationState.wideBlock(block))state=LegacyStationState.stateForData(block,world.getBlockData(pos));
                else return 0xffffff;

                access=new LegacyWorldSourceAccess(world);
                coordinate=c.position.newInstance(pos.x(),pos.y(),pos.z());
            }else{
                state=LegacyStationState.wideBlock(block)?LegacyStationState.defaultState(block):LegacyStationState.stateForData(block,meta);
            }
            int value;
            if(bnb&&world!=null&&pos!=null){
                synchronized(LegacyBnbTerrain.class){
                    var original=LegacyBnbBiomes.originalManager(world,pos);
                    if(original!=null)access=new LegacyWorldSourceAccess(world){@Override public net.minecraft.src.WorldChunkManager getWorldChunkManager(){return original;}};
                    value=((Number)c.color.invoke(c.colors,state,access,coordinate,index)).intValue();
                }
            }else value=((Number)c.color.invoke(c.colors,state,access,coordinate,index)).intValue();
            return value==-1?0xffffff:value&0xffffff;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){


            if(world!=null)synchronized(LegacyStationBlockColors.class){if(warned.add(block))Logger.warn("[stationapi] Original world color callback failed for "+LegacyStationContent.namedIdentifier(block)+": "+failure.getCause());}
            return 0xffffff;
        }
    }
}
