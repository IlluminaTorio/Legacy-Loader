package com.legacybridge.mixin;

import com.legacybridge.SteelUnifier;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RecipeEntryBase.class)
public abstract class SteelRecipeOutputMixin {
    @Inject(method="getOutput",at=@At("RETURN"),require=1)
    private void legacybridge$steelOutput(CallbackInfoReturnable<Object> cir){SteelUnifier.normalizeTree(cir.getReturnValue());}
}
