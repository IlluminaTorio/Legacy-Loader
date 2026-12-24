package com.legacybridge.bridge;
import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.entity.animal.MobWolf;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
                                                                          
                                                           
public final class LegacyWolfFoodCompat {
 private LegacyWolfFoodCompat(){}
 public static Boolean interact(MobWolf wolf,Player player){
  if(!wolf.isWolfTamed()||wolf.getHealth()>=wolf.getMaxHealth()||wolf.getHealth()<=0)return null;
  ItemStack stack=player.inventory.getCurrentItem();if(stack==null||stack.stackSize<=0)return null;
  for(var p:LegacyContentRegistry.items()){
   if(!p.registered||p.btaItem!=stack.getItem()||!(p.shimItem instanceof net.minecraft.src.ItemFood f)||!f.getIsWolfsFavoriteMeat())continue;
   if(player.getGamemode().hasBlockConsumption()&&--stack.stackSize<=0)player.inventory.setItem(player.inventory.getCurrentSlot(),null);
   wolf.heal(3);return true;
  }
  return null;
 }
}
