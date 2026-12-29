package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.handler.PacketHandler;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import java.io.*;
import java.lang.invoke.*;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.*;
import java.util.zip.ZipFile;

public final class LegacyStationPipeCodec {
    public static final int MAX_BYTES=2048, MIN_BYTES=54;
    private static final String BC="net.danygames2014.buildcraft.",STA="net.modificationstation.stationapi.api.";
    private static final String PACKET="packet.BlockEntityStateUpdateS2CPacket",PIPE="block.entity.pipe.PipeBlockEntity",RENDER="client.render.PipeRenderState",PLUG="client.render.block.PipePluggableState";
    private static final Map<String,String> HASHES=Map.ofEntries(
        Map.entry(PACKET,"671d24c4c0110a5cecd29edd86d3cfe5464048bd5e09114ced80cb026bfe2c0c"),
        Map.entry("packet.CoordinatesPacket","d3a2d50ba4b3d644ea0ce02cc462ece79c080f9d23c6dec54e0a79759aee631e"),
        Map.entry(PIPE,"d1d5944611610a6fbb6811ebe2097ac3f114a864159ea1f24b361253dd8146d6"),
        Map.entry(RENDER,"966c50075fc49fa39a309df23437f37f9adbc4a8e91ea2349a37bd118c6eb7a4"),
        Map.entry(PLUG,"137bb713b68ec00003e056e94049ca2fab7f0b6d9cdd36d690ba772b084aa37f"),
        Map.entry("registry.StateRegistry","43bdad9e438e6e2db8417151a24c705ce7a8966a35adf134db8487bf1c3cb644"),
        Map.entry("util.PipeConnectionMatrix","1b40cf79edf19f067dc9d9d213aa8a1cff84929ffa6146063faa9cf4a8f97f95"),
        Map.entry("util.TextureMatrix","61b0468b7baf8781f80b35bc3b0ae5dbc75b4ba881248bfa5e2fb37ecc830fe2"),
        Map.entry("util.WireMatrix","3db00b31db04d1302c2342f627bc9c6d47aab1a1dea49f9930c9544b457b9cd8"),
        Map.entry("util.ConnectionMatrix","a80fe163bcccc05d623d626743473c96d93263da8395d6dcd246cf3540fc5d45"),
        Map.entry("util.BitSetCodec","a785b49ec7a82d5158bfc0fb42453bcd138a3c71e3901b536aabc8c9a22749f3"),
        Map.entry("block.entity.pipe.PipeConnectionType","212252b033107a5f711210ddca3060bc9e9305b98e30808567ae712f92d05350"),
        Map.entry("block.entity.pipe.PipeWire","c3ae70e9082ead1066872f510c7fe5070f795ac44f8b586d3b412bfef3b81639"),
        Map.entry("block.PipeBlock","a192b460af5ed048b815d9c4e8351d1506f5802680420cda81c4f211c7f40670"),
        Map.entry("block.entity.pipe.PipeSideProperties","203373720f44595ac66746e2c98c6c4c3ec4ab3b30b597a75953d5b9396ce6e1"),
        Map.entry("block.entity.pipe.gate.Gate","304bb47c479f8592e4cf266d715abc41fef6e51b0f9603580a076ea98d513e3e"),
        Map.entry("block.entity.pipe.pluggable.PipePluggable","0625e01904cd0a45ddb8d371991acb3e4fea0ae8718f667ddd0ca05aa4d83d6a"),
        Map.entry("init.TextureListener","0a44aae844949c4b2df1d5c41afb3fbee4390742ad47bf32d7438e34ab25a3b0"));
    private static final Set<String> BLOCKS=Set.of("cobblestone_structure_pipe","wooden_item_pipe","cobblestone_item_pipe","stone_item_pipe","iron_item_pipe","sandstone_item_pipe","golden_item_pipe","diamond_item_pipe","obsidian_item_pipe","clay_item_pipe","void_item_pipe","wooden_fluid_pipe","cobblestone_fluid_pipe","stone_fluid_pipe","iron_fluid_pipe","sandstone_fluid_pipe","golden_fluid_pipe","diamond_fluid_pipe","void_fluid_pipe","wooden_energy_pipe","cobblestone_energy_pipe","stone_energy_pipe","iron_energy_pipe","sandstone_energy_pipe","golden_energy_pipe","diamond_energy_pipe");
    private static final MethodHandles.Lookup LOOKUP=MethodHandles.lookup();
    private static volatile Hooks hooks;
    private static final Set<String> WARNED=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private LegacyStationPipeCodec(){}
    public static void warning(String key,Throwable failure){
        if(failure instanceof VirtualMachineError v)throw v;if(failure instanceof ThreadDeath d)throw d;
        if(WARNED.add(key))Logger.warn("[station-bc-pipe] "+key+": "+failure);
    }
    private static Class<?> exact(ClassLoader loader,String name)throws ClassNotFoundException{
        Class<?> c=Class.forName(name,true,loader);
        if(c.getClassLoader()!=loader)throw new IllegalStateException("Foreign source pipe class "+name);
        return c;
    }
    private static Class<?> array(Class<?> type){return Array.newInstance(type,0).getClass();}
    private static MethodHandle getter(Class<?> c,String name,Class<?> type)throws ReflectiveOperationException{return MethodHandles.privateLookupIn(c,LOOKUP).findGetter(c,name,type);}
    private static MethodHandle staticGetter(Class<?> c,String name,Class<?> type)throws ReflectiveOperationException{return MethodHandles.privateLookupIn(c,LOOKUP).findStaticGetter(c,name,type);}
    private static MethodHandle virtual(Class<?> c,String name,Class<?> ret,Class<?>... args)throws ReflectiveOperationException{return MethodHandles.privateLookupIn(c,LOOKUP).findVirtual(c,name,MethodType.methodType(ret,args));}
    private static MethodHandle stat(Class<?> c,String name,Class<?> ret,Class<?>... args)throws ReflectiveOperationException{return MethodHandles.privateLookupIn(c,LOOKUP).findStatic(c,name,MethodType.methodType(ret,args));}
    private static void add(MessageDigest digest,String text){digest.update(text.getBytes(StandardCharsets.UTF_8));digest.update((byte)0);}
    public static Hooks ready(){
        var refinery=LegacyStationRefineryProtocol.ready();ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(refinery==null||source==null||BridgeRuntime.ownerOfClass(BC+PIPE)==null)return null;
        Hooks found=hooks;if(found!=null&&found.source==source&&found.refinery==refinery)return found.current()?found:null;
        synchronized(LegacyStationPipeCodec.class){
            found=hooks;if(found!=null&&found.source==source&&found.refinery==refinery)return found.current()?found:null;
            try{return hooks=new Hooks(source,refinery);}catch(Throwable bad){warning("exact source descriptor unavailable",bad);return null;}
        }
    }
    public static final class Hooks {
        private final ClassLoader source;
        private final LegacyStationRefineryProtocol.Hooks refinery;
        private final Class<?> pipe,packet,render,plug,pipeBlockType;
        private final Object registry,packetId,authored,factory;
        private final MethodHandle lookup,create,getType,stateId,stateClass,packetFor,stateList,x,y,z,stateCount,dataBuffer,renderState,plugState,glass,connectionMatrix,connections,textureMatrix,textures,wireMatrix,hasWire,wires,wireTextures,mask,pluggables,plugMatrix,pipeBlock,wireSet,sideProperties,sidePlugs,gates;
        private final Set<String> pipeTextures,wireArt;
        private final byte[] digest;
        Hooks(ClassLoader source,LegacyStationRefineryProtocol.Hooks refinery)throws Throwable {
            this.source=source;this.refinery=refinery;
            var bc=BridgeRuntime.ownerOfClass(BC+PIPE);
            if(bc==null||bc.classLoader!=source||!"buildcraft".equals(bc.id)||!LegacyStationNativeInventory.verifiedBuildcraft(bc.jar))throw new IOException("No matching original Babric BuildCraft archive");
            Set<String> art=new TreeSet<>(),wire=new TreeSet<>();
            MessageDigest hash=MessageDigest.getInstance("SHA-256");add(hash,"LL-BC-ordinary-pipe-v1");hash.update(refinery.digest());
            try(ZipFile zip=new ZipFile(bc.jar)){
                for(var entry:new TreeMap<>(HASHES).entrySet()){
                    String clazz=BC+entry.getKey();
                    if(BridgeRuntime.ownerOfClass(clazz)!=bc)throw new IOException("Source pipe owner mismatch "+clazz);
                    var f=zip.getEntry(bc.classRoot+clazz.replace('.','/')+".class");
                    if(f==null||f.getSize()<1||f.getSize()>65536)throw new IOException("Missing source pipe codec "+clazz);
                    try(var in=zip.getInputStream(f)){
                        String actual=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()));
                        if(!entry.getValue().equals(actual))throw new IOException("Source pipe codec mismatch "+clazz);
                    }
                    add(hash,clazz);add(hash,entry.getValue());
                }
                String prefix="assets/buildcraft/stationapi/textures/";
                var entries=zip.entries();while(entries.hasMoreElements()){
                    String name=entries.nextElement().getName();
                    if(!name.startsWith(prefix)||!name.endsWith(".png"))continue;
                    String path=name.substring(prefix.length(),name.length()-4);
                    if(path.matches("block/pipe/[a-z0-9_]+"))art.add("buildcraft:"+path);
                    else if(path.matches("block/pipewire/[a-z0-9_]+"))wire.add("buildcraft:"+path);
                }
            }
            if(art.size()<26||art.size()>64||wire.size()!=8)throw new IOException("Unexpected source pipe art catalogue");
            pipeTextures=Set.copyOf(art);wireArt=Set.copyOf(wire);for(String s:art)add(hash,s);for(String s:wire)add(hash,s);
            pipe=exact(source,BC+PIPE);packet=exact(source,BC+PACKET);render=exact(source,BC+RENDER);plug=exact(source,BC+PLUG);pipeBlockType=exact(source,BC+"block.PipeBlock");
            if(!TileEntity.class.isAssignableFrom(pipe)||!Packet.class.isAssignableFrom(packet))throw new IOException("Source pipe native hierarchy invalid");
            Class<?> packetType=exact(source,STA+"network.packet.PacketType"),registryType=exact(source,STA+"registry.Registry"),registryOwner=exact(source,STA+"registry.PacketTypeRegistry"),id=exact(source,STA+"util.Identifier"),factoryType=exact(source,STA+"network.packet.ManagedPacket$Factory");
            registry=staticGetter(registryOwner,"INSTANCE",registryType).invoke();

