package com.legacybridge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="net.minecraft.core.block.Blocks",remap=false)
public abstract class LegacyStationBlockItemsMixin {
    @Inject(method="init()V",at=@At("TAIL"),require=1)
    private static void lb$stationBlockItemCompletion(CallbackInfo ci){
        com.legacybridge.bridge.LegacyNyaFluidPairs.completeNative();
        com.legacybridge.bridge.LegacyNyaFluidVisuals.prepare();
        com.legacybridge.bridge.LegacyStationContent.completeNativeStates();
        com.legacybridge.bridge.LegacyStationBlockItems.complete();
    }
}
