package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace;





public final class LegacySandstonePlusCompat {
 private static final String ORIGINAL="cb93c8c8dcd4fd5745dc3d6b07562f44c8101adfbe0e3daad6d722a33268cee4";
 private static final Set<RecipeEntryFurnace> RECIPES=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
 private LegacySandstonePlusCompat(){}
 public static void register(String id,int legacyInput,Object entry){
  if(!"sandstoneplus".equals(id)||legacyInput!=24||!(entry instanceof RecipeEntryFurnace r))return;
  var out=r.getOutput();if(out==null||out.getItem()!=Blocks.GLASS.asItem()||out.getMetadata()!=0||out.stackSize!=4)return;
  for(var c:LegacyModManager.loaded())if(c.active()&&id.equals(c.id)&&c.jar!=null&&c.entryClasses.contains("mod_SandstonePlus"))try{
   if(Files.size(c.jar.toPath())==2059&&ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath()))))){RECIPES.add(r);Logger.info("[Sandstone+] exact original four-glass output capacity and NBT guard");return;}
  }catch(Exception e){Logger.warn("[Sandstone+] exact source gate rejected: "+e);}
 }
 public static boolean validOutput(TileEntityFurnace f){
  if(RECIPES.isEmpty())return true;var input=f.getItem(0);if(input==null||input.getItem()!=Blocks.SANDSTONE.asItem())return true;
  RecipeEntryFurnace winner=null;for(var r:Registries.RECIPES.getAllFurnaceRecipes())if(r!=null&&r.matches(input))winner=r;
  if(!RECIPES.contains(winner))return true;
  var out=winner.getOutput();if(out==null||out.stackSize<=0)return false;var current=f.getItem(2);
  int limit=Math.min(f.getMaxStackSize(),out.getMaxStackSize());
  if(current==null)return out.stackSize<=limit;
  limit=Math.min(limit,current.getMaxStackSize());
  return current.stackSize>0&&current.getItem()==out.getItem()&&current.getMetadata()==out.getMetadata()&&Objects.equals(current.getData(),out.getData())&&(long)current.stackSize+out.stackSize<=limit;
 }
}
