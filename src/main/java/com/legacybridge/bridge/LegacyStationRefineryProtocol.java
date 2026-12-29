package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import java.io.*;
import java.lang.reflect.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.handler.PacketHandler;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;


public final class LegacyStationRefineryProtocol {
    public static final String HELLO="LL:BCRefHello",ACK="LL:BCRefAck",READY="LL:BCRefReady",STATE="LL:BCRefState";
    public static final int VERSION=1, HASH_BYTES=32, HELLO_BYTES=41, ACK_BYTES=49, HEADER_BYTES=23, MAX_SOURCE_BYTES=640, MAX_PACKET_BYTES=HEADER_BYTES+MAX_SOURCE_BYTES;
    private static final String BC="net.danygames2014.buildcraft.",NYA="net.danygames2014.nyalib.",STA="net.modificationstation.stationapi.api.";
    private static final String BC_ID="buildcraft",TYPE_ID="buildcraft:update_blockentity",REFINERY=BC+"block.entity.RefineryBlockEntity",PACKET=BC+"packet.BlockEntityUpdateS2CPacket";
    private static final String BC_HASH="cff031cf003e107a16b1f0ed77a6a2fbc9e8cb52cb80806f3c4bc7f122d3901e",NYA_HASH="13e91fa44700a88c6322c393b414932c1d1919c0ab77ca647af6955e8b01fc55",STATION_HASH="697d3f5f9d533de2e0c87821417bc5b4085a9133da57c59676946d5b2b7821cb";
    private static final Map<String,String> BC_CLASSES=Map.of(REFINERY,"5dbcaec8cdb24ec34ca3ffa1b3b0ec4f72f6a03ce85993b5dd02d13f9e0dd8dd",PACKET,"15ff2b0678fb8cb7fbe5306347017bbcf0e66622cee1d83c7fe35a9e285dc6c0",BC+"packet.UpdatePacket","facdd9f2b0b53ba7e6ca0c98da9d2e8b446dd6342df091dfef6bf57dca80a2ae",BC+"block.entity.SyncedBlockEntity","5b75d684205039f7fcaa1db648ad1fa437ee0402796001a264ae667e69e60392",BC+"util.NetworkUtil","ac2ba104b7131302121abb22d73b97d6224379788acc9932f95a6ad52b982801");
    private static final Set<String> BC_TYPES=Set.of("update_pipe","update_blockentity","select_assembly_recipe","assembly_table_recipes_update","integration_table_preview","command","toggle_diamond_pipe_filter","architect_table_name_field","builder_command","fluid_update","power_update","blueprint_library_blueprint","request_synced_blockentity_update");
    private static final Set<String> STOCK_FLUIDS=Set.of("minecraft:water","minecraft:lava","minecraft:milk");
    private static volatile Hooks hooks;
    private static final ClassValue<Boolean> RAW_SOURCE_PACKET=new ClassValue<>(){
        @Override protected Boolean computeValue(Class<?> type){
            if(!type.getName().startsWith(BC+"packet.")||!(type.getClassLoader() instanceof LegacyClassLoader))return false;
            try{var source=type.getClassLoader();var owner=BridgeRuntime.ownerOfClass(type.getName());return owner!=null&&BC_ID.equals(owner.id)&&owner.classLoader==source&&LegacyStationNativeInventory.verifiedBuildcraft(owner.jar)&&LegacyStationAfterContent.verifiedModule(source,STA+"event.network.packet.PacketRegisterEvent","station-networking-v0",247118L,STATION_HASH)&&exactClass(source,STA+"network.packet.ManagedPacket").isAssignableFrom(type);}
            catch(Exception|LinkageError bad){warning("original raw packet identity unavailable",bad);return false;}
        }
    };

    public static boolean unwrapped(Packet packet){return packet!=null&&RAW_SOURCE_PACKET.get(packet.getClass());}

