package com.legacybridge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.minecraft.core.entity.EntityDispatcher",remap=false)
public abstract class LegacyStationEntityRegisterMixin {
    @Inject(method="init()V",at=@At("TAIL"),require=1)
    private static void lb$stationNamedEntities(CallbackInfo ci){
        com.legacybridge.bridge.LegacyStationEntities.dispatch();
    }
}
