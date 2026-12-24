package net.minecraft.src;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.achievement.stat.Stat;
import net.minecraft.core.achievement.stat.StatValueFormatter;
import net.minecraft.core.util.collection.NamespaceID;

                                                                                            
public class StatBasic extends net.minecraft.core.achievement.stat.StatBasic {
    private static final Set<StatBasic> PENDING = new LinkedHashSet<>();
    private boolean registered;
    private static NamespaceID id(int legacyId, String name) {
        String key = (name == null ? "stat" : name.toLowerCase(Locale.ROOT))
            .replaceAll("[^a-z0-9_]+", "_");
        return new NamespaceID("legacybridge", "stat_" + legacyId + "_" + key);
    }
    public StatBasic(int legacyId, String name) {
        super(id(legacyId, name), name);
    }
    public StatBasic(int legacyId, String name, StatValueFormatter formatter) {
        super(id(legacyId, name), name, formatter);
    }
    @Override public Stat registerStat() {
        synchronized (PENDING) {
            if (!registered) PENDING.add(this);
        }
        return this;
    }
    public static void flushPendingRegistrations() {
        synchronized (PENDING) {
            for (StatBasic stat : new ArrayList<>(PENDING)) {
                if (!stat.registered) {
                    try {
                        stat.registerNative();
                        PENDING.remove(stat);
                    } catch (RuntimeException | LinkageError e) {
                        com.legacybridge.Logger.warn("[statistics] Cannot register " + stat.statId + ": " + e);
                    }
                }
            }
        }
    }
    private void registerNative() {
        super.registerStat();
        registered = true;
    }
}
