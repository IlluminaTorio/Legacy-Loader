package net.minecraft.src;

import java.util.ArrayList;
import java.util.List;





public class CraftingManager {
        private static final CraftingManager INSTANCE = new CraftingManager();
        public final List<Object> recipes = forge.oredict.OreRecipe.liveList(new ArrayList<Object>(),null);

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
                                  items[i]=stack.toCore();
                                  if(items[i]==null)return null;
                                }
                        }
                        var result=net.minecraft.core.data.registry.Registries.RECIPES.findMatchingRecipe(grid);
                        return result==null?null:ItemStack.of(result);
                }catch(ReflectiveOperationException e){throw new IllegalStateException("Legacy crafting grid",e);}
        }




        public java.util.List<Object> getRecipeList() {
                var owner=com.legacybridge.BridgeRuntime.owner(null);
                var view=com.legacybridge.BridgeRuntime.buildLegacyRecipeList();
                if(owner!=null && owner.future!=null)
                        return forge.oredict.OreRecipe.liveList(view,owner);
                return view;
        }

}
