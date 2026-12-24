package net.minecraft.src;

   
                                      
  
                                                                             
                                                                              
                                                                   
                                               
                                                                         
                                                                          
                                                                       
                                                                        
   
public class ShapedRecipes implements IRecipe {
        public int recipeWidth;
        public int recipeHeight;
        public ItemStack[] recipeItems;
        public ItemStack recipeOutput;

        public ShapedRecipes(int width, int height, ItemStack[] items, ItemStack output) {
                this.recipeWidth = width;
                this.recipeHeight = height;
                this.recipeItems = items == null ? new ItemStack[0] : items;
                this.recipeOutput = output;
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
                return recipeWidth * recipeHeight;
        }
}
