package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.zip.ZipFile;
import net.minecraft.core.entity.Mob;import net.minecraft.core.block.Blocks;import net.minecraft.core.util.helper.MathHelper;
                                                                   
                                                                             
public final class LegacyOldLaddersCompat {
 private static volatile boolean active;
 private LegacyOldLaddersCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"old_ladders_b1".equals(c.id)||c.jar==null)return false;
  try(var z=new ZipFile(c.jar)){var e=z.getEntry("ls.class");if(e==null)return false;
   String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
   if(!"748b12509cb235678cfc3243d0f4d4594d186ea8ba8d700419abb9259461f7c3".equals(sha))return false;
   active=true;Logger.info("[OldLadders] exact original one-block ladder gap predicate active");return true;
  }catch(Exception|LinkageError err){return false;}
 }
 public static boolean above(Mob mob){
  if(!active||mob==null||mob.world==null||mob.bb==null)return false;
  int x=MathHelper.floor(mob.x),y=MathHelper.floor(mob.bb.minY)+1,z=MathHelper.floor(mob.z);
  return mob.world.getBlock(x,y,z)==Blocks.LADDER_OAK;
 }
}
