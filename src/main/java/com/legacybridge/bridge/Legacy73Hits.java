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

    public static HitResult raycast(net.minecraft.core.world.World world,net.minecraft.core.util.phys.Vec3 start,net.minecraft.core.util.phys.Vec3 end){
        return world.checkBlockCollisionBetweenPoints(start.asJomlVec(),end.asJomlVec());
    }
    public static HitResult raycast(net.minecraft.core.world.World world,net.minecraft.core.util.phys.Vec3 start,net.minecraft.core.util.phys.Vec3 end,boolean liquid){
        return world.checkBlockCollisionBetweenPoints(start.asJomlVec(),end.asJomlVec(),liquid);
    }
    public static HitResult raycast(net.minecraft.core.world.World world,net.minecraft.core.util.phys.Vec3 start,net.minecraft.core.util.phys.Vec3 end,boolean liquid,boolean ignoreNonCollider,boolean selector){
        return world.checkBlockCollisionBetweenPoints(start.asJomlVec(),end.asJomlVec(),liquid,ignoreNonCollider,selector);
    }
    public static net.minecraft.core.util.helper.Side side(HitResult result) {
        if(result==null)throw new NullPointerException("hitResult");
        return result instanceof HitResult.Tile tile?tile.side:null;
    }
    public static int x(HitResult result) {
        if(result==null)throw new NullPointerException("hitResult");
        return result instanceof HitResult.Tile tile?tile.tilePos.x():0;
    }
    public static int y(HitResult result) {
        if(result==null)throw new NullPointerException("hitResult");
        return result instanceof HitResult.Tile tile?tile.tilePos.y():0;
    }
    public static int z(HitResult result) {
        if(result==null)throw new NullPointerException("hitResult");
        return result instanceof HitResult.Tile tile?tile.tilePos.z():0;
    }

    public static Entity entity(HitResult result) {
        if (result == null) throw new NullPointerException("hitResult");
        return result instanceof HitResult.Entity ? ((HitResult.Entity) result).entity : null;
    }
}
