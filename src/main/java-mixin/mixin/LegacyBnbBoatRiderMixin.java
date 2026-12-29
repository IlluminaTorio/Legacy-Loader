package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyBnbBoat;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=Entity.class,remap=false)public abstract class LegacyBnbBoatRiderMixin{
 @Inject(method="isInLava()Z",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceRiderLava(CallbackInfoReturnable<Boolean> ci){if(LegacyBnbBoat.rider((Entity)(Object)this))ci.setReturnValue(false);}
 @Inject(method="lavaHurt()V",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceRiderLavaHurt(CallbackInfo ci){if(LegacyBnbBoat.rider((Entity)(Object)this))ci.cancel();}
 @Inject(method="fireHurt(Lnet/minecraft/core/block/Block;)V",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceRiderFire(Block<?> source,CallbackInfo ci){if(LegacyBnbBoat.rider((Entity)(Object)this))ci.cancel();}
 @Inject(method="burn(ILnet/minecraft/core/block/Block;)V",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceRiderBurn(int damage,Block<?> source,CallbackInfo ci){if(LegacyBnbBoat.rider((Entity)(Object)this))ci.cancel();}
 @Inject(method="baseTick()V",at=@At("HEAD"),require=1)
 private void lb$sourceRiderExtinguish(CallbackInfo ci){var e=(Entity)(Object)this;if(LegacyBnbBoat.rider(e))e.remainingFireTicks=0;}
 @Inject(method="moveExitingEntity(Lnet/minecraft/core/entity/Entity;)V",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceExit(Entity rider,CallbackInfo ci){var boat=(Entity)(Object)this;if(!LegacyBnbBoat.is(boat))return;
  rider.setPos(boat.x,boat.y+2.5,boat.z);rider.xd=boat.xd;rider.yd=boat.yd;rider.zd=boat.zd;ci.cancel();}
}
