package com.legacybridge.mixin;

import com.legacybridge.LegacyCraftingChoices;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=RecipeRegistry.class,remap=false)
public abstract class LegacyCraftingChoiceMixin {
    @Inject(method="findMatchingCraftingRecipe",at=@At("RETURN"),cancellable=true,require=1)
    private void legacybridge$select(ContainerCrafting grid,CallbackInfoReturnable<RecipeEntryCrafting<?,?>> cir){
        var chosen=LegacyCraftingChoices.select((RecipeRegistry)(Object)this,grid,cir.getReturnValue());
        if(chosen!=cir.getReturnValue())cir.setReturnValue(chosen);
    }
}
