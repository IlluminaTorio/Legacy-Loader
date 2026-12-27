package com.legacybridge.bridge;

import net.minecraft.core.entity.vehicle.EntityMinecart;




public interface LegacyMinecartMotionObserver {
    interface Attachment {
        void legacybridge$observeMinecart(LegacyMinecartMotionObserver observer);
    }

    boolean onMotion(EntityMinecart cart,double fromX,double fromZ,double requestedX,double requestedZ,double limitedX,double limitedZ);
}
