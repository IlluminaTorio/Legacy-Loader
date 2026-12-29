package com.legacybridge.client;

import com.legacybridge.LegacyIngredientAlternatives;
import com.legacybridge.Logger;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class LegacyEmiFiniteIngredient {
    private LegacyEmiFiniteIngredient(){}
    private static volatile boolean warned;
    private static Method wildcard,list;
    public static Object resolve(RecipeSymbol symbol) {
        if(symbol==null||LegacyIngredientAlternatives.rawChoices(symbol)==null)return null;
        try{
            if(wildcard==null||list==null){
                ClassLoader cl=LegacyEmiFiniteIngredient.class.getClassLoader();
                wildcard=Class.forName("com.rewindmc.retroemi.RetroEMI",false,cl).getMethod("wildcardIngredient",ItemStack.class);
                list=Class.forName("dev.emi.emi.api.stack.EmiIngredient",false,cl).getMethod("of",List.class);
            }
            List<Object> alternatives=new ArrayList<>();
            for(ItemStack item:symbol.resolve())alternatives.add(wildcard.invoke(null,item));
            return alternatives.size()==1?alternatives.get(0):list.invoke(null,alternatives);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            if(!warned){warned=true;Logger.warn("[recipe-alternatives] bEMI native finite ingredient bridge unavailable: "+failure);}
            return null;
        }
    }
}
