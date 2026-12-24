package net.minecraft.src;

   
                                                                
                                                               
   
public interface IRecipe {
                                            
        ItemStack getRecipeOutput();

                                                        
        boolean matches(InventoryCrafting inventory);

                                                  
        ItemStack getCraftingResult(InventoryCrafting inventory);

                                       
        int getRecipeSize();
}
