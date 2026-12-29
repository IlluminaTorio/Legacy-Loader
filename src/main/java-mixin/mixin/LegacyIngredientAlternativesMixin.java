package com.legacybridge.mixin;

import com.legacybridge.LegacyIngredientAlternatives;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;
import java.util.List;

@Mixin(value=RecipeSymbol.class,remap=false)
public abstract class LegacyIngredientAlternativesMixin implements LegacyIngredientAlternatives.Carrier {


    @Shadow private List<ItemStack> override;
    @Shadow public abstract int getAmount();
    @Shadow public abstract char getSymbol();
    @Unique private boolean legacybridge$finiteAlternatives;

    @Override public List<ItemStack> legacybridge$rawAlternatives() {
        if(!legacybridge$finiteAlternatives || override==null)return null;
        List<ItemStack> detached=new ArrayList<>(override.size());
        for(ItemStack stack:override)detached.add(stack.copy());
        return detached;
    }
    @Override public void legacybridge$installAlternatives(List<ItemStack> choices) {
        override=new ArrayList<>(choices.size());
        for(ItemStack stack:choices)override.add(stack.copy());
        legacybridge$finiteAlternatives=true;
    }
    @Inject(method="resolve()Ljava/util/List;",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$resolveFinite(CallbackInfoReturnable<List<ItemStack>> cir) {
        if(legacybridge$finiteAlternatives)cir.setReturnValue(LegacyIngredientAlternatives.scaled(override,getAmount()));
    }
    @Inject(method="copy()Lnet/minecraft/core/data/registry/recipe/RecipeSymbol;",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$copyFinite(CallbackInfoReturnable<RecipeSymbol> cir) {
        if(legacybridge$finiteAlternatives)cir.setReturnValue(LegacyIngredientAlternatives.create(getSymbol(),override,getAmount()));
    }
}
