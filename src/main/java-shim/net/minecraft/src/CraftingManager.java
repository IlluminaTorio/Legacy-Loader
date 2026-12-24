package net.minecraft.src;

import java.util.ArrayList;
import java.util.List;

   
                                                                              
                                                                              
   
public class CraftingManager {
        private static final CraftingManager INSTANCE = new CraftingManager();
        public final List<Object> recipes = new ArrayList<Object>();

        public static CraftingManager getInstance() {
                return INSTANCE;
        }

        private static ClassLoader cl() {
                ClassLoader cl = Thread.currentThread().getContextClassLoader();
                return cl != null ? cl : CraftingManager.class.getClassLoader();
        }

        public void addRecipe(ItemStack result, Object... parts) {
                recipes.add(new Object[]{result, parts});
                com.legacybridge.BridgeRuntime.shimAddRecipe(cl(), result, parts);
        }

        public void addRecipe(net.minecraft.core.item.ItemStack result, Object... parts) {
                if (result == null) return;
                addRecipe(net.minecraft.src.ItemStack.of(result), parts);
        }

        public void addShapelessRecipe(ItemStack result, Object... parts) {
                recipes.add(new Object[]{result, parts});
                com.legacybridge.BridgeRuntime.shimAddShapelessRecipe(cl(), result, parts);
        }

        public void addShapelessRecipe(net.minecraft.core.item.ItemStack result, Object... parts) {
                if (result == null) return;
                addShapelessRecipe(net.minecraft.src.ItemStack.of(result), parts);
        }

                                     

                                                                                   
        public net.minecraft.src.ItemStack findMatchingRecipe(net.minecraft.src.InventoryCrafting inventory) {
                if(inventory==null)return null;
                try {
                        var grid=new net.minecraft.core.player.inventory.container.ContainerCrafting(null,inventory.getWidth(),inventory.getHeight());
                        var field=grid.getClass().getDeclaredField("items");field.setAccessible(true);
                        var items=(net.minecraft.core.item.ItemStack[])field.get(grid);
                        for(int i=0;i<items.length;i++){
                                ItemStack stack=inventory.getStackInSlot(i);
                                if(stack!=null){
                                  Object block=null;
                                  if(stack.itemID>=0&&stack.itemID<256) {
                                    block=com.legacybridge.LegacyIdMap.blockHandleById(stack.itemID);
                                    if(block==null)block=com.legacybridge.VanillaBlocks.byLegacyId(stack.itemID);
                                  }
                                  if(block instanceof net.minecraft.core.block.Block) {
                                    items[i]=new net.minecraft.core.item.ItemStack((net.minecraft.core.block.Block<?>)block,stack.stackSize,stack.itemDamage);
                                  } else items[i]=stack.toCore();
                                  if(items[i]==null)return null;
                                }
                        }
                        var result=net.minecraft.core.data.registry.Registries.RECIPES.findMatchingRecipe(grid);
                        return result==null?null:ItemStack.of(result);
                }catch(ReflectiveOperationException e){throw new IllegalStateException("Legacy crafting grid",e);}
        }

                                                                         
                                                                           
                                                       
        public java.util.List<Object> getRecipeList() {
                return com.legacybridge.BridgeRuntime.buildLegacyRecipeList();
        }

}
