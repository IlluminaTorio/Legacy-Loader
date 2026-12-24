package com.legacybridge.mixin;

import com.legacybridge.LegacyAlchemyArmorCompat;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Mob.class, remap=false)
public abstract class LegacyAlchemyMovementMixin {
    @Inject(method="moveEntityWithHeading", at=@At("HEAD"), cancellable=true, require=1)
    private void lb$alchemyClimb(float strafe, float forward, CallbackInfo ci) {
        if ((Object)this instanceof Player p && LegacyAlchemyArmorCompat.climb(p)) ci.cancel();
    }

                                                                        
                                                                      
    @ModifyConstant(method="moveEntityWithHeading", constant={
        @Constant(doubleValue=0.8D, ordinal=0), @Constant(doubleValue=0.8D, ordinal=2)
    }, require=2)
    private double lb$alchemyWaterDrag(double oldValue) {
        return (Object)this instanceof Player p ? LegacyAlchemyArmorCompat.waterDrag(p, oldValue) : oldValue;
    }
}
