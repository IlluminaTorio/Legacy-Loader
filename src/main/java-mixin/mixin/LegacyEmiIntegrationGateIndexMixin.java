package com.legacybridge.mixin;

import com.legacybridge.client.LegacyEmiAdapter;
import java.util.List;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="dev.emi.emi.registry.EmiRecipes$Manager",remap=false)
public abstract class LegacyEmiIntegrationGateIndexMixin {
    @Inject(method="getRecipesByInput(Ldev/emi/emi/api/stack/EmiStack;)Ljava/util/List;",at=@At("RETURN"),cancellable=true,require=0,remap=false)
    private void lb$sourceGateInput(@Coerce Object stack,CallbackInfoReturnable<List<?>> cir){
        var filtered=LegacyEmiAdapter.filterStationIntegrationGateIndex(stack,cir.getReturnValue(),true);if(filtered!=null)cir.setReturnValue(filtered);
    }
    @Inject(method="getRecipesByOutput(Ldev/emi/emi/api/stack/EmiStack;)Ljava/util/List;",at=@At("RETURN"),cancellable=true,require=0,remap=false)
    private void lb$sourceGateOutput(@Coerce Object stack,CallbackInfoReturnable<List<?>> cir){
        var filtered=LegacyEmiAdapter.filterStationIntegrationGateIndex(stack,cir.getReturnValue(),false);if(filtered!=null)cir.setReturnValue(filtered);
    }
}
