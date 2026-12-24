package com.legacybridge.client;

import com.legacybridge.gl.LegacyGL11;
import net.minecraft.core.block.BlockLogicRail;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.logic.RailDirection;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.pos.TilePos;

public final class TrainStationaryPose {
    private TrainStationaryPose() {}

    public static void orient(Entity cart, int type, double x, double y, double z) {
        float angle = correction(cart,type,x,y,z);
        if (angle != 0.0f) LegacyGL11.glRotatef(angle,0.0f,1.0f,0.0f);
    }

    public static void rotateEngine(float angle, float x, float y, float z) {
        double length=Math.sqrt((double)x*x+(double)y*y+(double)z*z);
        if (length>0.0 && Double.isFinite(length)) {
            LegacyGL11.glRotatef(angle,(float)(x/length),(float)(y/length),(float)(z/length));
        }
    }

    static float correction(Entity cart, int type, double x, double y, double z) {
        if (type != 2 || cart == null || cart.xd != 0.0 || cart.zd != 0.0 || cart.world == null) return 0.0f;
        int bx = MathHelper.floor(x), by = MathHelper.floor(y), bz = MathHelper.floor(z);
        TilePos rail = new TilePos(bx,by - 1,bz);
        if (!BlockLogicRail.isRailBlockAt(cart.world,rail)) rail = new TilePos(bx,by,bz);
        return cart.world.getBlockType(rail) == Blocks.RAIL
            && Blocks.RAIL.getLogic().getRailDirection(cart.world,rail) == RailDirection.STRAIGHT_NS
            ? -90.0f : 0.0f;
    }
}
