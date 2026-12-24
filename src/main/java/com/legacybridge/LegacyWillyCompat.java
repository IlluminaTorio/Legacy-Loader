package com.legacybridge;

import java.util.ArrayList;
import java.util.Set;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.block.Block;

                                                                           
                                                                            
                                                                        
                                                                        
public final class LegacyWillyCompat {
 private static final Set<String> CRATES=Set.of("BlockZombie","BlockCreeper","BlockChicken","BlockSheep","BlockCow","BlockGhast","BlockPig","BlockPigZombie","BlockSkeleton","BlockSlime","BlockSpider","BlockSquid","BlockWolf","BlockEmpty");
 public static ItemStack[] drops(net.minecraft.src.Block shim,World world,int meta){
  if(!CRATES.contains(shim.getClass().getName()))return null;
  var owner=BridgeRuntime.ownerOfClass(shim.getClass().getName());if(owner==null||!"willy".equals(owner.id))return null;
  int count=shim.quantityDropped(world.rand);ArrayList<ItemStack> out=new ArrayList<>();
  for(int roll=0;roll<count;roll++){
   var selected=LegacyDropProvenance.query(()->shim.idDropped(meta,world.rand));int id=selected.id();if(id<=0)continue;if(selected.exact()){var stack=selected.stack(1,shim.damageDropped(meta));if(stack!=null)out.add(stack);continue;}Object obj=LegacyIdMap.blockHandleById(owner.id,id);
   if(!(obj instanceof Block<?>))obj=LegacyIdMap.itemById(owner.id,id);
   if(obj==null)obj=id<256?VanillaBlocks.byLegacyId(id):VanillaItems.byLegacyId(id);
   if(obj instanceof net.minecraft.src.Item legacy)obj=legacy.toCore();
   if(obj instanceof Block<?> b){Item i=b.asItem();if(i!=null)out.add(new ItemStack(i,1,shim.damageDropped(meta)));}
   else if(obj instanceof Item i&&i.id>=0&&i.id<Item.itemsList.length&&Item.itemsList[i.id]==i)out.add(new ItemStack(i,1,shim.damageDropped(meta)));
  }
  return out.toArray(ItemStack[]::new);
 }
}
