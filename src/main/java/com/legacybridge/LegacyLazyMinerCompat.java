package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;

                                                                            
                                                                            
                                                                      
                                                                        
                                                
public final class LegacyLazyMinerCompat {
 private static final String ORIGINAL="32657f6e5a03e5db828574bc57e2af952f1e1326921a7a51c3b78b3b7094f7bd",CLASS="19ea089d768fcfdeded67be79e6cb56d0bcf86df775bbcf13bf00c4f22882777";
 private static volatile LegacyModContainer owner;
 private static boolean applied;
 private static final Set<RecipeEntryCrafting<?,?>> SOURCE=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
 private record Ingredient(int legacyId,int metadata){}
 private record Spec(String key,int output,String[] rows,Map<Character,Ingredient> symbols){}
 private record NativeSpec(String key,RecipeEntryCraftingShaped entry){}
 private LegacyLazyMinerCompat(){}
 private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
 public static synchronized boolean activate(LegacyModContainer c){
  if(c==null||!"lazy_miner_exchange_b173".equals(c.id)||!"jarmod".equals(c.kind))return false;
  try(var zip=new ZipFile(c.jar)){
   if(Files.size(c.jar.toPath())!=5408||!ORIGINAL.equals(hash(Files.readAllBytes(c.jar.toPath()))))return false;
   var e=zip.getEntry("Classes/hk.class");if(e==null||!CLASS.equals(hash(LegacyArchiveLayout.readClass(zip,e))))return false;
   owner=c;c.version="Beta 1.7.3";Logger.info("[LazyMiner] exact original optional CraftingManager recipe delta active (intentionally cheat recipes)");return true;
  }catch(Exception|LinkageError failure){return false;}
 }
 public static boolean active(){return owner!=null;}
 public static boolean originalRecipe(RecipeEntryCrafting<?,?> e){return SOURCE.contains(e);}
 public static int registeredCount(){return SOURCE.size();}
 private static Ingredient b(int id){return new Ingredient(id,-1);}private static Ingredient i(int id){return new Ingredient(id,0);}private static Ingredient i(int id,int data){return new Ingredient(id,data);}
 private static Spec s(String key,int out,String[] rows,Map<Character,Ingredient> ingredients){return new Spec(key,out,rows,ingredients);}
 private static Spec one(String key,int out,Ingredient in){return s(key,out,new String[]{"#"},Map.of('#',in));}
 private static Spec two(String key,int out,Ingredient in){return s(key,out,new String[]{"##"},Map.of('#',in));}
 private static List<Spec> authored(){return List.of(
  s("replacement_tnt",46,new String[]{"X#X","#X#","X#X"},Map.of('X',i(289),'#',b(12))),
  s("replacement_ladder",65,new String[]{"# #","###","# #"},Map.of('#',i(280))),
  s("replacement_trapdoor",96,new String[]{"###","###"},Map.of('#',b(5))),
  one("replacement_planks",5,b(17)),
  s("replacement_torch_coal",50,new String[]{"X","#"},Map.of('X',i(263),'#',i(280))),
  s("replacement_torch_charcoal",50,new String[]{"X","#"},Map.of('X',i(263,1),'#',i(280))),
  s("replacement_rail",66,new String[]{"X X","X#X","X X"},Map.of('X',i(265),'#',i(280))),
  s("replacement_powered_rail",27,new String[]{"X X","X#X","XRX"},Map.of('X',i(266),'#',i(280),'R',i(331))),
  s("replacement_detector_rail",28,new String[]{"X X","X#X","XRX"},Map.of('X',i(265),'#',b(70),'R',i(331))),
  s("replacement_pumpkin_lantern",91,new String[]{"A","B"},Map.of('A',b(86),'B',b(50))),
  s("replacement_dispenser",23,new String[]{"###","#X#","#R#"},Map.of('#',b(4),'X',i(261),'R',i(331))),
  s("replacement_piston",33,new String[]{"TTT","#X#","#R#"},Map.of('T',b(5),'#',b(4),'X',i(265),'R',i(331))),
  s("replacement_sticky_piston",29,new String[]{"S","P"},Map.of('S',i(341),'P',b(33))),
  one("exchange_00_dirt",3,b(3)),two("exchange_01_cobblestone",4,b(3)),one("exchange_02_stone",1,b(4)),
  one("exchange_03_coal",263,b(1)),one("exchange_04_iron",265,i(263)),one("exchange_05_gold",266,i(265)),
  one("exchange_06_diamond",264,i(266)),two("exchange_07_redstone",331,i(264)),one("exchange_08_ore_coal",16,i(331)),
  one("exchange_09_ore_iron",15,b(16)),one("exchange_10_ore_gold",14,b(15)),one("exchange_11_ore_diamond",56,b(14)),
  one("exchange_12_ore_redstone",73,b(56)),two("exchange_13_log",17,b(4)),one("exchange_14_planks",5,b(17)),
  one("exchange_15_sand",12,b(5)),one("exchange_16_glass",20,b(12)),one("exchange_17_sponge",19,b(20)),
  one("exchange_18_leaves",18,b(19)),one("exchange_19_obsidian",49,b(73)),one("exchange_20_bedrock",7,b(49))
 );}
 private static ItemStack stack(int id,int quantity,int data){
  if(id<256){Object nativeBlock=VanillaBlocks.byLegacyId(id);if(!(nativeBlock instanceof Block<?> b)||b.asItem()==null)throw new IllegalStateException("missing native block "+id);return new ItemStack(b.asItem(),quantity,data);}
  Object nativeItem=VanillaItems.resolve(id);if(!(nativeItem instanceof Item item))throw new IllegalStateException("missing native item "+id);return new ItemStack(item,quantity,data);
 }
 private static RecipeSymbol symbol(char c,Ingredient in){
                                                                            
                                                                             
                                                                      
  if(in.legacyId()==17&&in.metadata()<0)return new RecipeSymbol(List.of(new ItemStack(Blocks.LOG_OAK.asItem(),1,-1),new ItemStack(Blocks.LOG_PINE.asItem(),1,-1),new ItemStack(Blocks.LOG_BIRCH.asItem(),1,-1)));
  return new RecipeSymbol(c,stack(in.legacyId(),1,in.metadata()));
 }
 public static synchronized void flush(){
  if(owner==null||applied||!VanillaItems.ready()||!VanillaBlocks.ready()||Registries.RECIPES==null)return;
  List<NativeSpec> prepared=new ArrayList<>();
  try{
   for(Spec spec:authored()){
    int height=spec.rows().length,width=spec.rows()[0].length();RecipeSymbol[] grid=new RecipeSymbol[width*height];Map<Character,RecipeSymbol> used=new HashMap<>();
    for(int y=0;y<height;y++)for(int x=0;x<width;x++){char c=spec.rows()[y].charAt(x);if(c!=' ')grid[y*width+x]=used.computeIfAbsent(c,k->symbol(k,spec.symbols().get(k)));}
    var result=stack(spec.output(),64,0);var entry=new RecipeEntryCraftingShaped(width,height,grid,result,false,true);
    prepared.add(new NativeSpec(owner.id+":workbench/"+spec.key(),entry));
   }
  }catch(RuntimeException|LinkageError unavailable){Logger.warn("[LazyMiner] exact base edit recipes not ready: "+unavailable);return;}
  LegacyContentRegistry.registerNamespace(owner.id);
  for(var spec:prepared){Registries.RECIPES.WORKBENCH.register(spec.key(),spec.entry());SOURCE.add(spec.entry());LegacyCraftingChoices.register(spec.entry());}
  Registries.RECIPES.invalidateCaches();applied=true;Logger.info("[LazyMiner] registered 34 exact source recipe entries (13 quantity replacements +21 conversions, including original identical duplicate)");
 }
}
