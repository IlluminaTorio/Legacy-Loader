package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;



public final class LegacyStationEvents {
    private static final String COMMON = "stationapi:event_bus";
    private static final String API = "net.modificationstation.stationapi.api.";
    private static final Set<ClassLoader> ATTEMPTED =
            Collections.newSetFromMap(new WeakHashMap<>());
    private LegacyStationEvents() {}

    public static synchronized void initialize(ClassLoader shared,
            List<BabricBridge.BabricMod> ordered,
            Map<BabricBridge.BabricMod, ? extends ModContainer> providers) {
        if (shared == null || ordered.stream().noneMatch(m -> m.applies()
                && "station-api-base".equals(m.id) && providers.containsKey(m))) return;
        if (!ATTEMPTED.add(shared)) return;
        String side = COMMON + "_" + FabricLoader.getInstance().getEnvironmentType()
                .name().toLowerCase(Locale.ROOT);
        String other = COMMON + "_" + (side.endsWith("_client") ? "server" : "client");
        List<BabricBridge.BabricMod> participants = new ArrayList<>();
        for (var m : ordered) {
            if (!m.applies() || !providers.containsKey(m)) continue;
            if (m.entrypoints.containsKey(other)) {
                if ("Custom entrypoint provider unavailable".equals(m.unsupported.get("entrypoint:" + other)))
                    m.unsupported.remove("entrypoint:" + other);
                m.skipped.put("entrypoint:" + other, "Other environment");
            }
            if (m.entrypoints.containsKey(COMMON) || m.entrypoints.containsKey(side))
                participants.add(m);
        }
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(shared);
        try {
            Class<?> station = Class.forName(API + "StationAPI", true, shared);
            Class<?> manager = Class.forName(API + "mod.entrypoint.EntrypointManager", true, shared);
            if (station.getClassLoader() != shared || manager.getClassLoader() != shared)
                throw new IllegalStateException("StationAPI is not owned by the legacy loader");
            Field managedField = station.getDeclaredField("MANAGED_EVENT_BUS");
            managedField.setAccessible(true);
            Object managed = managedField.get(null);
            Object bus = station.getField("EVENT_BUS").get(null);
            Method disable = managed.getClass().getMethod("disableDispatch", String.class);
            Method enable = managed.getClass().getMethod("enableDispatch");
            Method setup = manager.getMethod("setup", Object.class, ModContainer.class);


            boolean oldLookup=LegacyStationOldFields.verifiedStation(ordered)&&ordered.stream().anyMatch(m -> "station-api-base".equals(m.id)
                    && m.jar!=null && verifiedOldBase(m.jar));
            Method lookup = oldLookup?null:manager.getMethod("registerLookup", MethodHandles.Lookup.class);
            Map<?, ?> knownLookups=Map.of();
            if(!oldLookup){Field lookups = manager.getDeclaredField("LOOKUPS");
                lookups.setAccessible(true);knownLookups=(Map<?,?>)lookups.get(null);}
            else {



                ModContainer root=FabricLoader.getInstance().getModContainer("stationapi").orElseThrow();
                if(!(root instanceof LegacyBabricFabricContainer))throw new IllegalStateException("Old Station root not legacy owned");
                setup.invoke(null,station.getDeclaredConstructor().newInstance(),root);
                if(station.getField("INSTANCE").get(null)==null||station.getField("NAMESPACE").get(null)==null||station.getField("LOGGER").get(null)==null)
                    throw new IllegalStateException("Original old Station root setup incomplete");
                Logger.info("[stationapi] exact alpha.1.1 original listener builder (pre-registerLookup)");
            }

            for (String key : List.of(COMMON, side)) {
                disable.invoke(managed, "Legacy Loader: StationAPI listener registration");
                try {
                    for (var m : participants) {
                        if (!m.entrypoints.containsKey(key)) continue;
                        boolean ok = true;
                        ModContainer provider = providers.get(m);
                        if (!(provider instanceof LegacyBabricFabricContainer exact)
                                || !m.id.equals(provider.getMetadata().getId())) {
                            m.fail("entrypoint:" + key, "StationAPI provider ownership is unavailable");
                            continue;
                        }
                        LegacyModContainer owner = exact.legacyContainer();
                        for (String name : m.entrypoints.get(key)) {
                            try {
                                if (name.contains("::")) throw new UnsupportedOperationException(
                                        "StationAPI member entrypoints are not supported");
                                if (!exact.ownsClass(name))
                                    throw new IllegalArgumentException("Listener class not owned by declared provider");
                                BridgeRuntime.pushOwner(owner);
                                try {
                                    Class<?> type = Class.forName(name, true, shared);
                                    if (type.getClassLoader() != shared)
                                        throw new IllegalArgumentException("Listener not in legacy loader");
                                    if (lookup!=null&&!knownLookups.containsKey(type))
                                        lookup.invoke(null, LegacyStationLookup.lookup(type));
                                    Object listener = type.getDeclaredConstructor().newInstance();
                                    setup.invoke(null, listener, provider);
                                    m.successful.add(key + ":" + name);
                                    Logger.info("[stationapi] " + m.id + ": registered " + key + ":" + name);
                                } finally { BridgeRuntime.popOwner(); }
                            } catch (Throwable t) {
                                ok = false;
                                Throwable cause = cause(t);
                                m.fail(key + ":" + name, String.valueOf(cause));
                                Logger.error("[stationapi] " + m.id + ": listener " + name + " failed: " + cause, cause);
                            }
                        }
                        if (ok && !m.entrypoints.get(key).isEmpty()
                                && "Custom entrypoint provider unavailable".equals(m.unsupported.get("entrypoint:" + key)))
                            m.unsupported.remove("entrypoint:" + key);
                    }
                } finally { enable.invoke(managed); }
            }



            Class<?> init = Class.forName(API + "event.mod.InitEvent", true, shared);
            Object builder = init.getMethod("builder").invoke(null);
            Method build = init.getMethod("builder").getReturnType().getMethod("build");
            Object event = build.invoke(builder);
            Class<?> eventType = Class.forName("net.mine_diver.unsafeevents.Event", true, shared);
            Class<?> busType = Class.forName("net.mine_diver.unsafeevents.EventBus", true, shared);
            Object result = busType.getMethod("post", eventType).invoke(bus, event);
            if (result != event) throw new IllegalStateException("Unexpected StationAPI event dispatch result");
            Logger.info("[stationapi] Original InitEvent dispatched");
            if(FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER)
                LegacyStationServerTracker.install(shared,participants,providers,bus,busType,eventType);
            else com.legacybridge.client.LegacyStationKeys.install(shared,ordered,providers,bus,busType,eventType);
        } catch (Throwable t) {
            Throwable cause = cause(t);
            for (var m : participants) m.fail("stationapi:init", String.valueOf(cause));
            Logger.error("[stationapi] Original listener lifecycle failed: " + cause, cause);
        } finally { Thread.currentThread().setContextClassLoader(previous); }
    }

    private static boolean verifiedOldBase(java.io.File original){
        try{return "10c8ab1444c80055520cd58cd7e7ead3d985b5d549afa43b4ba7c5ea61110f99".equals(
                java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(original.toPath()))));}
        catch(Exception e){return false;}
    }

    private static Throwable cause(Throwable t) {
        Throwable c = t instanceof InvocationTargetException && t.getCause() != null ? t.getCause() : t;
        if (c instanceof VirtualMachineError v) throw v;
        if (c instanceof ThreadDeath d) throw d;
        return c;
    }
}
