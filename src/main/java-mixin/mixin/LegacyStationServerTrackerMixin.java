package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyStationServerTracker;
import net.minecraft.core.entity.Entity;
import net.minecraft.server.entity.EntityTrackerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value=EntityTrackerImpl.class, remap=false)
public abstract class LegacyStationServerTrackerMixin {
    @Unique private LegacyStationServerTracker lb$stationTracker;
    @Inject(method="trackEntity(Lnet/minecraft/core/entity/Entity;)V",at=@At("RETURN"),require=1)
    private void lb$stationTracking(Entity entity,CallbackInfo ci){
        if(!LegacyStationServerTracker.enabled())return;
        if(lb$stationTracker==null)lb$stationTracker=LegacyStationServerTracker.bind((EntityTrackerImpl)(Object)this);
        lb$stationTracker.afterNativeTrack(entity);
    }
}
