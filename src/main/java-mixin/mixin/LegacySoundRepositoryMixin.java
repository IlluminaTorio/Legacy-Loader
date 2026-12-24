package com.legacybridge.mixin;

import com.legacybridge.LegacySoundAssets;
import net.minecraft.client.sound.SoundRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

                                                                           
                                                                        
@Mixin(SoundRepository.class)
public class LegacySoundRepositoryMixin {
    @ModifyVariable(method="makeNamespaceFromKey",at=@At("HEAD"),argsOnly=true,require=1)
    private String lb$actualLegacySound(String key){return LegacySoundAssets.nativeKey(key);}
}
