package com.legacybridge;
import java.security.MessageDigest;import java.util.HexFormat;import java.util.zip.ZipFile;
import org.objectweb.asm.*;import org.objectweb.asm.commons.*;
                                                                             
                                                                                
final class LegacyPlantsArchive{
 static boolean verified(ZipFile z){
  try{
   var a=z.getEntry("rk.class");var b=z.getEntry("mod_Plantsandmore.class");
   if(a==null||b==null){var it=z.entries();while(it.hasMoreElements()){var e=it.nextElement();if(e.getName().endsWith("/rk.class"))a=e;if(e.getName().endsWith("/mod_Plantsandmore.class"))b=e;}}
   return a!=null&&b!=null&&"bb406f1ef990f46043355d266d2886e20658e8663fa6c6d669b14894b45f1c68".equals(sha(LegacyArchiveLayout.readClass(z,a)))&&"b6eb8233afb07b59a5436b8373a0d80b8c40fe46dddb7636d7d0ff6c687b3c5e".equals(sha(LegacyArchiveLayout.readClass(z,b)));
  }catch(Exception e){return false;}
 }
 private static String sha(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 static String name(String raw){return raw.equals("rk.class")?"LegacyPlantsSeeds.class":raw.endsWith("/rk.class")?raw.substring(0,raw.length()-8)+"LegacyPlantsSeeds.class":raw;}
 static byte[] transform(byte[] raw){var r=new ClassReader(raw);var w=new ClassWriter(0);r.accept(new ClassRemapper(w,new Remapper(){@Override public String map(String n){return n.equals("rk")?"LegacyPlantsSeeds":n;}}),0);return w.toByteArray();}
}
