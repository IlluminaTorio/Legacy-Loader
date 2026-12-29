package com.legacybridge.bridge;

import com.legacybridge.*;
import java.io.*;
import java.security.*;
import java.util.*;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.*;
import net.minecraft.core.data.registry.recipe.entry.*;
import net.minecraft.core.item.*;
import net.minecraft.core.player.inventory.container.ContainerCrafting;

public final class LegacyNfcMapWoodProgression {
    private static final String ORIGINAL="net.newfrontiercraft.nfc.events.init.RecipeListener",ITEMS="net.newfrontiercraft.nfc.events.init.ItemListener";
    private static final String WORKBENCH="/recipes/workbench.json",WORK_SHA="c148152995799c47b58fa520b9f995dedc84a4892dd08f99b2f5e7c6d56affaa",FURNACE="/recipes/furnace.json",FURNACE_SHA="ad3baf0b6d0aa6d0220a0d92802011a28ab3cb950aab98c15c3451a1dcdc4e7e";
    private static final String MAP_KEY="map",WOOD_KEY="logs_to_charcoal",WOOD_GROUP="minecraft:logs";
    private static final String KILN="net.newfrontiercraft.nfc.registry.KilnRecipeRegistry",META="net.newfrontiercraft.nfc.utils.data.recipe.ItemMeta",RESULT="net.newfrontiercraft.nfc.utils.data.recipe.KilnResult",HEAT="net.newfrontiercraft.nfc.utils.machine.heat.FuelLevel";
    private static LegacyModContainer owner;
    private static ClassLoader source,completed;
    private static RecipeEntryCrafting<?,?> stockMap;
    private static RecipeEntryFurnace stockWood;
    private static boolean healthy,mapDeclared,woodDeclared;
    private LegacyNfcMapWoodProgression(){}
    private static boolean verifiedOwner(ClassLoader loader){
        if(loader==null||loader!=LegacyClassLoader.sharedOrNull())return false;
        var actual=BridgeRuntime.ownerOfClass(ORIGINAL);
        if(actual==null||!actual.active()||!"nfc".equals(actual.id)||!"babric".equals(actual.kind)||actual.classLoader!=loader)return false;
        if(owner==actual)return true;if(!LegacyNfcMaterialCompat.verified(actual.jar))return false;owner=actual;return true;
    }
    private static boolean verifiedFile(String path,int size,String hash){
        try(var in=DataLoader.class.getResourceAsStream(path)){if(in==null)return false;var data=in.readNBytes(size+1);return data.length==size&&hash.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)));}catch(IOException|GeneralSecurityException ex){return false;}
    }
    private static boolean output(ItemStack out,Item item,int meta){return out!=null&&item!=null&&out.getItem()==item&&Item.getItem(item.id)==item&&out.stackSize==1&&out.getMetadata()==meta&&out.getData().getValue().isEmpty();}
    private static boolean exactPaper(RecipeSymbol s){if(s==null||s.getAmount()!=1)return false;var choices=s.resolve();if(choices==null||choices.size()!=1)return false;var paper=choices.get(0);return paper!=null&&paper.getItem()==Items.PAPER&&paper.stackSize==1&&(paper.getMetadata()==0||paper.getMetadata()==-1)&&paper.getData().getValue().isEmpty()&&s.matches(new ItemStack(Items.PAPER,1,0));}
    private static boolean stockMapShape(RecipeEntryCrafting<?,?> row){
        if(!(row instanceof RecipeEntryCraftingShaped shaped)||shaped.recipeWidth!=3||shaped.recipeHeight!=3||!((Object)row.getInput() instanceof RecipeSymbol[] symbols)||symbols.length!=9||!((Object)row.getOutput() instanceof ItemStack result)||!output(result,Items.MAP,0))return false;
        for(var symbol:symbols)if(!exactPaper(symbol))return false;return true;
    }



    private static int species(ItemStack stack){
        if(stack==null||!(stack.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> item)||Item.getItem(item.id)!=item)return -1;
        var block=item.getBlock();if(block!=Blocks.LOG_OAK&&block!=Blocks.LOG_PINE&&block!=Blocks.LOG_BIRCH)return -1;
        int meta=LegacyVanillaVariants.itemMetadata(item,stack.getMetadata());return meta>=0&&meta<=2&&LegacyVanillaVariants.itemTarget(17,meta)==block&&block.asItem()==item?meta:-1;
    }
    private static RecipeSymbol stockWoodSymbol(RecipeEntryFurnace row){
        if(row==null||!((Object)row.getOutput() instanceof ItemStack out)||!output(out,Items.COAL,1)||!((Object)row.getInput() instanceof RecipeSymbol symbol)||!WOOD_GROUP.equals(symbol.getItemGroup())||symbol.getAmount()!=1)return null;
        var choices=symbol.resolve();if(choices==null)return null;boolean[] found=new boolean[3];boolean other=false;
        for(var stack:choices){int meta=species(stack);if(meta>=0)found[meta]=true;else if(stack!=null)other=true;}
        return found[0]&&found[1]&&found[2]&&other?symbol:null;
    }
    public static synchronized void captureStock(String path){
        if((!WORKBENCH.equals(path)&&!FURNACE.equals(path))||!verifiedOwner(LegacyClassLoader.sharedOrNull()))return;
        if(WORKBENCH.equals(path)&&verifiedFile(WORKBENCH,259196,WORK_SHA)){var row=Registries.RECIPES.WORKBENCH.getItem(MAP_KEY);stockMap=stockMapShape(row)?row:null;Logger.info("[nfc] Authentic native old map craft captured="+(stockMap!=null));}
        if(FURNACE.equals(path)&&verifiedFile(FURNACE,6677,FURNACE_SHA)){var row=Registries.RECIPES.FURNACE.getItem(WOOD_KEY);stockWood=stockWoodSymbol(row)==null?null:row;Logger.info("[nfc] Authentic native mixed stock log charcoal row captured="+(stockWood!=null));}
    }
    public static synchronized void begin(Class<?> listener){
        source=listener!=null&&ORIGINAL.equals(listener.getName())&&verifiedOwner(listener.getClassLoader())?listener.getClassLoader():null;
        completed=null;mapDeclared=woodDeclared=false;healthy=source!=null;
    }
    public static synchronized void recordMap(net.minecraft.src.Item item){
        if(!healthy||source==null||completed!=null||item==null)return;
        try{if(item.toCore()!=Items.MAP)return;if(mapDeclared||item!=net.minecraft.src.Item.mapItem||!item.vanillaStatic||VanillaItems.byLegacyId(item.legacyId)!=Items.MAP)healthy=false;else mapDeclared=true;}
        catch(RuntimeException|LinkageError failure){healthy=false;Logger.warn("[nfc] Unverified source map declaration; retaining original native progression: "+failure);}
    }
    public static synchronized void recordWood(int oldId){
        if(!healthy||source==null||completed!=null)return;
        try{var wood=net.minecraft.src.Block.wood;var item=wood.asItem();if(item==null||oldId!=item.shiftedIndex)return;
            if(woodDeclared||!wood.vanillaStatic||wood!=net.minecraft.src.Block.ll$betaStock(17)||item.toCore()!=Blocks.LOG_OAK.asItem())healthy=false;else woodDeclared=true;
        }catch(RuntimeException|LinkageError failure){healthy=false;Logger.warn("[nfc] Unverified source wood declaration; retaining original native progression: "+failure);}
    }
    public static synchronized void complete(Class<?> listener){
        if(healthy&&mapDeclared&&woodDeclared&&listener!=null&&ORIGINAL.equals(listener.getName())&&listener.getClassLoader()==source&&verifiedOwner(source))completed=source;
    }
    private static Class<?> sourceClass(String name)throws ClassNotFoundException{var type=Class.forName(name,false,source);if(type.getClassLoader()!=source||BridgeRuntime.ownerOfClass(name)!=owner)throw new IllegalStateException("Foreign source "+name);return type;}
    private static boolean sourceMapRoute()throws ReflectiveOperationException{
        Object field=sourceClass(ITEMS).getField("emptyMap").get(null);if(!(field instanceof net.minecraft.src.Item blank)||blank.vanillaStatic||!LegacyNfcEmptyMap.ready(blank))return false;
        Item physical=blank.toCore();if(physical==null||physical.namespaceID==null||!"nfc:item/empty_map".equals(physical.namespaceID.toString())||Item.getItem(physical.id)!=physical)return false;
        var grid=new ContainerCrafting(null,3,3);var cells=grid.getClass().getDeclaredField("items");cells.setAccessible(true);var matrix=(ItemStack[])cells.get(grid);for(int i=0;i<9;i++)matrix[i]=new ItemStack(i==4?Items.TOOL_COMPASS:Items.PAPER,1,0);
        var wb=Registries.RECIPES.WORKBENCH;
        for(var row:wb.getAllRecipes()){
            String key=wb.getKey(row);if(key==null||!key.startsWith("nfc:workbench/")||!(row instanceof RecipeEntryCraftingShaped shaped)||shaped.recipeWidth!=3||shaped.recipeHeight!=3||!((Object)row.getOutput() instanceof ItemStack out)||!output(out,physical,0))continue;
            if(!row.matches(grid)||!output(row.getCraftingResult(grid),physical,0))continue;
            var selected=Registries.RECIPES.findMatchingRecipe(grid);if(output(selected,physical,0)||LegacyCraftingChoices.choices(Registries.RECIPES,grid).stream().anyMatch(x->x==row))return true;
        }
        return false;
    }
    private static boolean sourceWoodRoute()throws ReflectiveOperationException{
        var registry=sourceClass(KILN);var meta=sourceClass(META);var result=sourceClass(RESULT);var heat=sourceClass(HEAT);var cold=heat.getField("COLD").get(null);if(((Number)heat.getMethod("getHeat").invoke(cold)).intValue()!=250)return false;
        var instance=registry.getMethod("getInstance").invoke(null);var lookup=registry.getMethod("getResult",net.minecraft.src.ItemStack.class);var direct=registry.getMethod("getResult",meta);var constructor=meta.getConstructor(net.minecraft.src.Item.class,int.class);var token=net.minecraft.src.Block.wood.asItem();
        for(int i=0;i<3;i++){
            var block=LegacyVanillaVariants.itemTarget(17,i);var real=new ItemStack(block,1,0);var input=net.minecraft.src.ItemStack.of(real);if(species(real)!=i||input==null||input.getItemDamage()!=i)return false;
            var registered=direct.invoke(instance,constructor.newInstance(token,i));var actual=lookup.invoke(instance,input);
            if(registered==null||actual!=registered||actual.getClass()!=result||result.getMethod("requiredHeat").invoke(actual)!=cold||((Number)result.getMethod("requiredTime").invoke(actual)).intValue()!=200)return false;
            var out=result.getMethod("output").invoke(actual);if(!(out instanceof net.minecraft.src.ItemStack sourceOut)||!output(sourceOut.toCore(),Items.COAL,1))return false;
        }
        return true;
    }
    private static final class ExcludingOldWood extends RecipeSymbol{
        private final RecipeSymbol original;
        ExcludingOldWood(RecipeSymbol original){super(original.getItemGroup(),original.getAmount());this.original=original;}
        @Override public List<ItemStack> resolve(){var raw=original.resolve();if(raw==null)return List.of();var out=new ArrayList<ItemStack>(raw.size());for(var s:raw)if(species(s)<0)out.add(s==null?null:s.copy());return out;}
        @Override public boolean matches(ItemStack input){return input!=null&&species(input)<0&&original.matches(input);}
        @Override public RecipeSymbol copy(){return new ExcludingOldWood(original);}
    }
    public static synchronized void commit(){
        if(completed==null||!verifiedOwner(completed))return;boolean changed=false;
        if(mapDeclared&&stockMap!=null){var wb=Registries.RECIPES.WORKBENCH;try{
            if(wb.getItem(MAP_KEY)==stockMap&&stockMapShape(stockMap)&&sourceMapRoute()){wb.unregister(MAP_KEY);LegacyCraftingChoices.unregister(stockMap);changed=true;Logger.info("[nfc] Removed only original native nine-paper stock map craft; verified source blank recipe and native map converter retained");}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[nfc] Kept native stock map recipe: "+failure);}}
        if(woodDeclared&&stockWood!=null){var furnace=Registries.RECIPES.FURNACE;try{
            var old=furnace.getItem(WOOD_KEY);if(old==stockWood){var symbol=stockWoodSymbol(old);if(symbol!=null&&sourceWoodRoute()){
                var replacement=new RecipeEntryFurnace(new ExcludingOldWood(symbol),((ItemStack)old.getOutput()).copy());
                for(int i=0;i<3;i++){var stack=new ItemStack(LegacyVanillaVariants.itemTarget(17,i),1,0);if(!old.matches(stack)||replacement.matches(stack))throw new IllegalStateException("Old wood source species predicate mismatch "+i);}
                for(var s:symbol.resolve())if(s!=null&&species(s)<0){var actual=s.copy();if(actual.getMetadata()==-1)actual.setMetadata(0);if(old.matches(actual)!=replacement.matches(actual))throw new IllegalStateException("Unrelated original log variant changed");}
                furnace.unregister(WOOD_KEY);try{furnace.register(WOOD_KEY,replacement);}catch(RuntimeException|LinkageError error){furnace.register(WOOD_KEY,old);throw error;}
                changed=true;Logger.info("[nfc] Removed only original Beta wood species oak/pine/birch from exact native mixed stock charcoal furnace recipe; original source kiln routes and all dynamic foreign choices retained");
            }}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[nfc] Kept native original charcoal furnace recipe: "+failure);}}
        if(changed){Registries.RECIPES.invalidateCaches();LegacyCraftingChoices.invalidateIngredientCache();}
    }
}
