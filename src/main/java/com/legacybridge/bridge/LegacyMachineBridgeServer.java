package com.legacybridge.bridge;

import com.legacybridge.Logger;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.server.entity.player.PlayerServer;
import java.lang.ref.WeakReference;
import java.util.*;


public final class LegacyMachineBridgeServer {
    private record Peer(WeakReference<Object> handler,long last){}
    private static final Map<PlayerServer,Peer> peers=new WeakHashMap<>();
    private LegacyMachineBridgeServer(){}
    public static synchronized boolean receive(PlayerServer player,PacketCustomPayload packet){
        if(!LegacyMachineBridgeProtocol.HELLO.equals(packet.channel))return false;
        if(player==null||player.playerNetServerHandler==null)return true;
        try{
            long nonce=LegacyMachineBridgeProtocol.readHello(packet.data);
            long now=System.nanoTime();Peer previous=peers.get(player);
            if(previous!=null&&previous.handler.get()==player.playerNetServerHandler&&now-previous.last<500_000_000L)return true;
            peers.put(player,new Peer(new WeakReference<>(player.playerNetServerHandler),now));
            var keys=LegacyIndustryMaceratorBridge.authoritativeKeys();
            player.playerNetServerHandler.sendPacket(new PacketCustomPayload(LegacyMachineBridgeProtocol.STATE,LegacyMachineBridgeProtocol.state(nonce,keys)));
        }catch(IllegalArgumentException|java.io.IOException malformed){ }
        catch(RuntimeException|LinkageError failure){Logger.warn("[machine-bridges] source snapshot unavailable: "+failure);}
        return true;
    }
}
