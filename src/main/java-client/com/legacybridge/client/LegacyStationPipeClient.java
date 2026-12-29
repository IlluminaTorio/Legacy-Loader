package com.legacybridge.client;

import com.legacybridge.bridge.LegacyStationPipeCodec;
import com.legacybridge.bridge.LegacyStationPipeWire;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.world.WorldClientMP;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.net.packet.PacketBlockRegionUpdate;
import net.minecraft.core.net.packet.PacketChunkVisibility;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.*;

public final class LegacyStationPipeClient {
    private static final SecureRandom RANDOM=new SecureRandom();
    private static final long RESEND_NS=2_000_000_000L,PENDING_NS=10_000_000_000L;
    private static final int CAP=512,FRESH_CAP=2048;
    private static WeakReference<PacketHandlerClient> handler=new WeakReference<>(null);
    private static WeakReference<World> world=new WeakReference<>(null);
    private static WeakReference<Player> player=new WeakReference<>(null);
    private static LegacyStationPipeCodec.Hooks source;
    private static long challenge,token,sequence,lastHello,lastReady;private static boolean confirmed,seen;
    private static byte[] readyFrame;private static int readySends;
    private record Pending(byte[] wire,long sequence,long expires){}
    private record Chunk(int x,int z){}
    private static final LinkedHashMap<TilePos,Pending> pending=new LinkedHashMap<>();
    private static final LinkedHashMap<Chunk,Long> freshChunks=new LinkedHashMap<>();
    private LegacyStationPipeClient(){}
    private static long nonce(){long n;do{n=RANDOM.nextLong();}while(n==0);return n;}
    private static void reset(PacketHandlerClient h,World w,Player p){
        handler=new WeakReference<>(h);world=new WeakReference<>(w);player=new WeakReference<>(p);source=null;challenge=token=sequence=lastHello=lastReady=0;confirmed=seen=false;readyFrame=null;readySends=0;pending.clear();freshChunks.clear();
    }
    private static boolean session(PacketHandlerClient h,Minecraft mc){return h!=null&&handler.get()==h&&mc!=null&&mc.currentWorld instanceof WorldClientMP&&world.get()==mc.currentWorld&&mc.thePlayer instanceof PlayerLocalMultiplayer local&&local.sendQueue==h&&player.get()==local&&local.world==mc.currentWorld;}
    private static Chunk chunk(TilePos p){return new Chunk(Math.floorDiv(p.x(),16),Math.floorDiv(p.z(),16));}
    private static boolean inBounds(World w,TilePos p){
        return Math.abs((long)p.x())<32000000&&Math.abs((long)p.z())<32000000&&p.y()>=w.getWorldType().getMinY(w)&&p.y()<=w.getWorldType().getMaxY(w);
    }
    private static boolean loaded(World w,TilePos p){Chunk c=chunk(p);return w.isChunkLoaded(c.x,c.z);}
    private static void addPending(TilePos pos,byte[] wire,long next){
        Pending previous=pending.get(pos);if(previous!=null&&previous.sequence>=next)return;
        pending.remove(pos);if(pending.size()>=CAP)pending.remove(pending.keySet().iterator().next());
        pending.put(pos,new Pending(wire,next,System.nanoTime()+PENDING_NS));
    }
    private static void acknowledgeReady(PacketHandlerClient h){
        if(!confirmed||readyFrame==null||seen||readySends>=4)return;
        readySends++;lastReady=System.nanoTime();h.addToSendQueue(new PacketCustomPayload(LegacyStationPipeWire.READY,readyFrame.clone()));
    }
    public static synchronized void login(PacketHandlerClient h,Minecraft mc){reset(h,mc.currentWorld,mc.thePlayer);hello(h,mc);}
    public static synchronized void disconnect(PacketHandlerClient h){if(handler.get()==h)reset(null,null,null);}
    public static synchronized void tick(PacketHandlerClient h,Minecraft mc){
        if(handler.get()!=h)return;
        if(world.get()!=mc.currentWorld||player.get()!=mc.thePlayer||confirmed&&source!=LegacyStationPipeCodec.ready())reset(h,mc.currentWorld,mc.thePlayer);
        hello(h,mc);
        if(confirmed&&!seen&&System.nanoTime()-lastReady>=RESEND_NS)acknowledgeReady(h);
        if(session(h,mc)){long now=System.nanoTime();freshChunks.entrySet().removeIf(e->e.getValue()<now);drain(h,mc,null);}
    }
    private static void hello(PacketHandlerClient h,Minecraft mc){
        if(!session(h,mc)||confirmed)return;long now=System.nanoTime();if(challenge!=0&&now-lastHello<RESEND_NS)return;
        source=LegacyStationPipeCodec.ready();if(source==null)return;challenge=nonce();lastHello=now;
        byte[] wire=ByteBuffer.allocate(LegacyStationPipeWire.HELLO_BYTES).put((byte)LegacyStationPipeWire.VERSION).putLong(challenge).put(source.digest()).array();
        h.addToSendQueue(new PacketCustomPayload(LegacyStationPipeWire.HELLO,wire));
    }
    public static synchronized void chunkVisibility(PacketHandlerClient h,Minecraft mc,PacketChunkVisibility update){
        if(!session(h,mc)||source==null)return;Chunk c=new Chunk(update.chunkX,update.chunkZ);
        freshChunks.remove(c);
        if(update.playerAdded){if(freshChunks.size()>=FRESH_CAP)freshChunks.remove(freshChunks.keySet().iterator().next());freshChunks.put(c,System.nanoTime()+PENDING_NS);}
        else pending.keySet().removeIf(p->chunk(p).equals(c));
    }
    private static boolean covered(PacketBlockRegionUpdate r,TilePos p){
        return p.x()>=r.xPosition&&(long)p.x()<((long)r.xPosition+r.xSize)&&p.y()>=r.yPosition&&(long)p.y()<((long)r.yPosition+r.ySize)&&p.z()>=r.zPosition&&(long)p.z()<((long)r.zPosition+r.zSize);
    }
    public static synchronized void regionApplied(PacketHandlerClient h,Minecraft mc,PacketBlockRegionUpdate region){
        if(!session(h,mc)||source==null)return;
        if(region.xSize==16&&region.zSize==16&&Math.floorMod(region.xPosition,16)==0&&Math.floorMod(region.zPosition,16)==0)freshChunks.remove(new Chunk(Math.floorDiv(region.xPosition,16),Math.floorDiv(region.zPosition,16)));
        drain(h,mc,region);
    }
    private static void drain(PacketHandlerClient h,Minecraft mc,PacketBlockRegionUpdate applied){
        if(!confirmed||source==null||source!=LegacyStationPipeCodec.ready()||pending.isEmpty())return;
        var w=mc.currentWorld;var p=mc.thePlayer;long now=System.nanoTime();int budget=64;
        for(TilePos pos:new ArrayList<>(pending.keySet())){
            if(applied!=null&&!covered(applied,pos))continue;if(budget--<=0)break;
            Pending entry=pending.remove(pos);if(entry==null||entry.expires<now||!inBounds(w,pos))continue;
            try{
                if(!loaded(w,pos)){if(applied==null)pending.put(pos,entry);continue;}
                var tile=w.getTileEntity(pos);
                if(source.validTarget(p,w,pos,tile,false)){
                    source.apply(entry.wire,tile,h);sequence=Math.max(sequence,entry.sequence);seen=true;
                }else if(applied==null&&freshChunks.containsKey(chunk(pos)))pending.put(pos,entry);
            }catch(Throwable bad){LegacyStationPipeCodec.warning("invalid pending source pipe state refused",bad);}
        }
    }
    public static synchronized boolean receive(PacketHandlerClient h,Minecraft mc,PacketCustomPayload msg){
        if(!LegacyStationPipeWire.channel(msg.channel))return false;
        boolean ack=LegacyStationPipeWire.ACK.equals(msg.channel),state=LegacyStationPipeWire.STATE.equals(msg.channel);
        if(!ack&&!state)return true;
        if(msg.data==null||(ack?msg.data.length!=LegacyStationPipeWire.ACK_BYTES:msg.data.length<LegacyStationPipeWire.HEADER_BYTES+LegacyStationPipeCodec.MIN_BYTES||msg.data.length>LegacyStationPipeWire.MAX_PACKET_BYTES)||!session(h,mc)||source==null||source!=LegacyStationPipeCodec.ready())return true;
        try{
            ByteBuffer b=ByteBuffer.wrap(msg.data);int version=b.get()&255;
            if(ack){
                long returned=b.getLong(),received=b.getLong();byte[] digest=new byte[32];b.get(digest);
                if(confirmed||challenge==0||version!=LegacyStationPipeWire.VERSION||returned!=challenge||received==0||!source.matches(digest))return true;
                token=received;sequence=0;confirmed=true;readyFrame=msg.data.clone();acknowledgeReady(h);return true;
            }
            if(!confirmed)return true;
            long received=b.getLong(),next=b.getLong();int dimension=b.getInt(),kind=b.get()&255,length=b.getShort()&65535;
            if(version!=LegacyStationPipeWire.VERSION||received!=token||next<=sequence||kind>1||mc.currentWorld.getDimension()==null||dimension!=mc.currentWorld.getDimension().id||length!=b.remaining()||length>LegacyStationPipeCodec.MAX_BYTES)return true;
            byte[] wire=new byte[length];b.get(wire);var w=mc.currentWorld;var p=mc.thePlayer;TilePos pos=source.validate(wire);
            if(!inBounds(w,pos))return true;
            Pending prior=pending.get(pos);if(prior!=null&&prior.sequence>=next)return true;
            if(!loaded(w,pos)){if(kind==0){addPending(pos,wire,next);seen=true;}return true;}
            var tile=w.getTileEntity(pos);if(!source.validTarget(p,w,pos,tile,false)){
                if(kind==0&&freshChunks.containsKey(chunk(pos))){addPending(pos,wire,next);seen=true;}return true;
            }
            source.apply(wire,tile,h);pending.remove(pos);sequence=next;seen=true;
        }catch(Throwable bad){LegacyStationPipeCodec.warning("invalid source pipe state refused",bad);}
        return true;
    }
}