    private static final Set<String> WARNED=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private LegacyStationRefineryProtocol(){}
    public static void warning(String key,Throwable failure){if(WARNED.add(key))Logger.warn("[station-bc-refinery] "+key+": "+failure);}
    public static boolean channel(String s){return HELLO.equals(s)||ACK.equals(s)||READY.equals(s)||STATE.equals(s);}
    private static String hex(byte[] data)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));}
    private static String archive(LegacyModContainer owner)throws Exception{
        if(owner==null||owner.jar==null||owner.jar.length()<1||owner.jar.length()>64L*1024*1024)throw new IOException("Unverified source archive size");
        var digest=MessageDigest.getInstance("SHA-256");long length=owner.jar.length(),read=0;
        try(var in=Files.newInputStream(owner.jar.toPath())){byte[] b=new byte[32768];for(int n;(n=in.read(b))!=-1;){read+=n;if(read>length)throw new IOException("Source archive size changed");digest.update(b,0,n);}}
        if(read!=length)throw new IOException("Source archive size changed");return HexFormat.of().formatHex(digest.digest());
    }
    private static Class<?> exactClass(ClassLoader loader,String name)throws ReflectiveOperationException{
        Class<?> c=Class.forName(name,true,loader);if(c.getClassLoader()!=loader)throw new IllegalStateException("Foreign source class "+name);return c;
    }
    private static Hooks prepare(ClassLoader loader)throws Exception{
        if(!LegacyStationAfterContent.verifiedModule(loader,STA+"event.network.packet.PacketRegisterEvent","station-networking-v0",247118L,STATION_HASH)||!LegacyNyaFluidLifecycle.verified(loader))throw new IllegalStateException("Matching original source network/fluid modules unavailable");
        LegacyModContainer bc=BridgeRuntime.ownerOfClass(REFINERY);
        if(bc==null||!BC_ID.equals(bc.id)||!"babric".equals(bc.kind)||bc.classLoader!=loader||bc.jar==null||bc.jar.length()!=1250370||!BC_HASH.equals(archive(bc)))throw new IllegalStateException("No exact original BuildCraft 1.8 Babric archive");
        try(ZipFile zip=new ZipFile(bc.jar)){
            for(var entry:BC_CLASSES.entrySet()){
                if(BridgeRuntime.ownerOfClass(entry.getKey())!=bc)throw new IllegalStateException("Foreign source class owner "+entry.getKey());
                var f=zip.getEntry(bc.classRoot+entry.getKey().replace('.','/')+".class");if(f==null||f.getSize()<1||f.getSize()>65536)throw new IOException("Missing original source codec "+entry.getKey());
                try(var in=zip.getInputStream(f)){if(!entry.getValue().equals(hex(in.readAllBytes())))throw new IOException("Original source codec mismatch "+entry.getKey());}
            }
        }
        Class<?> packet=exactClass(loader,PACKET),tile=exactClass(loader,REFINERY),base=exactClass(loader,BC+"packet.UpdatePacket"),serial=exactClass(loader,BC+"api.core.Serializable");
        if(!Packet.class.isAssignableFrom(packet)||!TileEntity.class.isAssignableFrom(tile)||!serial.isAssignableFrom(tile))throw new IllegalStateException("Incompatible original source codec hierarchy");
        Class<?> packetType=exactClass(loader,STA+"network.packet.PacketType"),registryType=exactClass(loader,STA+"registry.Registry"),registryClass=exactClass(loader,STA+"registry.PacketTypeRegistry"),idClass=exactClass(loader,STA+"util.Identifier"),factoryClass=exactClass(loader,STA+"network.packet.ManagedPacket$Factory");
        Object registry=registryClass.getField("INSTANCE").get(null),authored=packet.getField("TYPE").get(null);
        var lookup=registryType.getMethod("get",idClass);Method of=idClass.getMethod("of",String.class);Object packetId=of.invoke(null,TYPE_ID);
        if(lookup.invoke(registry,packetId)!=authored||!packetType.isInstance(authored)||!packetType.getField("clientBound").getBoolean(authored)||packetType.getField("serverBound").getBoolean(authored))throw new IllegalStateException("Original source S2C packet identity mismatch");
        var snapshot=LegacyStationPacketRegistry.registrations();Set<String> names=new TreeSet<>();
        var ids=(Set<?>)registryType.getMethod("getIds").invoke(registry);if(ids.size()>4096)throw new IllegalStateException("Oversized original source packet registry");
        for(Object key:ids)if(key.toString().startsWith("buildcraft:"))names.add(key.toString());
        Set<String> expected=new HashSet<>();for(String n:BC_TYPES)expected.add("buildcraft:"+n);if(!names.equals(expected))throw new IllegalStateException("Original BuildCraft packet registry incomplete");
        MessageDigest digest=MessageDigest.getInstance("SHA-256");
        add(digest,"LL-refinery-state-v1",BC_HASH,NYA_HASH,STATION_HASH);
        for(var e:new TreeMap<>(BC_CLASSES).entrySet())add(digest,e.getKey(),e.getValue());
        var client=packetType.getField("clientBound");var server=packetType.getField("serverBound");var blocking=packetType.getField("blocking");List<PacketIdentity> registered=new ArrayList<>();
        for(String n:names){Object id=of.invoke(null,n),actual=lookup.invoke(registry,id);var m=snapshot.get(n);if(m==null||!packetType.isInstance(actual)||m.clientBound()!=client.getBoolean(actual)||m.serverBound()!=server.getBoolean(actual)||m.blocking()!=blocking.getBoolean(actual))throw new IllegalStateException("Original named packet declaration mismatch "+n);registered.add(new PacketIdentity(id,actual,m.clientBound(),m.serverBound(),m.blocking()));add(digest,n,Boolean.toString(m.clientBound()),Boolean.toString(m.serverBound()),Boolean.toString(m.blocking()));}
        Object factory=packetType.getField("factory").get(authored);Method create=factoryClass.getMethod("create");
        if(!factoryClass.isInstance(factory)||create.invoke(factory).getClass()!=packet)throw new IllegalStateException("Original registered factory returned unrelated packet");
        Class<?> fluidClass=exactClass(loader,NYA+"fluid.Fluid"),fluidRegistry=exactClass(loader,NYA+"fluid.FluidRegistry"),stock=exactClass(loader,NYA+"fluid.Fluids");
        Method fluidGet=fluidRegistry.getMethod("getRegistry"),fluidId=fluidClass.getMethod("getIdentifier");Map<?,?> live=(Map<?,?>)fluidGet.invoke(null);if(live.size()<5||live.size()>128)throw new IllegalStateException("Invalid actual source fluid registry size");
        Map<String,Object> fluids=new TreeMap<>();Map<String,String> owners=new TreeMap<>();
        for(var e:live.entrySet()){
            Object f=e.getValue();if(!fluidClass.isInstance(f)||f.getClass().getClassLoader()!=loader)throw new IllegalStateException("Foreign original fluid");
            Object key=fluidId.invoke(f);String n=String.valueOf(key);if(!validId(n)||!Objects.equals(key,e.getKey())||live.get(key)!=f||fluids.put(n,f)!=null)throw new IllegalStateException("Invalid canonical source fluid "+n);
            String ownerHash;if(STOCK_FLUIDS.contains(n)){
                if(stock.getField(n.substring(n.indexOf(':')+1).toUpperCase(Locale.ROOT)).get(null)!=f)throw new IllegalStateException("Foreign original stock fluid "+n);ownerHash=NYA_HASH;
            }else{
                String namespace=n.substring(0,n.indexOf(':'));var provider=FabricLoader.getInstance().getModContainer(namespace).orElse(null);
                if(!(provider instanceof LegacyBabricFabricContainer p)||p.legacyContainer().classLoader!=loader)throw new IllegalStateException("No actual source fluid owner "+n);
                ownerHash=owners.get(namespace);if(ownerHash==null){ownerHash=archive(p.legacyContainer());owners.put(namespace,ownerHash);}
            }

            owners.put("fluid/"+n,ownerHash+":"+f.getClass().getName());
        }
        if(!fluids.keySet().containsAll(Set.of("minecraft:water","minecraft:lava","minecraft:milk","buildcraft:oil","buildcraft:fuel")))throw new IllegalStateException("Original source fluid set incomplete");
        Class<?> listener=exactClass(loader,BC+"init.FluidListener");if(listener.getField("oil").get(null)!=fluids.get("buildcraft:oil")||listener.getField("fuel").get(null)!=fluids.get("buildcraft:fuel"))throw new IllegalStateException("Original BuildCraft fluid identity mismatch");
        for(var e:fluids.entrySet())add(digest,e.getKey(),owners.get("fluid/"+e.getKey()));
        Field payload=base.getDeclaredField("payload"),data=base.getDeclaredField("dataBuffer");payload.setAccessible(true);data.setAccessible(true);
        Class<?> direction=exactClass(loader,STA+"util.math.Direction"),stack=exactClass(loader,NYA+"fluid.FluidStack");
        MethodHandle capacity=MethodHandles.publicLookup().findVirtual(tile,"getFluidCapacity",MethodType.methodType(int.class,int.class,direction));
        MethodHandle getFluid=MethodHandles.publicLookup().findVirtual(tile,"getFluid",MethodType.methodType(stack,int.class,direction));
        MethodHandle getType=MethodHandles.publicLookup().findVirtual(packet,"getType",MethodType.methodType(packetType));
        capacity=capacity.asType(MethodType.methodType(int.class,Object.class,int.class,Object.class));
        getFluid=getFluid.asType(MethodType.methodType(Object.class,Object.class,int.class,Object.class));
        getType=getType.asType(MethodType.methodType(Object.class,Object.class));
        return new Hooks(loader,packet,tile,registry,lookup,packetId,authored,factory,create,fluidGet,fluidId,Map.copyOf(fluids),payload,data,packet.getField("x"),packet.getField("y"),packet.getField("z"),capacity,getFluid,getType,stack.getField("fluid"),stack.getField("amount"),tile.getField("animationSpeed"),registryType.getMethod("getIds"),List.copyOf(registered),client,server,blocking,digest.digest());
    }
    private static void add(MessageDigest digest,String... parts){for(String part:parts){digest.update(part.getBytes(StandardCharsets.UTF_8));digest.update((byte)0);}}
    private static boolean validId(String id){return id.length()<=176&&!id.contains("..")&&id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");}
    public static Hooks ready(){
        ClassLoader source=LegacyClassLoader.sharedOrNull();if(source==null||BridgeRuntime.ownerOfClass(REFINERY)==null)return null;
        Hooks found=hooks;if(found!=null&&found.source==source)return found.current()?found:null;
        synchronized(LegacyStationRefineryProtocol.class){found=hooks;if(found!=null&&found.source==source)return found.current()?found:null;try{hooks=found=prepare(source);return found;}catch(Exception|LinkageError bad){warning("source descriptor unavailable",bad);return null;}}
    }
    private record PacketIdentity(Object id,Object type,boolean client,boolean server,boolean blocking){}
    public static final class Hooks {
        final ClassLoader source;final Class<?> packet,tile;private final Object registry,packetId,authored,factory;private final Method lookup,create,fluidGet,fluidId,packetIds;private final MethodHandle capacity,getFluid,getType;private final List<PacketIdentity> registrations;private final Map<String,Object> fluids;private final Field payload,data,x,y,z,stackFluid,stackAmount,animationSpeed,clientBound,serverBound,blocking;private final byte[] digest;
        Hooks(ClassLoader source,Class<?> packet,Class<?> tile,Object registry,Method lookup,Object packetId,Object authored,Object factory,Method create,Method fluidGet,Method fluidId,Map<String,Object> fluids,Field payload,Field data,Field x,Field y,Field z,MethodHandle capacity,MethodHandle getFluid,MethodHandle getType,Field stackFluid,Field stackAmount,Field animationSpeed,Method packetIds,List<PacketIdentity> registrations,Field clientBound,Field serverBound,Field blocking,byte[] digest){this.source=source;this.packet=packet;this.tile=tile;this.registry=registry;this.lookup=lookup;this.packetId=packetId;this.authored=authored;this.factory=factory;this.create=create;this.fluidGet=fluidGet;this.fluidId=fluidId;this.fluids=fluids;this.payload=payload;this.data=data;this.x=x;this.y=y;this.z=z;this.capacity=capacity;this.getFluid=getFluid;this.getType=getType;this.stackFluid=stackFluid;this.stackAmount=stackAmount;this.animationSpeed=animationSpeed;this.packetIds=packetIds;this.registrations=registrations;this.clientBound=clientBound;this.serverBound=serverBound;this.blocking=blocking;this.digest=digest;}
        public byte[] digest(){return digest.clone();}
        public boolean matches(byte[] hash){return hash!=null&&hash.length==HASH_BYTES&&MessageDigest.isEqual(digest,hash);}
        boolean current(){try{if(LegacyClassLoader.sharedOrNull()!=source||lookup.invoke(registry,packetId)!=authored)return false;Set<?> ids=(Set<?>)packetIds.invoke(registry);if(ids.size()>4096||ids.stream().filter(id->id.toString().startsWith("buildcraft:")).count()!=registrations.size())return false;for(var entry:registrations)if(lookup.invoke(registry,entry.id)!=entry.type||clientBound.getBoolean(entry.type)!=entry.client||serverBound.getBoolean(entry.type)!=entry.server||blocking.getBoolean(entry.type)!=entry.blocking)return false;Map<?,?> actual=(Map<?,?>)fluidGet.invoke(null);if(actual.size()!=fluids.size())return false;for(var f:fluids.values())if(actual.get(fluidId.invoke(f))!=f)return false;return true;}catch(Exception|LinkageError bad){warning("source registry changed",bad);return false;}}
        TileEntity originalTarget(Packet p)throws Exception {if(p==null||p.getClass()!=packet||packetType(p)!=authored)return null;Object actual=payload.get(p);return actual!=null&&actual.getClass()==tile?(TileEntity)actual:null;}
        boolean packetCoordinates(Packet p,TilePos pos)throws ReflectiveOperationException{return x.getInt(p)==pos.x()&&y.getInt(p)==pos.y()&&z.getInt(p)==pos.z();}
        public boolean tile(TileEntity t){return t!=null&&t.getClass()==tile;}
        int capacity(TileEntity t,int slot)throws Exception {try{return (int)capacity.invokeExact((Object)t,slot,(Object)null);}catch(Throwable failure){throw rethrow(failure);}}
        Object actualFluid(TileEntity t,int slot)throws Exception {try{return (Object)getFluid.invokeExact((Object)t,slot,(Object)null);}catch(Throwable failure){throw rethrow(failure);}}
        Object packetType(Packet p)throws Exception {try{return (Object)getType.invokeExact((Object)p);}catch(Throwable failure){throw rethrow(failure);}}
        private static Exception rethrow(Throwable failure){if(failure instanceof Error error)throw error;if(failure instanceof Exception e)return e;return new IllegalStateException(failure);}
        public byte[] encode(Packet packet,TileEntity target)throws Exception{
            if(originalTarget(packet)!=target||!packetCoordinates(packet,target.tilePos))throw new IOException("Original packet does not identify actual source tile");
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(DataOutputStream out=new DataOutputStream(bytes)){packet.write(out);}byte[] wire=bytes.toByteArray();SourceBody parsed=parse(wire,target,this);if(!parsed.pos.equals(target.tilePos))throw new IOException("Original source coordinate mismatch");return wire;
        }
        public void apply(byte[] wire,TileEntity target,PacketHandler handler)throws Exception {
            if(handler==null||!handler.getClass().getName().equals("net.minecraft.client.net.handler.PacketHandlerClient")||!tile(target)||target.worldObj==null||!LegacyWorldBridge.isRemote(target.worldObj)||!current())throw new IOException("Missing actual local source packet target");SourceBody parsed=parse(wire,target,this);
            if(!parsed.pos.equals(target.tilePos))throw new IOException("Original packet target position mismatch");Object obj=create.invoke(factory);if(obj.getClass()!=packet||!(obj instanceof Packet p)||packetType(p)!=authored)throw new IOException("Original factory/session identity mismatch");
            try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(wire))){p.read(in);if(in.available()!=0||!packetCoordinates(p,target.tilePos)||!Arrays.equals((byte[])data.get(p),parsed.body))throw new IOException("Original source packet decoder mismatch");}

            p.handlePacket(handler);
            if(Float.floatToIntBits(animationSpeed.getFloat(target))!=Float.floatToIntBits(parsed.speed))throw new IOException("Original source handler did not apply authored animation state");
            for(int i=0;i<3;i++){Object actual=actualFluid(target,i);TankState expected=parsed.tanks[i];if(expected.id==null?actual!=null:actual==null||stackFluid.get(actual)!=fluids.get(expected.id)||stackAmount.getInt(actual)!=expected.amount)throw new IOException("Original source handler did not apply authored tank slot "+i);}
        }
    }
    private record TankState(String id,int amount){}
    private record SourceBody(TilePos pos,byte[] body,float speed,TankState[] tanks){}
    private static SourceBody parse(byte[] wire,TileEntity t,Hooks h)throws Exception{
        if(wire==null||wire.length<38||wire.length>MAX_SOURCE_BYTES||!h.tile(t))throw new IOException("Original source packet length/type");
        try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(wire))){
            TilePos pos=new TilePos(in.readInt(),in.readInt(),in.readInt());int length=in.readInt();if(length<22||length!=in.available())throw new IOException("Unbounded or truncated source codec body");byte[] body=in.readNBytes(length);
            TankState[] tanks=new TankState[3];float speed;try(DataInputStream state=new DataInputStream(new ByteArrayInputStream(body))){speed=state.readFloat();if(!Float.isFinite(speed)||speed<0F||speed>5.2F)throw new IOException("Invalid authored refinery animation speed");
                for(int slot=0;slot<3;slot++){String fluid=state.readUTF();if("null".equals(fluid)){tanks[slot]=new TankState(null,0);continue;}if(!validId(fluid)||!h.fluids.containsKey(fluid))throw new IOException("Unknown or unnegotiated source fluid");int amount=state.readInt(),capacity=h.capacity(t,slot);if(capacity!=4000||amount<0||amount>capacity)throw new IOException("Original source tank capacity exceeded");tanks[slot]=new TankState(fluid,amount);}
                if(state.available()!=0)throw new IOException("Trailing source state bytes");
            }return new SourceBody(pos,body,speed,tanks);
        }
    }
    public static TilePos position(byte[] wire)throws IOException{if(wire==null||wire.length<38||wire.length>MAX_SOURCE_BYTES)throw new IOException("Original source packet length");try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(wire))){return new TilePos(in.readInt(),in.readInt(),in.readInt());}}
    public static boolean positionInRange(Player player,World world,TilePos pos){
        if(player==null||world==null||player.world!=world||pos==null)return false;
        if(Math.abs((long)pos.x())>=32000000||Math.abs((long)pos.z())>=32000000||pos.y()<world.getWorldType().getMinY(world)||pos.y()>world.getWorldType().getMaxY(world))return false;
        double range=player.distanceToSqr(pos.x(),pos.y(),pos.z());
        return Double.isFinite(range)&&range<64D&&world.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16));
    }
    public static boolean validTarget(Player player,World world,TilePos pos,TileEntity tile,Hooks h){
        return h!=null&&h.tile(tile)&&tile.worldObj==world&&!tile.isInvalid()&&tile.tilePos!=null&&tile.tilePos.equals(pos)&&positionInRange(player,world,pos)&&world.getTileEntity(pos)==tile&&"buildcraft:block/refinery".equals(world.getBlockType(pos).namespaceId().toString());
    }
}
