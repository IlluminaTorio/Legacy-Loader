package com.legacybridge.bridge;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.phys.HitResult;

public final class Legacy73Hits {
    private Legacy73Hits() {}

    public enum HitType { TILE, ENTITY, MISS }

    public static HitType type(HitResult result) {
        if (result == null) throw new NullPointerException("hitResult");
        if (result instanceof HitResult.Tile) return HitType.TILE;
        if (result instanceof HitResult.Entity) return HitType.ENTITY;
        return HitType.MISS;
    }

    public static Entity entity(HitResult result) {
        if (result == null) throw new NullPointerException("hitResult");
        return result instanceof HitResult.Entity ? ((HitResult.Entity) result).entity : null;
    }
}
