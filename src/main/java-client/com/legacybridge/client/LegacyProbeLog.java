package com.legacybridge.client;

import com.legacybridge.Logger;







public final class LegacyProbeLog {

    private LegacyProbeLog() {}

    private static String pos(Object e) {
        try {
            return (int) e.getClass().getField("x").getDouble(e) + "/"
                    + (int) e.getClass().getField("y").getDouble(e) + "/"
                    + (int) e.getClass().getField("z").getDouble(e);
        } catch (Throwable t) {
            return "?";
        }
    }

    private static String health(Object e) {
        try {
            Object h = e.getClass().getMethod("getHealth").invoke(e);
            return String.valueOf(h);
        } catch (Throwable t) {
            return "?";
        }
    }

    private static void stack(String tag) {
        StackTraceElement[] st = new Throwable().getStackTrace();
        StringBuilder sb = new StringBuilder("[probe19] " + tag + " stack:");
        for (int i = 2; i < Math.min(st.length, 22); i++) {
            sb.append("\n    at ").append(st[i]);
        }
        Logger.warn(sb.toString());
    }

    public static void onDeath(String cls, Object self, Object killer) {
        Logger.warn("[probe19] EVENT onDeath " + cls + " pos=" + pos(self)
                + " health=" + health(self) + " killer=" + (killer == null ? "null" : killer.getClass().getName()));
        stack("onDeath:" + cls);
    }

    public static void onHurt(String cls, Object self, Object attacker, int amount, Object type) {
        Logger.warn("[probe19] EVENT hurt " + cls + " pos=" + pos(self)
                + " health=" + health(self) + " attacker="
                + (attacker == null ? "null" : attacker.getClass().getName())
                + " amount=" + amount + " type=" + type);
        stack("hurt:" + cls);
    }

    public static void onDamage(String cls, Object self, int amount, Object type) {
        Logger.warn("[probe19] EVENT damageEntity " + cls + " pos=" + pos(self)
                + " health=" + health(self) + " amount=" + amount + " type=" + type);
        stack("damageEntity:" + cls);
    }

    public static void onRemove(String cls, Object self) {
        Logger.warn("[probe19] EVENT remove " + cls + " pos=" + pos(self)
                + " health=" + health(self));
        stack("remove:" + cls);
    }
}
