  
                             
   
package com.legacybridge.bridge;

import com.legacybridge.LegacyEntityRegistry;
import com.legacybridge.bridge.LegacyEntityBridge;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;

public final class TrainControlProtocol {
    public static final String REQUEST = "LB73:TrainHello";
    public static final String GRANT = "LB73:TrainRide";
    public static final String CONTROL = "LB73:TrainInput";

    private TrainControlProtocol() {
    }

    public static Entity riddenTrain(Player player, boolean bl) {
        if (player == null || player.removed || !player.isAlive()) {
            return null;
        }
        Entity entity = LegacyEntityBridge.getRidingEntity(player);
        if (entity == null || entity.removed || entity.passenger != player || entity.world != player.world || !"EntityMinecartBis".equals(entity.getClass().getName())) {
            return null;
        }
        double d = entity.distanceToSqr(player);
        if (!Double.isFinite(d) || d > 16.0) {
            return null;
        }
        if (bl && player.world.getEntityByID(entity.id) != entity) {
            return null;
        }
        for (LegacyEntityRegistry.EntityEntry entityEntry : LegacyEntityRegistry.entities()) {
            if (!"train".equals(entityEntry.modId) || !entityEntry.registered || entityEntry.entityClass != entity.getClass()) continue;
            return entity;
        }
        return null;
    }
}

