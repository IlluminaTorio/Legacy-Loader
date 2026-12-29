package com.legacybridge;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import java.io.*;
import java.util.*;
import java.security.MessageDigest;





public final class LegacyTileDescriptions {
    private LegacyTileDescriptions(){}
    public static final String CHANNEL="LL:TileDesc";
    private static final String RP_PACKET="eloraam.core.Packet211TileDesc";
    private static final String RP_PACKET_HASH="1048763394845c6ffd6180cf367cf12ee6e40b3003353a443c2f10e328d97c45";
    private static final Map<String,String> RP_ARCHIVES=Map.of(
       "redpowercore","79bad41939ec197c257e0f1aa706a629087cdb88ae91c78506aaad7bf173ffa5",
       "redpowerwiring","213c6a56a26c33e7b67b53cef1ff7dbf5ad6c36d8c337f4337922942d16a3966",
       "redpowerlogic","15321dd15212d05d574025b05ad42bf453cc9c788642666a7948e7db7b30ba93",
       "redpowerlighting","7fec8294d3af030d698ed8d4c14f133ff97f7461d9633dd8b0a606eb50830853",
       "redpowerarray","199e171912fca5ad95ae23361d0b5b99085f263b31490f26ef3e9a9bbc0fb0d8");
    private static final Set<String> warnings=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static final int LIMIT=2048;
    private static boolean source(Class<?> c){
        if(!(c.getClassLoader() instanceof LegacyClassLoader))return false;
        try{
            var owner=BridgeRuntime.ownerOfClass(c.getName());
            return owner!=null&&RP_ARCHIVES.containsKey(owner.id)&&RP_ARCHIVES.get(owner.id).equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()));
        }catch(IOException|RuntimeException bad){return false;}
    }
    private static final ClassValue<Boolean> TILE=new ClassValue<>(){
        protected Boolean computeValue(Class<?> c){
            if(!TileEntity.class.isAssignableFrom(c)||!c.getName().startsWith("eloraam.")||!source(c))return false;
            try{return Class.forName("eloraam.core.IHandlePackets",false,c.getClassLoader()).isAssignableFrom(c);}
            catch(ReflectiveOperationException|LinkageError bad){return false;}
        }
    };
    private static final ClassValue<Boolean> PACKET=new ClassValue<>(){
        protected Boolean computeValue(Class<?> c){
            if(!RP_PACKET.equals(c.getName())||!source(c))return false;
            try{
                var owner=BridgeRuntime.ownerOfClass(c.getName());
                try(var z=LegacyArchiveLayout.open(owner.jar)){
                    var entry=z.getEntry(owner.classRoot+c.getName().replace('.','/')+".class");if(entry==null)return false;
                    try(var in=z.getInputStream(entry)){return RP_PACKET_HASH.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}
                }
            }catch(Exception|LinkageError bad){return false;}
        }
    };
    public static boolean sourceTile(TileEntity tile){return tile!=null&&TILE.get(tile.getClass());}
    public static boolean sourcePacket(Packet packet){return packet!=null&&PACKET.get(packet.getClass());}
    private static void warn(String key,String message){if(warnings.add(key))Logger.warn("[tile-desc] "+message);}


    public static Packet describe(TileEntity tile){
        if(tile==null)return null;
        if(LegacyBuildCraftTileSync.accepts(tile))try{byte[] body=LegacyBuildCraftTileSync.encode(tile);return body==null?null:envelope(tile,body);}catch(ReflectiveOperationException|IOException|RuntimeException|LinkageError bad){warn("bc-quarry","source quarry description conversion failed: "+bad);return null;}
        Packet originalPipe=com.legacybridge.bridge.LegacyStationPipeCodec.describe(tile);
        if(originalPipe!=null)return originalPipe;
        Packet packet;
        try{packet=tile.getDescriptionPacket();}
        catch(LinkageError bad){if(!(tile.getClass().getClassLoader() instanceof LegacyClassLoader))throw bad;warn(tile.getClass().getName(),"unsupported source description "+tile.getClass().getName()+": "+bad);return null;}
        if(packet==null)return null;
        if(!PACKET.get(packet.getClass())){
            if(packet.getClass().getClassLoader() instanceof LegacyClassLoader||packet instanceof net.minecraft.src.Packet230ModLoader){
                warn(packet.getClass().getName(),"unregistered legacy tile packet refused: "+packet.getClass().getName());return null;
            }
            return packet;
        }
        if(!TILE.get(tile.getClass())||tile.worldObj==null||tile.worldObj.isClientSide||tile.isInvalid())return null;
        try{
            var pos=tile.tilePos;if(pos==null||!coords(packet,pos))throw new IOException("source packet position does not match tile");
            if(!tile.worldObj.isBlockLoaded(pos))return null;
            byte[] body;try(var stream=new ByteArrayOutputStream();var out=new DataOutputStream(stream)){packet.write(out);out.flush();body=stream.toByteArray();}
            if(body.length==0||body.length>1024)throw new IOException("legacy description size");
            return envelope(tile,body);
        }catch(ReflectiveOperationException|IOException|RuntimeException|LinkageError bad){
            warn(tile.getClass().getName()+"-codec","source description conversion failed: "+bad);return null;
        }
    }
    private static Packet envelope(TileEntity tile,byte[] body)throws IOException{
        var pos=tile.tilePos;var buffer=new ByteArrayOutputStream();try(var out=new DataOutputStream(buffer)){
            out.writeByte(1);out.writeInt(pos.x());out.writeInt(pos.y());out.writeInt(pos.z());out.writeUTF(tile.getClass().getName());out.writeShort(body.length);out.write(body);
        }byte[] payload=buffer.toByteArray();if(payload.length>LIMIT)throw new IOException("tile envelope too big");return new PacketCustomPayload(CHANNEL,payload);
    }
    private static boolean coords(Packet packet,TilePos pos)throws ReflectiveOperationException{
        Class<?> c=packet.getClass();
        return c.getField("xCoord").getInt(packet)==pos.x()&&c.getField("yCoord").getInt(packet)==pos.y()&&c.getField("zCoord").getInt(packet)==pos.z();
    }
    private record Position(int x,int y,int z){TilePos tile(){return new TilePos(x,y,z);}}
    private record Pending(Position pos,String tileName,byte[] source,long expires){}
    private enum Apply {SUCCESS, RETRY, INVALID}



    private static java.lang.ref.WeakReference<World> pendingWorld=new java.lang.ref.WeakReference<>(null);
    private static final LinkedHashMap<Position,Pending> pending=new LinkedHashMap<>();
    private static void switchWorld(World world){if(pendingWorld.get()!=world){pending.clear();pendingWorld=new java.lang.ref.WeakReference<>(world);}}
    public static synchronized void tick(World world){
        LegacyBuildCraftTileSync.tickClient(world);
        if(world==null||!world.isClientSide){switchWorld(null);return;}
        switchWorld(world);if(pending.isEmpty())return;
        int budget=128;long now=System.nanoTime();
        for(var it=pending.entrySet().iterator();it.hasNext()&&budget-->0;){var p=it.next().getValue();if(p.expires<now||apply(world,p)!=Apply.RETRY)it.remove();}
    }


    public static synchronized boolean receive(World world,PacketCustomPayload message){
        if(!CHANNEL.equals(message.channel))return false;
        if(world==null||!world.isClientSide||message.data==null||message.data.length>LIMIT)return true;
        try(var in=new DataInputStream(new ByteArrayInputStream(message.data))){
            if(in.readUnsignedByte()!=1)return true;var pos=new Position(in.readInt(),in.readInt(),in.readInt());
            String tileName=in.readUTF();int length=in.readUnsignedShort();if(tileName.length()>192||(!tileName.startsWith("eloraam.")&&!LegacyBuildCraftTileSync.QUARRY.equals(tileName))||length==0||length>1024||length!=in.available())return true;
            switchWorld(world);
            var p=new Pending(pos,tileName,in.readNBytes(length),System.nanoTime()+10_000_000_000L);
            pending.remove(pos);
            if(apply(world,p)==Apply.RETRY){
                if(pending.size()>=2048)pending.remove(pending.keySet().iterator().next());
                pending.put(pos,p);
            }
        }catch(IOException|RuntimeException bad){warn("receive-"+bad.getClass().getName(),"invalid remote tile description ignored: "+bad);}
        return true;
    }
    private static Apply apply(World world,Pending p){
        TilePos pos=p.pos.tile();
        try{
            if(!world.isBlockLoaded(pos))return Apply.RETRY;
            TileEntity tile=world.getTileEntity(pos);
            if(tile==null||tile.isInvalid()||tile.worldObj!=world||!tile.getClass().getName().equals(p.tileName))return Apply.RETRY;
            if(LegacyBuildCraftTileSync.accepts(tile))return LegacyBuildCraftTileSync.apply(tile,p.source)?Apply.SUCCESS:Apply.RETRY;
            if(!TILE.get(tile.getClass()))return Apply.INVALID;
            Class<?> type=Class.forName(RP_PACKET,false,tile.getClass().getClassLoader());
            if(!PACKET.get(type))return Apply.INVALID;
            Packet packet=(Packet)type.getDeclaredConstructor().newInstance();
            try(var sourceIn=new DataInputStream(new ByteArrayInputStream(p.source))){packet.read(sourceIn);if(sourceIn.available()!=0||!coords(packet,pos))return Apply.INVALID;}


            tile.getClass().getMethod("handlePacket",type).invoke(tile,packet);
            return Apply.SUCCESS;
        }catch(ReflectiveOperationException|IOException|RuntimeException|LinkageError bad){warn("apply-"+bad.getClass().getName(),"invalid or incompatible remote source tile description ignored: "+bad);return Apply.INVALID;}
    }
}
