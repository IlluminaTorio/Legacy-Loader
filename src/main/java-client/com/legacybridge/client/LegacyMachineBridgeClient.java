package com.legacybridge.client;

import com.legacybridge.Logger;
import com.legacybridge.bridge.*;
import com.legacybridge.bridge.LegacyIndustryMaceratorBridge.RuleKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.core.net.packet.PacketCustomPayload;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;




public final class LegacyMachineBridgeClient {
    private record View(boolean remote,boolean confirmed,Set<RuleKey> keys){}
    private static volatile View view=new View(false,false,Set.of());
    private static WeakReference<PacketHandlerClient> handler=new WeakReference<>(null);
    private static boolean eligible,refreshRequested;
    private static int cooldown,missed;
    private static long nonce;
    private LegacyMachineBridgeClient(){}
    public static Set<RuleKey> viewerKeys(){
        View snapshot=view;
        return snapshot.remote?snapshot.keys:LegacyIndustryMaceratorBridge.authoritativeKeys();
    }

    public static boolean remoteConfirmed(){View snapshot=view;return snapshot.remote&&snapshot.confirmed;}
    public static synchronized void login(PacketHandlerClient current,Minecraft mc){
        handler=new WeakReference<>(current);eligible=LegacyIndustryMaceratorBridge.eligible();
        nonce=0;missed=0;cooldown=0;
        view=new View(true,false,Set.of());refreshRequested=eligible;
    }
    public static synchronized void disconnect(PacketHandlerClient current){
        if(handler.get()!=current)return;
        handler=new WeakReference<>(null);nonce=0;missed=0;cooldown=0;
        view=new View(false,false,Set.of());refreshRequested|=eligible;eligible=false;
    }
    public static synchronized boolean receive(PacketHandlerClient current,Minecraft mc,PacketCustomPayload packet){
        if(!LegacyMachineBridgeProtocol.STATE.equals(packet.channel))return false;
        if(!eligible||current!=handler.get()||mc.getSendQueue()!=current||!view.remote||nonce==0)return true;
        try{
            var snapshot=LegacyMachineBridgeProtocol.readState(packet.data);
            if(snapshot.nonce()!=nonce)return true;
            nonce=0;missed=0;cooldown=200;
            boolean changed=!view.keys.equals(snapshot.keys()),first=!view.confirmed;
            view=new View(true,true,snapshot.keys());
            if(changed||first){refreshRequested=true;Logger.info("[machine-bridges] remote authoritative snapshot rows="+snapshot.keys().size());}
        }catch(java.io.IOException|IllegalArgumentException ignored){}
        return true;
    }
    public static synchronized void tick(Minecraft mc){
        PacketHandlerClient current=handler.get();
        if(view.remote&&current!=null&&mc.getSendQueue()==current&&eligible){
            if(cooldown>0)cooldown--;
            else{
                missed++;
                if(missed>3&&view.confirmed){view=new View(true,false,Set.of());refreshRequested=true;}


                if(missed<=5){
                    do{nonce=ThreadLocalRandom.current().nextLong();}while(nonce==0);
                    current.addToSendQueue(new PacketCustomPayload(LegacyMachineBridgeProtocol.HELLO,LegacyMachineBridgeProtocol.hello(nonce)));
                    cooldown=20;
                }
            }
        }else if(view.remote&&!(mc.thePlayer instanceof PlayerLocalMultiplayer)&&mc.getSendQueue()==null){
            disconnect(current);
        }


        if(refreshRequested){
            refreshRequested=false;
            if(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("emi"))try{
                Class.forName("dev.emi.emi.runtime.EmiReloadManager").getMethod("reload").invoke(null);
            }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[machine-bridges] viewer refresh unavailable: "+failure);}
        }
    }
}
