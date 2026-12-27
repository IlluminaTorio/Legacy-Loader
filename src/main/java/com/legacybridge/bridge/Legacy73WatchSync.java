package com.legacybridge.bridge;
import java.util.*;
import java.io.*;
import java.nio.ByteBuffer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.data.SynchedEntityData;
import net.minecraft.core.net.packet.PacketCustomPayload;



public final class Legacy73WatchSync {
    public static final String CHANNEL="LB73:Watch";
    public static final int LIMIT=4+2+32*36;
    private Legacy73WatchSync(){}
    private static Legacy73WatchAccess access(SynchedEntityData data){
        if(data instanceof Legacy73WatchAccess a)return a;
        throw new IllegalStateException("Legacy synchronized data attachment unavailable");
    }
    private static int integer(Object value){
        if(!(value instanceof Integer i))throw new IllegalArgumentException("Legacy synchronized data requires Integer");
        return i;
    }
    public static void define(SynchedEntityData data,int sourceId,Object value,Class<?> type,String token){
        if(type!=Integer.class)throw new IllegalArgumentException("Unexpected legacy synchronized data type");
        access(data).lb$watchDefine(token,integer(value));
    }
    public static int getInt(SynchedEntityData data,int sourceId,String token){return access(data).lb$watchGet(token);}
    public static void set(SynchedEntityData data,int sourceId,Object value,String token){access(data).lb$watchSet(token,integer(value));}
    public static Map<String,Integer> snapshot(Entity e){
        if(e==null||!(e.getEntityData() instanceof Legacy73WatchAccess a))return Map.of();
        return a.lb$watchSnapshot();
    }
    public static PacketCustomPayload packet(int id,Map<String,Integer> state){
        if(state==null||state.isEmpty()||state.size()>32)return null;
        ByteBuffer b=ByteBuffer.allocate(4+2+state.size()*36);
        b.putInt(id).put((byte)1).put((byte)state.size());
        for(var e:new TreeMap<>(state).entrySet()){
            byte[] token;
            try{token=HexFormat.of().parseHex(e.getKey());}catch(IllegalArgumentException ex){return null;}
            if(token.length!=32||e.getValue()==null)return null;
            b.put(token).putInt(e.getValue());
        }
        return new PacketCustomPayload(CHANNEL,b.array());
    }
    public static boolean apply(Entity e,byte[] payload){
        if(e==null||e.world==null||!e.world.isClientSide||!(e.getEntityData() instanceof Legacy73WatchAccess a)||payload==null||payload.length<42||payload.length>LIMIT)return false;
        try{
            ByteBuffer b=ByteBuffer.wrap(payload);
            if(b.getInt()!=e.id||b.get()!=1)return false;
            int n=Byte.toUnsignedInt(b.get());
            if(n<1||n>32||b.remaining()!=36*n)return false;
            Map<String,Integer> values=new HashMap<>();
            byte[] token=new byte[32];
            for(int i=0;i<n;i++){
                b.get(token);String k=HexFormat.of().formatHex(token);
                if(values.put(k,b.getInt())!=null)return false;
            }
            return a.lb$watchApply(values);
        }catch(RuntimeException malformed){return false;}
    }
}
