package com.legacybridge.bridge;

import java.io.*;
import java.util.*;
import com.legacybridge.bridge.LegacyIndustryMaceratorBridge.RuleKey;



public final class LegacyMachineBridgeProtocol {
    public static final String HELLO="LB:MachineQ", STATE="LB:MachineA";
    public static final int MAX_BYTES=4096, MAX_KEYS=14;
    private LegacyMachineBridgeProtocol(){}
    public record Snapshot(long nonce,Set<RuleKey> keys){}
    public static byte[] hello(long nonce){
        return java.nio.ByteBuffer.allocate(9).put((byte)1).putLong(nonce).array();
    }
    public static long readHello(byte[] data){
        if(data==null||data.length!=9)throw new IllegalArgumentException("Invalid machine bridge hello length");
        var b=java.nio.ByteBuffer.wrap(data);if(b.get()!=1)throw new IllegalArgumentException("Invalid capability version");
        long nonce=b.getLong();if(nonce==0)throw new IllegalArgumentException("Invalid machine bridge challenge");return nonce;
    }
    public static byte[] state(long nonce,Set<RuleKey> keys)throws IOException{
        if(nonce==0||keys.size()>MAX_KEYS)throw new IllegalArgumentException("Invalid machine bridge snapshot");
        var bytes=new ByteArrayOutputStream();
        try(var out=new DataOutputStream(bytes)){
            out.writeByte(1);out.writeLong(nonce);out.writeByte(keys.size());
            for(RuleKey key:keys){
                out.writeUTF(key.input());out.writeUTF(key.target());out.writeUTF(key.output());out.writeByte(key.count());
            }
        }
        if(bytes.size()>MAX_BYTES)throw new IllegalArgumentException("Oversized machine bridge snapshot");
        return bytes.toByteArray();
    }
    public static Snapshot readState(byte[] packet)throws IOException{
        if(packet==null||packet.length<10||packet.length>MAX_BYTES)throw new IllegalArgumentException("Invalid machine bridge snapshot length");
        try(var in=new DataInputStream(new ByteArrayInputStream(packet))){
            if(in.readUnsignedByte()!=1)throw new IllegalArgumentException("Invalid capability version");
            long nonce=in.readLong();if(nonce==0)throw new IllegalArgumentException("Invalid machine bridge challenge");
            int count=in.readUnsignedByte();if(count>MAX_KEYS)throw new IllegalArgumentException("Invalid machine bridge count");
            var keys=new LinkedHashSet<RuleKey>();var inputs=new HashSet<String>();
            for(int i=0;i<count;i++){
                var key=new RuleKey(in.readUTF(),in.readUTF(),in.readUTF(),in.readUnsignedByte());
                if(!keys.add(key)||!inputs.add(key.input()))throw new IllegalArgumentException("Duplicate machine input");
            }
            if(in.available()!=0)throw new IllegalArgumentException("Trailing machine bridge data");
            return new Snapshot(nonce,Collections.unmodifiableSet(keys));
        }
    }
}
