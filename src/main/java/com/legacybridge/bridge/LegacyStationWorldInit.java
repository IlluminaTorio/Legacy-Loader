package com.legacybridge.bridge;

import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.world.World;

public final class LegacyStationWorldInit {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String EVENT=API+"event.world.WorldEvent$Init";
    private enum Phase {POSTING,READY,FAILED}
    private record Attempt(ClassLoader source,Phase phase){}
    private static final Map<World,Attempt> WORLDS=new WeakHashMap<>();
    private LegacyStationWorldInit(){}
    public static void dispatch(World world){
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(world==null||source==null||!LegacyStationAfterContent.verifiedModule(source,EVENT,"station-world-events-v0",247093L,"14b66ae1cc414768a93f45e3b379a376f5797421181d83128ade90c8831029aa"))return;
        synchronized(WORLDS){if(WORLDS.containsKey(world))return;WORLDS.put(world,new Attempt(source,Phase.POSTING));}
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(source);
        Phase phase=Phase.FAILED;
        try{
            Class<?> type=Class.forName(EVENT,true,source),station=Class.forName(API+"StationAPI",true,source);
            Class<?> eventBase=Class.forName("net.mine_diver.unsafeevents.Event",true,source),busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
            if(type.getClassLoader()!=source||station.getClassLoader()!=source)throw new IllegalStateException("Foreign Station world initialization event");
            var factory=type.getMethod("builder");Class<?> builderType=factory.getReturnType();
            Object builder=factory.invoke(null);builderType.getMethod("world",World.class).invoke(builder,world);
            Object event=builderType.getMethod("build").invoke(builder);
            if(type.getField("world").get(event)!=world)throw new IllegalStateException("Original World.Init supplied different native world");
            if(busType.getMethod("post",eventBase).invoke(station.getField("EVENT_BUS").get(null),event)!=event)throw new IllegalStateException("Original World.Init event result mismatch");
            phase=Phase.READY;
            LegacyStationBiomeFeatures.initialize(world);
            Logger.info("[stationapi] Original WorldEvent.Init dispatched for native dimension "+world.getDimension().id+" world@"+Integer.toHexString(System.identityHashCode(world)));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure;while(cause instanceof java.lang.reflect.InvocationTargetException&&cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
            if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;
            if(cause instanceof InterruptedException)Thread.currentThread().interrupt();
            Logger.error("[stationapi] Original WorldEvent.Init incomplete for native dimension "+world.getDimension().id+": "+cause,cause);
        }finally{
            synchronized(WORLDS){WORLDS.put(world,new Attempt(source,phase));}
            Thread.currentThread().setContextClassLoader(previous);
        }
    }
    static boolean blocked(World world){synchronized(WORLDS){Attempt attempt=WORLDS.get(world);return attempt!=null&&attempt.phase!=Phase.READY;}}
    static void release(ClassLoader source){synchronized(WORLDS){WORLDS.values().removeIf(attempt->attempt.source==source);}}
}
