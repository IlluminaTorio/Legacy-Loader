package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyEntityFactory;
import com.legacybridge.Logger;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.factories.EntityFactory;
import net.minecraft.core.util.collection.NamespaceID;

public final class LegacyStationEntities {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String EVENT=API+"event.entity.EntityRegisterEvent";
    private static final Set<ClassLoader> ATTEMPTED=Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Class<?>,String> NAMES=new WeakHashMap<>();
    private LegacyStationEntities(){}
    public static synchronized boolean rendererTarget(Class<?> type){
        if(type==null||type.getName().startsWith("net.minecraft."))return false;
        return NAMES.keySet().stream().anyMatch(type::isAssignableFrom);
    }
    public static synchronized void dispatch(){
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(source==null||ATTEMPTED.contains(source)||!LegacyStationAfterContent.verifiedModule(source,EVENT,"station-entities-v0",254374L,"a95b9e29d409a2d0cc9b2d0e7b78198224ab5044875f67c60d4c85da8cbaac70"))return;
        ATTEMPTED.add(source);
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(source);
        try{
            Class<?> type=Class.forName(EVENT,true,source),function=Class.forName(EVENT+"$RegisterFunction",true,source),identifier=Class.forName(API+"util.Identifier",true,source);
            Class<?> station=Class.forName(API+"StationAPI",true,source),eventBase=Class.forName("net.mine_diver.unsafeevents.Event",true,source),busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
            if(type.getClassLoader()!=source||function.getClassLoader()!=source||identifier.getClassLoader()!=source||station.getClassLoader()!=source)throw new IllegalStateException("Foreign Station entity registration API");
            Object callback=Proxy.newProxyInstance(source,new Class<?>[]{function},(proxy,method,args)->switch(method.getName()){
                case "register"->{if(args==null||args.length!=2||!(args[0] instanceof Class<?> c)||!identifier.isInstance(args[1]))throw new IllegalArgumentException("Invalid source entity registration");register(source,c,args[1].toString());yield null;}
                case "toString"->"LegacyStationEntities.RegisterFunction";
                case "equals"->proxy==args[0];
                case "hashCode"->System.identityHashCode(proxy);
                default->throw new UnsupportedOperationException(method.toString());
            });
            var builderFactory=type.getMethod("builder");Object builder=builderFactory.invoke(null);
            builderFactory.getReturnType().getMethod("register",function).invoke(builder,callback);
            Object event=builderFactory.getReturnType().getMethod("build").invoke(builder),bus=station.getField("EVENT_BUS").get(null);
            if(busType.getMethod("post",eventBase).invoke(bus,event)!=event)throw new IllegalStateException("Original Station entity event result mismatch");
            registerExactFrameMixin(source);
            Logger.info("[stationapi] Original EntityRegisterEvent dispatched; named source entities="+NAMES.size());
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure;while(cause instanceof java.lang.reflect.InvocationTargetException&&cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
            if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;
            Logger.error("[stationapi] Original EntityRegisterEvent incomplete",failure);
        }finally{Thread.currentThread().setContextClassLoader(previous);}
    }




    private static void registerExactFrameMixin(ClassLoader source){
        String name="io.github.comodo811.mapsandframes.entity.ItemFrameEntity";
        String mixin="io.github.comodo811.mapsandframes.mixin.EntityRegistryMixin";
        var owner=BridgeRuntime.ownerOfClass(name);
        if(owner==null||owner.classLoader!=source||!owner.active()||!"babric".equals(owner.kind)||!"mapsandframes".equals(owner.id)||owner.jar==null||owner.jar.length()!=103959L)return;
        try(var in=java.nio.file.Files.newInputStream(owner.jar.toPath())){
            var digest=java.security.MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];long count=0;
            for(int n;(n=in.read(b))!=-1;){count+=n;if(count>103959L)return;digest.update(b,0,n);}
            if(count!=103959L||!"c81b5c1fcce0924b1402849d2c37cb3911717bd00f8104ff58df968b2775d620".equals(java.util.HexFormat.of().formatHex(digest.digest())))return;
            Class<?> type=Class.forName(name,false,source);
            if(NAMES.containsKey(type))return;
            register(source,type,"mapsandframes:item_frame");
            Logger.info("[stationapi] Authored MapsAndFrames 0.3.0 mixin named identity restored without Beta numeric packet registration");
        }catch(java.io.IOException|java.security.GeneralSecurityException|ClassNotFoundException|RuntimeException|LinkageError failure){Logger.error("[stationapi] Exact original MapsAndFrames named entity registration unavailable",failure);}
    }
    private static void register(ClassLoader source,Class<?> type,String id){
        int colon=id.indexOf(':');
        if(id.length()>255||colon<1||colon!=id.lastIndexOf(':')||colon==id.length()-1)throw new IllegalArgumentException("Invalid source entity identifier "+id);
        String ns=id.substring(0,colon),path=id.substring(colon+1);
        if(!ns.matches("[a-z0-9_.-]+")||!path.matches("[A-Za-z0-9_./-]+")||path.contains("..")||path.startsWith("/")||path.endsWith("/"))throw new IllegalArgumentException("Invalid source entity identifier "+id);
        var owner=BridgeRuntime.ownerOfClass(type.getName());
        if(type.getClassLoader()!=source||owner==null||owner.classLoader!=source||!"babric".equals(owner.kind)||!ns.equals(owner.id)||!Entity.class.isAssignableFrom(type))throw new IllegalArgumentException("Foreign source entity "+type.getName()+" for "+id);
        for(String used:EntityDispatcher.Legacy.keyToClassMap.keySet())if(!used.equals(id)&&used.equalsIgnoreCase(id))throw new IllegalArgumentException("Case-colliding source entity identifier "+id);
        Class<? extends Entity> entityType=type.asSubclass(Entity.class);
        var dispatcher=EntityDispatcher.getInstance();
        if(dispatcher.entryForId(id)!=null||dispatcher.entryForClass(entityType)!=null||EntityDispatcher.Legacy.keyToClassMap.containsKey(id)||EntityDispatcher.Legacy.classToKeyMap.containsKey(entityType))throw new IllegalArgumentException("Duplicate source entity registration "+id+" / "+type.getName());
        map(dispatcher,entityType,ns,path,id);
        EntityDispatcher.Legacy.keyToClassMap.put(id,entityType);
        EntityDispatcher.Legacy.classToKeyMap.put(entityType,id);
        NAMES.put(type,id);LegacyStationVehicleTransport.register(entityType,id);
        Logger.info("[stationapi] Named entity "+id+" -> "+type.getName());
    }
    private static <T extends Entity> void map(EntityDispatcher dispatcher,Class<T> type,String namespace,String path,String id){
        EntityFactory<T> factory=w->type.cast(LegacyEntityFactory.constructRegistered(type,w,false,id));
        dispatcher.addMapping(type,new NamespaceID(namespace,path),factory,"entity."+namespace+"."+path+".name");
    }
}
