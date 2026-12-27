package com.legacybridge.bridge;
public interface LegacyEarlySwimState {
    void setSwimming(boolean state);
    boolean isSwimming();
    float getSwimAmount(float partial);
}
