package com.legacybridge;

import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.zip.ZipFile;
import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;

                                                                                            
final class LegacyPlayerModelArchive {
    private static String hash(ZipFile z,String n) throws Exception {
        var it=z.entries();
        while(it.hasMoreElements()){
            var e=it.nextElement();
            if(e.getName().equals(n)||e.getName().endsWith("/"+n))
                return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
        }
        return "";
    }
    static boolean verified(ZipFile z){
        try {
            return hash(z,"fh.class").equals("681a18b0f682d3b4a6cae0f4ea6525b0a9a61f17777f5a11f71e01c5366d821d")
                && hash(z,"mod_playerModelTweak.class").equals("3765d3d29c72df43df83f39afbb923d1e3b66f5056adcb45c9affcb6439ffec6");
        } catch(Exception e){return false;}
    }
    static String name(String raw){
        return raw.equals("fh.class")?"LegacyPlayerModelPose.class":raw.endsWith("/fh.class")?raw.substring(0,raw.length()-8)+"LegacyPlayerModelPose.class":raw;
    }
    static byte[] transform(byte[] raw){
        var r=new ClassReader(raw);var w=new ClassWriter(0);
        r.accept(new ClassRemapper(w,new Remapper(){
            @Override public String map(String n){return n.equals("fh")?"LegacyPlayerModelPose":n;}
            @Override public String mapFieldName(String owner,String name,String desc){
                if(owner.equals("fh")&&((name.length()==1&&name.charAt(0)>='a'&&name.charAt(0)<='i'&&desc.equals("Lps;"))
                      ||(name.equals("j")||name.equals("k")||name.equals("l"))&&desc.equals("Z")))
                    return "lb$pose$"+name;
                return name;
            }
        }),0);return w.toByteArray();
    }
}
