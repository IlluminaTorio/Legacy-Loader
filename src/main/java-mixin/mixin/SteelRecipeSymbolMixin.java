package com.legacybridge.mixin;

import com.legacybridge.SteelUnifier;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Mixin(RecipeSymbol.class)
public abstract class SteelRecipeSymbolMixin {
    @Inject(method="resolve",at=@At("RETURN"),require=1)
    private void legacybridge$steelChoices(CallbackInfoReturnable<List<ItemStack>> cir){for(ItemStack s:cir.getReturnValue())SteelUnifier.normalize(s);}
    @Inject(method="matches",at=@At("HEAD"),require=1)
    private void legacybridge$steelInput(ItemStack input,CallbackInfoReturnable<Boolean> cir){SteelUnifier.normalize(input);}
}
