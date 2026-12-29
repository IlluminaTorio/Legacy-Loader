package com.legacybridge.bridge;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.WeakHashMap;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;





public final class LegacyEarlySwimServer {
    private LegacyEarlySwimServer(){}
    private static final WeakHashMap<PlayerServer,Peer> peers=new WeakHashMap<>();
    private static final class Peer{
        final WeakReference<World> world;
        final WeakReference<PlayerServer> owner;
        final WeakReference<PacketHandlerServer> connection;
        long lastStart=Long.MIN_VALUE,lastStop=Long.MIN_VALUE,lastHello;
        boolean sent,lastPose;
        Peer(PlayerServer p){world=new WeakReference<>(p.world);owner=new WeakReference<>(p);connection=new WeakReference<>(p.playerNetServerHandler);}
        boolean matches(PlayerServer p){return owner.get()==p&&world.get()==p.world&&connection.get()==p.playerNetServerHandler;}
    }
    private static boolean eligible(PlayerServer p){
        return p!=null&&p.world!=null&&!p.world.isClientSide&&p.playerNetServerHandler!=null
            &&p instanceof LegacyEarlySwimPlayerControl&&LegacyEarlySwim.active();
    }
    private static void send(PlayerServer p,Peer peer,boolean force){
        boolean pose=((LegacyEarlySwimPlayerControl)p).isSwimming();
        if(!force&&peer.sent&&peer.lastPose==pose)return;
        p.playerNetServerHandler.sendPacket(new PacketCustomPayload(LegacyEarlySwim.STATE,
            ByteBuffer.allocate(6).put((byte)1).putInt(p.id).put((byte)(pose?1:0)).array()));
        peer.sent=true;peer.lastPose=pose;
    }
    private static boolean allowedStart(PlayerServer p){
        return p.isAlive()&&!p.isPassenger()&&!p.isPlayerSleeping()&&!p.hasNoPhysics()
            &&!p.isSneaking()&&p.isInWater()&&p.isUnderLiquid(Materials.WATER);
    }
    public static boolean receive(PlayerServer p,PacketCustomPayload packet){
        boolean hello=LegacyEarlySwim.HELLO.equals(packet.channel);
        if(!hello&&!LegacyEarlySwim.INPUT.equals(packet.channel)){

            return LegacyEarlySwim.STATE.equals(packet.channel);
        }
        if(!eligible(p)||packet.data==null||packet.data.length!=1)return true;
        int value=packet.data[0]&255;
        Peer peer=peers.get(p);
        if(hello){
            if(value!=1)return true;
            if(peer==null||!peer.matches(p)){

                var state=(LegacyEarlySwimPlayerControl)p;
                if(state.isSwimming())state.lb$applyServerSwimPose(false);


                peers.remove(p);peer=new Peer(p);peers.put(p,peer);
                peer.lastHello=p.world.getTotalWorldTime();send(p,peer,true);
            }else{



                long now=p.world.getTotalWorldTime();
                if(now-peer.lastHello>=10||now<peer.lastHello){peer.lastHello=now;send(p,peer,true);}
            }
            return true;
        }
        if(value>1||peer==null||!peer.matches(p))return true;
        long tick=p.world.getTotalWorldTime();
        if(value==1){if(peer.lastStart==tick)return true;peer.lastStart=tick;}
        else{if(peer.lastStop==tick)return true;peer.lastStop=tick;}
        var state=(LegacyEarlySwimPlayerControl)p;
        if(value==0)state.setSwimming(false);
        else if(!state.isSwimming()&&allowedStart(p))state.setSwimming(true);


        send(p,peer,true);
        return true;
    }
    public static void tick(PlayerServer p){
        if(!eligible(p))return;
        Peer peer=peers.get(p);
        var state=(LegacyEarlySwimPlayerControl)p;
        if(peer==null||!peer.matches(p)){
            if(state.isSwimming())state.lb$applyServerSwimPose(false);
            return;
        }
        if(state.isSwimming()&&(!p.isAlive()||p.isPassenger()||p.isPlayerSleeping()||p.hasNoPhysics()||!p.isInWater()))
            state.setSwimming(false);
        send(p,peer,false);
    }
}
