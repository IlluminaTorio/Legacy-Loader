package com.legacybridge.client;

import com.legacybridge.bridge.TrainControlProtocol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.net.packet.PacketCustomPayload;

import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;

public final class TrainControlClient {
    private static WeakReference<PacketHandlerClient> connection = new WeakReference<>(null);
    private static WeakReference<Entity> train = new WeakReference<>(null);
    private static long token;
    private static int sequence;
    private static long lastHello;
    private static int pending = -1;
    private static long queuedAt;
    private static final long INPUT_TIMEOUT_NS = 2_000_000_000L;

    private TrainControlClient() {}

    public static void send(Object mod, int key) {
        if (mod == null || !mod.getClass().getName().equals("mod_Train")
                || (key != 1 && key != 3 && key != 4 && key != 5 && key != 8)) return;
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc == null) return;
            PacketHandlerClient handler = mc.getSendQueue();
            Entity cart = handler == null ? null : TrainControlProtocol.riddenTrain(mc.thePlayer, false);
            if (handler != connection.get() || cart != train.get()) {
                connection = new WeakReference<>(handler);
                train = new WeakReference<>(cart);
                token = 0;
                sequence = 0;
                lastHello = 0;
                pending = -1;
            }
            if (cart == null) return;
            if (token == 0) {
                long now = System.nanoTime();
                if (pending < 0 || now - queuedAt >= INPUT_TIMEOUT_NS) {
                    pending = key;
                    queuedAt = now;
                }
                if (lastHello == 0 || now - lastHello >= 500_000_000L) {
                    lastHello = now;
                    handler.addToSendQueue(new PacketCustomPayload("LB73:TrainHello",
                            ByteBuffer.allocate(4).putInt(cart.id).array()));
                }
                return;
            }
            emit(handler, cart, key);
        } catch (LinkageError ignored) {}
    }

    private static void emit(PacketHandlerClient handler, Entity cart, int key) {
        if (sequence == Integer.MAX_VALUE) return;
        handler.addToSendQueue(new PacketCustomPayload("LB73:TrainInput",
                ByteBuffer.allocate(17).putInt(cart.id).putLong(token)
                        .putInt(++sequence).put((byte) key).array()));
    }

    public static boolean receive(PacketHandlerClient handler, PacketCustomPayload packet) {
        if (!"LB73:TrainRide".equals(packet.channel)) return false;
        Entity cart = train.get();
        if (handler != connection.get() || cart == null
                || packet.data == null || packet.data.length != 16) return true;
        ByteBuffer data = ByteBuffer.wrap(packet.data);
        if (data.getInt() != cart.id) return true;
        long rideToken = data.getLong();
        int acknowledged = data.getInt();
        if (rideToken != 0 && acknowledged >= 0) {
            if (token != rideToken) sequence = acknowledged;
            token = rideToken;
            int first = pending;
            pending = -1;
            if (first >= 0 && System.nanoTime() - queuedAt < INPUT_TIMEOUT_NS) {
                Minecraft mc = Minecraft.getMinecraft();
                if (mc != null && mc.getSendQueue() == handler
                        && TrainControlProtocol.riddenTrain(mc.thePlayer, false) == cart) {
                    emit(handler, cart, first);
                }
            }
        }
        return true;
    }
}
