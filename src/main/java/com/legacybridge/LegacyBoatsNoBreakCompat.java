package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.zip.ZipFile;
                                                                        
                                                                             
public final class LegacyBoatsNoBreakCompat {
 private static volatile boolean active;
 private LegacyBoatsNoBreakCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"boatsnobreak_modv1".equals(c.id)||c.jar==null)return false;
  try(var z=new ZipFile(c.jar)){var e=z.getEntry("fz.class");if(e==null)return false;
   String sha=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
   if(!"1ee6c5949ed81872e0fd4d506b0263efc525f0df5037f57ad4b1d0ca7d44b8d7".equals(sha))return false;
   active=true;Logger.info("[BoatsNoBreak] exact original five-plank drop active; native BTA collision movement retained");return true;
  }catch(Exception|LinkageError err){return false;}
 }
 public static boolean active(){return active;}
}
