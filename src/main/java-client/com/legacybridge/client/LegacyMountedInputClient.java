package com.legacybridge.client;
import com.legacybridge.LegacyMountedInput;
import java.nio.ByteBuffer;
import net.minecraft.client.entity.player.PlayerLocalMultiplayer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.net.packet.PacketCustomPayload;



public final class LegacyMountedInputClient {
    private LegacyMountedInputClient(){}
    private static byte axis(float v){if(!Float.isFinite(v))return 0;return (byte)Math.round(Math.max(-1f,Math.min(1f,v))*100f);}
    public static void beforePosition(PlayerLocalMultiplayer p){
        if(p==null||p.sendQueue==null||p.input==null||!p.isAlive()||!(p.vehicle instanceof Entity e)||e.world!=p.world||e.isRemoved()||e.getPassenger()!=p||!LegacyMountedInput.supported(e))return;
        p.sendQueue.addToSendQueue(new PacketCustomPayload(LegacyMountedInput.CHANNEL,ByteBuffer.allocate(8).put((byte)1).putInt(e.id).put(axis(p.input.moveForward)).put(axis(p.input.moveStrafe)).put((byte)(p.input.jump?1:0)).array()));
    }
}
