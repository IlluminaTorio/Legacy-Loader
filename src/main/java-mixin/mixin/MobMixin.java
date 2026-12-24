package com.legacybridge.mixin;

import net.minecraft.core.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                      
   
@Mixin(Mob.class)
public class MobMixin implements com.legacybridge.LegacyPainState.MobAccess,com.legacybridge.LegacyE22Compat.AttackAccess {
    @org.spongepowered.asm.mixin.injection.Inject(method="interact",at=@org.spongepowered.asm.mixin.injection.At("HEAD"),cancellable=true,require=1)
    private void lb$yatcInteract(net.minecraft.core.entity.player.Player p,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci){Boolean result=com.legacybridge.LegacyYatCCompat.interact((Mob)(Object)this,p);if(result!=null)ci.setReturnValue(result);}

        @org.spongepowered.asm.mixin.Shadow protected int entityAge;
        @org.spongepowered.asm.mixin.Shadow protected int lastDamage;
        @org.spongepowered.asm.mixin.Shadow protected void damageEntity(int amount,net.minecraft.core.util.helper.DamageType type){throw new AssertionError();}
        @Unique public boolean lb$e22Attack(net.minecraft.core.entity.Entity attacker,int damage,float power,boolean timeout){
            Mob target=(Mob)(Object)this;
            if(target.world.isClientSide)return false;
            entityAge=0;if(target.getHealth()<=0)return false;target.walkAnimSpeed=1.5f;
            boolean fresh=true;
            if(target.heartsFlashTime>target.heartsHalvesLife/2f||timeout){
                if(damage<=lastDamage)return false;damageEntity(damage-lastDamage,net.minecraft.core.util.helper.DamageType.COMBAT);lastDamage=damage;fresh=false;
            }else{
                lastDamage=damage;target.prevHealth=target.getHealth();target.prevBonusHealth=target.bonusHealth;target.heartsFlashTime=target.heartsHalvesLife;
                damageEntity(damage,net.minecraft.core.util.helper.DamageType.COMBAT);target.maxHurtTime=10;target.hurtTime=10;
            }
            target.attackedAtYaw=0;
            if(fresh){
                target.hurtMarked=true;
                if(attacker!=null){double dx=attacker.x-target.x,dz=attacker.z-target.z;while(dx*dx+dz*dz<1e-4){dx=(Math.random()-.5)*.02;dz=(Math.random()-.5)*.02;}target.attackedAtYaw=(float)Math.toDegrees(Math.atan2(dz,dx))-target.yRot;
                    if(power>0){double f=Math.hypot(dx,dz);target.xd=target.xd/2-dx/f*power;target.yd=Math.min(.4,target.yd/2+.4);target.zd=target.zd/2-dz/f*power;}}
                else target.attackedAtYaw=(int)(Math.random()*2)*180;
                target.world.sendTrackedEntityStatusUpdatePacket(target,(byte)2,target.attackedAtYaw);
            }
            if(target.getHealth()<=0){if(fresh)target.playDeathSound();target.onDeath(attacker);}else if(fresh)target.playHurtSound();
            return true;
        }

