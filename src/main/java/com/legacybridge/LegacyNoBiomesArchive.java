package com.legacybridge;
import java.security.MessageDigest;import java.util.*;import java.util.zip.ZipFile;
import org.objectweb.asm.*;import org.objectweb.asm.commons.*;
final class LegacyNoBiomesArchive{
 static boolean verified(ZipFile z){try{var e=z.getEntry("yf.class");var f=z.getEntry("uf.class");return e!=null&&f!=null&&"14684d0f956b50ebc350c99db31d292156dd09f248391aa54b6191d3c852797f".equals(sha(LegacyArchiveLayout.readClass(z,e)))&&"8254e4e03607fc7d77ede939f180d47b3bdf758ce385eba296305ed869450529".equals(sha(LegacyArchiveLayout.readClass(z,f)));}catch(Exception e){return false;}}
 private static String sha(byte[] b)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
 static String name(String raw){return switch(raw){case "yf.class"->"LegacyNoBiomesProvider.class";case "uf.class"->"LegacyNoBiomesOctaves.class";default->raw;};}
 static byte[] transform(byte[] raw){var r=new ClassReader(raw);if(!Set.of("yf","uf").contains(r.getClassName()))return raw;var w=new ClassWriter(0);r.accept(new ClassRemapper(w,new Remapper(){@Override public String map(String n){return switch(n){case "yf"->"LegacyNoBiomesProvider";case "uf"->"LegacyNoBiomesOctaves";default->n;};}}),0);return w.toByteArray();}
}
