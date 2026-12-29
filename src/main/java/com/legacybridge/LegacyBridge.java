





package com.legacybridge;

import com.legacybridge.LegacyModManager;
import com.legacybridge.Logger;
import net.fabricmc.api.ModInitializer;

public class LegacyBridge
implements ModInitializer {
    public static final String MOD_ID = "legacybridge";

    public static final String VERSION = declaredVersion();
    private static String declaredVersion() {
        try {
            return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(MOD_ID)
                    .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("unknown");
        } catch (RuntimeException | LinkageError unavailable) {
            return "unknown";
        }
    }
    private static LegacyBridge instance;
    private final LegacyModManager modManager = new LegacyModManager();

    public static LegacyBridge get() {
        return instance;
    }

    public LegacyModManager getModManager() {
        return this.modManager;
    }

    public void onInitialize() {
        com.legacybridge.bridge.BabricBridge.verifyAgentReceipts();
        instance = this;
        LegacyDedicatedClientStubMixins.apply();
        LegacyMenuPreferences.initialize();
        Logger.info("LegacyBridge " + VERSION + " initializing...");
        corepatchProbe();
        try {
            this.modManager.discoverAndLoad();
        }
        catch (Throwable throwable) {
            Logger.error("Fatal error during legacy mod loading", throwable);
        }



        try {
            com.legacybridge.bridge.LegacyBTA73Bridge.loadAll();
        } catch (Throwable t) {
            Logger.error("BTA 7.3x mod loading failed", t);
        }
        SteelUnifier.refresh();
        LegacyIdMap.logInitializationBlocker();
        Logger.info("LegacyBridge initialized. Loaded legacy mods: " + this.modManager.getLoadedCount());
    }


    private static void corepatchProbe() {
        try {
            Class<?> w = Class.forName("net.minecraft.core.world.World", false,
                    Thread.currentThread().getContextClassLoader());
            Logger.info("[corepatch-probe] World from: " + jarOf(w) + " cl=" + w.getClassLoader());
            Class<?> b = Class.forName("net.minecraft.core.block.Block", false,
                    Thread.currentThread().getContextClassLoader());
            Logger.info("[corepatch-probe] Block from: " + jarOf(b) + " cl=" + b.getClassLoader());
        } catch (Throwable t) {
            Logger.warn("[corepatch-probe] failed: " + t);
        }
        try {
            net.fabricmc.loader.api.FabricLoader fl = net.fabricmc.loader.api.FabricLoader.getInstance();
            java.lang.reflect.Method gm = fl.getClass().getMethod(
                            "getEntrypointContainers", String.class, Class.class);
            for (String key : new String[] {"main", "client", "beforeGameStart",
                            "afterGameStart", "afterClientStart", "afterItemInit"}) {
                java.util.List<?> containers = (java.util.List<?>) gm.invoke(fl, key, Object.class);
                StringBuilder sb = new StringBuilder("[ep-probe] " + key + ": " + containers.size() + " ->");
                for (Object c : containers) {
                    try {
                        net.fabricmc.loader.api.entrypoint.EntrypointContainer<?> ec =
                                        (net.fabricmc.loader.api.entrypoint.EntrypointContainer<?>) c;
                        sb.append(" ").append(ec.getProvider().getMetadata().getId());
                    } catch (Throwable t2) {
                        sb.append(" <").append(c.getClass().getSimpleName()).append(":").append(t2).append(">");
                    }
                }
                Logger.info(sb.toString());
            }
            Logger.info("[ep-probe] deep loaded: " + fl.isModLoaded("deep")
                            + ", container: " + fl.getModContainer("deep").isPresent());
            java.util.Optional<net.fabricmc.loader.api.ModContainer> dc = fl.getModContainer("deep");
            if (dc.isPresent()) {
                net.fabricmc.loader.api.ModContainer d = dc.get();
                Logger.info("[ep-probe] deep origin: " + d.getOrigin() + ", roots: " + d.getRootPaths());
                try {
                    java.util.Optional<java.nio.file.Path> p = d.findPath("fabric.mod.json");
                    if (p.isPresent()) {
                        byte[] all = java.nio.file.Files.readAllBytes(p.get());
                        String s = new String(all, "UTF-8");
                        Logger.info("[ep-probe] deep fabric.mod.json (" + all.length + " bytes): "
                                        + "hasEntrypoints=" + s.contains("entrypoints")
                                        + " mainKey=" + s.contains("\"main\"")
                                        + " head=" + s.substring(0, Math.min(120, s.length())).replace('\n', ' '));
                    } else {
                        Logger.info("[ep-probe] deep findPath(fabric.mod.json): EMPTY");
                    }
                } catch (Throwable t3) {
                    Logger.info("[ep-probe] deep json read failed: " + t3);
                }
                Logger.info("[ep-probe] deep epKeys: "
                                + (d.getMetadata() instanceof net.fabricmc.loader.impl.metadata.LoaderModMetadata
                                ? ((net.fabricmc.loader.impl.metadata.LoaderModMetadata) d.getMetadata()).getEntrypointKeys()
                                : "n/a"));
            }
        } catch (Throwable t) {
            Logger.warn("[ep-probe] failed: " + t);
        }
    }

    private static String jarOf(Class<?> c) {
        try {
            java.security.CodeSource cs = c.getProtectionDomain().getCodeSource();
            return cs == null || cs.getLocation() == null ? "?" : String.valueOf(cs.getLocation());
        } catch (Throwable t) {
            return "?";
        }
    }
}
