package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

                                                                                     
                                                                            
                                                                                  
                                                                             
                                                                                
public final class LegacyDeathChestBaseCompat {
 private static volatile boolean enabled;
 private LegacyDeathChestBaseCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"jarmod".equals(c.kind)||c.jar==null)return false;
  try{
   if(Files.size(c.jar.toPath())!=4190)return false;
   byte[] b=Files.readAllBytes(c.jar.toPath());
   if(!HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b)).equals("eb421daded15d8a73ea0b54d0624b2964e15416aca8a0bf8bc764ad10596657d"))return false;
   enabled=true;Logger.info("[Death Chest] exact original InventoryPlayer.g() adapted to native death drop");return true;
  }catch(Exception e){Logger.warn("[Death Chest] exact adapter activation failed: "+e);return false;}
 }
 private static final int[][] ORDER={{0,0},{-1,0},{1,0},{0,-1},{0,1}};
 public static void beforeDrop(Player player){
  if(!enabled||player==null||player.world==null||player.world.isClientSide)return;
  World w=player.world;
  var main=player.inventory.mainInventory;var armor=player.inventory.armorInventory;
  int chestSlot=-1;net.minecraft.core.block.Block<?> chestBlock=null;
                                                                      
                                                                    
                                                                            
  for(int n=0;n<main.length;n++){ItemStack s=main[n];if(s==null||s.stackSize<=0)continue;
   if(s.getItem()==Blocks.CHEST_LEGACY.asItem())chestBlock=Blocks.CHEST_LEGACY;
   else if(s.getItem()==Blocks.CHEST_PLANKS_OAK.asItem())chestBlock=Blocks.CHEST_PLANKS_OAK;
   if(chestBlock!=null){chestSlot=n;break;}
  }
  if(chestSlot<0)return;
                                                                     
                                                                    
  int x=(int)Math.floor(player.x),z=(int)Math.floor(player.z),y=Math.max(0,Math.min(w.getHeightBlocks()-1,(int)Math.floor(player.y+1.62)-1));
  TilePos place=null;
  for(int[] d:ORDER){var pos=new TilePos(x+d[0],y,z+d[1]);if(w.canBlockIdBePlacedAt(chestBlock.id(),pos,true,Side.BOTTOM)){place=pos;break;}}
  if(place==null)return;
  if(!w.setBlockTypeNotify(place,chestBlock)||!(w.getTileEntity(place) instanceof TileEntityChest chest))return;
                                                                              
  ItemStack payment=main[chestSlot];if(--payment.stackSize==0)main[chestSlot]=null;
  int slot=0;
  for(ItemStack[] inventory:new ItemStack[][]{main,armor}){
   for(int n=0;n<inventory.length&&slot<chest.getContainerSize();n++){
    ItemStack src=inventory[n];
    while(src!=null&&src.stackSize>0&&slot<chest.getContainerSize()){
                                                                           
                                                                           
     if(chest.getItem(slot)!=null){slot++;continue;}
     int moved=Math.min(src.stackSize,chest.getMaxStackSize());ItemStack copy=src.copy();copy.stackSize=moved;
     chest.setItem(slot++,copy);src.stackSize-=moved;
    }
    if(src!=null&&src.stackSize<=0)inventory[n]=null;
   }
  }
  chest.setChanged();
 }
}
