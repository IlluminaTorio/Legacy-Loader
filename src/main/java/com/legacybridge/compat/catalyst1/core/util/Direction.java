

package com.legacybridge.compat.catalyst1.core.util;

import net.minecraft.core.block.entity.TileEntity;
import org.joml.Vector3d;
import net.minecraft.core.world.WorldSource;

public enum Direction {
    X_POS (new Vec3i(1,0,0),5,"EAST"),
    X_NEG (new Vec3i(-1,0,0),4,"WEST"),
    Y_POS (new Vec3i(0,1,0),1,"UP"),
    Y_NEG (new Vec3i(0,-1,0),0,"DOWN"),
    Z_POS (new Vec3i(0,0,1),3,"SOUTH"),
    Z_NEG (new Vec3i(0,0,-1),2,"NORTH");

    private final Vec3i vec;
    private Direction opposite;
    private final int side;
    private final String name;

    Direction(Vec3i vec3I,int side,String name) {
        this.vec = vec3I;
        this.side = side;
        this.name = name;
    }

    public TileEntity getTileEntity(WorldSource world, TileEntity tile){
        Vec3i pos = new Vec3i(tile.tilePos.x() + vec.x, tile.tilePos.y() + vec.y, tile.tilePos.z() + vec.z);
        return world.getTileEntity(new net.minecraft.core.world.pos.TilePos(pos.x,pos.y,pos.z));
    }

    public TileEntity getTileEntity(WorldSource world, Vec3i baseVec){
        Vec3i pos = new Vec3i(baseVec.x + vec.x, baseVec.y + vec.y, baseVec.z + vec.z);
        return world.getTileEntity(new net.minecraft.core.world.pos.TilePos(pos.x,pos.y,pos.z));
    }

    public String getName() {
        return name;
    }

    public Direction getOpposite(){
        return opposite;
    }

    public Vec3i getVec() {
        return vec.copy();
    }

    public static Direction getDirectionFromSide(int side){
        for (Direction dir : values()) {
            if(dir.side == side){
                return dir;
            }
        }
        return Direction.X_NEG;
    }

    public static Direction getFromName(String name){
        for (Direction dir : values()) {
            if(dir.name.equalsIgnoreCase(name)){
                return dir;
            }
        }
        return null;
    }

    public Direction rotate(int amount){
        if(this == Y_POS || this == Y_NEG) return this;
        return getDirectionFromSide(net.minecraft.core.util.helper.Direction.fromId(this.side).rotate(net.minecraft.core.util.helper.Axis.Y,amount).id);
    }





    public int getSide() {
        return side;
    }

    public Vec3f getVecF(){
        return new Vec3f(vec.x, vec.y, vec.z);
    }

    public Vector3d getMinecraftVec(){
        return new Vector3d(vec.x,vec.y,vec.z);
    }

    static {
        X_POS.opposite = X_NEG;
        X_NEG.opposite = X_POS;
        Y_NEG.opposite = Y_POS;
        Y_POS.opposite = Y_NEG;
        Z_NEG.opposite = Z_POS;
        Z_POS.opposite = Z_NEG;
    }

}
