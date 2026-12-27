package com.legacybridge.mixin;

import com.legacybridge.LegacyCreativeVisibility;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;



@Pseudo
@Mixin(targets="dev.emi.emi.registry.EmiStackList",remap=false)
public abstract class LegacyEmiTechnicalIndexMixin {
    @Shadow public static List<?> stacks;
    @Inject(method="reload()V",at=@At("TAIL"),require=0,remap=false)
    private static void lb$hideTechnicalReload(CallbackInfo ci){stacks.removeIf(LegacyCreativeVisibility::hiddenEmiStack);LegacyCreativeVisibility.appendVerifiedEmiVariants(stacks);}
    @Inject(method="bake()V",at=@At(value="INVOKE",target="Ljava/util/List;stream()Ljava/util/stream/Stream;",ordinal=0),require=0,remap=false)
    private static void lb$hideTechnicalBeforeIndex(CallbackInfo ci){stacks.removeIf(LegacyCreativeVisibility::hiddenEmiStack);}
}