            lookup=virtual(registryType,"get",Object.class,id);
            packetId=stat(id,"of",id,String.class).invoke("buildcraft:update_pipe");
            authored=staticGetter(packet,"TYPE",packetType).invoke();getType=virtual(packet,"getType",packetType);
            if(lookup.invoke(registry,packetId)!=authored||!(boolean)getter(packetType,"clientBound",boolean.class).invoke(authored)||(boolean)getter(packetType,"serverBound",boolean.class).invoke(authored))throw new IOException("Original pipe packet direction/identity mismatch");
            var declaration=LegacyStationPacketRegistry.registrations().get("buildcraft:update_pipe");
            if(declaration==null||!declaration.clientBound()||declaration.serverBound())throw new IOException("Original pipe packet not registered");
            factory=getter(packetType,"factory",factoryType).invoke(authored);
            create=virtual(factoryType,"create",Packet.class);
            if(create.invoke(factory).getClass()!=packet)throw new IOException("Original pipe factory mismatch");
            Class<?> states=exact(source,BC+"registry.StateRegistry"),coordinates=exact(source,BC+"packet.CoordinatesPacket");
            stateId=stat(states,"getId",int.class,Class.class);stateClass=stat(states,"getClass",Class.class,int.class);
            if((int)stateId.invoke(render)!=0||(int)stateId.invoke(plug)!=1||stateClass.invoke(0)!=render||stateClass.invoke(1)!=plug)throw new IOException("Original pipe state IDs unavailable");
            packetFor=virtual(pipe,"getBlockEntityUpdatePacket",packet);stateList=getter(packet,"stateList",List.class);
            x=getter(coordinates,"x",int.class);y=getter(coordinates,"y",int.class);z=getter(coordinates,"z",int.class);
            stateCount=getter(packet,"stateCount",int.class);dataBuffer=getter(packet,"dataBuffer",byte[].class);
            renderState=getter(pipe,"renderState",render);plugState=getter(pipe,"pluggableState",plug);
            Class<?> conn=exact(source,BC+"util.PipeConnectionMatrix"),texture=exact(source,BC+"util.TextureMatrix"),wm=exact(source,BC+"util.WireMatrix"),matrix=exact(source,BC+"util.ConnectionMatrix"),plugType=exact(source,BC+"block.entity.pipe.pluggable.PipePluggable");
            glass=getter(render,"glassColor",byte.class);connectionMatrix=getter(render,"pipeConnectionMatrix",conn);connections=getter(conn,"connections",int[].class);
            textureMatrix=getter(render,"textureMatrix",texture);textures=getter(texture,"textureIndexes",array(id));
            wireMatrix=getter(render,"wireMatrix",wm);hasWire=getter(wm,"hasWire",BitSet.class);wires=getter(wm,"wires",array(matrix));wireTextures=getter(wm,"wireTextureIdentifiers",array(id));mask=getter(matrix,"mask",int.class);
            pluggables=getter(plug,"pluggables",array(plugType));plugMatrix=getter(plug,"pluggableMatrix",matrix);
            Class<?> properties=exact(source,BC+"block.entity.pipe.PipeSideProperties"),gate=exact(source,BC+"block.entity.pipe.gate.Gate");
            pipeBlock=getter(pipe,"pipeBlock",pipeBlockType);wireSet=getter(pipe,"wireSet",boolean[].class);sideProperties=getter(pipe,"sideProperties",properties);sidePlugs=getter(properties,"pluggables",array(plugType));gates=getter(pipe,"gates",array(gate));
            digest=hash.digest();
        }
        public byte[] digest(){return digest.clone();}
        public boolean matches(byte[] other){return other!=null&&other.length==32&&MessageDigest.isEqual(digest,other);}
        boolean current(){
            try{return source==LegacyClassLoader.sharedOrNull()&&refinery==LegacyStationRefineryProtocol.ready()&&lookup.invoke(registry,packetId)==authored&&(int)stateId.invoke(render)==0&&(int)stateId.invoke(plug)==1&&stateClass.invoke(0)==render&&stateClass.invoke(1)==plug;}
            catch(Throwable bad){warning("source pipe registry changed",bad);return false;}
        }
        public boolean packet(Packet p){return p!=null&&p.getClass()==packet;}
        public boolean tile(TileEntity tile){return tile!=null&&tile.getClass()==pipe;}
        public TilePos position(Packet p)throws Throwable{
            if(!packet(p)||getType.invoke(p)!=authored)throw new IOException("Unrelated original source packet");
            return new TilePos((int)x.invoke(p),(int)y.invoke(p),(int)z.invoke(p));
        }
        public Packet packetFor(TileEntity t)throws Throwable{
            if(!tile(t))return null;Object p=packetFor.invoke(t);
            return p instanceof Packet result&&packet(result)?result:null;
        }
        public boolean validTarget(Player player,World world,TilePos pos,TileEntity t,boolean periodic){
            if(player==null||world==null||player.world!=world||pos==null||!tile(t)||t.worldObj!=world||t.isInvalid()||t.tilePos==null||!t.tilePos.equals(pos))return false;
            if(Math.abs((long)pos.x())>=32000000||Math.abs((long)pos.z())>=32000000||pos.y()<world.getWorldType().getMinY(world)||pos.y()>world.getWorldType().getMaxY(world)||!world.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16)))return false;
            if(periodic){double d=player.distanceToSqr(pos.x(),pos.y(),pos.z());if(!Double.isFinite(d)||d>=1600D)return false;}
            if(world.getTileEntity(pos)!=t)return false;var nativeBlock=world.getBlockType(pos);String key=nativeBlock.namespaceId().toString();
            try{Object authored=pipeBlock.invoke(t);if(authored==null){if(!world.isClientSide)return false;}else if(authored.getClass()!=pipeBlockType||!(authored instanceof net.minecraft.src.Block block)||block.handle()!=nativeBlock)return false;}catch(Throwable bad){warning("source pipe block identity unavailable",bad);return false;}
            return key.startsWith("buildcraft:block/")&&BLOCKS.contains(key.substring("buildcraft:block/".length()));
        }
        private Snapshot actual(TileEntity t)throws Throwable{
            Object r=renderState.invoke(t),p=plugState.invoke(t),wire=wireMatrix.invoke(r);
            if(r==null||r.getClass()!=render||p==null||p.getClass()!=plug)throw new IOException("Foreign source pipe states");
            int[] sides=((int[])connections.invoke(connectionMatrix.invoke(r))).clone();
            String[] art=names((Object[])textures.invoke(textureMatrix.invoke(r))),wArt=names((Object[])wireTextures.invoke(wire));
            if(sides.length!=6||art.length!=7||wArt.length!=4)throw new IOException("Unexpected source pipe state shape");
            boolean plain=((BitSet)hasWire.invoke(wire)).isEmpty()&&(int)mask.invoke(plugMatrix.invoke(p))==0;
            Object[] wireMasks=(Object[])wires.invoke(wire),attachments=(Object[])pluggables.invoke(p);
            if(wireMasks.length!=4||attachments.length!=6)throw new IOException("Unexpected source pipe attachment shape");
            for(Object m:wireMasks)if((int)mask.invoke(m)!=0)plain=false;
            for(Object attachment:attachments)if(attachment!=null)plain=false;
            return new Snapshot((byte)glass.invoke(r),sides,art,wArt,plain);
        }
        private boolean sourcePlain(TileEntity t)throws Throwable {
            boolean[] active=(boolean[])wireSet.invoke(t);Object[] gateSet=(Object[])gates.invoke(t);Object props=sideProperties.invoke(t);if(active==null||active.length!=4||gateSet==null||gateSet.length!=6||props==null)return false;Object[] sides=(Object[])sidePlugs.invoke(props);if(sides==null||sides.length!=6)return false;for(boolean b:active)if(b)return false;for(Object gate:gateSet)if(gate!=null)return false;for(Object attachment:sides)if(attachment!=null)return false;return true;
        }
        public byte[] encode(Packet p,TileEntity t)throws Throwable {
            if(!current()||!tile(t)||!position(p).equals(t.tilePos))throw new IOException("Source pipe packet target mismatch");
            Object states=stateList.invoke(p);if(!(states instanceof List<?> list)||list.size()!=2||list.get(0)!=renderState.invoke(t)||list.get(1)!=plugState.invoke(t))throw new IOException("Source pipe state list identity mismatch");
            Snapshot old=actual(t);if(!sourcePlain(t)||!old.plain||!validSnapshot(old))throw new IOException("Source pipe has unnegotiated wire/plug/art");
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(DataOutputStream out=new DataOutputStream(bytes)){p.write(out);}
            byte[] data=bytes.toByteArray();Parsed parsed=parse(data);
            if(!parsed.pos.equals(t.tilePos)||parsed.snapshot.color!=Math.max(-1,old.color)||!Arrays.equals(parsed.snapshot.sides,old.sides)||!Arrays.equals(parsed.snapshot.art,old.art)||!Arrays.equals(parsed.snapshot.wireArt,old.wireArt))throw new IOException("Source pipe writer differs from authored state");
            return data;
        }
        private boolean validSnapshot(Snapshot s){
            if(s.color>15||s.color<-1&&s.color!=-127)return false;
            for(int n:s.sides)if(n<0||n>2)return false;
            for(String a:s.art)if(!a.isEmpty()&&!pipeTextures.contains(a))return false;
            for(String a:s.wireArt)if(!a.isEmpty()&&!wireArt.contains(a))return false;
            return true;
        }
        private Parsed parse(byte[] wire)throws IOException {
            if(wire==null||wire.length<MIN_BYTES||wire.length>MAX_BYTES)throw new IOException("Invalid source pipe wire length");
            try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(wire))){
                TilePos p=new TilePos(in.readInt(),in.readInt(),in.readInt());
                if(in.readUnsignedByte()!=2)throw new IOException("Unsupported source state count");
                int length=in.readInt();if(length!=in.available())throw new IOException("Invalid source state length");
                byte[] body=in.readNBytes(length);
                try(DataInputStream state=new DataInputStream(new ByteArrayInputStream(body))){
                    if(state.readUnsignedByte()!=0)throw new IOException("Wrong pipe render state ID");
                    byte color=state.readByte();if(color<-1||color>15)throw new IOException("Wrong pipe glass color");
                    int[] sides=new int[6];for(int i=0;i<6;i++)sides[i]=state.readUnsignedByte();
                    String[] art=new String[7],wArt=new String[4];for(int i=0;i<7;i++)art[i]=ascii(state,pipeTextures);
                    if(state.readUnsignedByte()!=0)throw new IOException("Unnegotiated source pipe wires");
                    for(int i=0;i<4;i++){if(state.readUnsignedByte()!=0)throw new IOException("Unnegotiated source wire connection");wArt[i]=ascii(state,wireArt);}
                    if(state.readUnsignedByte()!=1||state.readUnsignedByte()!=0||state.available()!=0)throw new IOException("Unnegotiated attachment or trailing state");
                    Snapshot s=new Snapshot(color,sides,art,wArt,true);if(!validSnapshot(s))throw new IOException("Invalid source pipe state values");return new Parsed(p,body,s);
                }
            }
        }
        public TilePos validate(byte[] wire)throws IOException{if(!current())throw new IOException("Original source pipe registry changed");return parse(wire).pos;}
        public void apply(byte[] wire,TileEntity target,PacketHandler handler)throws Throwable {
            if(!current()||!tile(target)||target.worldObj==null||!target.worldObj.isClientSide||handler==null||!handler.getClass().getName().equals("net.minecraft.client.net.handler.PacketHandlerClient"))throw new IOException("No actual source pipe client target");
            Parsed parsed=parse(wire);if(!parsed.pos.equals(target.tilePos))throw new IOException("Source pipe target position mismatch");
            Snapshot before=actual(target);Object decoded=create.invoke(factory);
            if(!(decoded instanceof Packet p)||!packet(p)||getType.invoke(p)!=authored)throw new IOException("Foreign pipe packet factory result");
            try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(wire))){p.read(in);if(in.available()!=0||!position(p).equals(target.tilePos)||(int)stateCount.invoke(p)!=2||!Arrays.equals((byte[])dataBuffer.invoke(p),parsed.body))throw new IOException("Original source pipe decoder mismatch");}
            p.handlePacket(handler);
            Snapshot now=actual(target),expected=parsed.snapshot;
            if(!now.plain||now.color!=expected.color||!Arrays.equals(now.sides,expected.sides)||!Arrays.equals(now.wireArt,expected.wireArt))throw new IOException("Original source pipe handler did not apply authored state");
            for(int i=0;i<7;i++)if(!Objects.equals(now.art[i],expected.art[i].isEmpty()?before.art[i]:expected.art[i]))throw new IOException("Original source pipe handler did not retain authored art");
        }
    }
    private record Snapshot(byte color,int[] sides,String[] art,String[] wireArt,boolean plain){}
    private record Parsed(TilePos pos,byte[] body,Snapshot snapshot){}
    private static String[] names(Object[] x){String[] s=new String[x.length];for(int i=0;i<x.length;i++)s[i]=x[i]==null?"":x[i].toString();return s;}
    private static String ascii(DataInputStream in,Set<String> allowed)throws IOException{
        int n=in.readUnsignedShort();if(n>128||n>in.available())throw new IOException("Unbounded source pipe art identifier");
        byte[] raw=in.readNBytes(n);for(byte b:raw)if(b<0x21||b>0x7e)throw new IOException("Non-ASCII source pipe art identifier");
        String s=new String(raw,StandardCharsets.US_ASCII);if(!s.isEmpty()&&!allowed.contains(s))throw new IOException("Unknown source pipe art");return s;
    }
    public static Packet describe(TileEntity tile){
        if(tile==null||tile.worldObj==null||tile.worldObj.isClientSide||!tile.getClass().getName().equals(BC+PIPE)||!(tile.getClass().getClassLoader() instanceof LegacyClassLoader))return null;
        try{
            var h=ready();if(h==null||!h.tile(tile))return null;
            return h.packetFor(tile);
        }catch(Throwable bad){warning("source initial pipe descriptor refused",bad);return null;}
    }
    public static TilePos position(byte[] wire)throws IOException{
        if(wire==null||wire.length<MIN_BYTES||wire.length>MAX_BYTES)throw new IOException("Invalid source pipe frame");
        try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(wire))){return new TilePos(in.readInt(),in.readInt(),in.readInt());}
    }
}
