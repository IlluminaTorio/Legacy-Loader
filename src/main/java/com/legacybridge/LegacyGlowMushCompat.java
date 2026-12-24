package com.legacybridge;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
                                                                        
                                                                             
public final class LegacyGlowMushCompat {
 private static final String MOD="c1f4ada09eefab13619cc5b26a5025ea9e1fd05ed002a2c57be59d1a152c0409";
 private static final String POISON="b84b89db64018f4b455cf315ad4afca95b45c2ba695ae5c4aec898bccc0bf2ac";
 private LegacyGlowMushCompat(){}
 private static boolean hash(ZipFile zip,String path,String expected)throws Exception{var e=zip.getEntry(path);if(e==null)return false;try(var in=zip.getInputStream(e)){return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes())));}}
 public static boolean exactPoison(LegacyContentRegistry.PendingBlock p){
  if(p==null||!p.registered||!"caveshroom".equals(p.modId)||!(p.shimBlock instanceof net.minecraft.src.Block b)||!"BlockPoison".equals(b.getClass().getName())||b.getRenderBlockPass()!=1)return false;
  for(var c:LegacyModManager.loaded())if(c.active()&&p.modId.equals(c.id)&&c.classLoader==b.getClass().getClassLoader()&&c.entryClasses.contains("mod_Caveshroom"))try(var zip=new ZipFile(c.jar)){String root=c.classRoot==null?"":c.classRoot;if(hash(zip,root+"mod_Caveshroom.class",MOD)&&hash(zip,root+"BlockPoison.class",POISON)&&Class.forName("mod_Caveshroom",false,c.classLoader).getField("poison").get(null)==b)return true;}catch(Exception|LinkageError ignored){}
  return false;
 }
}
