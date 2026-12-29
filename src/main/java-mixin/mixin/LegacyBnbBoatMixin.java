package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyBnbBoat;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.World;
import org.joml.primitives.AABBdc;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=EntityBoat.class,remap=false)public abstract class LegacyBnbBoatMixin {
 @Shadow private ItemStack flag;
 @Redirect(method="tick()V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;isAABBInMaterial(Lorg/joml/primitives/AABBdc;Lnet/minecraft/core/block/material/Material;)Z"),require=1)
 private boolean lb$sourceLava(World world,AABBdc box,Material material){
  return world.isAABBInMaterial(box,LegacyBnbBoat.is(this)?Materials.LAVA:material);
 }
 @Redirect(method="tick()V",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;spawnParticle(Ljava/lang/String;DDDDDDIZ)V"),require=2)
 private void lb$sourceParticle(World world,String name,double x,double y,double z,double vx,double vy,double vz,int dim,boolean force){
  if(LegacyBnbBoat.is(this)){
   if(world.rand.nextInt(16)>0)return;
   name=world.rand.nextBoolean()?"flame":"lava";
  }
  world.spawnParticle(name,x,y,z,vx,vy,vz,dim,force);
 }
 @Inject(method="hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceDamage(Entity attacker,int damage,DamageType type,CallbackInfoReturnable<Boolean> ci){
  EntityBoat boat=(EntityBoat)(Object)this;
  if(!LegacyBnbBoat.is(boat))return;
  var source=LegacyBnbBoat.item();if(source==null)return;


  if(boat.world.isClientSide||boat.removed){ci.setReturnValue(true);return;}
  if(type==DamageType.FIRE){ci.setReturnValue(false);return;}
  boat.boatRockDirection=-boat.boatRockDirection;boat.boatTimeSinceHit=10;boat.boatCurrentDamage+=damage*10;boat.hurtMarked=true;
  if(boat.boatCurrentDamage>100){
   boat.dropItem(new ItemStack(source,1,0),0f);
   if(flag!=null)boat.dropItem(flag.copy(),0f);
   boat.remove();
  }
  ci.setReturnValue(true);
 }
}
