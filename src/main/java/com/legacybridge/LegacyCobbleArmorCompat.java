package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.IdentityHashMap;
import java.util.zip.ZipFile;
import net.minecraft.core.item.material.ArmorMaterial;
import net.minecraft.core.util.helper.DamageType;
                                                                        
                                                                           
                                                                               
public final class LegacyCobbleArmorCompat {
 private LegacyCobbleArmorCompat(){}
 private static final IdentityHashMap<LegacyModContainer,Boolean> exact=new IdentityHashMap<>();
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
 public static synchronized boolean original(LegacyModContainer c){
  if(c==null||!"cobblearmour".equals(c.id))return false;
  if(exact.containsKey(c))return exact.get(c);
  boolean yes=false;try(var z=new ZipFile(c.jar)){
   String root=c.classRoot==null?"":c.classRoot;
   yes=hash(z,root+"mod_cobbleArmour.class","06c7af1c0a1b4d42a74d7863b03960b6fa3278462666d4593150b2646682353f")&&hash(z,root+"ds.class","6545855b7c3c8168b5ecff5cc21934820db02d368aba638781f49f6219867825");
  }catch(Exception|LinkageError ignored){}
  exact.put(c,yes);return yes;
 }
 public static ArmorMaterial balance(ArmorMaterial material){
  material.withProtectionPercentage(DamageType.COMBAT,20);
  material.withProtectionPercentage(DamageType.BLAST,25);
  material.withProtectionPercentage(DamageType.FIRE,25);
  material.withProtectionPercentage(DamageType.FALL,5);
  return material;
 }
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer c){
  return original(c)&&item.getRenderIndex()==5&&LegacyBuiltinArmor.profile(c.id,item)!=null&&LegacyArmorBridge.patchedStatsFor(c.id,item)==null;
 }
}
