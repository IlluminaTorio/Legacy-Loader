package com.legacybridge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.core.world.World;

@Mixin(value=World.class,remap=false)
public abstract class LegacyStationWorldInitMixin {
    @Inject(method="<init>(Lnet/minecraft/core/world/Dimension;Lnet/minecraft/core/world/save/LevelStorage;Lnet/minecraft/core/world/settings/WorldConfiguration;Lnet/minecraft/core/world/save/LevelData;Lnet/minecraft/core/world/save/DimensionData;)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/core/net/command/CommandManager;init()V",shift=At.Shift.AFTER,unsafe=true),require=1)
    private void lb$stationWorldInitBeforeGeneration(CallbackInfo ci){
        com.legacybridge.bridge.LegacyStationWorldInit.dispatch((World)(Object)this);
    }
}
