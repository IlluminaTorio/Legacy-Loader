package com.legacybridge;

import java.nio.file.*;
import java.util.Random;
import javax.imageio.ImageIO;
import net.minecraft.core.block.*;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.entity.EntityFallingBlock;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.*;
import net.minecraft.core.enums.EnumDropCause;

                                                                      
                                                                             
public final class LegacySandCastlesCompat {
 private static boolean active;
 private static Block<?> sand,gravel,soul;
 public static boolean active(){return active;}
 public static boolean sand(Object block){return active&&block==sand;}
 public static boolean sandLogic(Object logic){return active&&sand!=null&&logic==sand.getLogic();}
 private static boolean falling(Object logic){return active&&(logic==sand.getLogic()||logic==gravel.getLogic());}
 public static int itemMeta(int meta){return meta==0||meta==15?0:5;}
 public static boolean wet(int meta){return meta>=1&&meta<15;}
 public static Block<?> block(){return sand;}
 public static void writeAssets(Path assets){
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_SandCastles"))try{
   if(c.jar==null||!"e15982b4d83eb28280a92c6d6f7f38e579ad4eaf956cfb6cd5e747d0e3081c75".equals(LegacyArchiveCache.fingerprint(c.jar.toPath())))continue;
   sand=(Block<?>)VanillaBlocks.byLegacyId(12);gravel=(Block<?>)VanillaBlocks.byLegacyId(13);soul=(Block<?>)VanillaBlocks.byLegacyId(88);
   var p=assets.resolve("legacybridge/textures/block");Files.createDirectories(p);
   var img=LegacyTextureBridge.loadImage(c,null,"wetsand.png",false);if(img==null)throw new IllegalStateException("missing original wetsand");
   ImageIO.write(img,"png",p.resolve("sandcastles_wet.png").toFile());
   sand.setTicking(true);var subtypes=net.minecraft.core.item.Item.class.getDeclaredMethod("setHasSubtypes",boolean.class);subtypes.setAccessible(true);subtypes.invoke(sand.asItem(),true);
   active=true;Logger.info("[SandCastles] original wet texture and native stock sand metadata activated");return;
  }catch(Exception e){Logger.warn("[SandCastles] exact source setup "+e);}
 }
 private static TilePos at(TilePosc p,int x,int y,int z){return new TilePos(p.x()+x,p.y()+y,p.z()+z);}
 private static boolean is(World w,TilePosc p,Block<?> b){return w.getBlockType(p)==b;}
 private static boolean sandAt(World w,TilePosc p){return is(w,p,sand);}
 private static boolean water(World w,TilePosc p){Block<?> b=w.getBlockType(p);return b==VanillaBlocks.byLegacyId(8)||b==VanillaBlocks.byLegacyId(9);}
 private static boolean waterNearby(World w,TilePosc p){for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++)if(water(w,at(p,x,y,z)))return true;return false;}
 public static void placed(Object logic,World w,TilePosc p){if(sandLogic(logic)&&waterNearby(w,p))w.setBlockDataNotify(p,5);}
 private static void moisten(World w,TilePosc p){
  for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)for(int z=-1;z<=1;z++){
   TilePos a=at(p,x,y,z);Block<?> b=w.getBlockType(a);int data=w.getBlockData(p);
   if(water(w,a)){if(data!=5)w.setBlockDataNotify(p,5);return;}
   if((data!=15&&data!=0&&b==VanillaBlocks.byLegacyId(10))||b==VanillaBlocks.byLegacyId(11)||b==VanillaBlocks.byLegacyId(51)){
    if(data!=0)w.setBlockDataNotify(p,0);return;
   }
  }
 }
 private static boolean hanging(World w,TilePosc p){
  int[][] dirs={{-1,0},{1,0},{0,-1},{0,1}};
  for(int i=0;i<4;i++)if(sandAt(w,at(p,dirs[i][0],0,dirs[i][1]))){
   if(sandAt(w,at(p,dirs[i][0],-1,dirs[i][1])))return true;
   for(int j=i+1;j<4;j++)if(sandAt(w,at(p,dirs[j][0],0,dirs[j][1])))return true;
  }
  return false;
 }
 private static boolean below(World w,TilePosc p){Block<?> b=w.getBlockType(p);return b==Blocks.AIR||b.hasTag(BlockTags.PLACE_OVERWRITES);}
 public static boolean tick(Object logic,World w,TilePosc p,Random rand){
  if(!falling(logic))return false;
  Block<?> b=w.getBlockType(p);if(b!=sand&&b!=gravel)return true;
  boolean isSand=b==sand;
  if(isSand){
   moisten(w,p);int data=w.getBlockData(p);var info=new net.minecraft.src.WorldInfo();info.bindWorld(w);
   if(rand.nextInt(10)==0&&wet(data)&&!waterNearby(w,p)&&!info.getRaining()){
    w.setBlockDataNotify(p,data-1<=0?15:data-1);return true;
   }
  }
  int meta=w.getBlockData(p);
  for(int[] d:new int[][]{{-1,0},{1,0},{0,-1},{0,1}})if(is(w,at(p,d[0],0,d[1]),soul))return true;
  if(isSand&&meta>0&&hanging(w,p))return true;
  if(p.y()>=0&&below(w,at(p,0,-1,0))){
   if(BlockLogicFallingBlock.fallInstantly||!w.areBlocksLoaded(at(p,-32,-32,-32),at(p,32,32,32))){
    w.setBlockTypeNotify(p,Blocks.AIR);TilePos q=at(p,0,0,0);
    while(q.y()>0&&below(w,at(q,0,-1,0)))q.down();
    if(q.y()>0)w.setBlockTypeDataNotify(q,b,meta);
   }else{
    var entity=new EntityFallingBlock(w,p.x()+.5,p.y()+.5,p.z()+.5,b.id(),isSand&&meta==15?0:meta,null);
    w.entityJoinedWorld(entity);
   }
  }
  return true;
 }
 public static ItemStack[] drops(Object logic,EnumDropCause cause,int meta){
  return sandLogic(logic)?new ItemStack[]{new ItemStack(sand,1,itemMeta(meta))}:null;
 }
}
