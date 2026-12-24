package com.legacybridge.mixin;

import com.legacybridge.SteelUnifier;
import net.minecraft.core.data.registry.recipe.RecipeGroup;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RecipeGroup.class)
public abstract class SteelRecipeGroupMixin {
    @Inject(method="register(Ljava/lang/String;Lnet/minecraft/core/data/registry/recipe/RecipeEntryBase;)V",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$steelConversion(String key,RecipeEntryBase<?,?,?> entry,CallbackInfo ci){
        if(SteelUnifier.redundantRecipe(entry)){com.legacybridge.Logger.info("[steel] ignored redundant conversion "+key);ci.cancel();}
    }
}
