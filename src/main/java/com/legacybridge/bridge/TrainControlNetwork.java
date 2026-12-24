  
                             
   
package com.legacybridge.bridge;

import com.legacybridge.Logger;
import com.legacybridge.bridge.TrainControlProtocol;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.security.SecureRandom;
import java.util.WeakHashMap;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.server.entity.player.PlayerServer;

public final class TrainControlNetwork {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final WeakHashMap<PlayerServer, Ride> RIDES = new WeakHashMap();

    private TrainControlNetwork() {
    }

      
                                       
                                            
                                               
       
    public static boolean receive(PlayerServer playerServer, PacketCustomPayload packetCustomPayload) {
        boolean bl = "LB73:TrainHello".equals(packetCustomPayload.channel);
        if (!bl && !"LB73:TrainInput".equals(packetCustomPayload.channel)) {
            return false;
        }
        int n = bl ? 4 : 17;
        if (playerServer == null) return true;
        if (packetCustomPayload.data == null) return true;
        if (packetCustomPayload.data.length != n) return true;
        if (playerServer.playerNetServerHandler == null) {
            return true;
        }
        ByteBuffer byteBuffer = ByteBuffer.wrap(packetCustomPayload.data);
        int n2 = byteBuffer.getInt();
        Entity entity = TrainControlProtocol.riddenTrain(playerServer, true);
        if (entity == null || entity.id != n2) {
            RIDES.remove(playerServer);
            return true;
        }
        Ride ride = RIDES.get(playerServer);
        long l = playerServer.world.getTotalWorldTime();
        if (bl) {
            if (ride == null || ride.train.get() != entity) {
                ride = new Ride(entity);
                RIDES.put(playerServer, ride);
            }
            if (ride.lastHello != Long.MIN_VALUE && l - ride.lastHello < 10L) {
                return true;
            }
            ride.lastHello = l;
            playerServer.playerNetServerHandler.sendPacket(new PacketCustomPayload("LB73:TrainRide", ByteBuffer.allocate(16).putInt(n2).putLong(ride.token).putInt(ride.sequence).array()));
            return true;
        }
        long l2 = byteBuffer.getLong();
        int n3 = byteBuffer.getInt();
        int n4 = byteBuffer.get() & 0xFF;
        if (ride == null) return true;
        if (ride.train.get() != entity) return true;
        if (ride.token != l2) return true;
        if (n3 <= ride.sequence) return true;
        if (n4 != 1 && n4 != 3 && n4 != 4 && n4 != 5 && n4 != 8) {
            return true;
        }
        if (ride.lastInput == l) return true;
        if (n4 == 8 && ride.lastHorn != Long.MIN_VALUE && l - ride.lastHorn < 20L) {
            return true;
        }
        ride.sequence = n3;
        ride.lastInput = l;
        if (n4 == 8) {
            ride.lastHorn = l;
        }
        try {
            int n5 = entity.getClass().getField("minecartType").getInt(entity);
            if (!((Boolean)entity.getClass().getMethod("isLocomotive", Integer.TYPE).invoke(null, n5)).booleanValue() && n5 != 3) {
                return true;
            }
            double d = playerServer.xd;
            double d2 = playerServer.zd;
            if (n4 == 4) {
                if (!Float.isFinite(playerServer.yRot)) {
                    return true;
                }
                double d3 = Math.toRadians(playerServer.yRot);
                playerServer.xd = -Math.sin(d3) * 0.1;
                playerServer.zd = Math.cos(d3) * 0.1;
            }
            try {
                entity.getClass().getMethod("pressKey", Integer.TYPE).invoke((Object)entity, n4);
                return true;
            }
            finally {
                playerServer.xd = d;
                playerServer.zd = d2;
            }
        }
        catch (LinkageError | ReflectiveOperationException throwable) {
            Logger.warn("[train] native control failed: " + throwable);
        }
        return true;
    }

    private static final class Ride {
        final WeakReference<Entity> train;
        final long token;
        int sequence;
        long lastInput = Long.MIN_VALUE;
        long lastHello = Long.MIN_VALUE;
        long lastHorn = Long.MIN_VALUE;

        Ride(Entity entity) {
            long l;
            this.train = new WeakReference<Entity>(entity);
            while ((l = RANDOM.nextLong()) == 0L) {
            }
            this.token = l;
        }
    }
}

