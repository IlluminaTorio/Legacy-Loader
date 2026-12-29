package com.legacybridge.bridge;

import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import net.minecraft.core.net.packet.Packet;
import java.lang.reflect.Proxy;
import java.util.*;

public final class LegacyStationPacketRegistry {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String EVENT=API+"event.network.packet.PacketRegisterEvent";
    private static final String CALLBACK=API+"event.network.packet.PacketRegister";



    private static final Map<String,String> DIRECT_PRELUDE=Map.ofEntries(
        Map.entry("stationapi:flattening/chunk_data","impl.packet.FlattenedChunkDataS2CPacket"),
        Map.entry("stationapi:flattening/multi_block_change","impl.packet.FlattenedMultiBlockChangeS2CPacket"),
        Map.entry("stationapi:flattening/block_change","impl.packet.FlattenedBlockChangeS2CPacket"),
        Map.entry("stationapi:flattening/chunk_section_data","impl.packet.FlattenedChunkSectionDataS2CPacket"),
        Map.entry("stationapi:items/slot","impl.network.packet.c2s.play.StationClickSlotC2SPacket"),
        Map.entry("stationapi:items/equipment","impl.network.packet.s2c.play.StationEntityEquipmentUpdateS2CPacket"),
        Map.entry("stationapi:items/inventory","impl.network.packet.s2c.play.StationInventoryS2CPacket"),
        Map.entry("stationapi:items/entity_spawn","impl.network.packet.s2c.play.StationItemEntitySpawnS2CPacket"),
        Map.entry("stationapi:items/interact","impl.network.packet.c2s.play.StationPlayerInteractBlockC2SPacket"),
        Map.entry("stationapi:items/slot_update","impl.network.packet.s2c.play.StationScreenHandlerSlotUpdateS2CPacket"),
        Map.entry("stationapi:message","api.network.packet.MessagePacket")
    );
    private static boolean directPreludeOnly(ClassLoader source,Object registry,java.lang.reflect.Method get,Set<?> existing)throws ReflectiveOperationException {
        for(Object id:existing){String name=DIRECT_PRELUDE.get(id.toString());if(name==null)return false;
            Class<?> type=source.loadClass("net.modificationstation.stationapi."+name);
            if(type.getClassLoader()!=source||get.invoke(registry,id)!=type.getField("TYPE").get(null))return false;
        }return true;
    }
    private static final Set<ClassLoader> ATTEMPTED=Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<String,Registration> REGISTERED=new LinkedHashMap<>();
    private static ClassLoader active;
    private static final int CAP=4096;
    public record Registration(String id,boolean clientBound,boolean serverBound,boolean blocking) {}
    private record Raw(int id,boolean client,boolean server,Class<?> type) {}
    private LegacyStationPacketRegistry(){}
    public static void unsupportedDeclaration(String id,LinkageError failure){
        Throwable cause=failure;while(cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
        if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;
        Logger.warn("[stationapi] Original source packet declaration unavailable "+id+": "+cause+"; unrelated original declarations continue, no raw transport installed");
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass("net.danygames2014.nyalib.init.multipart.PacketListener");
        if(owner!=null)owner.skipped.put("runtime:packet-declaration:"+id,String.valueOf(cause));
    }
    public static synchronized Map<String,Registration> registrations(){return active==LegacyClassLoader.sharedOrNull()?Map.copyOf(REGISTERED):Map.of();}
    public static synchronized void release(ClassLoader source){if(active==source){active=null;REGISTERED.clear();}ATTEMPTED.remove(source);}
    public static synchronized void dispatch(){
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(source==null||ATTEMPTED.contains(source)||!LegacyStationAfterContent.verifiedModule(source,EVENT,"station-networking-v0",247118L,"697d3f5f9d533de2e0c87821417bc5b4085a9133da57c59676946d5b2b7821cb"))return;
        ATTEMPTED.add(source);active=source;REGISTERED.clear();
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(source);
        Set<Raw> raw=new LinkedHashSet<>();
        try{
            Class<?> type=source.loadClass(EVENT),cb=source.loadClass(CALLBACK),station=source.loadClass(API+"StationAPI");
            Class<?> busClass=source.loadClass("net.mine_diver.unsafeevents.EventBus"),base=source.loadClass("net.mine_diver.unsafeevents.Event");
            Class<?> registryType=source.loadClass(API+"registry.Registry"),packetType=source.loadClass(API+"network.packet.PacketType"),factoryType=source.loadClass(API+"network.packet.ManagedPacket$Factory"),identifier=source.loadClass(API+"util.Identifier");
            Class<?> registryOwner=source.loadClass(API+"registry.PacketTypeRegistry");
            for(Class<?> c:List.of(type,cb,station,registryType,packetType,factoryType,identifier,registryOwner))if(c.getClassLoader()!=source)throw new IllegalStateException("Foreign original source packet registry "+c.getName());
            Object registry=registryOwner.getField("INSTANCE").get(null);
            if(!registryType.isInstance(registry))throw new IllegalStateException("Invalid original source packet registry");
            Object prior=registryType.getMethod("getIds").invoke(registry);
            if(!(prior instanceof Set<?> existing)||existing.size()>CAP)throw new IllegalStateException("Invalid original source initial packet registry");
            var get=registryType.getMethod("get",identifier);
            Map<Object,Object> priorTypes=new IdentityHashMap<>();for(Object id:existing)priorTypes.put(id,get.invoke(registry,id));
            boolean posted=directPreludeOnly(source,registry,get,existing);
            Logger.info("[stationapi] Original source packet prelude="+existing+"; dispatch required="+posted);

            if(posted){
            Object proxy=Proxy.newProxyInstance(source,new Class<?>[]{cb},(p,m,a)->switch(m.getName()){
                case "register" -> {
                    if(a==null||a.length!=4||!(a[0] instanceof Integer id)||!(a[1] instanceof Boolean client)||!(a[2] instanceof Boolean server)||!(a[3] instanceof Class<?> c)||!Packet.class.isAssignableFrom(c))throw new IllegalArgumentException("Invalid raw source packet declaration");
                    if(raw.size()>=CAP)throw new IllegalArgumentException("Too many raw source packet declarations");
                    raw.add(new Raw(id,client,server,c));yield null;
                }
                case "toString" -> "LegacyStationPacketRegistry.RawCollector";
                case "hashCode" -> System.identityHashCode(p);
                case "equals" -> p==a[0];
                default -> throw new UnsupportedOperationException(m.toString());
            });
            var builderFactory=type.getMethod("builder");Object builder=builderFactory.invoke(null);
            var bt=builderFactory.getReturnType();bt.getMethod("register",cb).invoke(builder,proxy);
            Object event=bt.getMethod("build").invoke(builder),bus=station.getField("EVENT_BUS").get(null);
            if(type.getField("register").get(event)!=proxy)throw new IllegalStateException("Original source raw collector not retained");
            var post=busClass.getMethod("post",base);
            if(post.invoke(bus,event)!=event)throw new IllegalStateException("Original PacketRegisterEvent result mismatch");
            }
            for(var priorType:priorTypes.entrySet())if(get.invoke(registry,priorType.getKey())!=priorType.getValue())throw new IllegalStateException("Original prior named packet identity changed "+priorType.getKey());
            var ids=registryType.getMethod("getIds").invoke(registry);
            if(!(ids instanceof Set<?> set)||set.size()>CAP)throw new IllegalStateException("Invalid original source named packet IDs");
            var client=packetType.getField("clientBound");var server=packetType.getField("serverBound");var blocking=packetType.getField("blocking");var factory=packetType.getField("factory");
            Map<String,Registration> snapshot=new TreeMap<>();
            for(Object id:set){
                if(!identifier.isInstance(id))throw new IllegalStateException("Foreign original source packet identifier");
                String key=id.toString();if(key.length()>255||!key.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")||key.contains(".."))throw new IllegalStateException("Invalid original source packet identifier "+key);
                Object p=get.invoke(registry,id);
                if(!packetType.isInstance(p)||!factoryType.isInstance(factory.get(p)))throw new IllegalStateException("Invalid original source packet type "+key);
                if(snapshot.putIfAbsent(key,new Registration(key,client.getBoolean(p),server.getBoolean(p),blocking.getBoolean(p)))!=null)throw new IllegalStateException("Duplicate original source packet identifier "+key);
            }
            REGISTERED.putAll(snapshot);
            Logger.info("[stationapi] Original PacketRegisterEvent "+(posted?"dispatched":"already populated; reused")+": "+REGISTERED.size()+" genuine named packet declarations; "+raw.size()+" raw legacy declarations not installed in native protocol");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure;while(cause instanceof java.lang.reflect.InvocationTargetException&&cause.getCause()!=null&&cause.getCause()!=cause)cause=cause.getCause();
            if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;
            Logger.error("[stationapi] Original source packet declaration lifecycle incomplete; no native legacy packets installed",failure);
        }finally{Thread.currentThread().setContextClassLoader(previous);}
    }
}
