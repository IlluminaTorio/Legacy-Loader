package net.minecraft.src;

   
                                         
  
                                                                          
                                                                 
                                                  
   
public class ShapelessRecipes implements IRecipe {
        public ItemStack recipeOutput;
        public java.util.List<Object> recipeItems;

        public ShapelessRecipes(ItemStack output, java.util.List<Object> items) {
                this.recipeOutput = output;
                this.recipeItems = items == null ? new java.util.ArrayList<Object>(0) : items;
        }

        public ItemStack getRecipeOutput() {
                return recipeOutput;
        }

        public boolean matches(InventoryCrafting inventory) {
                return false;                                                        
        }

        public ItemStack getCraftingResult(InventoryCrafting inventory) {
                return recipeOutput;
        }

        public int getRecipeSize() {
                return recipeItems == null ? 0 : recipeItems.size();
        }
}
