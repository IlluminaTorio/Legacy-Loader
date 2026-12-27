package net.minecraft.src;

import java.util.LinkedHashMap;
import java.util.Map;














public class FurnaceRecipes {
	private static final FurnaceRecipes INSTANCE = new FurnaceRecipes();
	public final Map<Integer, net.minecraft.core.item.ItemStack> smeltingList =
		new LinkedHashMap<Integer, net.minecraft.core.item.ItemStack>();

        private final Map<Long, net.minecraft.src.ItemStack> damageSmeltingList = new LinkedHashMap<>();

        public void addSmelting(int input,int damage,ItemStack output) {
                addSmeltingWithDamage(input,damage,output);
        }

        public void addSmeltingWithDamage(int input, int damage, ItemStack output) {
                if (output == null) return;
                damageSmeltingList.put(((long) input << 32) | (damage & 0xFFFFFFFFL), output.copy());
                com.legacybridge.BridgeRuntime.shimAddSmeltingWithDamage(FurnaceRecipes.class.getClassLoader(), input, damage, output);
        }

	public static FurnaceRecipes smelting() {
		return INSTANCE;
	}



	public void addSmelting(int input, ItemStack output) {
		if (output == null) return;
		net.minecraft.core.item.ItemStack nativeOutput = output.toCore();
		if (nativeOutput == null) return;
		smeltingList.put(input, nativeOutput.copy());
		try {
			com.legacybridge.BridgeRuntime.shimAddSmelting(
					FurnaceRecipes.class.getClassLoader(), input, output);
		} catch (Throwable ignored) {
		}
	}

        public net.minecraft.src.ItemStack getSmeltingResult(ItemStack input) {
                if (input == null) return null;




                net.minecraft.core.item.ItemStack physical=input.toCore();
                if(physical!=null&&physical.getItem()!=null){
                        net.minecraft.core.item.ItemStack result=null;
                        var registry=net.minecraft.core.data.registry.Registries.RECIPES;
                        if(registry!=null)for(var recipe:registry.getAllFurnaceRecipes()){
                                if(recipe!=null&&recipe.matches(physical))result=recipe.getOutput();
                        }
                        if(result!=null)return ItemStack.of(result.copy());



                        var actual=physical.getItem();
                        int key=com.legacybridge.VanillaItems.legacyIdOf(actual);
                        if(actual instanceof net.minecraft.core.item.block.ItemBlock<?> block)
                                key=com.legacybridge.VanillaBlocks.legacyIdOf(block.getBlock());


                        if(actual instanceof Item legacy&&!legacy.vanillaStatic)key=legacy.legacyId;
                        else if(com.legacybridge.LegacyContentRegistry.ownerOfItem(actual)!=null){
                                key=com.legacybridge.LegacyIdMap.legacyItemId(actual);
                                if(key<0&&actual instanceof net.minecraft.core.item.block.ItemBlock<?> block)
                                        key=com.legacybridge.LegacyIdMap.legacyBlockId(block.getBlock());
                        }
                        if(key<=0||key!=input.itemID)return null;
                        var canonical=new ItemStack(key,1,input.getItemDamage()).toCore();
                        if(canonical==null||canonical.getItem()!=actual||canonical.getMetadata()!=physical.getMetadata()
                                ||!java.util.Objects.equals(canonical.getData(),physical.getData()))return null;
                }else if(input.originalRecipeItem()!=null||input.originalNamedBlock()!=null)return null;
                ItemStack exact = damageSmeltingList.get(((long) input.itemID << 32) | (input.getItemDamage() & 0xFFFFFFFFL));
                return exact == null ? getSmeltingResult(input.itemID) : exact.copy();
        }



	public void addSmelting(int input, net.minecraft.core.item.ItemStack output) {
		if (output == null) return;
		smeltingList.put(input, output.copy());
	}





        public net.minecraft.src.ItemStack getSmeltingResult(int legacyItemId) {
                net.minecraft.core.item.ItemStack local = smeltingList.get(legacyItemId);
                if (local != null) return net.minecraft.src.ItemStack.of(local.copy());
                Object out = com.legacybridge.BridgeRuntime.shimGetSmelting(legacyItemId);
                return out instanceof net.minecraft.src.ItemStack ? (net.minecraft.src.ItemStack) out : null;
        }


        public java.util.Map<Integer, net.minecraft.src.ItemStack> getSmeltingList() {
                LinkedHashMap<Integer, net.minecraft.src.ItemStack> out =
                                new LinkedHashMap<Integer, net.minecraft.src.ItemStack>();





                try{
                        for(var entry:net.minecraft.core.data.registry.Registries.RECIPES.FURNACE.getAllRecipes()){
                                if(!(entry instanceof net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace furnace))continue;
                                var output=com.legacybridge.LegacyCompat.stackOf(furnace.getOutput());
                                if(output==null)continue;
                                for(var input:furnace.getInput().resolve()){
                                        if(input==null||(input.getMetadata()!=0&&input.getMetadata()!=-1))continue;
                                        var old=com.legacybridge.LegacyCompat.stackOf(input);
                                        if(old==null||old.itemID<=0)continue;
                                        var canonical=new ItemStack(old.itemID,1,0).toCore();
                                        if(canonical==null||canonical.getItem()!=input.getItem()||!furnace.matches(canonical))continue;
                                        out.putIfAbsent(old.itemID,output.copy());
                                }
                        }
                }catch(RuntimeException|LinkageError failure){com.legacybridge.Logger.warn("[recipe] Native furnace enumeration: "+failure);}
                for (Map.Entry<Integer, net.minecraft.core.item.ItemStack> e : smeltingList.entrySet()) {
                        net.minecraft.src.ItemStack shim = net.minecraft.src.ItemStack.of(e.getValue().copy());
                        if (shim == null) continue;
                        out.put(e.getKey(), shim);
                }
                return out;
        }

}
