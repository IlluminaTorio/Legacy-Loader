package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.WeakHashMap;import java.util.zip.ZipFile;
import org.objectweb.asm.*;import org.objectweb.asm.commons.*;
import net.minecraft.core.item.Item;import net.minecraft.core.item.material.ArmorMaterial;import net.minecraft.core.util.helper.DamageType;import net.minecraft.core.util.collection.NamespaceID;
                                                                                 
                                                                                   
                                                                                    
public final class LegacyDirtArmorCompat {
 private LegacyDirtArmorCompat(){}
 private static final String ORIGINAL="mod_Armor",RENAMED="mod_DirtArmor";
 private static final WeakHashMap<LegacyModContainer,Boolean> exact=new WeakHashMap<>();
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
 public static boolean verified(ZipFile z){try{return hash(z,"mod_Armor.class","84771b16f882621657f1f96c937224a9206394dcc73a75942068a3edb0aed443")&&hash(z,"ds.class","b8d2e82de44624aad43a0a6337a5d42493c88e6c145ddf4415a8cf77978bdeff");}catch(Exception|LinkageError e){return false;}}
 public static synchronized boolean original(LegacyModContainer c){return c!=null&&"dirtarmor".equals(c.id)&&exact.computeIfAbsent(c,m->{try(var z=new ZipFile(m.jar)){return verified(z);}catch(Exception|LinkageError e){return false;}});}
 public static String outputName(String n){return "mod_Armor.class".equals(n)?"mod_DirtArmor.class":n;}
 public static byte[] transform(byte[] raw){var r=new ClassReader(raw);if(!ORIGINAL.equals(r.getClassName()))return raw;var w=new ClassWriter(0);r.accept(new ClassRemapper(w,new Remapper(){@Override public String map(String n){return ORIGINAL.equals(n)?RENAMED:n;}}),0);return w.toByteArray();}
 public static ArmorMaterial balance(ArmorMaterial m){m.withProtectionPercentage(DamageType.COMBAT,10);m.withProtectionPercentage(DamageType.BLAST,10);m.withProtectionPercentage(DamageType.FIRE,5);m.withProtectionPercentage(DamageType.FALL,15);return m;}
 public static boolean directWeight(net.minecraft.src.ItemArmor item,LegacyModContainer c){return original(c)&&item.getRenderIndex()==5&&LegacyBuiltinArmor.profile(c.id,item)!=null&&LegacyArmorBridge.patchedStatsFor(c.id,item)==null;}
 public static void registerLegacyAlias(LegacyContentRegistry.PendingItem p){
  if(p==null||!"dirtarmor".equals(p.modId)||!(p.shimItem instanceof net.minecraft.src.ItemArmor a)||a.getRenderIndex()!=5||!(p.btaItem instanceof Item it))return;
  LegacyModContainer c=BridgeRuntime.owner(null);if(!original(c))for(var m:LegacyModManager.loaded())if(original(m)){c=m;break;}
  if(!original(c))return;
  String expected=switch(a.getArmorPiece()){case 0->"ajsdf_6002";case 1->"asdf_6000";case 2->"ajsfdf_6003";case 3->"ajsfdgf_6004";default->"";};
  if(!expected.equals(p.slug))return;
  var key=new NamespaceID("armor","item/"+expected).makePermanent();Object old=Item.itemsMap.putIfAbsent(key,it);if(old==null||old==it)Item.nameToIdMap.putIfAbsent("item.armor."+expected,it.id);else Logger.warn("[dirtarmor] old item alias already occupied; left it untouched: "+key);
 }
}
