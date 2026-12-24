package com.legacybridge.client;

                                                                       
public final class LegacyReloadGuard {
    private final ThreadLocal<Boolean> active = new ThreadLocal<Boolean>();

    public void run(Runnable task) {
        if (Boolean.TRUE.equals(active.get())) return;
        active.set(Boolean.TRUE);
        try {
            task.run();
        } finally {
            active.remove();
        }
    }
}
