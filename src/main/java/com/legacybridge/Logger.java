package com.legacybridge;

import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.Date;





public final class Logger {

    private static final Object LOCK = new Object();
    private static PrintStream fileStream;
    private static final SimpleDateFormat FMT = new SimpleDateFormat("HH:mm:ss");

    private Logger() {
    }

    public static void initFile(java.nio.file.Path logFile) {
        synchronized (LOCK) {
            try {
                java.nio.file.Files.createDirectories(logFile.getParent());
                fileStream = new PrintStream(java.nio.file.Files.newOutputStream(
                        logFile, java.nio.file.StandardOpenOption.CREATE,
                        java.nio.file.StandardOpenOption.APPEND), true, "UTF-8");
                fileStream.println("=== LegacyBridge session " + FMT.format(new Date()) + " ===");
            } catch (Exception e) {
                System.out.println("[LegacyBridge] cannot open log file: " + e);
            }
        }
    }



    private static final String[] ROUTINE = {
        "[heartbeat]", "[mem]", "[Tick]", "[ep-probe]", "[corepatch-probe]",
        "[content]", "[recipe] registered ", "[remap]", "[entity]", "[armor]", "[TE]",
        "[bta73]", "[bta73-syn]", "[bta73-model]", "[bta73-ov]", "[machine-emi]",
        "[millenaire] Terrain height migrations ", "[worldgen] chunk coordinate strategy:",
        "AddName[", "addOverride[", "AddRecipe[", "AddShapelessRecipe[", "AddSmelting[",
        "RegisterBlock[", "RegisterEntityID[", "RegisterTileEntity[", "AddLocalization", "[AddLocalization]",
        "Extracted nested mod jar:", "Detected legacy archive:", "Loading legacy mod:",
        "Mappings loaded:", "method redirects:", "Bridge spec loaded:", "field getters loaded:",
        "final methods loaded", "BTA superchain loaded:", "obf hierarchy loaded:", "VanillaBlocks:",
        "VanillaItems:", "Remapped "
    };
    public static boolean debugEnabled() {
        String value=System.getProperty("legacybridge.debug");
        return value!=null && (value.isEmpty() || Boolean.parseBoolean(value));
    }
    public static void info(String msg) {
        if(!debugEnabled() && msg!=null) {
            for(String prefix:ROUTINE)if(msg.startsWith(prefix))return;
        }
        write("INFO", msg, null);
    }

    public static void debug(String msg) {

        if (debugEnabled()) {
            write("DEBUG",msg,null);
        }
    }

    public static void warn(String msg) {
        write("WARN", msg, null);
    }

    public static void error(String msg, Throwable t) {
        write("ERROR", msg, t);
    }

    private static void write(String level, String msg, Throwable t) {
        String line = "[" + FMT.format(new Date()) + "] [LegacyBridge/" + level + "] " + msg;
        System.out.println(line);
        if (t != null) {
            t.printStackTrace(System.out);
        }
        synchronized (LOCK) {
            if (fileStream != null) {
                fileStream.println(line);
                if (t != null) {
                    t.printStackTrace(fileStream);
                }
            }
        }
    }
}
