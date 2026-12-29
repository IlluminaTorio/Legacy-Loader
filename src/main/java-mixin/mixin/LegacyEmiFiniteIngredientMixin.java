package com.legacybridge.mixin;

import com.legacybridge.client.LegacyEmiFiniteIngredient;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets="dev.emi.emi.recipe.EmiShapedRecipe",remap=false)
public abstract class LegacyEmiFiniteIngredientMixin {
    @Inject(method="resolveSymbol(Lnet/minecraft/core/data/registry/recipe/RecipeSymbol;)Ldev/emi/emi/api/stack/EmiIngredient;",at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private static void lb$finite(RecipeSymbol source,CallbackInfoReturnable<Object> cir){
        Object result=LegacyEmiFiniteIngredient.resolve(source);if(result!=null)cir.setReturnValue(result);
    }
}
