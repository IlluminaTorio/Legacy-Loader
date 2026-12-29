package com.legacybridge;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;






public final class LegacyIngredientAlternatives {
    private LegacyIngredientAlternatives() {}
    public static final String WIRE_FIELD = "legacybridge:alternatives";
    public static final int MAX_CHOICES = 256;


    public interface Carrier {
        List<ItemStack> legacybridge$rawAlternatives();
        void legacybridge$installAlternatives(List<ItemStack> choices);
    }

    public static RecipeSymbol create(char symbol, List<ItemStack> choices) {
        return create(symbol,choices,1);
    }
    public static RecipeSymbol create(char symbol, List<ItemStack> choices, int amount) {
        if (choices==null || choices.isEmpty() || choices.size()>MAX_CHOICES || amount<1 || amount>32768)
            throw new IllegalArgumentException("Invalid finite source ingredient alternatives");
        List<ItemStack> frozen=new ArrayList<>(choices.size());
        for (ItemStack choice:choices) {
            if(!validChoice(choice,amount))throw new IllegalArgumentException("Invalid concrete source ingredient choice");


            frozen.add(choice.copy());
        }
        RecipeSymbol recipe=new RecipeSymbol(symbol,frozen.get(0).copy(),amount);
        ((Carrier)recipe).legacybridge$installAlternatives(frozen);
        return recipe;
    }
    public static boolean validChoice(ItemStack choice,int amount) {
        if(choice==null || choice.stackSize<1 || amount<1 || amount>32768 ||
            (long)choice.stackSize*amount>Integer.MAX_VALUE)return false;
        Item item=choice.getItem();
        return item!=null && item.id>=0 && item.id<Item.itemsList.length && Item.itemsList[item.id]==item
            && item.namespaceID!=null && Item.itemsMap.get(item.namespaceID)==item
            && choice.getMetadata()>=-1 && choice.getMetadata()<=65535;
    }
    public static boolean same(ItemStack a,ItemStack b) {
        return a!=null && b!=null && a.getItem()==b.getItem() && a.stackSize==b.stackSize
                && a.getMetadata()==b.getMetadata() && Objects.equals(a.getData(),b.getData());
    }
    public static List<ItemStack> rawChoices(RecipeSymbol symbol) {
        return symbol instanceof Carrier c ? c.legacybridge$rawAlternatives() : null;
    }
    public static List<ItemStack> scaled(List<ItemStack> raw,int amount) {
        List<ItemStack> result=new ArrayList<>(raw.size());
        for(ItemStack prototype:raw){
            ItemStack copy=prototype.copy();copy.stackSize=Math.multiplyExact(copy.stackSize,amount);result.add(copy);
        }
        return result;
    }
}
