package com.legacybridge.bridge;

import com.legacybridge.*;
import java.util.*;
import java.io.*;
import java.security.*;
import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.*;
import net.minecraft.core.data.registry.recipe.entry.*;
import net.minecraft.core.item.*;
import net.minecraft.core.player.inventory.container.ContainerCrafting;


public final class LegacyNfcFoodProgression {
 private static final String ORIGINAL="net.newfrontiercraft.nfc.events.init.RecipeListener", ITEMS="net.newfrontiercraft.nfc.events.init.ItemListener";
 private static final String PATH="/recipes/workbench.json", SHA="c148152995799c47b58fa520b9f995dedc84a4892dd08f99b2f5e7c6d56affaa";
 private record Food(String key,net.minecraft.core.item.Item baked,int oldCount,String rawField,String rawKey){}
 private static Food[] targets(){return new Food[]{
  new Food("cake",Items.FOOD_CAKE,1,"rawCakeItem","nfc:item/raw_cake_item"),
  new Food("cookie",Items.FOOD_COOKIE,16,"cookieDoughChocolate","nfc:item/cookie_dough_chocolate")};}
 private static final Map<String,RecipeEntryCrafting<?,?>> STOCK=new HashMap<>();
 private static final Set<String> declared=new HashSet<>();
 private static LegacyModContainer owner;
 private static ClassLoader source,completed;
 private static boolean healthy;
 private LegacyNfcFoodProgression(){}
 private static boolean verifiedOwner(ClassLoader loader){
  if(loader==null||loader!=LegacyClassLoader.sharedOrNull())return false;
  var c=BridgeRuntime.ownerOfClass(ORIGINAL);
  if(c==null||!c.active()||!"nfc".equals(c.id)||!"babric".equals(c.kind)||c.classLoader!=loader)return false;
  if(owner==c)return true;
  if(!LegacyNfcMaterialCompat.verified(c.jar))return false;
  owner=c;return true;
 }
 private static boolean same(ItemStack out,Item item,int count){return out!=null&&item!=null&&out.getItem()==item&&Item.getItem(item.id)==item&&out.stackSize==count&&out.getMetadata()==0&&out.getData().getValue().isEmpty();}
 private static boolean stockShape(RecipeEntryBase<?,?,?> row,Food f){
  if(row==null||!(row.getOutput() instanceof ItemStack out)||!same(out,f.baked,f.oldCount))return false;
  if(f.key.equals("cake")){
   if(!(row instanceof RecipeEntryCraftingShaped shaped)||shaped.recipeWidth!=3||shaped.recipeHeight!=3||!(row.getInput() instanceof RecipeSymbol[] symbols)||symbols.length!=9)return false;
   for(var s:symbols)if(s==null)return false;return true;
  }
  return row instanceof RecipeEntryCraftingShapeless&&row.getInput() instanceof List<?> list&&list.size()==3&&list.stream().allMatch(x->x instanceof RecipeSymbol);
 }
 private static boolean authenticStockAsset(){try(var in=DataLoader.class.getResourceAsStream(PATH)){if(in==null)return false;var data=in.readNBytes(259197);return data.length==259196&&SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)));}catch(IOException|GeneralSecurityException ex){return false;}}
 public static synchronized void captureStock(String path){
  if(!PATH.equals(path)||!verifiedOwner(LegacyClassLoader.sharedOrNull())||!authenticStockAsset())return;
  STOCK.clear();var wb=Registries.RECIPES.WORKBENCH;
  for(Food f:targets()){var row=wb.getItem(f.key);if(stockShape(row,f))STOCK.put(f.key,row);}
  Logger.info("[nfc] Exact native original stock food craft rows captured="+STOCK.size());
 }
 public static synchronized void begin(Class<?> listener){
  source=listener!=null&&ORIGINAL.equals(listener.getName())&&verifiedOwner(listener.getClassLoader())?listener.getClassLoader():null;
  completed=null;declared.clear();healthy=source!=null;
 }
 public static synchronized void record(net.minecraft.src.Item item){
  if(!healthy||source==null||completed!=null||item==null)return;
  try{
   for(Food f:targets()){
    if(item.toCore()!=f.baked)continue;
    net.minecraft.src.Item original=f.key.equals("cake")?net.minecraft.src.Item.cake:net.minecraft.src.Item.cookie;
    if(item!=original||!item.vanillaStatic||VanillaItems.byLegacyId(item.legacyId)!=f.baked||!declared.add(f.key))healthy=false;
   }
  }catch(RuntimeException|LinkageError failure){healthy=false;Logger.warn("[nfc] Unverified source food declaration, keeping native stock: "+failure);}
 }
 public static synchronized void complete(Class<?> listener){
  if(healthy&&listener!=null&&ORIGINAL.equals(listener.getName())&&listener.getClassLoader()==source&&verifiedOwner(source)&&declared.size()==2)completed=source;
 }
 private static Item raw(Food f)throws ReflectiveOperationException{
  Class<?> c=Class.forName(ITEMS,false,source);
  if(c.getClassLoader()!=source||BridgeRuntime.ownerOfClass(c.getName())!=owner)return null;
  Object field=c.getField(f.rawField).get(null);
  if(!(field instanceof net.minecraft.src.Item item)||item.vanillaStatic)return null;
  Item actual=item.toCore();return actual!=null&&Item.getItem(actual.id)==actual&&actual.namespaceID!=null&&f.rawKey.equals(actual.namespaceID.toString())?actual:null;
 }
 private static ItemStack choice(RecipeSymbol symbol){
  if(symbol==null)return null;for(var stack:symbol.resolve())if(stack!=null&&stack.getItem()!=null&&Item.getItem(stack.getItem().id)==stack.getItem()&&stack.stackSize>0){
   var copy=stack.copy();if(copy.getMetadata()==-1)copy.setMetadata(0);return copy;
  }throw new IllegalStateException("No physical authored food ingredient");
 }
 private static boolean physicalRawCraft(Food f,Item raw)throws ReflectiveOperationException{
  var wb=Registries.RECIPES.WORKBENCH;
  for(var row:wb.getAllRecipes()){
   String key=wb.getKey(row);if(key==null||!key.startsWith("nfc:workbench/")||!((Object)row.getOutput() instanceof ItemStack out)||!same(out,raw,1))continue;
   var grid=new ContainerCrafting(null,3,3);var field=grid.getClass().getDeclaredField("items");field.setAccessible(true);var actual=(ItemStack[])field.get(grid);
   if(f.key.equals("cake")){
    if(!(row instanceof RecipeEntryCraftingShaped shaped)||shaped.recipeWidth!=3||shaped.recipeHeight!=3||!(row.getInput() instanceof RecipeSymbol[] symbols)||symbols.length!=9)continue;
    boolean full=true;for(int n=0;n<9;n++){actual[n]=choice(symbols[n]);if(actual[n]==null)full=false;}if(!full)continue;
    if(actual[0].getItem()!=Items.BUCKET_IRON||actual[2].getItem()!=Items.BUCKET_IRON||!ItemBucket.STATE_MILK.equals(ItemBucket.getState(actual[0]))||!ItemBucket.STATE_MILK.equals(ItemBucket.getState(actual[2])))continue;
    var left=actual[0];var right=actual[2];
    actual[0]=ItemBucket.createRecipeInput(Items.BUCKET_IRON,ItemBucket.STATE_EMPTY);actual[2]=ItemBucket.createRecipeInput(Items.BUCKET_IRON,ItemBucket.STATE_EMPTY);
    boolean acceptsEmpty=row.matches(grid);actual[0]=left;actual[2]=right;if(acceptsEmpty)continue;

   }else{
    if(!(row instanceof RecipeEntryCraftingShapeless)||!(row.getInput() instanceof List<?> list)||list.size()<2||list.size()>3)continue;
    boolean complete=true;for(int n=0;n<list.size();n++){if(!(list.get(n) instanceof RecipeSymbol symbol)){complete=false;break;}actual[n]=choice(symbol);}if(!complete)continue;
   }
   if(!row.matches(grid)||!same(row.getCraftingResult(grid),raw,1))continue;
   var selected=Registries.RECIPES.findMatchingRecipe(grid);
   if(same(selected,raw,1)||LegacyCraftingChoices.choices(Registries.RECIPES,grid).stream().anyMatch(x->x==row))return true;
  }
  return false;
 }

 private static boolean nativeFurnacePath(Food f,Item raw){
  var input=new ItemStack(raw,1,0);var group=Registries.RECIPES.FURNACE;RecipeEntryFurnace last=null;
  for(var row:Registries.RECIPES.getAllFurnaceRecipes())if(row!=null&&row.matches(input))last=row;
  if(last==null)return false;String key=group.getKey(last);
  return key!=null&&key.startsWith("nfc:furnace/")&&((Object)last.getOutput() instanceof ItemStack out)&&same(out,f.baked,1);
 }
 public static synchronized void commit(){
  if(completed==null||!verifiedOwner(completed))return;var wb=Registries.RECIPES.WORKBENCH;int changed=0;
  for(Food f:targets())try{
   var old=STOCK.get(f.key);if(!declared.contains(f.key)||old==null||wb.getItem(f.key)!=old||!stockShape(old,f))continue;
   Item raw=raw(f);
   if(raw==null||!physicalRawCraft(f,raw)||!nativeFurnacePath(f,raw)){Logger.warn("[nfc] No verified native source raw craft and physical furnace route; kept stock "+f.key);continue;}
   wb.unregister(f.key);LegacyCraftingChoices.unregister(old);changed++;Logger.info("[nfc] Exact original stock food recipe replaced by authored native raw-craft and furnace path: "+f.key);
  }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[nfc] Kept native stock food recipe "+f.key+": "+failure);}
  if(changed>0){Registries.RECIPES.invalidateCaches();LegacyCraftingChoices.invalidateIngredientCache();}
 }
}
