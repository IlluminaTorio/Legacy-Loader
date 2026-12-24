package com.legacybridge;

import java.util.Map;

   
                                                    
  
                                                                           
                                                             
                                                                            
                                                                          
                                       
  
                                                                       
                                                                       
                                                                           
                                                                            
  
                                                                       
                                                                         
                                                                          
                                                  
   
public final class LegacyWatchdog {

    private static final long WATCHDOG_MS = 20_000;
    private static final long RATELIMIT_MS = 30_000;

    private static volatile long lastBeatMs = System.currentTimeMillis();
    private static volatile long armedAtMs = 0L;
    private static volatile boolean beatSinceArm;
    private static volatile long lastDumpMs;
    private static Thread thread;

    private LegacyWatchdog() {}

                                                                 
                                                                     
    public static void armWorldLoad() {
        armedAtMs = System.currentTimeMillis();
        beatSinceArm = false;
        if (thread == null) {
            synchronized (LegacyWatchdog.class) {
                if (thread == null) {
                    Thread t = new Thread(LegacyWatchdog::run, "LegacyBridge Watchdog");
                    t.setDaemon(true);
                    t.start();
                    thread = t;
                }
            }
        }
        Logger.info("[watchdog] world load started - watchdog armed (dump if no tick for "
                        + WATCHDOG_MS / 1000 + "s)");
    }

                                                            
    public static void beat() {
        lastBeatMs = System.currentTimeMillis();
        if (!beatSinceArm && armedAtMs != 0L) {
            beatSinceArm = true;
            Logger.info("[watchdog] ticks resumed after world load (" +
                            (lastBeatMs - armedAtMs) + " ms)");
        }
    }

                                                                             
      
                                                                          
                                                                             
                                                                            
                                                                          
                                                                             
                                                                         
                                                                          

    private static volatile long lastFrameMs = System.currentTimeMillis();
    private static volatile boolean frameWatchArmed;
    private static volatile long lastFrameDumpMs;
    private static final long FRAME_SILENCE_MS = 15_000;

                                                                          
    public static void frameBeat() {
        lastFrameMs = System.currentTimeMillis();
        frameWatchArmed = true;
    }

    private static void run() {
        while (true) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
            long now = System.currentTimeMillis();
            if (armedAtMs == 0L) continue;                                        
            long silence = now - lastBeatMs;
            boolean stale = (!beatSinceArm && now - armedAtMs > WATCHDOG_MS + 5000)
                            || (beatSinceArm && silence > WATCHDOG_MS);
                                                                                
            if (!stale && frameWatchArmed && beatSinceArm) {
                long frameSilence = now - lastFrameMs;
                if (frameSilence > FRAME_SILENCE_MS
                                && now - lastFrameDumpMs > RATELIMIT_MS) {
                    lastFrameDumpMs = now;
                    dump("RENDER LOOP SILENT for " + frameSilence / 1000
                                    + "s while ticks keep running (last frame "
                                    + frameSilence / 1000 + "s ago) - GUI/draw hang");
                    continue;
                }
            }
            if (!stale) continue;
            if (now - lastDumpMs < RATELIMIT_MS) continue;
            lastDumpMs = now;
            dump(beatSinceArm
                            ? silence / 1000 + "s of silence AFTER ticks had resumed"
                            : (now - armedAtMs) / 1000 + "s since world load started, no tick yet");
        }
    }

    private static void dump(String why) {
        try {
            StringBuilder sb = new StringBuilder(4096);
            sb.append("\n[watchdog] *** MAIN THREAD FREEZE SUSPECTED: ").append(why)
                            .append(" - full thread dump follows ***");
            Logger.info(sb.toString());
            Map<Thread, StackTraceElement[]> all = Thread.getAllStackTraces();
            Thread main = null;
            for (Thread t : all.keySet()) {
                if ("main".equals(t.getName())) { main = t; break; }
            }
            if (main != null) {
                StringBuilder m = new StringBuilder("[watchdog] \"main\" state=")
                                .append(main.getState()).append(" alive=").append(main.isAlive());
                Logger.info(m.toString());
                for (StackTraceElement e : main.getStackTrace()) {
                    Logger.info("[watchdog]     at " + e);
                }
            } else {
                Logger.info("[watchdog] \"main\" thread NOT FOUND");
            }
            Logger.info("[watchdog] --- other threads (top 12 frames) ---");
            for (Map.Entry<Thread, StackTraceElement[]> en : all.entrySet()) {
                Thread t = en.getKey();
                if (t == main || t == Thread.currentThread()) continue;
                StackTraceElement[] st = en.getValue();
                if (st.length == 0 && !t.isAlive()) continue;
                Logger.info("[watchdog] \"" + t.getName() + "\" state=" + t.getState());
                for (int i = 0; i < Math.min(st.length, 12); i++) {
                    Logger.info("[watchdog]     at " + st[i]);
                }
            }
            Logger.info("[watchdog] *** end dump (next dump in " + RATELIMIT_MS / 1000 + "s) ***");
        } catch (Throwable t) {
            System.out.println("[LegacyBridge/watchdog] dump failed: " + t);
        }
    }
}
