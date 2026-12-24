package com.legacybridge;

import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.*;
import net.minecraft.core.util.collection.NamespaceID;

                                                                     
                                                                        
                                                                           
                                                                               
public final class LegacyBucketRecipeSymbol extends RecipeSymbol {
    private final NamespaceID state;
    public LegacyBucketRecipeSymbol(char symbol,NamespaceID state){
        super(symbol,ItemBucket.createRecipeInput(Items.BUCKET_IRON,state));
        this.state=state;
    }
    @Override public boolean matches(ItemStack stack){
        return stack!=null&&stack.getItem()==Items.BUCKET_IRON&&state.equals(ItemBucket.getState(stack));
    }
    @Override public RecipeSymbol copy(){return new LegacyBucketRecipeSymbol(getSymbol(),state);}
}
