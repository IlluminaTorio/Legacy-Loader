package com.legacybridge.mixin;
import com.legacybridge.client.LegacyStationKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="net.minecraft.client.option.GameSettings",remap=false)
public abstract class LegacyStationKeyOptionsMixin {
 @Inject(method="init(Ljava/io/File;)V",at=@At("HEAD"),require=1)
 private static void lb$stationRegister(java.io.File directory,CallbackInfo ci){LegacyStationKeys.register();}
}
