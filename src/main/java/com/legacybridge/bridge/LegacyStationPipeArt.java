package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.FabricPaths;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;


public final class LegacyStationPipeArt {
    private static final String BC="net.danygames2014.buildcraft.";
    private static final String PREFIX="assets/buildcraft/stationapi/textures/block/pipe/";
    private static final String SOURCE_PREFIX="buildcraft:block/pipe/";
    private static final String NATIVE_PREFIX="legacybridge:block/station_pipes/buildcraft/";
    private static final int COUNT=44, MAX_PNG=4096, MAX_TOTAL=64*1024;
    private static final Map<String,Asset> ASSETS=new LinkedHashMap<>();
    private static final Set<ClassLoader> ATTEMPTED=Collections.newSetFromMap(new WeakHashMap<>());
    private static ClassLoader active;
    private record Asset(String source,String alias,String basename,byte[] image) {}
    private LegacyStationPipeArt(){}
    public static synchronized boolean active(ClassLoader source){return active==source&&ASSETS.size()==COUNT;}
    public static synchronized String alias(ClassLoader source,String id){
        if(!active(source))return null;Asset a=ASSETS.get(id);return a==null?null:a.alias;
    }
    public static synchronized Set<String> sourceIds(ClassLoader source){return active(source)?Set.copyOf(ASSETS.keySet()):Set.of();}
    public static synchronized void release(ClassLoader source){
        if(active==source){active=null;ASSETS.clear();}ATTEMPTED.remove(source);
    }

    public static synchronized void prepareAndExport(){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT)return;
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(source==null)return;
        if(active(source)){
            try{for(Asset a:ASSETS.values())export(a);}catch(IOException failure){Logger.warn("[stationapi] Original pipe atlas alias export failed: "+failure);active=null;ASSETS.clear();}
            return;
        }
        if(!ATTEMPTED.add(source))return;
        var owner=BridgeRuntime.ownerOfClass(BC+"Buildcraft");
        if(owner==null||!owner.active()||owner.classLoader!=source||!"babric".equals(owner.kind)
                ||!"buildcraft".equals(owner.id)||!LegacyStationNativeInventory.verifiedBuildcraft(owner.jar))return;
        try{
            Map<String,Asset> all=new TreeMap<>();int total=0;
            try(ZipFile zip=new ZipFile(owner.jar)){
                var entries=zip.entries();
                while(entries.hasMoreElements()){
                    ZipEntry e=entries.nextElement();String name=e.getName();
                    if(e.isDirectory()||!name.startsWith(PREFIX)||!name.endsWith(".png"))continue;
                    String leaf=name.substring(PREFIX.length(),name.length()-4);
                    if(!leaf.matches("[a-z0-9_]{1,80}")||e.getSize()<24||e.getSize()>MAX_PNG||all.size()>=COUNT)
                        throw new IOException("Unreviewed original pipe PNG path/size "+name);
                    byte[] image;
                    try(var input=zip.getInputStream(e)){image=input.readNBytes(MAX_PNG+1);}
                    if(image.length!=e.getSize()||image.length>MAX_PNG||total+image.length>MAX_TOTAL)
                        throw new IOException("Original pipe PNG size mismatch "+name);
                    ByteBuffer png=ByteBuffer.wrap(image);
                    if(png.getLong()!=0x89504e470d0a1a0aL||png.getInt(12)!=0x49484452||png.getInt(16)!=16||png.getInt(20)!=16)
                        throw new IOException("Unexpected original pipe PNG geometry "+name);
                    String hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(image));
                    String basename=leaf+"_"+hash.substring(0,16), id=SOURCE_PREFIX+leaf;
                    if(all.put(id,new Asset(id,NATIVE_PREFIX+basename,basename,image))!=null)
                        throw new IOException("Duplicate original pipe sprite "+id);
                    total+=image.length;
                }
            }
            if(all.size()!=COUNT)throw new IOException("Incomplete exact original pipe artwork count="+all.size());

            for(Asset a:all.values())export(a);
            ASSETS.clear();ASSETS.putAll(all);active=source;
            Logger.info("[stationapi] Original BuildCraft pipe atlas aliases="+all.size()+" bytes="+total);
        }catch(IOException|RuntimeException|LinkageError failure){ASSETS.clear();active=null;Logger.warn("[stationapi] Original pipe artwork unavailable: "+failure);}
        catch(java.security.NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
    }
    private static void export(Asset a)throws IOException{
        Path root=FabricPaths.gameDir().resolve("legacybridge/assets").toAbsolutePath().normalize();
        Path dst=root.resolve("legacybridge/textures/block/station_pipes/buildcraft").resolve(a.basename+".png").normalize();
        if(!dst.startsWith(root))throw new IOException("Generated pipe alias outside native asset root");
        Files.createDirectories(dst.getParent());
        if(Files.exists(dst,LinkOption.NOFOLLOW_LINKS)){
            if(!Files.isRegularFile(dst,LinkOption.NOFOLLOW_LINKS)||Files.size(dst)!=a.image.length||!Arrays.equals(Files.readAllBytes(dst),a.image))
                throw new IOException("Generated pipe alias conflict "+a.source);
        }else Files.write(dst,a.image,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE);
    }
}
