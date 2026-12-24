package com.legacybridge;
import java.util.*;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
                                                                          
                                                                               
                                                                             
                                                                          
public final class LegacyObsidianToolsCompat {
 private LegacyObsidianToolsCompat(){}
 private static final String SHA="26cffec05c6e3a422a9b4567f34ee72346848a22addd3e59d6f8d10a3e4f95e0";
 private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
 private static final int[] IDS={129,135,142,155,161,167};
 private static final String[] NAMES={"Obsidian wood ingot","Obsidian stone ingot","Obsidian iron ingot","Obsidian gold ingot","Obsidian diamond ingot","pure Obsidian ingot"};
 private record Pair(LegacyContentRegistry.PendingItem old,LegacyContentRegistry.PendingItem canonical){}
 private static synchronized boolean original(LegacyModContainer c){return c!=null&&c.jar!=null&&c.entryClasses.contains("mod_Item7")&&c.entryClasses.contains("mod_tools")&&SOURCE.computeIfAbsent(c,m->{try{return SHA.equals(LegacyArchiveCache.fingerprint(m.jar.toPath()));}catch(Exception failure){return false;}});}
 private static boolean owner(String mod){if(mod==null)return false;for(var c:LegacyModManager.loaded())if(mod.equals(c.id)&&original(c))return true;return false;}
 private static Pair pair(String mod,int k){
  if(k<0||k>=IDS.length||!owner(mod))return null;
  LegacyContentRegistry.PendingItem old=null,canonical=null;String stem="obingot"+(k+2)+"_"+IDS[k];
  for(var p:LegacyContentRegistry.items())if(p.registered&&mod.equals(p.modId)&&p.legacyId==IDS[k]&&p.shimItem!=null&&p.shimItem.getClass().getName().equals("Itemobingot"+(k+2))&&p.btaItem instanceof Item){
    if(stem.equals(p.slug))old=p;else if((stem+"_2").equals(p.slug))canonical=p;
  }
  return old!=null&&canonical!=null&&old.btaItem!=canonical.btaItem?new Pair(old,canonical):null;
 }
 private static Pair pair(String mod,Item item){if(item==null||!owner(mod))return null;for(int k=0;k<IDS.length;k++){Pair p=pair(mod,k);if(p!=null&&(p.old.btaItem==item||p.canonical.btaItem==item))return p;}return null;}
 public static void prepare(){for(var c:LegacyModManager.loaded())if(original(c))for(int k=0;k<IDS.length;k++){
   Pair p=pair(c.id,k);if(p==null)continue;var old=(net.minecraft.src.Item)p.old.shimItem;var canonical=(net.minecraft.src.Item)p.canonical.shimItem;old.iconIndex=canonical.iconIndex;
   LegacyContentRegistry.addName(old,NAMES[k]);Logger.info("[obsidian-tools] restored old source ingot alias "+p.old.slug+" / "+p.canonical.slug);
  }}
 public static boolean redundantAlias(LegacyContentRegistry.PendingItem item){if(item==null||!owner(item.modId))return false;for(int k=0;k<IDS.length;k++){Pair p=pair(item.modId,k);if(p!=null&&p.old==item)return true;}return false;}
 public static ItemStack output(String mod,ItemStack stack){if(stack==null)return null;Pair p=pair(mod,stack.getItem());if(p==null||p.canonical.btaItem==stack.getItem())return stack;return new ItemStack((Item)p.canonical.btaItem,stack.stackSize,stack.getMetadata());}
 public static RecipeSymbol ingredient(String mod,ItemStack stack){if(stack==null)return null;Pair p=pair(mod,stack.getItem());if(p==null)return null;return new RecipeSymbol(List.of(new ItemStack((Item)p.canonical.btaItem,1,stack.getMetadata()),new ItemStack((Item)p.old.btaItem,1,stack.getMetadata())));}
}
