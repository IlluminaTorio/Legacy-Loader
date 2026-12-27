package com.legacybridge.mixin;

import com.legacybridge.client.LegacyEmiSearch;
import java.util.Locale;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="dev.emi.emi.search.ModQuery",remap=false)
public abstract class LegacyEmiUnbakedModQueryMixin {
    @Shadow @Final private String name;
    @Inject(method="matchesUnbaked(Ldev/emi/emi/api/stack/EmiStack;)Z",at=@At("RETURN"),cancellable=true,require=0,remap=false)
    private void lb$legacyNamespace(@Coerce Object stack,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValueZ())return;
        String owner=LegacyEmiSearch.owner(stack);
        if(owner!=null&&owner.toLowerCase(Locale.ROOT).contains(name))cir.setReturnValue(true);
    }
}
