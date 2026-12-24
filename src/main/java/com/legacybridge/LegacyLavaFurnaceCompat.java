package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.zip.ZipFile;
import net.minecraft.core.block.Blocks;import net.minecraft.core.block.entity.TileEntityFurnace;import net.minecraft.core.world.pos.TilePos;
                                                                            
                                                                             
                                                                          
public final class LegacyLavaFurnaceCompat {
 private LegacyLavaFurnaceCompat(){}
 private static volatile boolean active;
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"lavafurnace_b173".equals(c.id)||c.jar==null)return false;
  try(var z=new ZipFile(c.jar)){
   var e=z.getEntry("LavaFurnace/minecraft jar/sk.class");if(e==null)return false;
   String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
   if(!"15918d781deb8250f5a3635102f364cf768300b7b111f79547b3e89b760632e2".equals(sha))return false;
   active=true;Logger.info("[LavaFurnace] exact source base edit active for native furnace heat fallback");return true;
  }catch(Exception|LinkageError err){return false;}
 }
 public static boolean active(){return active;}
 public static void fallbackHeat(TileEntityFurnace f,boolean canSmelt){
  if(!active||!canSmelt||f==null||f.currentBurnTime!=0||f.worldObj==null||f.tilePos==null)return;
  var w=f.worldObj;var p=f.tilePos;if(w.isClientSide||w.getTileEntity(p)!=f)return;
  var below=w.getBlockType(new TilePos(p.x(),p.y()-1,p.z()));
                                                                        
                                                                          
  boolean heat=below==Blocks.FLUID_LAVA_FLOWING||below==Blocks.FLUID_LAVA_STILL
    ||w.getBlockType(new TilePos(p.x()-1,p.y(),p.z()))==Blocks.FLUID_LAVA_STILL
    ||w.getBlockType(new TilePos(p.x()+1,p.y(),p.z()))==Blocks.FLUID_LAVA_STILL
    ||w.getBlockType(new TilePos(p.x(),p.y(),p.z()-1))==Blocks.FLUID_LAVA_STILL
    ||w.getBlockType(new TilePos(p.x(),p.y(),p.z()+1))==Blocks.FLUID_LAVA_STILL;
  if(heat){f.currentBurnTime=200;f.maxBurnTime=200;f.setChanged();}
 }
}
