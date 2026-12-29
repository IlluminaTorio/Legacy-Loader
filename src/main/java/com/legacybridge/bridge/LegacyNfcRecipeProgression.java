package com.legacybridge.bridge;

import com.legacybridge.*;
import java.io.*;
import java.security.*;
import java.util.*;
import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.*;
import net.minecraft.core.data.registry.recipe.entry.*;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;


public final class LegacyNfcRecipeProgression {
 private static final String ORIGINAL="net/newfrontiercraft/nfc/events/init/RecipeListener", REMOVER="net/newfrontiercraft/nfc/utils/data/recipe/RecipeRemover", SELF="com/legacybridge/bridge/LegacyNfcRecipeProgression";
 private static final String BLOCK="net/minecraft/src/Block", ITEM="net/minecraft/src/Item";
 private static final String STOCK_PATH="/recipes/workbench.json", STOCK_SHA="c148152995799c47b58fa520b9f995dedc84a4892dd08f99b2f5e7c6d56affaa";
 private static final Map<String,RecipeEntryCrafting<?,?>> STOCK=new HashMap<>();
 private static final Set<Item> INTENDED=Collections.newSetFromMap(new IdentityHashMap<>());
 private static final Set<Integer> SMELT=new LinkedHashSet<>();
 private static ClassLoader source,completed;private static int blockCalls,itemCalls;
 private record Target(int betaId,String key,int oldAmount,String oldMask,int newAmount,String newMask){}
 private static Target[] supported(){return new Target[]{
  new Target(66,"rail",16,"X X"+"XXX"+"X X",24,"XXXXXXXXX"),new Target(27,"powered_rail",8,"X X"+"XXX"+"XXX",8,"XXXXXXXXX"),new Target(28,"detector_rail",8,"X X"+"XXX"+"XXX",8,"XXXXXXXXX"),
  new Target(44,"polished_stone_slab",6,"XXX",6,"XXX"),new Target(53,"wooden_stairs",6,"X  XX XXX",8,"X  XX XXX"),new Target(67,"cobblestone_stairs",6,"X  XX XXX",8,"X  XX XXX"),
  new Target(33,"piston",1,"XXXXXXXXX",1,"XXXXXXXXX"),new Target(23,"dispenser",1,"XXXXXXXXX",1,"XXXXXXXXX"),new Target(46,"tnt",1,"XXXXXXXXX",1,"XXXXXXXXX")};}
 private static Item nativePhysical(int id){
  Object raw=VanillaBlocks.byLegacyId(id);
  if(!(raw instanceof net.minecraft.core.block.Block<?> actual))return null;
  Item item=actual.asItem();return item!=null&&Item.getItem(item.id)==item?item:null;
 }
 private LegacyNfcRecipeProgression(){}
 private static boolean verified(Class<?> listener){
  if(listener==null||!ORIGINAL.replace('/','.').equals(listener.getName())||listener.getClassLoader()!=LegacyClassLoader.sharedOrNull())return false;
  var owner=BridgeRuntime.ownerOfClass(listener.getName());return owner!=null&&owner.active()&&"nfc".equals(owner.id)&&"babric".equals(owner.kind)&&owner.classLoader==listener.getClassLoader()&&LegacyNfcMaterialCompat.verified(owner.jar);
 }
 private static Item physical(net.minecraft.src.Block block){
  if(block==null||!block.vanillaStatic||block.legacyId<=0||net.minecraft.src.Block.ll$betaStock(block.legacyId)!=block)throw new IllegalArgumentException("Not original Beta stock block");
  var token=block.asItem();if(token==null)throw new IllegalStateException("Original source stock block item missing");var nativeItem=token.toCore();
  if(!(VanillaBlocks.byLegacyId(block.legacyId) instanceof net.minecraft.core.block.Block<?> actual)||actual.asItem()!=nativeItem||nativeItem==null||Item.getItem(nativeItem.id)!=nativeItem)throw new IllegalStateException("Foreign stock block item");return nativeItem;
 }
 private static boolean verifiedResource(){try(var in=DataLoader.class.getResourceAsStream(STOCK_PATH)){if(in==null)return false;var data=in.readNBytes(259197);return data.length==259196&&STOCK_SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)));}catch(IOException|GeneralSecurityException ex){return false;}}
 private static boolean healthy;
 private static boolean shaped(RecipeEntryBase<?,?,?> row,Item target,int count,String mask){
  if(!(row instanceof RecipeEntryCraftingShaped shape)||!(row.getOutput() instanceof ItemStack output)||output.getItem()!=target||target==null||Item.getItem(target.id)!=target||output.stackSize!=count||output.getMetadata()!=0||!(row.getInput() instanceof RecipeSymbol[] symbols)||symbols.length!=mask.length())return false;
  int width=3,height=mask.length()/width;
  if(shape.recipeWidth!=width||shape.recipeHeight!=height)return false;
  for(int n=0;n<symbols.length;n++)if((symbols[n]!=null)!=(mask.charAt(n)=='X'))return false;
  return true;
 }
 public static synchronized void captureStock(String path){
  if(!STOCK_PATH.equals(path)||!verifiedResource())return;
  var owner=BridgeRuntime.ownerOfClass(ORIGINAL.replace('/','.'));if(owner==null||owner.classLoader!=LegacyClassLoader.sharedOrNull()||!owner.active()||!LegacyNfcMaterialCompat.verified(owner.jar))return;
  var wb=Registries.RECIPES.WORKBENCH;STOCK.clear();
  for(Target t:supported()){var row=wb.getItem(t.key);if(shaped(row,nativePhysical(t.betaId),t.oldAmount,t.oldMask))STOCK.put(t.key,row);}
  Logger.info("[nfc] Exact native old workbench progression rows captured="+STOCK.size());
 }
 public static synchronized void begin(Class<?> listener){source=verified(listener)?listener.getClassLoader():null;completed=null;INTENDED.clear();SMELT.clear();blockCalls=itemCalls=0;healthy=source!=null;LegacyNfcMapWoodProgression.begin(listener);LegacyNfcIronSmelting.begin(listener);LegacyNfcFoodProgression.begin(listener);}
 private static boolean active(){return healthy&&source!=null&&source==LegacyClassLoader.sharedOrNull()&&completed==null;}

 public static synchronized void stockBlock(net.minecraft.src.Block block){if(!active())return;try{
  boolean known=false;for(Target t:supported())if(block!=null&&block.legacyId==t.betaId)known=true;
  if(!known||!INTENDED.add(physical(block)))throw new IllegalStateException("Unknown/duplicate NFC block target");blockCalls++;
 }catch(RuntimeException|LinkageError failure){healthy=false;Logger.warn("[nfc] Original stock progression declaration not verified; retained old native recipes: "+failure);}}
 public static synchronized void stockItem(net.minecraft.src.Item item){if(!active())return;itemCalls++;LegacyNfcMapWoodProgression.recordMap(item);LegacyNfcFoodProgression.record(item);}
 public static synchronized void stockSmelt(int oldId){if(!active())return;if(!SMELT.add(oldId))healthy=false;LegacyNfcMapWoodProgression.recordWood(oldId);LegacyNfcIronSmelting.record(oldId);}
 public static synchronized void complete(Class<?> listener){if(active()&&verified(listener)&&source==listener.getClassLoader()&&blockCalls==9&&itemCalls==4&&SMELT.size()==2)completed=source;if(completed!=null&&completed==source)LegacyNfcMapWoodProgression.complete(listener);LegacyNfcIronSmelting.complete(listener);LegacyNfcFoodProgression.complete(listener);}
 private static ItemStack choice(RecipeSymbol symbol){
  if(symbol==null)return null;for(var stack:symbol.resolve())if(stack!=null&&stack.getItem()!=null&&Item.getItem(stack.getItem().id)==stack.getItem()){
   var copy=stack.copy();if(copy.getMetadata()==-1)copy.setMetadata(0);if(copy.stackSize<=0)continue;return copy;
  }throw new IllegalStateException("No physical input for original source recipe");
 }
 private static boolean matchingSource(RecipeEntryCrafting<?,?> row,Item target,Target spec){
  try{
   if(!shaped(row,target,spec.newAmount,spec.newMask))return false;
   var grid=new ContainerCrafting(null,3,3);var field=grid.getClass().getDeclaredField("items");field.setAccessible(true);var actual=(ItemStack[])field.get(grid);
   if(row instanceof RecipeEntryCraftingShaped shaped&&row.getInput() instanceof RecipeSymbol[] symbols){int w=shaped.recipeWidth,h=shaped.recipeHeight;if(w<1||w>3||h<1||h>3||symbols.length!=w*h)return false;for(int y=0;y<h;y++)for(int x=0;x<w;x++)actual[y*3+x]=choice(symbols[y*w+x]);}
   else if(row instanceof RecipeEntryCraftingShapeless&&row.getInput() instanceof List<?> symbols){if(symbols.isEmpty()||symbols.size()>9)return false;for(int i=0;i<symbols.size();i++){if(!(symbols.get(i) instanceof RecipeSymbol symbol))return false;actual[i]=choice(symbol);}}
   else return false;
   var actualResult=row.getCraftingResult(grid);return row.matches(grid)&&actualResult!=null&&actualResult.getItem()==target&&actualResult.stackSize==spec.newAmount&&actualResult.getMetadata()==0;
  }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){return false;}
 }
 public static synchronized void commit(){
  if(completed==null||completed!=LegacyClassLoader.sharedOrNull())return;var wb=Registries.RECIPES.WORKBENCH;int changed=0;
  for(Target target:supported()){
   Item item=nativePhysical(target.betaId);if(item==null||!INTENDED.contains(item))continue;
   var original=STOCK.get(target.key);if(original==null||wb.getItem(target.key)!=original||!shaped(original,item,target.oldAmount,target.oldMask))continue;
   boolean replacement=false;for(var row:wb.getAllRecipes()){String key=wb.getKey(row);if(key!=null&&key.startsWith("nfc:workbench/")&&matchingSource(row,item,target)){replacement=true;break;}}
   if(!replacement){Logger.warn("[nfc] Kept original stock craft until physical replacement verified: "+target.key);continue;}
   wb.unregister(target.key);LegacyCraftingChoices.unregister(original);changed++;Logger.info("[nfc] Replaced exact old stock craft with genuine authored native alternative: "+target.key);
  }
  if(changed>0){Registries.RECIPES.invalidateCaches();LegacyCraftingChoices.invalidateIngredientCache();}


 }
 public static byte[] transform(byte[] raw){
  var r=new ClassReader(raw);if(!ORIGINAL.equals(r.getClassName()))return raw;var n=new ClassNode();r.accept(n,0);int b=0,i=0,s=0,returns=0;AbstractInsnNode begin=null,last=null;MethodNode selected=null;
  for(var m:n.methods)if(m.name.equals("registerRecipes")&&m.desc.equals("(Lnet/modificationstation/stationapi/api/event/recipe/RecipeRegisterEvent;)V")){selected=m;for(var ins:m.instructions.toArray()){
   if(ins.getOpcode()==Opcodes.RETURN){returns++;last=ins;}
   if(ins instanceof FieldInsnNode f&&f.getOpcode()==Opcodes.PUTSTATIC&&f.owner.equals(ORIGINAL)&&f.name.equals("registeredRecipes")&&f.desc.equals("Z"))begin=f;
   if(ins instanceof MethodInsnNode c&&c.getOpcode()==Opcodes.INVOKESTATIC&&c.owner.equals(REMOVER)){
    String replacement=null;if(c.name.equals("removeRecipe")&&c.desc.equals("(L"+BLOCK+";)V")){b++;replacement="stockBlock";}else if(c.name.equals("removeRecipe")&&c.desc.equals("(L"+ITEM+";)V")){i++;replacement="stockItem";}else if(c.name.equals("removeSmeltingRecipe")&&c.desc.equals("(I)V")){s++;replacement="stockSmelt";}if(replacement!=null){
      var hook=new InsnList();hook.add(new InsnNode(Opcodes.DUP));hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,replacement,c.desc,false));m.instructions.insertBefore(c,hook);
    }
   }
  }}
  if(selected==null||begin==null||last==null||returns!=2||b!=9||i!=4||s!=2)throw new IllegalStateException("Unreviewed source NFC recipe removal calls "+b+"/"+i+"/"+s+" returns="+returns);
  var first=new InsnList();first.add(new LdcInsnNode(Type.getObjectType(ORIGINAL)));first.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"begin","(Ljava/lang/Class;)V",false));selected.instructions.insert(begin,first);
  var finish=new InsnList();finish.add(new LdcInsnNode(Type.getObjectType(ORIGINAL)));finish.add(new MethodInsnNode(Opcodes.INVOKESTATIC,SELF,"complete","(Ljava/lang/Class;)V",false));selected.instructions.insertBefore(last,finish);
  var w=new ClassWriter(ClassWriter.COMPUTE_MAXS);n.accept(w);return w.toByteArray();
 }
}
