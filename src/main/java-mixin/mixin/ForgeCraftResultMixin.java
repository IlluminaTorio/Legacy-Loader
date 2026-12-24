package com.legacybridge.mixin;

import forge.ForgeHooks;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import net.minecraft.core.player.inventory.slot.SlotResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = SlotResult.class, remap = false)
public abstract class ForgeCraftResultMixin {
    @Shadow private Player thePlayer;

    @Redirect(method = "onTake", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/data/registry/recipe/RecipeRegistry;onCraftResult(Lnet/minecraft/core/player/inventory/container/ContainerCrafting;)[Lnet/minecraft/core/item/ItemStack;"), require = 1)
    private ItemStack[] legacybridge$dispatchCraft(RecipeRegistry registry, ContainerCrafting grid, ItemStack result) {
        RecipeEntryCrafting<?, ?> recipe = registry.findMatchingCraftingRecipe(grid);
        if (recipe == null) return null;
        com.legacybridge.LegacyModCrafting.taken(thePlayer,net.minecraft.src.ItemStack.of(result));
        if (!ForgeHooks.hasCraftingHandlers(thePlayer)) return recipe.onCraftResult(grid);
        ForgeHooks.onTakeNativeCraft(thePlayer, result, grid);
        return recipe.onCraftResult(grid);
    }
}
