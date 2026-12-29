package com.legacybridge.bridge;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.*;

public final class LegacyStationPipeServer {
    private static final SecureRandom RANDOM=new SecureRandom();
    private static final Map<PlayerServer,Peer> PEERS=new WeakHashMap<>();
    private static final Map<PlayerServer,Pending> QUEUES=new WeakHashMap<>();
    private static final long PENDING_NS=15_000_000_000L,HELLO_THROTTLE_NS=1_000_000_000L;
    private static final int CAP=512,BUDGET=32;
    private LegacyStationPipeServer(){}
    private static final class Peer{
        final WeakReference<World> world;final WeakReference<PacketHandlerServer> handler;final LegacyStationPipeCodec.Hooks source;
        final long challenge,token,started;boolean ready;long sequence,worldTick=Long.MIN_VALUE;int sent;
        Peer(PlayerServer p,LegacyStationPipeCodec.Hooks h,long challenge,long token,long now){world=new WeakReference<>(p.world);handler=new WeakReference<>(p.playerNetServerHandler);source=h;this.challenge=challenge;this.token=token;started=now;}
        boolean current(PlayerServer p){return world.get()==p.world&&handler.get()==p.playerNetServerHandler&&source==LegacyStationPipeCodec.ready();}
    }
    private record Entry(WeakReference<TileEntity> tile,boolean periodic,long expires){}
    private static final class Pending{
        final WeakReference<World> world;final WeakReference<PacketHandlerServer> handler;
        final LinkedHashMap<TilePos,Entry> entries=new LinkedHashMap<>();
        Pending(PlayerServer p){world=new WeakReference<>(p.world);handler=new WeakReference<>(p.playerNetServerHandler);}
        boolean current(PlayerServer p){return world.get()==p.world&&handler.get()==p.playerNetServerHandler;}
    }
    private static long nonce(){long n;do{n=RANDOM.nextLong();}while(n==0);return n;}
    public static boolean channel(String s){return LegacyStationPipeWire.channel(s);}
    public static synchronized boolean receive(PlayerServer p,PacketHandlerServer handler,PacketCustomPayload msg){
        if(!channel(msg.channel))return false;
        boolean hello=LegacyStationPipeWire.HELLO.equals(msg.channel),confirm=LegacyStationPipeWire.READY.equals(msg.channel);
        if(!hello&&!confirm)return true;
        if(!LegacyStationRefineryServer.connected(p,handler)||msg.data==null||msg.data.length!=(hello?LegacyStationPipeWire.HELLO_BYTES:LegacyStationPipeWire.ACK_BYTES))return true;
        try{
            var h=LegacyStationPipeCodec.ready();if(h==null){PEERS.remove(p);QUEUES.remove(p);return true;}
            ByteBuffer b=ByteBuffer.wrap(msg.data);int version=b.get()&255;long challenge=b.getLong();long token=hello?0:b.getLong();byte[] digest=new byte[32];b.get(digest);
            if(version!=LegacyStationPipeWire.VERSION||challenge==0||!h.matches(digest)){PEERS.remove(p);QUEUES.remove(p);return true;}
            long now=System.nanoTime();Peer prior=PEERS.get(p);
            if(hello){
                if(prior!=null&&prior.current(p)&&now-prior.started<HELLO_THROTTLE_NS)return true;
                Peer next=new Peer(p,h,challenge,nonce(),now);PEERS.put(p,next);
                byte[] ack=ByteBuffer.allocate(LegacyStationPipeWire.ACK_BYTES).put((byte)LegacyStationPipeWire.VERSION).putLong(challenge).putLong(next.token).put(h.digest()).array();
                handler.sendPacket(new PacketCustomPayload(LegacyStationPipeWire.ACK,ack));
            }else if(prior!=null&&!prior.ready&&prior.current(p)&&now-prior.started<=PENDING_NS&&challenge==prior.challenge&&token==prior.token){
                prior.ready=true;com.legacybridge.Logger.info("[station-bc-pipe] Exact original ordinary pipe S2C peer negotiated");
                tick(p,handler);
            }
        }catch(RuntimeException|LinkageError bad){PEERS.remove(p);QUEUES.remove(p);LegacyStationPipeCodec.warning("pipe handshake refused",bad);}
        return true;
    }
    private static void queue(PlayerServer p,TilePos pos,TileEntity t,boolean periodic){
        var q=QUEUES.get(p);if(q==null||!q.current(p)){q=new Pending(p);QUEUES.put(p,q);}
        Entry prior=q.entries.remove(pos);
        boolean period=periodic&&(prior==null||prior.tile.get()!=t||prior.periodic);
        if(q.entries.size()>=CAP)q.entries.remove(q.entries.keySet().iterator().next());
        q.entries.put(pos,new Entry(new WeakReference<>(t),period,System.nanoTime()+PENDING_NS));
    }
    private enum Send {SENT,RETRY,INVALID}
    private static Send send(PlayerServer p,Peer peer,TileEntity tile,TilePos pos,boolean periodic,Packet authored){
        try{
            if(peer==null||!peer.ready||!peer.current(p))return Send.RETRY;
            var h=peer.source;if(!h.validTarget(p,p.world,pos,tile,periodic))return Send.INVALID;
            if(!LegacyStationRefineryServer.watches(p,pos))return Send.RETRY;
            long time=p.world.getTotalWorldTime();if(peer.worldTick!=time){peer.worldTick=time;peer.sent=0;}if(peer.sent>=BUDGET||peer.sequence==Long.MAX_VALUE)return Send.RETRY;
            if(authored==null)authored=h.packetFor(tile);
            if(authored==null)return Send.INVALID;
            byte[] data=h.encode(authored,tile);long next=++peer.sequence;
            byte[] frame=ByteBuffer.allocate(LegacyStationPipeWire.HEADER_BYTES+data.length).put((byte)LegacyStationPipeWire.VERSION).putLong(peer.token).putLong(next).putInt(p.world.getDimension().id).put((byte)(periodic?1:0)).putShort((short)data.length).put(data).array();
            peer.sent++;PacketCustomPayload wrapped=new PacketCustomPayload(LegacyStationPipeWire.STATE,frame);wrapped.isChunkDataPacket=true;p.playerNetServerHandler.sendPacket(wrapped);return Send.SENT;
        }catch(Throwable bad){LegacyStationPipeCodec.warning("original pipe state declined",bad);return Send.INVALID;}
    }
    public static synchronized void tick(PlayerServer p,PacketHandlerServer handler){
        if(!LegacyStationRefineryServer.connected(p,handler)){PEERS.remove(p);QUEUES.remove(p);return;}
        var q=QUEUES.get(p);var peer=PEERS.get(p);if(peer!=null&&!peer.current(p)){PEERS.remove(p);peer=null;}
        if(q==null)return;if(!q.current(p)){QUEUES.remove(p);return;}
        long now=System.nanoTime();int inspected=0;
        for(TilePos pos:new ArrayList<>(q.entries.keySet())){
            if(inspected++>=BUDGET)break;Entry entry=q.entries.remove(pos);if(entry==null)continue;TileEntity tile=entry.tile.get();
            if(entry.expires<now||tile==null)continue;
            if(peer==null||!peer.ready||send(p,peer,tile,pos,entry.periodic,null)==Send.RETRY)q.entries.put(pos,entry);
        }
        if(q.entries.isEmpty())QUEUES.remove(p);
    }
    private static synchronized void sourceSend(Player actor,Packet packet,boolean periodic){
        if(!(actor instanceof PlayerServer p)||!LegacyStationRefineryServer.connected(p,p.playerNetServerHandler))return;
        try{
            var h=LegacyStationPipeCodec.ready();if(h==null||!h.packet(packet))return;
            TilePos pos=h.position(packet);if(Math.abs((long)pos.x())>=32000000||Math.abs((long)pos.z())>=32000000||pos.y()<p.world.getWorldType().getMinY(p.world)||pos.y()>p.world.getWorldType().getMaxY(p.world)||!p.world.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16)))return;
            TileEntity tile=p.world.getTileEntity(pos);if(!h.validTarget(p,p.world,pos,tile,periodic))return;
            Peer peer=PEERS.get(p);if(send(p,peer,tile,pos,periodic,packet)==Send.RETRY)queue(p,pos,tile,periodic);
        }catch(Throwable bad){LegacyStationPipeCodec.warning("source pipe send refused",bad);}
    }
    public static void periodic(Player actor,Packet packet){sourceSend(actor,packet,true);}
    public static boolean initial(PlayerServer player,Packet packet){


        if(packet==null||!packet.getClass().getName().equals("net.danygames2014.buildcraft.packet.BlockEntityStateUpdateS2CPacket"))return false;
        var source=LegacyStationPipeCodec.ready();
        if(source!=null&&source.packet(packet)){sourceSend(player,packet,false);return true;}
        return LegacyStationRefineryProtocol.unwrapped(packet);
    }
}
