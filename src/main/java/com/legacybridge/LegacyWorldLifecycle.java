package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.world.World;

public final class LegacyWorldLifecycle {
    private LegacyWorldLifecycle() {}
    private static final Map<World,Boolean> CLOSED=new WeakHashMap<>();

    public static boolean isClosed(World world) {
        synchronized(CLOSED) { return CLOSED.containsKey(world); }
    }

    public static void closed(World world) {
        if (world == null) return;
        synchronized(CLOSED) { CLOSED.put(world,Boolean.TRUE); }
        try {
            LegacyChestWebCompat.releaseWorld(world);
        } catch (RuntimeException|LinkageError failure) {
            Logger.warn("[world] Chest Web release failed: " + failure);
        }
        try {
            LegacyMagicChestQuantumCompat.releaseWorld(world);
        } catch (RuntimeException|LinkageError failure) {
            Logger.warn("[world] Quantum storage release failed: " + failure);
        }
        try {
            LegacyTicker.releaseClosedWorld(world);
        } catch (RuntimeException failure) {
            Logger.warn("[world] legacy tile release failed: " + failure);
        }
        com.legacybridge.bridge.TrainCouplings.releaseWorld(world);
        releaseIC2(world);
    }

    private static void releaseIC2(World world) {
        LegacyModContainer owner = BridgeRuntime.ownerOfClass("mod_IC2");
        if (owner == null || !owner.active() || owner.classLoader == null) return;
        try {
            Class<?> type = Class.forName("ic2.EnergyNet", false, owner.classLoader);
            Field field = type.getDeclaredField("worldToEnergyNetMap");
            if (!Modifier.isStatic(field.getModifiers()) || !Map.class.isAssignableFrom(field.getType())) return;
            field.setAccessible(true);
            if (!(field.get(null) instanceof Map<?, ?> worlds)) return;
            Iterator<?> keys = worlds.keySet().iterator();
            while (keys.hasNext()) {
                if (keys.next() == world) {
                    keys.remove();
                    Logger.info("[world] released closed IC2 energy state");
                    break;
                }
            }
        } catch (ClassNotFoundException | NoSuchFieldException absent) {
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            Logger.warn("[world] IC2 energy state release failed: " + failure);
        }
    }
}
