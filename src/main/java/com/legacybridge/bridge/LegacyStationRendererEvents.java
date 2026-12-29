package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyEntityRegistry;
import com.legacybridge.Logger;
import java.util.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.entity.Entity;




public final class LegacyStationRendererEvents {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String EVENT=API+"client.event.render.entity.EntityRendererRegisterEvent";
    private static final Set<ClassLoader> ATTEMPTED=Collections.newSetFromMap(new WeakHashMap<>());
    private LegacyStationRendererEvents(){}
    public static synchronized int dispatch(){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT)return 0;
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(source==null||ATTEMPTED.contains(source)||!LegacyStationAfterContent.verifiedModule(source,EVENT,"station-entities-v0",254374L,"a95b9e29d409a2d0cc9b2d0e7b78198224ab5044875f67c60d4c85da8cbaac70"))return 0;
        ATTEMPTED.add(source);
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(source);
        Map<Class<?>,Object> recorded=new LinkedHashMap<>();
        try{
            Class<?> type=Class.forName(EVENT,true,source),station=Class.forName(API+"StationAPI",true,source);
            Class<?> eventBase=Class.forName("net.mine_diver.unsafeevents.Event",true,source),busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
            if(type.getClassLoader()!=source||station.getClassLoader()!=source)throw new IllegalStateException("Foreign Station renderer event");
            var factory=type.getMethod("builder");Object builder=factory.invoke(null);
            factory.getReturnType().getMethod("renderers",Map.class).invoke(builder,recorded);
            Object event=factory.getReturnType().getMethod("build").invoke(builder),bus=station.getField("EVENT_BUS").get(null);
            if(busType.getMethod("post",eventBase).invoke(bus,event)!=event)throw new IllegalStateException("Original Station renderer event result mismatch");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure;while(cause instanceof java.lang.reflect.InvocationTargetException&&cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
            if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;
            Logger.error("[stationapi] Original EntityRendererRegisterEvent incomplete; retaining valid original registrations",cause);
        }finally{Thread.currentThread().setContextClassLoader(previous);}
        int accepted=0;
        for(var e:recorded.entrySet()){
            Class<?> entity=e.getKey();Object renderer=e.getValue();
            if(entity==null||renderer==null||entity.getClassLoader()!=source||renderer.getClass().getClassLoader()!=source||
                !Entity.class.isAssignableFrom(entity)||!LegacyStationEntities.rendererTarget(entity))continue;
            var owner=BridgeRuntime.ownerOfClass(entity.getName());var artOwner=BridgeRuntime.ownerOfClass(renderer.getClass().getName());
            if(owner==null||artOwner==null||owner.classLoader!=source||artOwner.classLoader!=source||!owner.active()||!artOwner.active()||!"babric".equals(owner.kind)||!"babric".equals(artOwner.kind))continue;
            if(!(renderer instanceof net.minecraft.src.Render))continue;
            LegacyEntityRegistry.addRenderer(entity,renderer);accepted++;
        }
        Logger.info("[stationapi] Original EntityRendererRegisterEvent: "+accepted+"/"+recorded.size()+" source renderer registrations");
        return accepted;
    }
}
