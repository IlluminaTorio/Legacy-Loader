package com.legacybridge.mixin;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.legacybridge.LegacyJsonRecipes;
import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(DataLoader.class)
public class LegacyJsonDataLoaderMixin {
    @Redirect(method = {"loadRecipesFromFile", "loadRecipesFromString"},
            at = @At(value = "INVOKE", target = "Lcom/google/gson/Gson;fromJson(Lcom/google/gson/JsonElement;Ljava/lang/Class;)Ljava/lang/Object;"),
            require = 2)
    private static Object legacybridge$decodeLegacyRecipe(Gson gson, JsonElement json, Class<?> type) {
        return LegacyJsonRecipes.deserialize(gson, json, type);
    }

    @Redirect(method = {"loadRecipesFromFile", "loadRecipesFromString"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/data/registry/recipe/RecipeRegistry;addCustomRecipe(Ljava/lang/String;Lnet/minecraft/core/data/registry/recipe/RecipeEntryBase;)V"),
            require = 2)
    private static void legacybridge$skipUnresolvedRecipe(RecipeRegistry registry, String key, RecipeEntryBase<?, ?, ?> recipe) {
        LegacyJsonRecipes.register(registry, key, recipe);
    }
}
