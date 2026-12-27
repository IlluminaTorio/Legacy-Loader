package com.legacybridge.bridge;

import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;

final class LegacyNativeModelEntrypoints {
    private LegacyNativeModelEntrypoints() {}

    static boolean owns(String key, String modId, String className) {
        try {
            FabricLoader loader = FabricLoader.getInstance();
            return loader.isModLoaded("halplibe")
                    && owns(loader.getEntrypointContainers(key, Object.class), modId, className);
        } catch (IllegalStateException unavailable) {
            return false;
        }
    }




    static boolean ownsFabricLifecycle(String key, String method, String modId, String className) {
        boolean fabricPhase = switch (key) {
            case "main" -> "onInitialize".equals(method);
            case "client" -> "onInitializeClient".equals(method);
            case "preLaunch" -> "onPreLaunch".equals(method);
            default -> false;
        };
        if (!fabricPhase) return false;
        try {
            return owns(FabricLoader.getInstance().getEntrypointContainers(key, Object.class), modId, className);
        } catch (IllegalStateException unavailable) {
            return false;
        }
    }

    static boolean owns(List<EntrypointContainer<Object>> nativeEntries, String modId, String className) {
        for (EntrypointContainer<Object> entry : nativeEntries) {
            String definition = entry.getDefinition();
            if (modId.equals(entry.getProvider().getMetadata().getId()) && className.equals(definition)) {
                return true;
            }
        }
        return false;
    }
}
