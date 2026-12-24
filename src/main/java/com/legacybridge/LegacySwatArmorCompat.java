package com.legacybridge;
import java.util.*;
import java.security.MessageDigest;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.helper.DamageType;

                                                                                                    
public final class LegacySwatArmorCompat {
 private LegacySwatArmorCompat() {}
 private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
 public static synchronized boolean original(LegacyModContainer owner){
  if(owner==null||!"swat".equals(owner.id)||owner.jar==null)return false;
  return SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
   String base=c.classRoot==null?"":c.classRoot;var a=zip.getEntry(base+"mod_Swat.class");var b=zip.getEntry(base+"ds.class");if(a==null||b==null)return false;
   var sha=MessageDigest.getInstance("SHA-256");var hex=HexFormat.of();return "973b02c6a911b91347dc19944b5342a0d31c6253df41155f49f73154323d384d".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,a))))&&"0320859d02d2f2b15c04b103d8b2b4b7908b09fc8cb9f1439daf95fc86b6eebc".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,b))));
  }catch(Exception e){return false;}});
 }
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer owner){return item!=null&&item.getRenderIndex()==5&&original(owner);}
 public static void balance(ArmorMaterial material){material.withProtectionPercentage(DamageType.COMBAT,50);material.withProtectionPercentage(DamageType.BLAST,80);material.withProtectionPercentage(DamageType.FIRE,70);material.withProtectionPercentage(DamageType.FALL,45);}
 public static java.awt.image.BufferedImage layer(LegacyModContainer owner,String file){if(!original(owner)||!(file.equals("swat_1.png")||file.equals("swat_2.png")))return null;try(var zip=new java.util.zip.ZipFile(owner.jar)){String root=owner.classRoot==null?"":owner.classRoot;var e=zip.getEntry(root+"PUT IN ARMOR FOLDER/"+file);if(e==null)e=zip.getEntry("PUT IN ARMOR FOLDER/"+file);if(e!=null)try(var in=zip.getInputStream(e)){return javax.imageio.ImageIO.read(in);}}catch(Exception ignored){}return null;}
}
