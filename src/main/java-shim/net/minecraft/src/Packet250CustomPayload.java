package net.minecraft.src;

public class Packet250CustomPayload extends Packet230ModLoader {
    public String channel;
    public int length;
    public byte[] data;
    public boolean isChunkDataPacket;
    public Packet250CustomPayload(){}
    public Packet250CustomPayload(String channel,byte[] data){
        this.channel=channel;this.data=data;length=data==null?0:data.length;
    }
}