        @Unique public int dazed,slime;
        @Unique public boolean isUsingParachute;
        @Inject(method="onLivingUpdate",at=@At("HEAD"),require=1)
        private void lb$e22Motion(CallbackInfo ci){
            if(!com.legacybridge.LegacyE22Compat.active())return;Mob m=(Mob)(Object)this;
            if(dazed>0){double factor=200d/(200-dazed+.01);m.xd/=factor;m.zd/=factor;--dazed;}
            if(slime>0){m.xd/=2;m.zd/=2;--slime;}
            if(isUsingParachute){m.yd=Math.max(m.yd,-.3);m.fallDistance=4f;
              if(m.onGround){isUsingParachute=false;
               var owner=com.legacybridge.BridgeRuntime.ownerOfClass("EI_ItemParachute");
               if(owner!=null)try{Class.forName("EI_ItemParachute",true,com.legacybridge.LegacyClassLoader.sharedOrNull()).getMethod("DropChute",Mob.class,boolean.class).invoke(null,m,false);}
               catch(ReflectiveOperationException e){com.legacybridge.Logger.warn("[E22] original DropChute failed: "+e);}
              }
            }
        }
                                                                         
                                                                             
        @Unique public int uID=-1,mobtype,team,orders,guardX=-1,guardY=-1,guardZ=-1,enhanced,guardEntID=-1,mountEntID=-1,kills,state,maxhealth,AIDelay,mineDelay,PFDelay,curBlockX,curBlockZ,noMoveTicks,nearbyMinerCount,noSeeTicks,pathfindDelay,swingTick;
        @Unique public float curBlockDmg,info,pathFollowDist=1.2f,plDist;
        @Unique public boolean mining,forcejump,canSwitchTarget,noTick,swingArm;
        @Unique public String info2;
        @Unique public net.minecraft.core.entity.Entity guardEnt,attackingEnt;
        @Unique private boolean lb$entInit;
        @Inject(method="tick",at=@At("HEAD"))
        private void lb$entPre(CallbackInfo ci){
            if(!((Object)this instanceof net.minecraft.core.entity.MobPathfinder m)||!com.legacybridge.LegacyEntApiCompat.active())return;
            if(!lb$entInit){lb$entInit=true;com.legacybridge.LegacyEntApiCompat.hook("Init",new Class<?>[]{net.minecraft.core.entity.MobPathfinder.class,net.minecraft.core.world.World.class},m,m.world);}
            if(pathfindDelay>0)pathfindDelay--;
            com.legacybridge.LegacyEntApiCompat.hook("onUpdate_pre",new Class<?>[]{net.minecraft.core.entity.MobPathfinder.class},m);
        }
        @Inject(method="tick",at=@At("TAIL"))
        private void lb$entPost(CallbackInfo ci){
            if((Object)this instanceof net.minecraft.core.entity.MobPathfinder m&&com.legacybridge.LegacyEntApiCompat.active())com.legacybridge.LegacyEntApiCompat.hook("onUpdate_post",new Class<?>[]{net.minecraft.core.entity.MobPathfinder.class},m);
        }
                                                                               
                                                                                
        @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
        private void lb$entSave(com.mojang.nbt.tags.CompoundTag tag,CallbackInfo ci){
            if(!((Object)this instanceof net.minecraft.core.entity.MobPathfinder m)||!com.legacybridge.LegacyEntApiCompat.active())return;
            tag.putShort("uID",(short)uID);tag.putShort("MobType",(short)mobtype);tag.putShort("Team",(short)team);
            tag.putShort("Orders",(short)orders);tag.putShort("guardX",(short)guardX);tag.putShort("guardY",(short)guardY);tag.putShort("guardZ",(short)guardZ);
            tag.putShort("enhanced",(short)enhanced);tag.putShort("guardEntID",(short)guardEntID);tag.putShort("mountEntID",(short)mountEntID);
            tag.putShort("mineDelay",(short)mineDelay);tag.putShort("kills",(short)kills);
            tag.putInt("LLPetMaxHealth",maxhealth);
            com.legacybridge.LegacyEntApiCompat.hook("Saved",new Class<?>[]{net.minecraft.core.entity.MobPathfinder.class,com.mojang.nbt.tags.CompoundTag.class},m,tag);
        }
        @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
        private void lb$entLoad(com.mojang.nbt.tags.CompoundTag tag,CallbackInfo ci){
            if(!((Object)this instanceof net.minecraft.core.entity.MobPathfinder m)||!com.legacybridge.LegacyEntApiCompat.active()||!tag.containsKey("Team"))return;
            uID=tag.getShort("uID");mobtype=tag.getShort("MobType");team=tag.getShort("Team");orders=tag.getShort("Orders");
            guardX=tag.getShort("guardX");guardY=tag.getShort("guardY");guardZ=tag.getShort("guardZ");
            enhanced=tag.getShort("enhanced");guardEntID=tag.getShort("guardEntID");mountEntID=tag.getShort("mountEntID");
            mineDelay=tag.getShort("mineDelay");kills=tag.getShort("kills");
            maxhealth=tag.containsKey("LLPetMaxHealth")?tag.getInteger("LLPetMaxHealth"):Math.max(m.getMaxHealth(),m.getHealth());
            lb$entInit=true;
            com.legacybridge.LegacyEntApiCompat.hook("Loaded",new Class<?>[]{net.minecraft.core.entity.MobPathfinder.class,com.mojang.nbt.tags.CompoundTag.class},m,tag);
        }
        @Unique public net.minecraft.src.PathEntity getPath(){return (Object)this instanceof net.minecraft.core.entity.MobPathfinder m?com.legacybridge.LegacyEntApiCompat.path(m):null;}
        @Unique public boolean tryPath(net.minecraft.core.entity.Entity target,float range){return tryPath(target,range,false);}
        @Unique public boolean tryPath(net.minecraft.core.entity.Entity target,float range,boolean pet){
            if(!((Object)this instanceof net.minecraft.core.entity.MobPathfinder m)||target==null||pathfindDelay>0||m.distanceTo(target)>range)return false;
            pathfindDelay=(int)range*2+m.tickCount%100;var path=m.world.getPathToEntity(m,target,range);m.setPathToEntity(path);return path!=null;
        }
        @Unique public boolean tryPathXYZ(int x,int y,int z,float range){
            if(!((Object)this instanceof net.minecraft.core.entity.MobPathfinder m)||pathfindDelay>0)return false;
            if(m.distanceToSqr(x,y,z)>range*range)return false;
            pathfindDelay=(int)range*2+m.tickCount%100;var path=m.world.getEntityPathToTilePos(m,new net.minecraft.core.world.pos.TilePos(x,y,z),range);m.setPathToEntity(path);return path!=null;
        }
        @Unique public float getXZDistanceToEntity(net.minecraft.core.entity.Entity target){Mob m=(Mob)(Object)this;return (float)Math.hypot(m.x-target.x,m.z-target.z);}
        @Unique public double pain;
        @Unique public int paindelay,hittime;
        @Unique private double lb$painPenalty=1;
        public double lb$pain(){return pain;}
        public int lb$hitTime(){return hittime;}
        public void lb$clearPain(){pain=0;paindelay=0;}
        @Inject(method="damageEntity",at=@At("TAIL"))
        private void lb$painDamage(int amount,net.minecraft.core.util.helper.DamageType type,CallbackInfo ci){
            if(com.legacybridge.LegacyPainState.active()){pain+=amount;paindelay=100;hittime=2;}
        }
        @Inject(method="heal",at=@At("TAIL"))
        private void lb$painHeal(int amount,CallbackInfo ci){
            if(com.legacybridge.LegacyPainState.active()&&((Mob)(Object)this).getHealth()>0){paindelay=0;pain=Math.max(0,pain-amount);}
        }
        @Inject(method="tick",at=@At("TAIL"))
        private void lb$painTick(CallbackInfo ci){
            if(!com.legacybridge.LegacyPainState.active())return;
            if(paindelay>0)paindelay--;if(hittime>0)hittime--;
            if(paindelay==0&&pain>0){pain=Math.max(0,pain-.1);if(pain<.01)pain=0;}
            lb$painPenalty=Math.max(.01,(80-pain)/80);
        }
        @Inject(method="hurt",at=@At("RETURN"))
        private void lb$adrenalineOnSuccessfulHit(net.minecraft.core.entity.Entity attacker,int amount,net.minecraft.core.util.helper.DamageType type,org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> ci){
            if(com.legacybridge.LegacyPainState.active()&&Boolean.TRUE.equals(ci.getReturnValue())&&attacker instanceof com.legacybridge.LegacyPainState.PlayerAccess a)
                a.lb$addAdrenaline(amount+(((Mob)(Object)this).getHealth()<=0?5:0));
        }
        @Inject(method="knockBack",at=@At("TAIL"))
        private void lb$painKnockback(net.minecraft.core.entity.Entity attacker,int amount,double dx,double dz,CallbackInfo ci){
            if(com.legacybridge.LegacyPainState.active()){Mob m=(Mob)(Object)this;m.xd/=lb$painPenalty;m.zd/=lb$painPenalty;}
        }
        @org.spongepowered.asm.mixin.injection.ModifyArgs(method="moveEntityWithHeading",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/Mob;move(DDD)V",ordinal=5),require=0)
        private void lb$painMotion(org.spongepowered.asm.mixin.injection.invoke.arg.Args args){
            if(com.legacybridge.LegacyPainState.active()){args.set(0,((Double)args.get(0))*lb$painPenalty);args.set(2,((Double)args.get(2))*lb$painPenalty);}
        }

        @org.spongepowered.asm.mixin.injection.ModifyConstant(method="moveEntityWithHeading",constant=@org.spongepowered.asm.mixin.injection.Constant(doubleValue=0.08),require=2)
        private double lb$lunarGravity(double g){
            Mob m=(Mob)(Object)this;
            return m instanceof net.minecraft.core.entity.player.Player&&com.legacybridge.LegacyMoonDimension.lunar(m)?0.021:g;
        }


                                                                              
                                                                         
                                                                             
                                                                       
                                                                          
                                                                            
                                                                              
                                                                            
                                                                      
                                                                          
                                                                               
        @Unique
        public float fKnockBack = 0.4F;

        @org.spongepowered.asm.mixin.injection.ModifyConstant(method="knockBack",
                constant=@org.spongepowered.asm.mixin.injection.Constant(floatValue=0.4F),require=1)
        private float lb$legacyKnockBackStrength(float stock){
            float requested=fKnockBack; fKnockBack=stock; return requested;
        }

                                                                          
                                                                          
                                                                     
                                                                         
                                                        
        @Unique
        public float prevLegYaw;
        @Unique
        public float legYaw;
        @Unique
        public float legSwing;

                                                                           
                                                                            
                                                                
        @Unique
        public String skinUrl;

                                                                         
        @Unique
        public void onEntityDeath() {
        }

                                                                      
        @Unique
        public void damageEntity(int damage) {
                                                                                    
                try {
                        Mob self = (Mob) (Object) this;
                        Object dt = Class.forName("net.minecraft.core.util.helper.DamageType")
                                        .getField("GENERIC").get(null);
                        self.getClass().getMethod("damageEntity", int.class,
                                        Class.forName("net.minecraft.core.util.helper.DamageType"))
                                        .invoke(self, damage, dt);
                } catch (Throwable ignored) {
                }
        }

                                                                             
        @Unique
        public net.minecraft.src.Vec3D getPosition(float partialTick) {
                Mob self = (Mob) (Object) this;
                try {
                        Object v = self.getClass().getMethod("getEyePosition").invoke(self);
                        if (v instanceof org.joml.Vector3dc) {
                                org.joml.Vector3dc vec = (org.joml.Vector3dc) v;
                                return new net.minecraft.src.Vec3D(vec.x(), vec.y(), vec.z());
                        }
                } catch (Throwable ignored) {
                }
                return new net.minecraft.src.Vec3D(self.x, self.y + self.getHeadHeight(), self.z);
        }

        @Inject(method="dropDeathItems",at=@At("HEAD"),cancellable=true,require=1)
        private void lb$legacyDeathItems(CallbackInfo ci){
                if(com.legacybridge.LegacyMobDrops.drop((Mob)(Object)this))ci.cancel();
        }

                                                               
        @Unique
        public void dropFewItems() {
        }

                                                                        
                                                                          
                                                                            
                                                                             
                                                                            
                                                                              
                                                                           
                                                                         
                                                                            
                                                                           
                                                                       
        @Inject(method = "tick", at = @At("HEAD"), require = 0)
        private void lb$syncPrevBodyHead(CallbackInfo ci) {
                Mob self = (Mob) (Object) this;
                if (self.getClass().getName().startsWith("net.minecraft.")) return;
                try {
                        self.yBodyRotO = self.yBodyRot;
                } catch (Throwable ignored) {
                }
        }

                                                                         
                                                                         
                                                                         
                                                                             
                                                                        
                                                                          
                     
        @Inject(method = "tick", at = @At("TAIL"))
        private void lb$legacyTick(CallbackInfo ci) {
                Mob self = (Mob) (Object) this;
                this.prevLegYaw = self.walkAnimSpeedO;
                this.legYaw = self.walkAnimSpeed;
                this.legSwing = self.walkAnimPos;
                com.legacybridge.bridge.LegacyEntityBridge.legacyMobTick(self);
        }
}
