package com.legacybridge;

import java.io.File;
import java.nio.file.Path;

                                                                                        
public final class FabricPaths {

    private static Path gameDir;

    private FabricPaths() {
    }

    public static Path gameDir() {
        if (gameDir != null) return gameDir;
                                                                                  
        try {
            Class<?> fl = Class.forName("net.fabricmc.loader.api.FabricLoader");
            Object inst = fl.getMethod("getInstance").invoke(null);
            Object gd = fl.getMethod("getGameDir").invoke(inst);
            gameDir = (Path) gd;
            return gameDir;
        } catch (Throwable t) {
                                  
            gameDir = new File(".").getAbsoluteFile().toPath();
            Logger.warn("FabricLoader not found, using CWD as game dir: " + gameDir);
            return gameDir;
        }
    }
}
