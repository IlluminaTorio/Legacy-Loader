package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyDoggyTalentsCompat;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.util.helper.DamageType;
import net.minecraft.core.world.IVehicle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

                                                                      
@Mixin(MobWolf.class)
public abstract class DoggyTalentsWolfMixin implements IVehicle {
    @org.spongepowered.asm.mixin.Unique private MobWolf doggy$self(){return (MobWolf)(Object)this;}

    @Inject(method="interact",at=@At("HEAD"),cancellable=true)
    private void doggy$interact(Player player,CallbackInfoReturnable<Boolean> ci){
        Boolean handled=LegacyDoggyTalentsCompat.interact(doggy$self(),player);
        if(handled==null)handled=com.legacybridge.bridge.LegacyWolfFoodCompat.interact(doggy$self(),player);
        if(handled!=null)ci.setReturnValue(handled);
    }
    @Inject(method="getMaxHealth",at=@At("HEAD"),cancellable=true)
    private void doggy$health(CallbackInfoReturnable<Integer> ci){
        if(LegacyDoggyTalentsCompat.active(doggy$self()))ci.setReturnValue(LegacyDoggyTalentsCompat.maximum(doggy$self()));
    }
    @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
    private void doggy$save(CompoundTag tag,CallbackInfo ci){LegacyDoggyTalentsCompat.save(doggy$self(),tag);}
    @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
    private void doggy$load(CompoundTag tag,CallbackInfo ci){LegacyDoggyTalentsCompat.load(doggy$self(),tag);}
    @Inject(method="tick",at=@At("TAIL"))
    private void doggy$tick(CallbackInfo ci){LegacyDoggyTalentsCompat.onTick(doggy$self());}
    @Inject(method="setPathToOwnerOrTeleport",at=@At("HEAD"),cancellable=true)
    private void doggy$freeRoam(Entity owner,float distance,CallbackInfo ci){
        MobWolf wolf=doggy$self();
        if(LegacyDoggyTalentsCompat.active(wolf)&&LegacyDoggyTalentsCompat.state(wolf).freeRoam)ci.cancel();
    }
    @Inject(method="updateAI",at=@At("HEAD"),cancellable=true)
    private void doggy$rideAI(CallbackInfo ci){
        MobWolf wolf=doggy$self();
        if(LegacyDoggyTalentsCompat.active(wolf)&&wolf.getPassenger() instanceof Player){
            wolf.setTarget(null);wolf.setPathToEntity(null);ci.cancel();
        }
    }
    @Inject(method="attackEntity",at=@At("HEAD"),cancellable=true)
    private void doggy$noInjuredAttack(Entity target,float distance,CallbackInfo ci){
        if(!LegacyDoggyTalentsCompat.canAttack(doggy$self()))ci.cancel();
    }
    @Redirect(method="attackEntity",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/Entity;hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z"))
    private boolean doggy$bite(Entity target,Entity source,int amount,DamageType type){
        return LegacyDoggyTalentsCompat.bite(doggy$self(),target,amount,type);
    }
    @ModifyArgs(method="damageEntity",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/animal/MobAnimal;damageEntity(ILnet/minecraft/core/util/helper/DamageType;)V"))
    private void doggy$damage(Args args){
        args.set(0,LegacyDoggyTalentsCompat.damage(doggy$self(),args.get(0),args.get(1)));
    }
    @ModifyConstant(method="attackEntity",constant=@Constant(doubleValue=0.5D))
    private double doggy$dash(double value){return LegacyDoggyTalentsCompat.leap(doggy$self(),value);}
    @Inject(method="getLivingSound",at=@At("HEAD"),cancellable=true)
    private void doggy$warn(CallbackInfoReturnable<String> ci){
        if(LegacyDoggyTalentsCompat.warnsOfCreeper(doggy$self()))ci.setReturnValue("mob.wolf.growl");
    }
    @Inject(method="getEntityTexture",at=@At("RETURN"),cancellable=true)
    private void doggy$texture(CallbackInfoReturnable<String> ci){
        ci.setReturnValue(LegacyDoggyTalentsCompat.texture(doggy$self(),ci.getReturnValue()));
    }
}
