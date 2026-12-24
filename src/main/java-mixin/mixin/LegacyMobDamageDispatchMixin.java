package com.legacybridge.mixin;
import com.legacybridge.LegacyMobDamageDispatch;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.util.helper.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Mob.class,remap=false)
public abstract class LegacyMobDamageDispatchMixin {
    @Inject(method="hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$originalDamage(Entity source,int amount,DamageType type,CallbackInfoReturnable<Boolean> cir){
        Boolean result=LegacyMobDamageDispatch.dispatch((Mob)(Object)this,source,amount,type);
        if(result!=null)cir.setReturnValue(result);
    }
}
