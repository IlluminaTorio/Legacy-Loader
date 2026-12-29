package com.legacybridge.client;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import com.legacybridge.bridge.LegacyEarlySwim;
import com.legacybridge.bridge.LegacyEarlySwimPlayerControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.world.World;



public final class LegacyEarlySwimClient {
    private LegacyEarlySwimClient(){}
    private static WeakReference<PacketHandlerClient> handler=new WeakReference<>(null);
    private static WeakReference<PlayerLocalMultiplayer> player=new WeakReference<>(null);
    private static WeakReference<World> world=new WeakReference<>(null);
    private static boolean ready,lastSent,helloSent;
    private static int helloAttempts,helloCooldown;
    private static boolean matches(PlayerLocalMultiplayer p){
        return p!=null&&handler.get()==p.sendQueue&&player.get()==p&&world.get()==p.world;
    }
    public static boolean canPredict(Player p){
        if(!(p instanceof PlayerLocalMultiplayer local))return true;
        return matches(local)&&ready;
    }
    private static void begin(PlayerLocalMultiplayer p){
        handler=new WeakReference<>(p.sendQueue);player=new WeakReference<>(p);world=new WeakReference<>(p.world);
        ready=false;lastSent=false;helloSent=false;helloAttempts=0;helloCooldown=0;
    }
    private static void retryHello(PlayerLocalMultiplayer p){
        if(ready||helloAttempts>=5||p.sendQueue==null)return;
        if(helloCooldown>0){helloCooldown--;return;}
        if(LegacyEarlySwim.active()&&p.sendQueue!=null){
            p.sendQueue.addToSendQueue(new PacketCustomPayload(LegacyEarlySwim.HELLO,new byte[]{1}));
            helloSent=true;helloAttempts++;helloCooldown=19;
        }
    }
    public static void beforePosition(PlayerLocalMultiplayer p){
        if(!(p instanceof LegacyEarlySwimPlayerControl state)||!LegacyEarlySwim.active())return;
        if(!matches(p))begin(p);
        retryHello(p);
        if(!ready){if(state.isSwimming())state.lb$applyServerSwimPose(false);return;}
        boolean desired=state.isSwimming();
        if(desired!=lastSent){
            p.sendQueue.addToSendQueue(new PacketCustomPayload(LegacyEarlySwim.INPUT,new byte[]{(byte)(desired?1:0)}));
            lastSent=desired;
        }
    }
    public static boolean receive(PacketHandlerClient current,Minecraft mc,PacketCustomPayload packet){
        if(!LegacyEarlySwim.STATE.equals(packet.channel))return false;
        if(!LegacyEarlySwim.active()||!helloSent||current!=handler.get()||mc.getSendQueue()!=current
           ||!(mc.thePlayer instanceof PlayerLocalMultiplayer p)||!matches(p)||packet.data==null||packet.data.length!=6
           ||!(p instanceof LegacyEarlySwimPlayerControl state))return true;
        ByteBuffer data=ByteBuffer.wrap(packet.data);
        if(data.get()!=1||data.getInt()!=p.id)return true;
        int flag=data.get()&255;if(flag>1)return true;
        ready=true;lastSent=flag==1;
        state.lb$applyServerSwimPose(lastSent);
        return true;
    }
}
