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

    public static void info(String msg) {
        write("INFO", msg, null);
    }

    public static void debug(String msg) {
                                                                           
        if (System.getProperty("legacybridge.debug") != null) {
            info(msg);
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
