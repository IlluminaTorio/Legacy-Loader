package com.legacybridge.mixin;

import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

                                                                                                  
@Mixin(Block.class)
public abstract class LegacyBlockNameMixin {
    @Inject(method="getLanguageKey(I)Ljava/lang/String;", at=@At("HEAD"), cancellable=true, require=1)
    private void legacybridge$metadataName(int meta, CallbackInfoReturnable<String> result) {
        String key = LegacyContentRegistry.blockNameKey(this, meta);
        if (key != null) result.setReturnValue(key);
    }
}
