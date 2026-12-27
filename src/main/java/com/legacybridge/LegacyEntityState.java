package com.legacybridge;

public interface LegacyEntityState {
    net.minecraft.src.DataWatcher lb$legacyDataWatcher();
    Object lb$legacyAttachment(Class<?> key);
    Object lb$setLegacyAttachment(Class<?> key,Object value);
    int lb$sickness();
    int lb$sicknessTimer();
    void lb$setSickness(int value);
    void lb$setSicknessTimer(int value);
}
