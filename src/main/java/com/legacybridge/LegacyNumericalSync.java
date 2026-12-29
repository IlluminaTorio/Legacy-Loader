package com.legacybridge;

import com.mojang.nbt.NbtIo;
import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.IntTag;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.util.collection.NamespaceID;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.GZIPInputStream;




public final class LegacyNumericalSync {
    private LegacyNumericalSync(){}
    private static final String MOD="uselessnumerical", KEY="LegacyLoaderIdMap1";
    private static final int MAX=512*1024;
    private static boolean warnedSize, warnedApi;
    public static boolean supported(){
        try{return FabricLoader.getInstance().getModContainer(MOD).map(m->"1.1.1".equals(m.getMetadata().getVersion().getFriendlyString())).orElse(false);}
        catch(RuntimeException|LinkageError bad){return false;}
    }
    private static boolean client(){return FabricLoader.getInstance().getEnvironmentType()==EnvType.CLIENT;}


    public static boolean live(Object object){
        try{var f=object.getClass().getDeclaredField("instance");f.setAccessible(true);return f.get(null)==object;}
        catch(ReflectiveOperationException|RuntimeException bad){return false;}
    }
    public static byte[] readExtension(CompoundTag root){
        if(!supported()||root==null||!root.containsKey(KEY))return null;
        try{byte[] bytes=root.getByteArray(KEY);return valid(bytes)?bytes.clone():null;}
        catch(RuntimeException bad){return null;}
    }
    public static void writeExtension(Object config,CompoundTag root,byte[] received){
        if(!supported()||root==null)return;
        byte[] manifest=live(config)?LegacyIdMap.exportNumericalManifest():received;
        if(!valid(manifest))return;
        root.putByteArray(KEY,manifest.clone());


        if(!client()){
            try(var buffer=new ByteArrayOutputStream()){
                NbtIo.writeCompressed(root,buffer);
                if(buffer.size()>32768){
                    root.getValue().remove(KEY);
                    if(!warnedSize){warnedSize=true;Logger.warn("[numerical-sync] native packet has no room for LL ID manifest; synchronize LL config manually");}
                }
            }catch(IOException|RuntimeException e){root.getValue().remove(KEY);}
        }
    }


    public static void rename(boolean item,NamespaceID oldId,NamespaceID newId,int id){
        if(!supported()||oldId==null||newId==null||id<0)return;
        try{
            Class<?> type=Class.forName("gungun974.uselessnumerical.MinecraftIdsConfiguration");
            Object config=type.getMethod("getInstance").invoke(null);
            var f=type.getDeclaredField(item?"localItemsMap":"localBlockMap");f.setAccessible(true);
            @SuppressWarnings("unchecked") Map<NamespaceID,Integer> map=(Map<NamespaceID,Integer>)f.get(config);
            map.remove(oldId);map.put(newId,id);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){
            if(!warnedApi){warnedApi=true;Logger.warn("[numerical-sync] optional native registry alias update unavailable: "+bad.getClass().getSimpleName());}
        }
    }


