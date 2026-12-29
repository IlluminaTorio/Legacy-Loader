package com.legacybridge.bridge;

import com.legacybridge.*;
import java.util.*;
import java.io.*;
import java.security.*;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace;
import net.minecraft.core.item.*;


public final class LegacyNfcIronSmelting {
 private static final String ORIGINAL="net.newfrontiercraft.nfc.events.init.RecipeListener", MANAGER="net.newfrontiercraft.nfc.registry.BrickOvenManager", RECIPE="net.newfrontiercraft.nfc.registry.BrickOvenShapelessRecipe", HEAT="net.newfrontiercraft.nfc.utils.machine.heat.FuelLevel";
 private static final String PATH="/recipes/furnace.json",SHA="ad3baf0b6d0aa6d0220a0d92802011a28ab3cb950aab98c15c3451a1dcdc4e7e",KEY="iron_ores_to_iron_ingot",GROUP="minecraft:iron_ores";
 private static LegacyModContainer owner;
 private static ClassLoader source,completed;
 private static RecipeEntryFurnace stock;
 private static boolean declared,healthy;
 private LegacyNfcIronSmelting(){}
 private static boolean verifiedOwner(ClassLoader loader){
  if(loader==null||loader!=LegacyClassLoader.sharedOrNull())return false;
  var o=BridgeRuntime.ownerOfClass(ORIGINAL);
  if(o==null||!o.active()||!"nfc".equals(o.id)||!"babric".equals(o.kind)||o.classLoader!=loader)return false;
  if(owner==o)return true;if(!LegacyNfcMaterialCompat.verified(o.jar))return false;owner=o;return true;
 }
 private static boolean verifiedFile(){try(var in=DataLoader.class.getResourceAsStream(PATH)){if(in==null)return false;var data=in.readNBytes(6678);return data.length==6677&&SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)));}catch(IOException|GeneralSecurityException ex){return false;}}
 private static Item canonical(){return Blocks.ORE_IRON_STONE.asItem();}
 private static boolean output(ItemStack out){return out!=null&&out.getItem()==Items.INGOT_IRON&&Item.getItem(out.getItem().id)==out.getItem()&&out.stackSize==1&&out.getMetadata()==0&&out.getData().getValue().isEmpty();}
 private static RecipeSymbol stockSymbol(RecipeEntryFurnace row){
  if(row==null||!((Object)row.getOutput() instanceof ItemStack out)||!output(out)||!((Object)row.getInput() instanceof RecipeSymbol symbol)||!GROUP.equals(symbol.getItemGroup())||symbol.getAmount()!=1)return null;
  var choices=symbol.resolve();return choices!=null&&choices.stream().anyMatch(x->x!=null&&x.getItem()==canonical())&&choices.stream().anyMatch(x->x!=null&&x.getItem()!=canonical())?symbol:null;
 }
 public static synchronized void captureStock(String path){
  if(!PATH.equals(path)||!verifiedOwner(LegacyClassLoader.sharedOrNull())||!verifiedFile())return;
  var row=Registries.RECIPES.FURNACE.getItem(KEY);stock=stockSymbol(row)==null?null:row;
  Logger.info("[nfc] Authentic native mixed stock iron recipe captured="+(stock!=null));
 }
 public static synchronized void begin(Class<?> listener){
  source=listener!=null&&ORIGINAL.equals(listener.getName())&&verifiedOwner(listener.getClassLoader())?listener.getClassLoader():null;
  completed=null;declared=false;healthy=source!=null;
 }
 public static synchronized void record(int oldId){
  if(!healthy||source==null||completed!=null)return;
  try{
   var raw=net.minecraft.src.Block.oreIron;var item=raw.asItem();
   if(oldId!=item.shiftedIndex)return;
   if(declared||!raw.vanillaStatic||raw!=net.minecraft.src.Block.ll$betaStock(raw.legacyId)||item.toCore()!=canonical()||Item.getItem(canonical().id)!=canonical())healthy=false;
   else declared=true;
  }catch(RuntimeException|LinkageError failure){healthy=false;Logger.warn("[nfc] Original old iron smelting declaration unverified; keeping stock: "+failure);}
 }
 public static synchronized void complete(Class<?> listener){
  if(healthy&&declared&&listener!=null&&ORIGINAL.equals(listener.getName())&&listener.getClassLoader()==source&&verifiedOwner(source))completed=source;
 }
 private static Class<?> sourceClass(String name)throws ClassNotFoundException{
  var type=Class.forName(name,false,source);if(type.getClassLoader()!=source||BridgeRuntime.ownerOfClass(name)!=owner)throw new IllegalStateException("Foreign source "+name);return type;
 }

 private static boolean originalBrickOven()throws ReflectiveOperationException{
  var type=sourceClass(MANAGER);var recipeType=sourceClass(RECIPE);var heatType=sourceClass(HEAT);
  Object hot=heatType.getField("HOT").get(null);int threshold=((Number)heatType.getMethod("getHeat").invoke(hot)).intValue()-50;String level=(String)heatType.getMethod("getName").invoke(hot);
  if(threshold!=600||!"fuel_level.hot".equals(level))return false;
  Object manager=type.getMethod("getInstance").invoke(null);Object recipes=type.getMethod("getShapelessRecipes").invoke(manager);
  if(!(recipes instanceof List<?> list))return false;
  var inputs=new net.minecraft.src.ItemStack[9];inputs[0]=net.minecraft.src.ItemStack.of(new ItemStack(canonical(),1,0));
  for(Object row:list)if(row!=null&&row.getClass()==recipeType){
   if(((Number)recipeType.getMethod("getTime").invoke(row)).intValue()!=200||((Number)recipeType.getMethod("getHeatRequirement").invoke(row)).intValue()!=threshold||!level.equals(recipeType.getMethod("getHeatLevelName").invoke(row))||((Number)recipeType.getMethod("getSize").invoke(row)).intValue()!=1)continue;
   if(!Boolean.TRUE.equals(recipeType.getMethod("matches",net.minecraft.src.ItemStack[].class).invoke(row,(Object)inputs)))continue;
   Object result=recipeType.getMethod("getOutput").invoke(row);if(result instanceof net.minecraft.src.ItemStack out&&output(out.toCore()))return true;
  }
  return false;
 }

 private static final class ExcludingCanonical extends RecipeSymbol {
  private final RecipeSymbol original;private final Item excluded;
  ExcludingCanonical(RecipeSymbol original,Item excluded){super(original.getItemGroup(),original.getAmount());this.original=original;this.excluded=excluded;}
  @Override public List<ItemStack> resolve(){
   var raw=original.resolve();if(raw==null)return List.of();var result=new ArrayList<ItemStack>(raw.size());
   for(var s:raw)if(s==null||s.getItem()!=excluded)result.add(s==null?null:s.copy());return result;
  }
  @Override public boolean matches(ItemStack input){return input!=null&&input.getItem()!=excluded&&original.matches(input);}
  @Override public RecipeSymbol copy(){return new ExcludingCanonical(original,excluded);}
 }
 public static synchronized void commit(){
  if(completed==null||!verifiedOwner(completed)||stock==null)return;
  var furnace=Registries.RECIPES.FURNACE;var old=furnace.getItem(KEY);if(old!=stock)return;var symbol=stockSymbol(old);if(symbol==null)return;
  try{
   if(!originalBrickOven()){Logger.warn("[nfc] Exact original source HOT200 iron replacement unverified; kept native original furnace group");return;}
   var filtered=new ExcludingCanonical(symbol,canonical());var replacement=new RecipeEntryFurnace(filtered,((ItemStack)old.getOutput()).copy());
   if(replacement.matches(new ItemStack(canonical(),1,0)))throw new IllegalStateException("Canonical input survived exclusion");
   for(var s:symbol.resolve())if(s!=null&&s.getItem()!=canonical()&&old.matches(s)!=replacement.matches(s))throw new IllegalStateException("Unrelated original input changed");
   furnace.unregister(KEY);
   try{furnace.register(KEY,replacement);}catch(RuntimeException|LinkageError failure){furnace.register(KEY,old);throw failure;}
   Registries.RECIPES.invalidateCaches();LegacyCraftingChoices.invalidateIngredientCache();
   Logger.info("[nfc] Removed only genuine canonical stone iron ore input from exact native stock mixed furnace recipe; dynamic other choices retained");
  }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[nfc] Kept native original iron furnace recipe: "+failure);}
 }
}
