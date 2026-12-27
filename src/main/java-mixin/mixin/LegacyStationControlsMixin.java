package com.legacybridge.mixin;
import com.legacybridge.client.LegacyStationKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="net.minecraft.client.gui.options.data.OptionsPages",remap=false)
public abstract class LegacyStationControlsMixin {
 @Inject(method="init()V",at=@At("RETURN"),require=1)
 private static void lb$stationControls(CallbackInfo ci){LegacyStationKeys.addControls();}
}
