package com.legacybridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.HumanArmorShape;

                                                                        
                                                                              
public final class LegacySlimeBootsCompat {
 private static Object boots;
 private static boolean scanned;
 private static void resolve(){
  scanned=true;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_slimeBoots"))try{
   String sha=LegacyArchiveCache.fingerprint(c.jar.toPath());
   if(!sha.equals("9f095f8fbdcdb3e2e29b120995e457c66d75328d7a1f391c9ca642683db1f589")&&!sha.equals("d43cc24bf05553c25f8297ce2a69bc59ae1382756fde69741e28d89cc7ff94e4"))continue;
   boots=m.getClass().getField("bootsSlime").get(null);return;
  }catch(Exception e){Logger.warn("[SlimeBoots] exact item lookup "+e);}
 }
 public static boolean item(Object item){if(!scanned)resolve();return boots!=null&&item==boots;}
 public static boolean equipped(Player p){if(p==null)return false;var s=p.inventory.armorItemInSlot(HumanArmorShape.BOOTS);return s!=null&&item(s.getItem());}
 public static float fall(Player p,float distance){return equipped(p)?(float)Math.floor(distance*.5d):distance;}
 public static void jump(Player p){if(equipped(p)&&!p.hasNoPhysics())p.yd*=1.4d;}
}
