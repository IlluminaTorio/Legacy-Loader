package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.WeakHashMap;import java.util.zip.ZipFile;
import net.minecraft.core.item.material.ArmorMaterial;import net.minecraft.core.util.helper.DamageType;
                                                                                                
                                                                                    
public final class LegacyRedsArmorCompat {
 private LegacyRedsArmorCompat(){}
 private static final WeakHashMap<LegacyModContainer,Boolean> exact=new WeakHashMap<>();
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
 public static synchronized boolean original(LegacyModContainer c){return c!=null&&"redsarmor".equals(c.id)&&exact.computeIfAbsent(c,m->{try(var z=new ZipFile(m.jar)){String root=m.classRoot==null?"":m.classRoot;return hash(z,root+"mod_RedsArmor.class","1258ad287283b1f1bb084a28aa8c4fafc4c01c92abe9bed5c3f706fb364243a6")&&hash(z,root+"ds.class","9e87f228f3286b87757f71f5f84392422c3e7d096b14ff427d6e784bc201127a");}catch(Exception|LinkageError e){return false;}});}
 public static ArmorMaterial balance(ArmorMaterial m){m.withProtectionPercentage(DamageType.COMBAT,30);m.withProtectionPercentage(DamageType.BLAST,35);m.withProtectionPercentage(DamageType.FIRE,25);m.withProtectionPercentage(DamageType.FALL,15);return m;}
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer c){return original(c)&&item.getRenderIndex()==5&&LegacyBuiltinArmor.profile(c.id,item)!=null&&LegacyArmorBridge.patchedStatsFor(c.id,item)==null;}
}
