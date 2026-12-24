package com.legacybridge;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;
                                                                              
                                                                          
                                                                             
public final class LegacyBlockStackIdentity {
 private LegacyBlockStackIdentity(){}
 public static void normalize(ItemStack stack){
  int id=stack.itemID;if(id<0||id>=Item.itemsList.length)return;
  if(!(Item.itemsList[id] instanceof net.minecraft.src.ItemBlock original))return;
  Object mapped=LegacyContentRegistry.nativeBlockForOriginalItem(original);
  if(mapped instanceof Block<?> b&&b.id()!=id&&b.id()>=0&&b.id()<Item.itemsList.length&&Item.itemsList[b.id()]!=null)stack.itemID=b.id();
 }
}
