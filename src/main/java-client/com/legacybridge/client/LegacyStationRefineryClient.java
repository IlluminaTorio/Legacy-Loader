package com.legacybridge.client;

import com.legacybridge.bridge.LegacyStationRefineryProtocol;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.world.WorldClientMP;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;

public final class LegacyStationRefineryClient {
    private static final SecureRandom RANDOM=new SecureRandom();
    private static final long RESEND_NS=2_000_000_000L;
    private static WeakReference<PacketHandlerClient> handler=new WeakReference<>(null);
    private static WeakReference<World> world=new WeakReference<>(null);
    private static WeakReference<Player> player=new WeakReference<>(null);
    private static LegacyStationRefineryProtocol.Hooks source;
    private static long challenge,token,sequence,lastHello;private static boolean confirmed;
    private LegacyStationRefineryClient(){}
    private static long challenge(){long n;do{n=RANDOM.nextLong();}while(n==0);return n;}
    private static void reset(PacketHandlerClient h,World w,Player p){handler=new WeakReference<>(h);world=new WeakReference<>(w);player=new WeakReference<>(p);source=null;challenge=token=sequence=lastHello=0;confirmed=false;}
    private static boolean session(PacketHandlerClient h,Minecraft mc){return h!=null&&handler.get()==h&&mc!=null&&mc.currentWorld instanceof WorldClientMP&&world.get()==mc.currentWorld&&mc.thePlayer instanceof PlayerLocalMultiplayer local&&local.sendQueue==h&&player.get()==local&&local.world==mc.currentWorld;}
    public static synchronized void login(PacketHandlerClient h,Minecraft mc){reset(h,mc.currentWorld,mc.thePlayer);hello(h,mc);}
    public static synchronized void disconnect(PacketHandlerClient h){if(handler.get()==h)reset(null,null,null);}
    public static synchronized void tick(PacketHandlerClient h,Minecraft mc){if(handler.get()!=h)return;if(world.get()!=mc.currentWorld||player.get()!=mc.thePlayer)reset(h,mc.currentWorld,mc.thePlayer);hello(h,mc);}
    private static void hello(PacketHandlerClient h,Minecraft mc){
        if(!session(h,mc)||confirmed)return;long now=System.nanoTime();if(challenge!=0&&now-lastHello<RESEND_NS)return;
        source=LegacyStationRefineryProtocol.ready();if(source==null)return;
        challenge=challenge();lastHello=now;
        byte[] wire=ByteBuffer.allocate(LegacyStationRefineryProtocol.HELLO_BYTES).put((byte)LegacyStationRefineryProtocol.VERSION).putLong(challenge).put(source.digest()).array();
        h.addToSendQueue(new PacketCustomPayload(LegacyStationRefineryProtocol.HELLO,wire));
    }
    public static synchronized boolean receive(PacketHandlerClient h,Minecraft mc,PacketCustomPayload msg){
        if(!LegacyStationRefineryProtocol.channel(msg.channel))return false;
        boolean ack=LegacyStationRefineryProtocol.ACK.equals(msg.channel),state=LegacyStationRefineryProtocol.STATE.equals(msg.channel);
        if(!ack&&!state)return true;
        if(msg.data==null||(ack?msg.data.length!=LegacyStationRefineryProtocol.ACK_BYTES:msg.data.length<LegacyStationRefineryProtocol.HEADER_BYTES+38||msg.data.length>LegacyStationRefineryProtocol.MAX_PACKET_BYTES)||!session(h,mc)||source==null||source!=LegacyStationRefineryProtocol.ready())return true;
        try{
            if(ack){
                if(confirmed||challenge==0||msg.data.length!=LegacyStationRefineryProtocol.ACK_BYTES)return true;
                ByteBuffer b=ByteBuffer.wrap(msg.data);int version=b.get()&255;long returned=b.getLong(),received=b.getLong();byte[] hash=new byte[32];b.get(hash);
                if(version!=LegacyStationRefineryProtocol.VERSION||returned!=challenge||received==0||!source.matches(hash))return true;
                token=received;sequence=0;confirmed=true;h.addToSendQueue(new PacketCustomPayload(LegacyStationRefineryProtocol.READY,msg.data.clone()));return true;
            }
            if(!confirmed)return true;
            ByteBuffer b=ByteBuffer.wrap(msg.data);int version=b.get()&255;long session=b.getLong(),next=b.getLong();int dimension=b.getInt(),length=b.getShort()&0xffff;
            if(version!=LegacyStationRefineryProtocol.VERSION||session!=token||next<=sequence||mc.currentWorld.getDimension()==null||dimension!=mc.currentWorld.getDimension().id||length!=b.remaining()||length>LegacyStationRefineryProtocol.MAX_SOURCE_BYTES)return true;
            byte[] wire=new byte[length];b.get(wire);var w=mc.currentWorld;var p=mc.thePlayer;var pos=LegacyStationRefineryProtocol.position(wire);


            if(!LegacyStationRefineryProtocol.positionInRange(p,w,pos))return true;var tile=w.getTileEntity(pos);
            if(!LegacyStationRefineryProtocol.validTarget(p,w,pos,tile,source))return true;
            source.apply(wire,tile,h);sequence=next;
        }catch(Exception|LinkageError bad){LegacyStationRefineryProtocol.warning("invalid original refinery state refused",bad);}
        return true;
    }
}
