package com.legacybridge;
import java.util.*;
import java.security.MessageDigest;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.DamageType;

                                                                                          
                                                                                              
public final class LegacyPowerArmorCompat {
 private LegacyPowerArmorCompat() {}
 private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
 private static final Map<String,ArmorMaterial> MATERIALS=new HashMap<>();
 public static synchronized boolean original(LegacyModContainer owner){
  if(owner==null||!"powerarmor".equals(owner.id)||owner.jar==null)return false;
  return SOURCE.computeIfAbsent(owner,c->{try(var zip=new java.util.zip.ZipFile(c.jar)){
   String base=c.classRoot==null?"":c.classRoot;var a=zip.getEntry(base+"mod_PowerArmor.class");var b=zip.getEntry(base+"MoareAI/Class/ConfigPowerArmor.class");if(a==null||b==null)return false;
   var sha=MessageDigest.getInstance("SHA-256");var hex=HexFormat.of();return "e68f98ee4ae9202159c9affc803cbd57a59b4d90567510f4a6d7e5f20a336917".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,a))))&&"104f50e745047f04ca55f8e499b12a5ae16e36ea220a044f746eb8cbcc8f14b1".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,b))));
  }catch(Exception e){return false;}});
 }
 private static String role(net.minecraft.src.ItemArmor item,LegacyModContainer owner){
  if(item==null||item.itemName==null||!original(owner))return null;
  String n=item.itemName.toLowerCase(Locale.ROOT).replaceAll("[^a-z]","");String p=n.startsWith("powerarmor")?"power":n.startsWith("reconarmor")?"recon":null;if(p==null)return null;
  String tail=n.substring(p.length()+5);boolean shape=switch(item.getArmorPiece()){case 0->tail.equals("helm")||tail.equals("helmet");case 1->tail.equals("torso");case 2->tail.equals("greaves");case 3->tail.equals("boots");default->false;};return shape?p:null;
 }
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer owner){return role(item,owner)!=null;}
 public static ArmorMaterial material(net.minecraft.src.ItemArmor item,LegacyModContainer owner){String r=role(item,owner);if(r==null)return null;synchronized(MATERIALS){return MATERIALS.computeIfAbsent(r,n->{boolean p=n.equals("power");var m=new ArmorMaterial(NamespaceID.fromPool("legacybridge","powerarmor_"+n),160);m.withProtectionPercentage(DamageType.COMBAT,p?55:45);m.withProtectionPercentage(DamageType.BLAST,p?55:35);m.withProtectionPercentage(DamageType.FIRE,p?75:35);m.withProtectionPercentage(DamageType.FALL,p?55:35);ArmorMaterial.register(m);return m;});}}
 public static String layerAlias(String file){if(file.matches("PowerArmor_[12]\\.png"))return "powerarmor_power"+file.substring(file.lastIndexOf('_'));if(file.matches("ReconArmor_[12]\\.png"))return "powerarmor_recon"+file.substring(file.lastIndexOf('_'));return null;}
}
