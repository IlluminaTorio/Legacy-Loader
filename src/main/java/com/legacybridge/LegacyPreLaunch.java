package com.legacybridge;

import com.legacybridge.bridge.LegacyBTA73Bridge;





























public class LegacyPreLaunch implements
                net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {

    @Override
    public void onPreLaunch() {
        com.legacybridge.bridge.BabricBridge.verifyAgentReceipts();
        com.legacybridge.agent.LegacyBabricAutoSetup.prepare();
        LegacyDedicatedClientStubMixins.apply();
        try {
            var fabric=net.fabricmc.loader.api.FabricLoader.getInstance();
            if(fabric.getModContainer("minecraft").map(m->"8.0.1".equals(m.getMetadata().getVersion().getFriendlyString())).orElse(false))
                com.legacybridge.tools.SeededDependencyCatalog.prepare(fabric.getGameDir(),
                        !Boolean.getBoolean("legacybridge.disableEarlyCompatibility"));
        } catch (java.io.IOException | LinkageError failure) {
            System.err.println("[LegacyBridge] Early compatibility catalog setup skipped: "+failure);
        }
        try {
            var fabric=net.fabricmc.loader.api.FabricLoader.getInstance();
            if(fabric.getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT)
                com.legacybridge.experimental.FutureLegacyNormalization.initializeFolders(fabric.getGameDir());
        } catch (RuntimeException | LinkageError e) {
            System.err.println("[LegacyBridge] Cannot initialize future mod directories: "+e);
        }
        try {
            LegacyBTA73Bridge.preLaunchHook();
        } catch (Throwable t) {

            System.err.println("[LegacyBridge] preLaunch hook failed: " + t);
        }
        try {




            com.legacybridge.bridge.BabricBridge.preLaunchSwap();
        } catch (Throwable t) {
            System.err.println("[LegacyBridge] babric preLaunch swap failed: " + t);
        }
        try {





            com.legacybridge.bridge.LegacyBTA73Bridge.softenNativeMixinConfigs();
        } catch (Throwable t) {
            System.err.println("[LegacyBridge] native mixin soften failed: " + t);
        }
    }
}
