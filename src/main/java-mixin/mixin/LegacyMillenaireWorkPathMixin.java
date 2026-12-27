package com.legacybridge.mixin;

import java.util.Random;
import net.minecraft.core.entity.Entity;
import net.minecraft.src.PathEntity;
import net.minecraft.src.PathPoint;
import net.minecraft.src.Vec3D;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.pos.TilePos;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;




@Pseudo
@Mixin(targets="net.minecraft.src.EntityCreature",remap=false)
public abstract class LegacyMillenaireWorkPathMixin {
    @Shadow private PathEntity pathToEntity;
    @Redirect(method="updateAI()V",at=@At(value="INVOKE",
        target="Ljava/util/Random;nextInt(I)I",ordinal=3),require=0,remap=false)
    private int lb$preserveOriginalVillageWorkPath(Random random,int bound){
        int roll=random.nextInt(bound);
        if(roll!=0||bound!=100)return roll;
        Entity actor=(Entity)(Object)this;
        PathEntity current=pathToEntity;
        if(current!=null&&current.lb$isMillenaireWorkPath()&&!current.isFinished()
                &&actor.world!=null&&!actor.world.isClientSide
                &&"MLEntityVillager".equals(actor.getClass().getName()))return 1;
        return roll;
    }





    @Redirect(method="updateAI()V",at=@At(value="INVOKE",
        target="Lnet/minecraft/src/Vec3D;squareDistanceTo(DDD)D",ordinal=0),require=0,remap=false)
    private double lb$centerOriginalVillageDoorTurn(Vec3D node,double x,double y,double z){
        double actual=node.squareDistanceTo(x,y,z);
        PathEntity current=pathToEntity;
        Entity actor=(Entity)(Object)this;
        if(current==null||!current.lb$isMillenaireWorkPath()||actor.world==null||actor.world.isClientSide
                ||!"MLEntityVillager".equals(actor.getClass().getName())||actual<=0.0484
                ||actual>=4.0*actor.bbWidth*actor.bbWidth)return actual;
        for(int offset=-1;offset<=1;offset++){
            PathPoint point=current.lb$pointRelative(offset);
            if(point==null||!actor.world.isChunkLoaded(Math.floorDiv(point.xCoord,16),Math.floorDiv(point.zCoord,16)))continue;
            var block=actor.world.getBlockType(new TilePos(point.xCoord,point.yCoord,point.zCoord));
            if(block==Blocks.DOOR_PLANKS_OAK_BOTTOM||block==Blocks.DOOR_PLANKS_OAK_TOP)return Double.MAX_VALUE;
        }
        return actual;
    }
}
