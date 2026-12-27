package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyCompat;
import com.legacybridge.Logger;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShapeless;
import net.minecraft.core.item.ItemStack;
import net.minecraft.src.Block;
import net.minecraft.src.CraftingManager;
import net.minecraft.src.IRecipe;
import net.minecraft.src.Item;
import net.minecraft.src.ShapedRecipes;
import net.minecraft.src.ShapelessRecipes;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;




public final class LegacyMostlyModernRecipesCompat {
 private static final String SOURCE="com/github/telvarost/mostlymodernrecipes/events/init/RecipeListener";
 private static final String SELF="com/legacybridge/bridge/LegacyMostlyModernRecipesCompat";
 private static final String SHA="0865ddf55b44bf5c70bde5b75d71c32ad82ea093f788d546cfaf441276712841";
 private LegacyMostlyModernRecipesCompat(){}
 public static boolean verifiedDependencies(){var mods=BabricBridge.detect();return LegacyStationOldFields.verifiedStation(mods)&&LegacyStationOldFields.verifiedGcapi(mods);}
 public static byte[] transform(byte[] raw){var reader=new ClassReader(raw);if(!SOURCE.equals(reader.getClassName()))return raw;var n=new ClassNode();reader.accept(n,0);int calls=0;
  for(var m:n.methods)if(m.name.equals("registerRecipes")&&m.desc.equals("(Lnet/modificationstation/stationapi/api/event/recipe/RecipeRegisterEvent;)V"))for(var i:m.instructions.toArray())if(i instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKEVIRTUAL&&c.owner.equals("net/minecraft/src/CraftingManager")&&c.name.equals("getRecipeList")&&c.desc.equals("()Ljava/util/List;")){c.setOpcode(Opcodes.INVOKESTATIC);c.owner=SELF;c.name="recipeList";c.desc="(Lnet/minecraft/src/CraftingManager;)Ljava/util/List;";c.itf=false;calls++;}
  if(calls!=2)throw new IllegalStateException("Unexpected exact MostlyModernRecipes list call count: "+calls);var out=new ClassWriter(0);n.accept(out);return out.toByteArray();
 }
 private static ItemStack b(Block block,int count){return new net.minecraft.src.ItemStack(block.asItem(),count,0).toCore();}
 private static ItemStack i(Item item,int count){return new net.minecraft.src.ItemStack(item,count,0).toCore();}
 private static record Spec(String key,ItemStack oldOut,ItemStack newOut,int oldWidth,int oldHeight,ItemStack[] oldInput,int newWidth,int newHeight,ItemStack[] newInput){}
 private static List<Spec> targets(){var stick=i(Item.stick,1);var pl=b(Block.planks,1);var paper=i(Item.paper,1);var stone=b(Block.stone,1);return List.of(
  new Spec("ladder",b(Block.ladder,2),b(Block.ladder,3),3,3,new ItemStack[]{stick,null,stick,stick,stick,stick,stick,null,stick},3,3,new ItemStack[]{stick,null,stick,stick,stick,stick,stick,null,stick}),
  new Spec("wooden_fence",b(Block.fence,6),b(Block.fence,3),3,2,new ItemStack[]{pl,stick,pl,pl,stick,pl},3,3,new ItemStack[]{pl,stick,pl,pl,stick,pl,null,null,null}),
  new Spec("book",i(Item.book,1),i(Item.book,1),0,0,new ItemStack[]{paper,paper,paper},0,0,new ItemStack[]{paper,paper,paper,i(Item.leather,1)}),
  new Spec("stone_button",b(Block.button,4),b(Block.button,1),0,0,new ItemStack[]{stone},0,0,new ItemStack[]{stone}));}
 private static boolean same(ItemStack x,ItemStack y){return x==y||x!=null&&y!=null&&x.getItem()==y.getItem()&&x.getMetadata()==y.getMetadata()&&x.stackSize==y.stackSize&&x.getData().equals(y.getData());}
 private static boolean sameSymbol(RecipeSymbol x,ItemStack y){return x==null?y==null:y!=null&&x.getAmount()==1&&x.getItemGroup()==null&&same(x.getStack(),y);}
 private static boolean original(RecipeEntryCrafting<?,?> e,Spec s){if(!e.toString().equals("minecraft:workbench/"+s.key)||!same((ItemStack)e.getOutput(),s.oldOut))return false;
  if(e instanceof RecipeEntryCraftingShaped shaped){if(s.oldWidth<=0||shaped.recipeWidth!=s.oldWidth||shaped.recipeHeight!=s.oldHeight)return false;RecipeSymbol[] in=shaped.getInput();if(in.length!=s.oldInput.length)return false;for(int a=0;a<in.length;a++)if(!sameSymbol(in[a],s.oldInput[a]))return false;return true;}
  if(e instanceof RecipeEntryCraftingShapeless shapeless&&s.oldWidth==0){var in=shapeless.getInput();if(in.size()!=s.oldInput.length)return false;for(int a=0;a<in.size();a++)if(!sameSymbol(in.get(a),s.oldInput[a]))return false;return true;}return false;
 }
 private static boolean exactOwner(){var owner=BridgeRuntime.owner(null);if(owner==null||!"mostlymodernrecipes".equals(owner.id)||!"babric".equals(owner.kind)||owner.jar==null||owner.jar.length()!=21891L)return false;
  try{return SHA.equals(HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath()))));}catch(Exception e){return false;}}
 private static net.minecraft.src.ItemStack shim(ItemStack stack){return stack==null?null:LegacyCompat.stackOf(stack.copy());}
 private static IRecipe view(RecipeEntryCrafting<?,?> e,Spec s){var result=shim((ItemStack)e.getOutput());if(s.oldWidth>0){var in=new net.minecraft.src.ItemStack[s.oldInput.length];for(int idx=0;idx<in.length;idx++)in[idx]=shim(s.oldInput[idx]);return new ShapedRecipes(s.oldWidth,s.oldHeight,in,result);}var in=new ArrayList<Object>();for(var x:s.oldInput)in.add(shim(x));return new ShapelessRecipes(result,in);}
 private static record Row(Spec spec,RecipeEntryCrafting<?,?> original,IRecipe view){}
 public static List<Object> recipeList(CraftingManager ignored){if(!exactOwner())throw new IllegalStateException("MostlyModernRecipes replacement requires exact source owner");var wb=Registries.RECIPES.WORKBENCH;var rows=new ArrayList<Row>();
  for(var s:targets()){var e=wb.getItem(s.key);if(e instanceof RecipeEntryCrafting<?,?> r&&original(r,s))rows.add(new Row(s,r,view(r,s)));}
  return new AbstractList<>(){
   @Override public int size(){return rows.size();}
   @Override public Object get(int idx){return rows.get(idx).view;}
   @Override public Object set(int idx,Object replacement){var row=rows.get(idx);if(!(replacement instanceof IRecipe next)||!exactOwner())throw new IllegalArgumentException("Unowned source recipe replacement");replace(row,next);rows.set(idx,new Row(row.spec,row.original,next));return row.view;}
  };
 }
 private static Object field(Object obj,String name){try{var f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);}catch(ReflectiveOperationException e){throw new IllegalStateException("Exact source recipe fields unavailable: "+name,e);}}
 private static void replace(Row row,IRecipe authored){var s=row.spec;var wb=Registries.RECIPES.WORKBENCH;if(wb.getItem(s.key)!=row.original||!original(row.original,s))throw new IllegalStateException("Native stock recipe changed before original replacement: "+s.key);
  ItemStack out=authored.getRecipeOutput().toCore();if(!same(out,s.newOut))throw new IllegalArgumentException("Source replacement output mismatch "+s.key);var inputs=new ArrayList<ItemStack>();RecipeEntryCrafting<?,?> replacement;
  if(authored instanceof ShapedRecipes shaped&&s.newWidth>0&&((Integer)field(shaped,"recipeWidth"))==s.newWidth&&((Integer)field(shaped,"recipeHeight"))==s.newHeight){for(var x:(net.minecraft.src.ItemStack[])field(shaped,"recipeItems"))inputs.add(x==null?null:x.toCore());if(inputs.size()!=s.newInput.length)throw new IllegalArgumentException("Source shaped length mismatch");var symbols=new RecipeSymbol[inputs.size()];for(int n=0;n<inputs.size();n++){if(!same(inputs.get(n),s.newInput[n]))throw new IllegalArgumentException("Source shaped ingredient mismatch "+s.key);if(inputs.get(n)!=null)symbols[n]=new RecipeSymbol((char)('A'+n),inputs.get(n));}replacement=new RecipeEntryCraftingShaped(s.newWidth,s.newHeight,symbols,out);}
  else if(authored instanceof ShapelessRecipes shapeless&&s.newWidth==0){for(var x:(List<?>)field(shapeless,"recipeItems")){if(!(x instanceof net.minecraft.src.ItemStack stack))throw new IllegalArgumentException("Source shapeless token mismatch");inputs.add(stack.toCore());}if(inputs.size()!=s.newInput.length)throw new IllegalArgumentException("Source shapeless length mismatch");var symbols=new ArrayList<RecipeSymbol>();for(int n=0;n<inputs.size();n++){if(!same(inputs.get(n),s.newInput[n]))throw new IllegalArgumentException("Source shapeless ingredient mismatch "+s.key);symbols.add(new RecipeSymbol((char)('A'+n),inputs.get(n)));}replacement=new RecipeEntryCraftingShapeless(symbols,out);}
  else throw new IllegalArgumentException("Source replacement type mismatch "+s.key);
  replacement.consolidationGroup=row.original.consolidationGroup;wb.unregister(s.key);try{wb.register(s.key,replacement);}catch(RuntimeException|LinkageError failure){if(wb.getItem(s.key)==replacement)wb.unregister(s.key);wb.register(s.key,row.original);throw failure;}
  Registries.RECIPES.invalidateCaches();Logger.info("[mostlymodernrecipes] Original source replacement at exact native stock key "+s.key);
 }
}
