package com.legacybridge.mixin;
import com.legacybridge.LegacyRealisticTime;
import net.minecraft.core.world.World;
import net.minecraft.core.world.type.overworld.WorldTypeOverworld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=WorldTypeOverworld.class,remap=false)
public abstract class LegacyRealisticTimeMixin {
    @Inject(method="getCelestialAngle",at=@At("HEAD"),cancellable=true,require=1)
    private void legacy$realtime(World w,long tick,float pt,CallbackInfoReturnable<Float> cir){
        Float value=LegacyRealisticTime.angle(w,tick,pt);
        if(value!=null)cir.setReturnValue(value);
    }
}
