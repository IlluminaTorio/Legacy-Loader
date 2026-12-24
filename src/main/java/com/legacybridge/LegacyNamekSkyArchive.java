package com.legacybridge;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
                                                                       
                                                                              
final class LegacyNamekSkyArchive {
 static boolean verified(ZipFile z){try{var e=z.getEntry("jd.class");return e!=null&&"0e2abe02aa62e86d4e34c121e089e00e38891442f7542a0b5bb5ff2530b31e83".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e))));}catch(Exception e){return false;}}
 static String name(String raw){return raw.equals("jd.class")?"LegacyNamekSkyProvider.class":raw;}
 static byte[] transform(byte[] raw){var r=new ClassReader(raw);if(!r.getClassName().equals("jd"))return raw;var w=new ClassWriter(0);r.accept(new ClassRemapper(w,new Remapper(){@Override public String map(String n){return n.equals("jd")?"LegacyNamekSkyProvider":n;}}),0);return w.toByteArray();}
}