    public static boolean claimHook(Object config,boolean item,NamespaceID nsid,int preferred){
        if(!supported())return false;
        String owner=com.legacybridge.bridge.LegacyContentRegistryBridge.verifyNumericalHook(item,nsid,preferred);
        if(owner==null)return false;
        try{
            var f=config.getClass().getDeclaredField(item?"localItemsMap":"localBlockMap");f.setAccessible(true);
            @SuppressWarnings("unchecked") Map<NamespaceID,Integer> map=(Map<NamespaceID,Integer>)f.get(config);
            for(var e:map.entrySet())if(e.getValue()!=null&&e.getValue()==preferred&&!e.getKey().equals(nsid)&&!owner.equals(e.getKey().namespace())&&!LegacyRedPowerCompat.sameFamily(owner,e.getKey().namespace())){
                Logger.warn("[numerical-sync] preferred LL slot "+preferred+" also belongs to "+e.getKey()+"; preserving native conflict checks");
                return false;
            }
            map.put(nsid,preferred);
            return true;
        }catch(ReflectiveOperationException|RuntimeException bad){return false;}
    }
    static boolean valid(byte[] bytes){
        if(bytes==null||bytes.length==0||bytes.length>MAX)return false;
        String s=new String(bytes,StandardCharsets.UTF_8);
        if(!Arrays.equals(s.getBytes(StandardCharsets.UTF_8),bytes))return false;
        Set<String> keys=new HashSet<>();Set<Integer> blocks=new HashSet<>(),items=new HashSet<>();
        int count=0;
        for(String line:s.split("\\R")){
            line=line.trim();if(line.isEmpty()||line.startsWith("#"))continue;
            if(++count>49152)return false;
            String[] t=line.split("\\s+");if(t.length!=4)return false;
            try{
                if(t[0].equals("s")){
                    int n=Integer.parseInt(t[2]);
                    if(!t[1].matches("stationapi/[a-z0-9_.-]+:[a-z0-9_./-]+")||n<2||n>4096||!t[3].matches("[a-f0-9]{64}")||!keys.add("s "+t[1]))return false;
                }else if(t[0].equals("b")||t[0].equals("i")){
                    if(!t[1].matches("[A-Za-z0-9_.:/-]{1,192}"))return false;
                    int legacy=Integer.parseInt(t[2]),slot=Integer.parseInt(t[3]);boolean item=t[0].equals("i");
                    if(legacy<=0||legacy>=65536||slot<=0||slot>=(item?32768:16384)||!keys.add(t[0]+" "+t[1]+" "+legacy)||!(item?items:blocks).add(slot))return false;
                }else return false;
            }catch(NumberFormatException e){return false;}
        }
        return count>0;
    }
    private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    private static CompoundTag readNative(Path p)throws IOException{
        if(!Files.isRegularFile(p)||Files.size(p)>1024*1024)return null;
        try(var raw=Files.newInputStream(p);var gz=new GZIPInputStream(raw)){
            byte[] data=gz.readNBytes(2*1024*1024+1);
            if(data.length>2*1024*1024)throw new IOException("oversized native ID map");
            try(var in=new DataInputStream(new ByteArrayInputStream(data))){return NbtIo.read(in);}
        }
    }
    private static String nativeFingerprint(CompoundTag root)throws Exception{
        if(root==null)return null;StringBuilder s=new StringBuilder();
        for(String kind:new String[]{"Blocks","Items"}){
            CompoundTag group=root.getCompound(kind);if(group==null)return null;
            TreeMap<String,Integer> sorted=new TreeMap<>();
            for(var e:group.getValue().entrySet())if(e.getValue() instanceof IntTag n)sorted.put(e.getKey(),n.getValue());
            s.append(kind).append('\n');for(var e:sorted.entrySet())s.append(e.getKey()).append(' ').append(e.getValue()).append('\n');
        }
        return hash(s.toString().getBytes(StandardCharsets.UTF_8));
    }
    private static Path profileDir(){return FabricPaths.gameDir().resolve("config/legacybridge/numerical-profiles");}
    private static Path worldPair(Path world)throws Exception{
        Path saves=FabricPaths.gameDir().resolve("saves").toAbsolutePath().normalize(),w=world.toAbsolutePath().normalize();
        if(!w.startsWith(saves)||w.getNameCount()!=saves.getNameCount()+1||Files.isSymbolicLink(w))return null;
        return profileDir().resolve("world-"+hash(w.getFileName().toString().getBytes(StandardCharsets.UTF_8))+".map");
    }
    private static byte[] readMap(Path map)throws IOException{
        if(map==null||!Files.isRegularFile(map)||Files.size(map)>MAX)return null;
        byte[] bytes=Files.readAllBytes(map);return valid(bytes)?bytes:null;
    }
    private static void snapshotExistingWorlds(byte[] old)throws Exception{
        Path saves=FabricPaths.gameDir().resolve("saves");
        if(!Files.isDirectory(saves)||Files.isSymbolicLink(saves))return;
        try(var stream=Files.list(saves)){
            for(Path w:stream.toList()){
                if(!Files.isDirectory(w)||Files.isSymbolicLink(w)||!Files.isRegularFile(w.resolve("level.dat")))continue;
                Path pair=worldPair(w);if(pair!=null&&!Files.exists(pair))atomic(pair,old);
            }
        }
    }


