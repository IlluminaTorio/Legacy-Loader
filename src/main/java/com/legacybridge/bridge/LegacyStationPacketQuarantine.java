package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import net.minecraft.core.net.packet.Packet;



public final class LegacyStationPacketQuarantine {
    private static final String MANAGED="net.modificationstation.stationapi.api.network.packet.ManagedPacket";
    private static final ClassValue<Boolean> GENUINE=new ClassValue<>(){
        @Override protected Boolean computeValue(Class<?> type){
            ClassLoader source=type.getClassLoader();if(!(source instanceof LegacyClassLoader)||!Packet.class.isAssignableFrom(type))return false;
            try{
                var owner=BridgeRuntime.ownerOfClass(type.getName());
                if(owner==null||owner.classLoader!=source||!"babric".equals(owner.kind)||owner.jar==null||!owner.jar.isFile())return false;
                if(!LegacyStationAfterContent.verifiedModule(source,MANAGED,"station-networking-v0",247118L,"697d3f5f9d533de2e0c87821417bc5b4085a9133da57c59676946d5b2b7821cb"))return false;
                Class<?> api=Class.forName(MANAGED,false,source);return api.getClassLoader()==source&&api.isInterface()&&api.isAssignableFrom(type);
            }catch(ClassNotFoundException|RuntimeException|LinkageError failure){return false;}
        }
    };
    private static final ClassValue<Boolean> LOGGED=new ClassValue<>(){
        @Override protected Boolean computeValue(Class<?> type){
            boolean mapped=Packet.getPacketClassToIdMap().containsKey(type);
            Logger.warn("[station-packet-quarantine] Refused unwrapped original source managed packet "+type.getName()+"; "+(mapped?"unexpected native numeric mapping also refused":"no native numeric mapping")+"; a matching reviewed transport is required");
            return true;
        }
    };
    private LegacyStationPacketQuarantine(){}
    public static boolean refuse(Packet packet){
        if(packet==null||!(packet.getClass().getClassLoader() instanceof LegacyClassLoader))return false;
        Class<?> type=packet.getClass();if(!GENUINE.get(type)){GENUINE.remove(type);return false;}



        LOGGED.get(packet.getClass());return true;
    }
}
