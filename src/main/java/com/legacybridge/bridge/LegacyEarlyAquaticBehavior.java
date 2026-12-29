package com.legacybridge.bridge;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.MobPathfinder;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.world.pos.TilePos;


public final class LegacyEarlyAquaticBehavior {
 private LegacyEarlyAquaticBehavior(){}
 public static boolean validTarget(MobPathfinder fish,Entity target){return target!=null&&target.isAlive()&&fish.isInWater()&&target.isInWater()&&(!(target instanceof Player p)||p.getGamemode().hasHostileMobs());}
 public static Entity filterTarget(Entity target,MobPathfinder fish){return validTarget(fish,target)?target:null;}
 private static boolean waterAt(MobPathfinder mob,TilePos p,int x,int y,int z){p.x=x;p.y=y;p.z=z;return mob.world.getBlockMaterial(p)==Materials.WATER;}
 private static int floor(double v){return (int)Math.floor(v);}
 public static boolean beforeAI(MobPathfinder fish){
  if(fish.noAI)return false;
  if(fish.getTarget()!=null&&!validTarget(fish,fish.getTarget())){fish.setTarget(null);fish.setPathToEntity(null);}
  if(fish.isInWater())return true;
  fish.setTarget(null);fish.setPathToEntity(null);

  if((fish.tickCount&3)!=0)return false;
  int x=floor(fish.x),y=floor(fish.bb.minY+.1),z=floor(fish.z);TilePos pos=new TilePos();
  double best=Double.POSITIVE_INFINITY,bx=0,bz=0;
  for(int dx=-5;dx<=5;dx++)for(int dz=-5;dz<=5;dz++){
   if(dx==0&&dz==0)continue;double d=dx*dx+dz*dz;if(d>25||d>=best)continue;
   if(waterAt(fish,pos,x+dx,y,z+dz)||waterAt(fish,pos,x+dx,y-1,z+dz)){best=d;bx=x+dx+.5;bz=z+dz+.5;}
  }
  if(best<Double.POSITIVE_INFINITY){double vx=bx-fish.x,vz=bz-fish.z,dist=Math.hypot(vx,vz);if(dist>.01){fish.xd=vx/dist*.10;fish.zd=vz/dist*.10;fish.yRot=(float)Math.toDegrees(Math.atan2(-vx,vz));}}
  return false;
 }
 public static boolean allowMotion(MobPathfinder fish,float strafe,float forward){
  if(!fish.isInWater())return false;
  double yaw=Math.toRadians(fish.yRot),dx=strafe*Math.cos(yaw)-forward*Math.sin(yaw),dz=forward*Math.cos(yaw)+strafe*Math.sin(yaw);
  double len=Math.hypot(dx,dz);if(len<.001){dx=fish.xd;dz=fish.zd;len=Math.hypot(dx,dz);}
  if(len<.001)return true;
  int y=floor(fish.bb.minY+.1);TilePos pos=new TilePos();double look=.45+Math.min(.4,Math.hypot(fish.xd,fish.zd));
  int x=floor(fish.x+dx/len*look),z=floor(fish.z+dz/len*look);
  boolean water=waterAt(fish,pos,x,y,z)||waterAt(fish,pos,x,y-1,z);
  if(!water){fish.setPathToEntity(null); if(fish.hurtTime==0){fish.xd=0;fish.zd=0;}}
  return water;
 }
}
