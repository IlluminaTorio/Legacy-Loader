package com.legacybridge.mixin;
import com.legacybridge.LegacyPlayerBases;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Entity.class,remap=false)
public abstract class LegacyPlayerAPIEntityMixin {
    @Inject(method="isInWater",at=@At("RETURN"),cancellable=true)
    private void legacy$water(CallbackInfoReturnable<Boolean> cir){
        if((Object)this instanceof Player p)cir.setReturnValue(LegacyPlayerBases.inWater(p,cir.getReturnValue()));
    }
    @Inject(method="distanceToSqr(DDD)D",at=@At("RETURN"),cancellable=true)
    private void legacy$distance(double x,double y,double z,CallbackInfoReturnable<Double> cir){
        if((Object)this instanceof Player p)cir.setReturnValue(LegacyPlayerBases.distance(p,x,y,z,cir.getReturnValue()));
    }
}
