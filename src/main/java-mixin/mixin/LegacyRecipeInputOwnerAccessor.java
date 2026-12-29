package com.legacybridge.mixin;

import com.legacybridge.LegacyRecipeIngredientPatches;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value=RecipeEntryBase.class,remap=false)
public abstract class LegacyRecipeInputOwnerAccessor implements LegacyRecipeIngredientPatches.InputOwner {
    @Shadow @Final @Mutable private Object input;
    @Override public void legacybridge$setInput(Object detachedInput){ input=detachedInput; }
}
