package com.legacybridge.bridge;

import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryBlastFurnace;
import net.minecraft.core.item.ItemStack;

public final class LegacyEarlyBlastRecipeCompat {
    private LegacyEarlyBlastRecipeCompat(){}
    public static RecipeSymbol singleInput(RecipeEntryBlastFurnace entry){
        if(entry==null)return null;
        RecipeSymbol[] symbols=entry.getInput();
        return symbols!=null&&symbols.length==1&&symbols[0]!=null&&symbols[0].getAmount()==1?symbols[0]:null;
    }
    public static boolean matchesSingle(RecipeEntryBlastFurnace entry,ItemStack stack){
        RecipeSymbol symbol=singleInput(entry);
        return symbol!=null&&symbol.matches(stack);
    }
}
