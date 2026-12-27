package com.legacybridge.bridge;

import com.legacybridge.FabricPaths;
import com.legacybridge.Logger;
import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.*;
import java.util.zip.*;


final class Legacy73NestedLibraries {
    private static final String PARENT="c60fbba09015d9b82269acd1f41733fb753b27acb7a60c5af0497110f6d5a8a3";
    private static final String CONFIG="a8dbd1b2d539bc438bbe493ce9774d896eeba2206841631d47d6d8e0b29eee7e";
    private static final String ENTRY="META-INF/jars/config-1.4.3.jar";
    private static String hash(byte[] bytes) throws Exception {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    static boolean referencesGuava(File f) throws IOException {
        try(ZipFile zip=new ZipFile(f)){
            var entries=zip.entries();
            while(entries.hasMoreElements()){
                var e=entries.nextElement();
                if(!e.getName().endsWith(".class")||e.getSize()>2_000_000)continue;
                try(InputStream in=zip.getInputStream(e)){
                    var r=new org.objectweb.asm.ClassReader(in);
                    char[] buf=new char[r.getMaxStringLength()];
                    for(int i=1;i<r.getItemCount();i++){int off=r.getItem(i);if(off!=0&&r.readByte(off-1)==7){
                        String name=r.readUTF8(off,buf);
                        if(name!=null&&name.startsWith("com/google/common/")&&zip.getEntry(name+".class")==null)return true;
                    }}
                }
            }
        }
        return false;
    }
    static boolean verified(LegacyBTA73Bridge.ClaimedMod mod) throws Exception {
        return "betterbattletowers".equals(mod.id)&&mod.jar.length()==1460893L&&PARENT.equals(hash(Files.readAllBytes(mod.jar.toPath())));
    }
    static List<URL> forInbox(LegacyBTA73Bridge.ClaimedMod mod, ClassLoader knot) throws Exception {
        if(!mod.fromInbox||!verified(mod)) return List.of();
        List<URL> urls=new ArrayList<>();
        for(File library:com.legacybridge.LegacyBabricLibraries.prepareGuava(knot)) urls.add(library.toURI().toURL());

        if(knot.getResource("com/typesafe/config/ConfigException.class")!=null) return urls;
        byte[] raw;
        try(ZipFile zip=new ZipFile(mod.jar)) {
            ZipEntry entry=zip.getEntry(ENTRY);
            if(entry==null||entry.getSize()!=296265L) throw new IOException("Missing exact declared Config library");
            try(InputStream in=zip.getInputStream(entry)){raw=in.readNBytes(296266);}
        }
        if(raw.length!=296265||!CONFIG.equals(hash(raw))) throw new IOException("Nested library hash mismatch");
        Path base=FabricPaths.gameDir().toRealPath();
        for(String name:new String[]{"config","legacybridge","cache73-libraries"}){
            base=base.resolve(name);
            if(Files.isSymbolicLink(base)) throw new IOException("Refusing symbolic nested library cache");
            Files.createDirectories(base);
        }
        Path target=base.resolve("config-1.4.3-"+CONFIG+".jar");
        if(Files.exists(target,LinkOption.NOFOLLOW_LINKS)){
            if(!Files.isRegularFile(target,LinkOption.NOFOLLOW_LINKS)||Files.size(target)!=raw.length||!CONFIG.equals(hash(Files.readAllBytes(target))))throw new IOException("Invalid existing nested library cache; remove only that generated cache file");
        }else{
            Path part=Files.createTempFile(base,".nested-",".part");
            try {Files.write(part,raw); Files.move(part,target);}
            finally {Files.deleteIfExists(part);}
        }
        Logger.info("[bta73] "+mod.id+": exact declared Config 1.4.3 nested library staged");
        urls.add(target.toUri().toURL());
        return urls;
    }
}
