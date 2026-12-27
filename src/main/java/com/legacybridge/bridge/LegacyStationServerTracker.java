package com.legacybridge.bridge;

import com.legacybridge.Logger;
import com.legacybridge.LegacyBabricFabricContainer;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.entity.Entity;
import net.minecraft.server.entity.EntityTrackerImpl;
import net.minecraft.src.MCHash;

import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;



public final class LegacyStationServerTracker {
    private static final String EVENT="net.modificationstation.stationapi.api.server.event.entity.TrackEntityEvent";
    private static volatile EventPlan plan;
    private final EntityTrackerImpl tracker;
    private final LiveHash trackedEntities;
    private LegacyStationServerTracker(EntityTrackerImpl tracker){this.tracker=tracker;this.trackedEntities=new LiveHash(tracker);}
    public static boolean enabled(){return plan!=null;}
    public static LegacyStationServerTracker bind(EntityTrackerImpl tracker){return new LegacyStationServerTracker(tracker);}

    public void method_1666(Entity entity,int distance,int period){method_1667(entity,distance,period,false);}
    public void method_1667(Entity entity,int distance,int period,boolean velocity){
        if(period<=0||distance<0)throw new IllegalArgumentException("Invalid legacy tracking parameters");
        tracker.trackEntity(entity,distance,period,velocity);
    }
    public void method_1669(Entity entity){tracker.untrackEntity(entity);}

    private static final class LiveHash extends MCHash implements LegacyServerHash.LiveContains {
        final EntityTrackerImpl tracker;
        LiveHash(EntityTrackerImpl tracker){this.tracker=tracker;}
        @Override public boolean containsKey(int id){return tracker.trackedEntityHashTable.containsKey(id);}
        @Override public Object lookup(int id){return tracker.trackedEntityHashTable.get(id);}
        @Override public void addKey(int id,Object entry){throw new UnsupportedOperationException("Use the native tracker to register entities");}
        @Override public Object removeObject(int id){throw new UnsupportedOperationException("Use the native tracker to unregister entities");}
        @Override public void clearMap(){throw new UnsupportedOperationException("Native tracker owns entity entries");}
    }
    private record EventPlan(ClassLoader loader,Object bus,Method builder,Method tracker,Method entities,
                             Method entity,Method build,Method post){}
    static void install(ClassLoader shared,List<BabricBridge.BabricMod> participants,Map<BabricBridge.BabricMod,? extends ModContainer> providers,Object bus,Class<?> busType,Class<?> eventType){
        var owner=participants.stream().filter(m->"station-entities-v0".equals(m.id)&&m.loader==shared&&m.successful.stream().anyMatch(x->x.contains("TrackingParametersImpl"))&&!m.failures.containsKey("stationapi:init")).findFirst().orElse(null);
        if(owner==null)return;
        try{
            if(!(providers.get(owner) instanceof LegacyBabricFabricContainer exact)||!exact.ownsClass(EVENT))
                throw new IllegalStateException("Station tracker event is not owned by its declared provider");
            Class<?> type=Class.forName(EVENT,true,shared);
            if(type.getClassLoader()!=shared)throw new IllegalStateException("Station tracker event ownership mismatch");
            Method builder=type.getMethod("builder");Class<?> b=builder.getReturnType();
            plan=new EventPlan(shared,bus,builder,b.getMethod("entityTracker",LegacyStationServerTracker.class),
                    b.getMethod("trackedEntities",MCHash.class),b.getMethod("entityToTrack",Entity.class),
                    b.getMethod("build"),busType.getMethod("post",eventType));
            Logger.info("[stationapi] Native dedicated TrackEntityEvent enabled");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){owner.fail("stationapi:tracking",failure.toString());Logger.warn("[stationapi] Native tracker bridge unavailable: "+failure);}
    }
    public void afterNativeTrack(Entity entity){
        EventPlan p=plan;if(p==null)return;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();
        try{
            Thread.currentThread().setContextClassLoader(p.loader);
            Object b=p.builder.invoke(null);
            p.tracker.invoke(b,this);
            p.entities.invoke(b,trackedEntities);p.entity.invoke(b,entity);
            Object event=p.build.invoke(b);
            if(p.post.invoke(p.bus,event)!=event)throw new IllegalStateException("Unexpected TrackEntityEvent dispatch result");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure instanceof InvocationTargetException t&&t.getCause()!=null?t.getCause():failure;
            if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;

            if(plan==p){plan=null;Logger.error("[stationapi] Native TrackEntityEvent disabled: "+cause,cause);}
        }finally{Thread.currentThread().setContextClassLoader(previous);}
    }
}
