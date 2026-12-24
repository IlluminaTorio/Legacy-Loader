package com.legacybridge.mixin;

import com.legacybridge.LegacySoundAssets;
import net.minecraft.core.sound.SoundTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

                                                                          
                                                                            
                                                                             
@Mixin(value=SoundTypes.class, remap=false)
public abstract class LegacyNativeSoundTypesMixin {
    @Inject(method="registerSounds()V", at=@At("TAIL"), require=1)
    private static void lb$registerLegacyEvents(CallbackInfo ci) {
        LegacySoundAssets.registerNativeEvents();
    }

                                                                             
                                                                             
    @ModifyVariable(method="getSoundId(Ljava/lang/String;)I", at=@At("HEAD"), argsOnly=true, require=1)
    private static String lb$actualLegacySound(String key) {
        return LegacySoundAssets.nativeKey(key);
    }
}
