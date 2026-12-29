package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.util.collection.NamespaceID;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.BiConsumer;




public final class LegacyStationTileRegistry {
    private static final String EVENT="net.modificationstation.stationapi.api.event.block.entity.BlockEntityRegisterEvent";
    private static final Set<ClassLoader> posted=Collections.newSetFromMap(new WeakHashMap<>());
    private record Entry(LegacyModContainer owner,Class<? extends TileEntity> type,String id){}
    private LegacyStationTileRegistry(){}

    public static synchronized boolean dispatch(ClassLoader shared,List<BabricBridge.BabricMod> ordered,Object bus,Class<?> busType,Class<?> eventBase) throws ReflectiveOperationException {
        final Class<?> event;
        try{event=Class.forName(EVENT,false,shared);}catch(ClassNotFoundException absent){return false;}
        var source=BridgeRuntime.ownerOfClass(event.getName());
        if(event.getClassLoader()!=shared||source==null||!"station-blockentities-v0".equals(source.id))return false;
        if(!posted.add(shared))return true;
        var listeners=ordered.stream().filter(m->LegacyStationContent.listens(m,event,shared)).toList();
        if(listeners.isEmpty())return true;
        Map<String,BabricBridge.BabricMod> owners=new LinkedHashMap<>();for(var m:listeners)owners.put(m.id,m);
        Map<String,Entry> ids=new LinkedHashMap<>();Map<Class<?>,Entry> classes=new IdentityHashMap<>();Set<String> nativePaths=new HashSet<>();


        BiConsumer<Class<?>,String> register=(raw,id)->{
            if(raw==null||raw.getClassLoader()!=shared||!TileEntity.class.isAssignableFrom(raw)||Modifier.isAbstract(raw.getModifiers())||!Modifier.isPublic(raw.getModifiers()))throw new IllegalArgumentException("Station block entity is not a concrete native source class");
            LegacyModContainer owner=BridgeRuntime.ownerOfClass(raw.getName());
            if(owner==null||!owners.containsKey(owner.id))throw new IllegalArgumentException("Station block entity has no participating source owner: "+raw.getName());
            var provider=FabricLoader.getInstance().getModContainer(owner.id).orElseThrow();
            if(!(provider instanceof LegacyBabricFabricContainer exact)||exact.legacyContainer()!=owner||!exact.ownsClass(raw.getName()))throw new IllegalArgumentException("Station tile class ownership mismatch: "+raw.getName());
            if(id==null||id.isBlank()||id.length()>192)throw new IllegalArgumentException("Invalid source block entity ID");
            var colon=id.indexOf(':');
            if(colon>=0){if(!id.substring(0,colon).equals(owner.id)||!id.substring(colon+1).matches("[a-z0-9_./-]+"))throw new IllegalArgumentException("Foreign or invalid source block entity ID: "+id);for(String part:id.substring(colon+1).split("/",-1))if(part.isEmpty()||part.equals(".")||part.equals(".."))throw new IllegalArgumentException("Invalid source tile path: "+id);}
            else if(!id.matches("[A-Za-z0-9_ .-]+"))throw new IllegalArgumentException("Invalid old source block entity ID: "+id);
            try{if(!Modifier.isPublic(raw.getDeclaredConstructor().getModifiers()))throw new IllegalArgumentException("Source block entity lacks a public constructor: "+raw.getName());}
            catch(NoSuchMethodException absent){throw new IllegalArgumentException("Source block entity lacks a no-arg constructor: "+raw.getName(),absent);}
            var entry=new Entry(owner,raw.asSubclass(TileEntity.class),id);
            var priorId=ids.get(id);var priorType=classes.get(raw);
            if(priorId!=null||priorType!=null){if(entry.equals(priorId)&&entry.equals(priorType))return;throw new IllegalArgumentException("Conflicting original source block entity mapping "+id);}
            if(ids.size()>=256)throw new IllegalArgumentException("Too many original source block entities");
            Class<?> alias=TileEntityDispatcher.Legacy.getClassFromID(id);
            if(alias!=null&&alias!=raw)throw new IllegalArgumentException("Original source tile raw ID conflicts with native registry: "+id);
            String nativePath=owner.id+"/"+id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_./-]","_");
            if(!nativePaths.add(nativePath))throw new IllegalArgumentException("Colliding native source tile key: "+nativePath);
            var key=NamespaceID.getPermanent("legacybridge",nativePath);
            Class<?> nativeId=TileEntityDispatcher.getClassFromID(key);
            if(nativeId!=null&&nativeId!=raw)throw new IllegalArgumentException("Original source tile physical ID conflicts with native registry: "+key);
            var nativeType=TileEntityDispatcher.getIDFromClass(entry.type);
            if(nativeType!=null&&(!key.equals(nativeType)||alias!=raw))throw new IllegalArgumentException("Original tile already mapped under different source ID: "+raw.getName());
            ids.put(id,entry);classes.put(raw,entry);
        };
        var factory=event.getMethod("builder");Object builder=factory.invoke(null);Class<?> builderType=factory.getReturnType();
        builderType.getMethod("register",BiConsumer.class).invoke(builder,register);Object sourceEvent=builderType.getMethod("build").invoke(builder);
        if(busType.getMethod("post",eventBase).invoke(bus,sourceEvent)!=sourceEvent)throw new IllegalStateException("Unexpected StationAPI block-entity dispatch result");
        int registered=0;
        for(var e:ids.values()){
            if(TileEntityDispatcher.getIDFromClass(e.type)==null)BridgeRuntime.registry().registerTileEntity(e.owner,e.type,e.id);
            var nativeId=TileEntityDispatcher.getIDFromClass(e.type);
            if(nativeId==null||TileEntityDispatcher.getClassFromID(nativeId)!=e.type||TileEntityDispatcher.Legacy.getClassFromID(e.id)!=e.type){owners.get(e.owner.id).fail("stationapi:BlockEntityRegisterEvent", "Native block entity mapping unavailable: "+e.id);continue;}
            registered++;
        }
        Logger.info("[stationapi] Original BlockEntityRegisterEvent dispatched: "+registered+"/"+ids.size()+" physical native tile mappings");
        return true;
    }
}
