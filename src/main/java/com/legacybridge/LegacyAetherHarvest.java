package com.legacybridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.block.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.enums.EnumDropCause;
import java.util.Set;
                                                                           
                                                                  
public final class LegacyAetherHarvest{
 private static final Set<String> SOURCES=Set.of("BlockAetherDirt","BlockAetherGrass","BlockAetherLog","BlockAmbrosiumOre","BlockHolystone","BlockQuicksoil","BlockIcestone");
 private static final ThreadLocal<Player> ACTIVE=new ThreadLocal<>();
 public record Drop(int count,int meta){}
 public static boolean hasCustom(String cls){return SOURCES.contains(cls);}
 public static Player enter(String cls,Player p){Player old=ACTIVE.get();if(SOURCES.contains(cls))ACTIVE.set(p);return old;}
 public static void exit(Player old){if(old==null)ACTIVE.remove();else ACTIVE.set(old);}
 private static boolean same(Item held,String owner,String name){
  if(held==null)return false;
  try{var cl=LegacyClassLoader.sharedOrNull();if(cl==null)return false;
   var f=Class.forName(owner,false,cl).getField(name);Object source=f.get(null);
   if(source==held)return true;
   for(var entry:LegacyContentRegistry.items())if(entry.registered&&entry.shimItem==source&&entry.btaItem==held)return true;
  }catch(ReflectiveOperationException|LinkageError absent){}
  return false;
 }
                                                                         
                                                                           
                                                                       
                                                                         
 public static ItemStack[] logDrops(String cls,Block<?> block,World world,int meta,EnumDropCause cause){
  Player p=ACTIVE.get();
  if(!"BlockAetherLog".equals(cls)||p==null||cause!=EnumDropCause.PROPER_TOOL)return null;
  var held=p.getCurrentEquippedItem();Item i=held==null?null:held.getItem();
  boolean skyroot=same(i,"AetherItems","AxeSkyroot")||same(i,"AetherItems","skyrootPaxel")||same(i,"mod_PaxelAetherCompt","skyrootPaxel");
  ItemStack logs=new ItemStack(block,skyroot&&meta!=1?2:1,0);
  if(meta<2||!(same(i,"AetherItems","AxeZanite")||same(i,"AetherItems","AxeGravitite"))||!world.rand.nextBoolean())return new ItemStack[]{logs};
  try{
   Object original=Class.forName("AetherItems",false,LegacyClassLoader.sharedOrNull()).getField("GoldenAmber").get(null);
   for(var e:LegacyContentRegistry.items())if(e.registered&&e.shimItem==original&&e.btaItem instanceof Item amber)
    return new ItemStack[]{logs,new ItemStack(amber,2+world.rand.nextInt(2),0)};
  }catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[aether] original golden amber unavailable: "+failure);}
  return new ItemStack[]{logs};
 }

                                                                         
                                                                           
                                                                          
                                                                    
 public static int icestoneBlockId(World world,int x,int y,int z){
  int legacy=com.legacybridge.bridge.LegacyEngineBridge.getBlockId(world,x,y,z);
  if((legacy==8||legacy==10)&&world.getBlockData(new net.minecraft.core.world.pos.TilePos(x,y,z))==0)return legacy+1;
  return legacy;
 }
 public static Drop adjust(String cls,int meta,int count,int damage,EnumDropCause cause){
  if(!SOURCES.contains(cls))return new Drop(count,damage);
  Player p=ACTIVE.get();if(p==null||cause!=EnumDropCause.PROPER_TOOL)return new Drop(count,0);
  var stack=p.getCurrentEquippedItem();Item item=stack==null?null:stack.getItem();
  boolean paxel=same(item,"AetherItems","skyrootPaxel")||same(item,"mod_PaxelAetherCompt","skyrootPaxel");
  boolean pick=paxel||same(item,"AetherItems","PickSkyroot"),axe=paxel||same(item,"AetherItems","AxeSkyroot"),shovel=paxel||same(item,"AetherItems","ShovelSkyroot");
  boolean twice=switch(cls){case "BlockAetherGrass"->shovel;case "BlockAetherDirt","BlockQuicksoil"->shovel&&meta==0;case "BlockAmbrosiumOre","BlockIcestone"->pick&&meta==0;case "BlockAetherLog"->axe&&meta!=1;case "BlockHolystone"->pick&&(meta==0||meta==2);default->false;};
  return new Drop(twice?count*2:count,cls.equals("BlockHolystone")&&meta>1?2:0);
 }
}
