package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyNyaFluidPairs;
import net.minecraft.core.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Mob.class,remap=false)
public abstract class LegacySourceFluidDragMixin {
    @Unique private double ll$sourceDrag=.8;
    @Inject(method="moveEntityWithHeading",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/Mob;move(DDD)V",ordinal=1),require=1)
    private void ll$gather(float strafe,float forward,CallbackInfo ci){ll$sourceDrag=LegacyNyaFluidPairs.movement((Mob)(Object)this,.8);}
    @Inject(method="moveEntityWithHeading",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/Mob;move(DDD)V",ordinal=1,shift=At.Shift.AFTER),require=1)
    private void ll$drag(float strafe,float forward,CallbackInfo ci){
        if(ll$sourceDrag==.8)return;Mob mob=(Mob)(Object)this;double ratio=ll$sourceDrag/.8;
        mob.xd*=ratio;mob.yd*=ratio;mob.zd*=ratio;
    }
}
