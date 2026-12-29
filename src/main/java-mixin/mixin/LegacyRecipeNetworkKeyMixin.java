package com.legacybridge.mixin;

import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;





@Mixin(RecipeRegistry.class)
public abstract class LegacyRecipeNetworkKeyMixin {
    @Inject(method="deconstructKey",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$preserveLegacyOwner(String key, CallbackInfoReturnable<String[]> ci) {
        if (key == null) return;
        int colon=key.indexOf(':'), slash=key.indexOf('/',colon+1);
        if(colon<=0 || slash<=colon+1 || slash+1>=key.length())return;
        String local=key.substring(slash+1);
        if(!local.matches("[a-z0-9_.-]+:(workbench|furnace|blast_furnace|trommel)/[a-z0-9_./-]+"))return;
        ci.setReturnValue(new String[]{key.substring(0,colon),key.substring(colon+1,slash),local});
    }
}
