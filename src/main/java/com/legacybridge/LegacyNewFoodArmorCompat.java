package com.legacybridge;
import java.util.*;import java.util.zip.ZipFile;import java.security.MessageDigest;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.helper.DamageType;
                                                                            
                                                                                
public final class LegacyNewFoodArmorCompat {
 private LegacyNewFoodArmorCompat(){}
 private static final Map<LegacyModContainer,Boolean> SOURCE=new WeakHashMap<>();
 private static final Map<String,ArmorMaterial> MATERIALS=new HashMap<>();
 public static synchronized boolean original(LegacyModContainer c){return c!=null&&"something".equals(c.id)&&c.jar!=null&&SOURCE.computeIfAbsent(c,m->{try(var zip=new ZipFile(m.jar)){String root=m.classRoot==null?"":m.classRoot;var a=zip.getEntry(root+"mod_Something.class");var b=zip.getEntry(root+"ds.class");if(a==null||b==null)return false;var sha=MessageDigest.getInstance("SHA-256");var hex=HexFormat.of();return "c456895629761e210a5f7d60445aa7859968e063405f9407bb437322568fd943".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,a))))&&"b483c31518da3b1a7aabee64b89178b0ebf02d6ac6fc55b461fb21b0a38349ab".equals(hex.formatHex(sha.digest(LegacyArchiveLayout.readClass(zip,b))));}catch(Exception e){return false;}});}
 private static String role(net.minecraft.src.ItemArmor item,LegacyModContainer c){if(item==null||item.getClass()!=net.minecraft.src.ItemArmor.class||!original(c))return null;int slot=item.getArmorPiece();if(slot<0||slot>=4)return null;
                                                                               
                                                                               
                                                                         
  if(item.getRenderIndex()==3&&item.legacyId==3004+slot)return "stone";
  if(item.getRenderIndex()==4&&item.legacyId==3008+slot)return "redstone";
  return null;
 }
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer c){return role(item,c)!=null;}
 public static ArmorMaterial material(net.minecraft.src.ItemArmor item,LegacyModContainer c){String r=role(item,c);if(r==null)return null;synchronized(MATERIALS){return MATERIALS.computeIfAbsent(r,n->{boolean stone=n.equals("stone");var m=new ArmorMaterial(NamespaceID.fromPool("legacybridge","something_"+n),160);m.withProtectionPercentage(DamageType.COMBAT,stone?25:30);m.withProtectionPercentage(DamageType.BLAST,stone?30:35);m.withProtectionPercentage(DamageType.FIRE,stone?30:25);m.withProtectionPercentage(DamageType.FALL,stone?5:15);ArmorMaterial.register(m);return m;});}}
 public static String layerAlias(String file){return file.matches("(stone|redstone)_[12]\\.png")?"something_"+file:null;}
}
