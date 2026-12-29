package com.legacybridge;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.WeakHashMap;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;




public final class LegacyMountedInputServer {
    private LegacyMountedInputServer(){}
    private static final WeakHashMap<PlayerServer,Peer> PEERS=new WeakHashMap<>();
    private record Peer(WeakReference<PlayerServer> owner,WeakReference<PacketHandlerServer> connection,WeakReference<World> world,WeakReference<Entity> mount,int tick,LegacyMountedInput.Input input){
        boolean matches(PlayerServer p,Entity e){return owner.get()==p&&connection.get()==p.playerNetServerHandler&&world.get()==p.world&&mount.get()==e;}
    }
    private static Entity mount(PlayerServer p){
        if(p==null||p.world==null||p.world.isClientSide||p.playerNetServerHandler==null||!p.isAlive()||p.hasNoPhysics()||!(p.vehicle instanceof Entity e)||e.world!=p.world||e.isRemoved()||e.getPassenger()!=p||!LegacyMountedInput.supported(e))return null;
        return e;
    }
    public static synchronized void clear(Entity rider){if(rider instanceof PlayerServer p)PEERS.remove(p);}
    public static synchronized boolean receive(PlayerServer p,PacketCustomPayload packet){
        if(!LegacyMountedInput.CHANNEL.equals(packet.channel))return false;
        Entity e=mount(p);if(e==null||packet.data==null||packet.data.length!=8)return true;
        var b=ByteBuffer.wrap(packet.data);int version=b.get()&255,id=b.getInt(),forward=b.get(),strafe=b.get(),jump=b.get()&255;
        if(version!=1||id!=e.id||forward<-100||forward>100||strafe<-100||strafe>100||jump>1)return true;
        Peer old=PEERS.get(p);if(old!=null&&!old.matches(p,e))PEERS.remove(p);
        PEERS.put(p,new Peer(new WeakReference<>(p),new WeakReference<>(p.playerNetServerHandler),new WeakReference<>(p.world),new WeakReference<>(e),p.tickCount,new LegacyMountedInput.Input(forward/100f,strafe/100f,jump==1)));
        return true;
    }
    public static synchronized LegacyMountedInput.Input read(Mob actor){
        if(!(actor instanceof PlayerServer p))return null;Entity e=mount(p);
        if(e==null){PEERS.remove(p);return null;}
        Peer peer=PEERS.get(p);if(peer==null||!peer.matches(p,e)||p.tickCount-peer.tick()<0||p.tickCount-peer.tick()>6){PEERS.remove(p);return LegacyMountedInput.Input.ZERO;}
        return peer.input();
    }
}
