package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.block.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

                                                                              
                                                                                 
                                                                               
public final class LegacyDoubleDoorCompat {
 private static volatile boolean enabled;
 private static final String ORIGINAL="a18e43bf04fbd7eaebf45c3094a074c0f90c63122ad4c2db2408db674c4959c5";
 private static final ThreadLocal<Boolean> updating=new ThreadLocal<>();
 private LegacyDoubleDoorCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"jarmod".equals(c.kind)||c.jar==null)return false;
  try{if(Files.size(c.jar.toPath())!=11399)return false;
   if(!ORIGINAL.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath())))))return false;
   enabled=true;Logger.info("[DoubleDoor] exact original client/server base edits adapted to native door/trapdoor transitions");return true;
  }catch(Exception e){Logger.warn("[DoubleDoor] exact archive activation failed: "+e);return false;}
 }
 private static TilePos at(TilePosc p,int dx,int dy,int dz){return new TilePos(p.x()+dx,p.y()+dy,p.z()+dz);}
 private static boolean pair(int self,int other,int d){
  self&=3;other&=3;
  return switch(d){case 0->self==0&&other==3||self==1&&other==2;
   case 1->self==2&&other==3||self==1&&other==0;
   case 2->self==3&&other==0||self==2&&other==1;
   case 3->self==3&&other==2||self==0&&other==1;default->false;};
 }
 private static Block<?> top(Block<?> b){if(b==Blocks.DOOR_PLANKS_OAK_BOTTOM)return Blocks.DOOR_PLANKS_OAK_TOP;if(b==Blocks.DOOR_IRON_BOTTOM)return Blocks.DOOR_IRON_TOP;return null;}
 private static boolean valid(World w,TilePosc p,Block<?> b,Block<?> upper){return w.getBlockType(p)==b&&w.getBlockType(at(p,0,1,0))==upper;}
 private static final int[][] DOOR_DIR={{1,0,3},{-1,0,1},{0,1,0},{0,-1,2}};
 public static void doorChanged(World w,TilePosc p){
  if(!enabled||w==null||w.isClientSide||Boolean.TRUE.equals(updating.get()))return;
  Block<?> b=w.getBlockType(p),upper=top(b);if(upper==null||!valid(w,p,b,upper))return;
  int data=w.getBlockData(p);boolean open=BlockLogicDoor.isOpen(data);
  updating.set(true);
  try{for(int[] d:DOOR_DIR){TilePos other=at(p,d[0],0,d[1]);if(!valid(w,other,b,upper))continue;
    int a=w.getBlockData(other),t=w.getBlockData(at(other,0,1,0));
                                                                              
                                                                                
    if(!pair(data,a,d[2])||((data^a)&8)==0||((a^t)&11)!=0||BlockLogicDoor.isOpen(a)==open)continue;
    w.setBlockDataNotify(at(other,0,1,0),t^4);w.setBlockDataNotify(other,a^4);
    w.markBlocksDirty(other,at(other,0,1,0));w.playBlockEvent(other,1003,0);
   }}finally{updating.remove();}
 }
 public static void trapChanged(World w,TilePosc p){
  if(!enabled||w==null||w.isClientSide||Boolean.TRUE.equals(updating.get())||w.getBlockType(p)!=Blocks.TRAPDOOR_PLANKS_OAK)return;
  int a=w.getBlockData(p);TilePos other=switch(a&3){case 0->at(p,0,0,-1);case 1->at(p,0,0,1);case 2->at(p,-1,0,0);default->at(p,1,0,0);};
  if(w.getBlockType(other)!=Blocks.TRAPDOOR_PLANKS_OAK)return;
  int b=w.getBlockData(other);
                                                                          
                                                                              
  if(((a^b)&10)!=0||((a^b)&4)==0)return;
  updating.set(true);
  try{w.setBlockDataNotify(other,b^4);w.playBlockEvent(other,1003,0);}
  finally{updating.remove();}
 }
}
