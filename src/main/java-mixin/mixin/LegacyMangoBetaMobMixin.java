package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoBetaTweaksCompat;
import net.minecraft.core.entity.*;
import net.minecraft.core.util.helper.DamageType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=Mob.class,remap=false)public abstract class LegacyMangoBetaMobMixin {
 @Inject(method="canClimb()Z",at=@At("RETURN"),cancellable=true,require=1)
 private void ll$mangoGap(CallbackInfoReturnable<Boolean> ci){if(!ci.getReturnValue()&&LegacyMangoBetaTweaksCompat.ladder((Mob)(Object)this))ci.setReturnValue(true);}
 @Inject(method="hurt(Lnet/minecraft/core/entity/Entity;ILnet/minecraft/core/util/helper/DamageType;)Z",at=@At("RETURN"),require=1)
 private void ll$mangoWool(Entity e,int damage,DamageType t,CallbackInfoReturnable<Boolean> ci){if(ci.getReturnValue()&&damage>0)LegacyMangoBetaTweaksCompat.sheep((Mob)(Object)this,e);}
}
