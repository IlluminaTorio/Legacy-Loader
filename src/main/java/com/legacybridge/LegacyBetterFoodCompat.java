package com.legacybridge;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.item.*;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
                                                                           
                                                                          
                                                                                   
public final class LegacyBetterFoodCompat {
 private static volatile boolean enabled;
 private static boolean applied;
 private LegacyBetterFoodCompat(){}
 private static Item[] foods(){return new Item[]{Items.FOOD_APPLE,Items.FOOD_STEW_MUSHROOM,Items.FOOD_BREAD,Items.FOOD_PORKCHOP_RAW,Items.FOOD_PORKCHOP_COOKED,Items.FOOD_APPLE_GOLD,Items.FOOD_FISH_RAW,Items.FOOD_FISH_COOKED,Items.FOOD_COOKIE};}
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"jarmod".equals(c.kind)||c.jar==null)return false;
  try{if(Files.size(c.jar.toPath())!=3482)return false;
   if(!"caf6e0c727b4a78d0ebc2cc05c135aa0e7e920b22f09b58854526b3b75d5ee00".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath())))))return false;
   if(c.displayName==null)c.displayName="BetterFood v1";if(c.version==null||"?".equals(c.version))c.version="1";
   var patch=LegacyConfigManager.patchFor(c.id,c.jar,c.parentJar);if(c.patchVersion==null||(patch.generatedScaffold&&"?".equals(c.patchVersion)))c.patchVersion="1";if(c.description==null)c.description="Stacks food while restricting large stacks from being eaten.";
   enabled=true;Logger.info("[BetterFood] exact original archive activated, native caps wait for Items.init if necessary");applyIfReady();return true;
  }catch(Exception|LinkageError failure){enabled=false;Logger.warn("[BetterFood] exact archive activation failed: "+failure);return false;}
 }
 public static synchronized void applyIfReady(){
  if(!enabled||applied)return;var fs=foods();for(Item it:fs)if(!(it instanceof ItemFood))return;
  for(Item it:fs)it.setMaxStackSize(it==Items.FOOD_COOKIE?8:64);applied=true;
  Logger.info("[BetterFood] exact original base edit applied to "+fs.length+" Beta-native foods, preserving native healing");
 }
 private static boolean sourceFood(Item item){if(!enabled||item==null)return false;for(Item f:foods())if(f==item)return true;return false;}
 public static boolean blocked(ItemStack st,Player player){
  if(st==null||!sourceFood(st.getItem()))return false;
                                                                                  
  st.getItem().setMaxStackSize(64);
  return st.stackSize<=0||(st.getItem()!=Items.FOOD_COOKIE&&st.stackSize>4)||player==null||player.getHealth()>=player.getMaxHealth();
 }
 public static boolean soup(ItemStack st){return enabled&&st!=null&&st.getItem()==Items.FOOD_STEW_MUSHROOM;}
 public static void bowlForRemaining(World world,Player player,ItemStack remaining,int before){
                                                                  
                                                                                   
  if(world==null||world.isClientSide||player==null||before<=1||!soup(remaining)||remaining.stackSize!=before-1)return;
  var bowl=Items.BOWL.getDefaultStack();player.inventory.insertItem(bowl,true);if(bowl.stackSize>0)player.dropPlayerItem(bowl);
 }
}
