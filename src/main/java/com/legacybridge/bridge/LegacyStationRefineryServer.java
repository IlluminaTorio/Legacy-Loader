package com.legacybridge.bridge;

import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.ChunkCoordinate;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import net.minecraft.server.player.PlayerManager;

public final class LegacyStationRefineryServer {
    private static final SecureRandom RANDOM=new SecureRandom();
    private static final Map<PlayerServer,Peer> PEERS=new WeakHashMap<>();
    private static final long PENDING_NS=10_000_000_000L,HELLO_THROTTLE_NS=1_000_000_000L;
    private LegacyStationRefineryServer(){}
    private static final class Peer {
        final WeakReference<PacketHandlerServer> handler;final WeakReference<World> world;final LegacyStationRefineryProtocol.Hooks source;
        final long clientNonce,token,started;boolean ready;long sequence,lastWorldTick;int sentThisTick;
        Peer(PlayerServer p,LegacyStationRefineryProtocol.Hooks source,long clientNonce,long token,long now){this.handler=new WeakReference<>(p.playerNetServerHandler);this.world=new WeakReference<>(p.world);this.source=source;this.clientNonce=clientNonce;this.token=token;this.started=now;lastWorldTick=Long.MIN_VALUE;}
        boolean current(PlayerServer p){return handler.get()==p.playerNetServerHandler&&world.get()==p.world&&source==LegacyStationRefineryProtocol.ready();}
    }
    private static long token(){long l;do{l=RANDOM.nextLong();}while(l==0);return l;}
    static boolean connected(PlayerServer p,PacketHandlerServer handler){return p!=null&&handler!=null&&p.playerNetServerHandler==handler&&p.world!=null&&!p.world.isClientSide&&p.mcServer!=null&&p.mcServer.playerList!=null&&p.world.getDimension()!=null&&p.dimension==p.world.getDimension().id&&p.mcServer.getDimensionWorld(p.dimension)==p.world&&p.mcServer.playerList.playerEntities.contains(p)&&p.world.players.contains(p);}
    public static synchronized boolean receive(PlayerServer p,PacketHandlerServer handler,PacketCustomPayload msg){
        if(!LegacyStationRefineryProtocol.channel(msg.channel))return false;

        boolean hello=LegacyStationRefineryProtocol.HELLO.equals(msg.channel),confirm=LegacyStationRefineryProtocol.READY.equals(msg.channel);
        if(!hello&&!confirm)return true;
        if(msg.data==null||msg.data.length!=(hello?LegacyStationRefineryProtocol.HELLO_BYTES:LegacyStationRefineryProtocol.ACK_BYTES)||!connected(p,handler))return true;
        try{
            var h=LegacyStationRefineryProtocol.ready();if(h==null){PEERS.remove(p);return true;}long now=System.nanoTime();Peer prior=PEERS.get(p);
            if(hello){
                ByteBuffer b=ByteBuffer.wrap(msg.data);int version=b.get()&255;long challenge=b.getLong();byte[] hash=new byte[32];b.get(hash);
                if(version!=LegacyStationRefineryProtocol.VERSION||challenge==0||!h.matches(hash)){PEERS.remove(p);return true;}
                if(prior!=null&&prior.current(p)&&now-prior.started<HELLO_THROTTLE_NS)return true;
                Peer next=new Peer(p,h,challenge,token(),now);PEERS.put(p,next);
                byte[] ack=ByteBuffer.allocate(LegacyStationRefineryProtocol.ACK_BYTES).put((byte)LegacyStationRefineryProtocol.VERSION).putLong(challenge).putLong(next.token).put(h.digest()).array();
                handler.sendPacket(new PacketCustomPayload(LegacyStationRefineryProtocol.ACK,ack));return true;
            }
            if(confirm){
                if(prior==null||prior.ready||!prior.current(p)||now-prior.started>PENDING_NS||msg.data.length!=LegacyStationRefineryProtocol.ACK_BYTES)return true;
                ByteBuffer b=ByteBuffer.wrap(msg.data);int version=b.get()&255;long challenge=b.getLong(),token=b.getLong();byte[] hash=new byte[32];b.get(hash);
                if(version==LegacyStationRefineryProtocol.VERSION&&challenge==prior.clientNonce&&token==prior.token&&h.matches(hash)){prior.ready=true;com.legacybridge.Logger.info("[station-bc-refinery] Exact original source S2C peer negotiated");}
            }
        }catch(RuntimeException|LinkageError failure){PEERS.remove(p);LegacyStationRefineryProtocol.warning("native handshake refused",failure);}
        return true;
    }


    private static final class Tracking {
        final Method instance;final Field viewers;
        Tracking()throws ReflectiveOperationException{
            instance=PlayerManager.class.getDeclaredMethod("getPlayerInstance",int.class,int.class,boolean.class);instance.setAccessible(true);
            Class<?> type=instance.getReturnType();if(!type.getName().equals("net.minecraft.server.player.PlayerManager$PlayerInstance"))throw new NoSuchMethodException("Unexpected native tracking type");
            viewers=type.getDeclaredField("players");viewers.setAccessible(true);
        }
        boolean watches(PlayerServer p,TilePos pos)throws ReflectiveOperationException {
            int cx=Math.floorDiv(pos.x(),16),cz=Math.floorDiv(pos.z(),16);
            if(p.loadedChunks==null||p.loadedChunks.contains(new ChunkCoordinate(cx,cz)))return false;
            PlayerManager manager=p.mcServer.playerList.getPlayerManager(p.dimension);if(manager==null||!manager.players.contains(p))return false;
            Object watched=instance.invoke(manager,cx,cz,false);return watched!=null&&viewers.get(watched) instanceof List<?> list&&list.contains(p);
        }
    }
    private static Tracking tracking;
    static synchronized boolean watches(PlayerServer p,TilePos pos){try{if(tracking==null)tracking=new Tracking();return tracking.watches(p,pos);}catch(ReflectiveOperationException|RuntimeException|LinkageError bad){LegacyStationRefineryProtocol.warning("native chunk watching unavailable",bad);return false;}}


    public static synchronized void sendTo(Player actor,Packet sourcePacket){
        if(!(actor instanceof PlayerServer p)||!connected(p,p.playerNetServerHandler))return;
        Peer peer=PEERS.get(p);if(peer==null||!peer.ready||!peer.current(p))return;
        try{
            var h=peer.source;TileEntity tile=h.originalTarget(sourcePacket);if(tile==null||tile.tilePos==null)return;var pos=tile.tilePos;World world=p.world;
            if(!LegacyStationRefineryProtocol.validTarget(p,world,pos,tile,h)||!watches(p,pos))return;
            long tick=world.getTotalWorldTime();if(peer.lastWorldTick!=tick){peer.lastWorldTick=tick;peer.sentThisTick=0;}if(peer.sentThisTick>=64||peer.sequence==Long.MAX_VALUE)return;
            byte[] source=h.encode(sourcePacket,tile);long next=++peer.sequence;
            byte[] frame=ByteBuffer.allocate(LegacyStationRefineryProtocol.HEADER_BYTES+source.length).put((byte)LegacyStationRefineryProtocol.VERSION).putLong(peer.token).putLong(next).putInt(world.getDimension().id).putShort((short)source.length).put(source).array();
            peer.sentThisTick++;p.playerNetServerHandler.sendPacket(new PacketCustomPayload(LegacyStationRefineryProtocol.STATE,frame));
        }catch(Exception|LinkageError bad){LegacyStationRefineryProtocol.warning("original refinery S2C refused",bad);}
    }
}
