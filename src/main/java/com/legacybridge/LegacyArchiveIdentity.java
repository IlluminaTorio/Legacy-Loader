package com.legacybridge;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;






final class LegacyArchiveIdentity {
    private LegacyArchiveIdentity(){}
    static String classOnly(File jar,ZipFile zip,String root,String old){
        try{
            if(match(zip,root+"xt.class","d94ae96d929786d5318ae5fd7653712ba92c8157a4b95e8959a71f6ef8f94013"))return "milksquid";
            if(match(zip,root+"ww.class","8db9e8c47f4fef592a4001da6f75845109a4824b01e3d88d5f162d0abfbf22d9"))return "chickengliding";

            if(match(zip,"LavaFurnace/minecraft jar/sk.class","15918d781deb8250f5a3635102f364cf768300b7b111f79547b3e89b760632e2"))return "lavafurnace_b173";
            if(match(zip,"sk.class","8b2e2af551dcfb083aa98d27945114212d4d60cb555c05c5554244aff3450298"))return "insta-furnace_b173";
            if(match(zip,"fz.class","1ee6c5949ed81872e0fd4d506b0263efc525f0df5037f57ad4b1d0ca7d44b8d7"))return "boatsnobreak_modv1";
            if(match(zip,"ls.class","748b12509cb235678cfc3243d0f4d4594d186ea8ba8d700419abb9259461f7c3"))return "old_ladders_b1";
            if(match(zip,"ve.class","53e9aad0e94be3ecdf3744184cdd4707f683329e68d10583d640334d0031a788")&&match(zip,"PropertyReader.class","f72696b628646aed69245637a7154b3402170c909e4cf1371b02da47717271cc"))return "refreshing_beds_b173";
            MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new DigestInputStream(Files.newInputStream(jar.toPath()),md)){in.transferTo(OutputStream.nullOutputStream());}
            String hash=HexFormat.of().formatHex(md.digest());
            if(hash.equals("32657f6e5a03e5db828574bc57e2af952f1e1326921a7a51c3b78b3b7094f7bd"))return "lazy_miner_exchange_b173";
            return persisted(hash,root,jar.getName(),old);
        }catch(Exception|LinkageError failure){Logger.warn("[identity] cannot persist class-only identity: "+failure);return old;}
    }
    private static boolean match(ZipFile zip,String path,String expected)throws Exception{
        ZipEntry e=zip.getEntry(path);if(e==null)return false;
        return expected.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(zip,e))));
    }
    private static synchronized String persisted(String sha,String root,String filename,String old)throws Exception{
        Path config=FabricPaths.gameDir().resolve("config/legacybridge"),p=config.resolve("archive-identities.properties");Properties props=new Properties();if(Files.isRegularFile(p))try(InputStream in=Files.newInputStream(p)){props.load(in);}
        String key=sha+":"+root;String existing=props.getProperty(key);if(existing!=null&&existing.matches("[a-z0-9_-]{2,64}"))return existing;

        boolean useOld=false;
        Path manifest=config.resolve("id-map.json");if(Files.isRegularFile(manifest))for(String line:Files.readAllLines(manifest)){String[] fields=line.trim().split("\\s+");if(fields.length==4&&(fields[0].equals("b")||fields[0].equals("i"))&&fields[1].equals(old)){useOld=true;break;}}
        Path report=config.resolve("load-report.json");if(!useOld&&Files.isRegularFile(report))try(var reader=Files.newBufferedReader(report)){var obj=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();for(var a:obj.getAsJsonArray("archives")){var row=a.getAsJsonObject();if(row.has("jar")&&filename.equals(row.get("jar").getAsString())&&row.has("id")&&old.equals(row.get("id").getAsString())){useOld=true;break;}}}catch(RuntimeException ignored){}
        String id=useOld?old:"legacy_"+sha.substring(0,16);
        props.setProperty(key,id);Files.createDirectories(config);Path temp=Files.createTempFile(config,"archive-id-",".properties");try(OutputStream out=Files.newOutputStream(temp)){props.store(out,"Stable class-only archive identities; do not delete alongside a save");}try{Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException unsupported){Files.move(temp,p,StandardCopyOption.REPLACE_EXISTING);}finally{Files.deleteIfExists(temp);}return id;
    }
}