    public static byte[] worldManifest(Path world){
        if(!supported()||!client()||world==null)return null;
        try{
            CompoundTag root=readNative(world.resolve("uselessNumericalSave.dat"));
            if(root==null)root=readNative(world.resolve("uselessNumericalSave.dat_old"));
            byte[] direct=readExtension(root);if(valid(direct))return direct;
            String id=nativeFingerprint(root);
            if(id!=null){byte[] paired=readMap(profileDir().resolve(id+".map"));if(valid(paired))return paired;}
            return readMap(worldPair(world));
        }catch(Exception|LinkageError bad){return null;}
    }
    public static boolean different(byte[] desired){
        if(!valid(desired))return false;
        byte[] current=LegacyIdMap.exportNumericalManifest();
        return valid(current)&&!Arrays.equals(desired,current);
    }
    public static String localWorldBlocker(Path world){
        if(!different(worldManifest(world)))return null;
        return "This saved world has a previous Legacy Loader ID configuration. Return to world selection and accept its ID restart. If it has no Useless Numerical data, restore its saved map from config/legacybridge/numerical-profiles before reopening it. The world was not changed.";
    }
    private static void atomic(Path p,byte[] bytes)throws IOException{
        Files.createDirectories(p.getParent());Path t=Files.createTempFile(p.getParent(),".numerical-map-",".tmp");
        try{
            try(FileChannel out=FileChannel.open(t,StandardOpenOption.WRITE)){ByteBuffer b=ByteBuffer.wrap(bytes);while(b.hasRemaining())out.write(b);out.force(true);}
            Files.move(t,p,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(t);}
    }




    public static void adoptAccepted(Path target){
        if(!supported()||!client())return;
        try{
            Path game=FabricPaths.gameDir(), profiles=target.getParent().resolve("numerical-profiles");
            CompoundTag current=readNative(game.resolve("uselessNumericalInstance.dat"));
            String identity=nativeFingerprint(current);
            if(identity==null)return;
            byte[] old=Files.isRegularFile(target)&&Files.size(target)<=MAX?Files.readAllBytes(target):null;
            byte[] desired=readExtension(current);
            Path paired=profiles.resolve(identity+".map");
            if(desired==null&&Files.isRegularFile(paired)&&Files.size(paired)<=MAX)desired=Files.readAllBytes(paired);
            if(!valid(desired))return;
            if(Arrays.equals(old,desired)){if(!Files.isRegularFile(paired))atomic(paired,desired);return;}
            if(old!=null&&!valid(old)){Logger.warn("[numerical-sync] local manifest is invalid; refusing automatic replacement");return;}
            if(old!=null){
                snapshotExistingWorlds(old);

                Path backup=profiles.resolve("backup-"+hash(old)+".map");
                if(!Files.exists(backup))atomic(backup,old);
                String previous=nativeFingerprint(readNative(game.resolve("uselessNumericalInstance.dat_old")));
                if(previous!=null&&!previous.equals(identity)){
                    Path previousFile=profiles.resolve(previous+".map");
                    if(!Files.exists(previousFile))atomic(previousFile,old);
                }
            }
            atomic(paired,desired);atomic(target,desired);
            Logger.info("[numerical-sync] applied user-accepted native ID configuration; previous LL map preserved in numerical-profiles");
        }catch(Exception|LinkageError bad){Logger.warn("[numerical-sync] native config adoption skipped; preserved current map: "+bad.getClass().getSimpleName()+": "+bad.getMessage());}
    }
}
