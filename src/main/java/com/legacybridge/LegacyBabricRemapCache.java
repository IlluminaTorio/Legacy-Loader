package com.legacybridge;

import com.legacybridge.bridge.BabricBridge;
import com.legacybridge.bridge.LegacyStationLookup;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.ModLoader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;




final class LegacyBabricRemapCache {
    private static final String SCHEMA="babric-batch-remap-v1";
    private static final long MAX_OUTPUT=(1L<<30)+(64L<<20);
    private record Input(BabricBridge.BabricMod mod,String name,int index){}
    private final Path directory;
    private final List<Input> translated;
    private final Map<BabricBridge.BabricMod,Input> byMod;
    private final Map<Path,String> snapshots;
    private final Map<Path,Path> aliases;
    private final String patchSignature;
    private final String configSignature;
    private final boolean legacyConfig;

    private LegacyBabricRemapCache(Path directory,List<Input> translated,
            Map<Path,String> snapshots,Map<Path,Path> aliases,String patchSignature,String configSignature,boolean legacyConfig) {
        this.directory=directory;this.translated=List.copyOf(translated);
        this.snapshots=Map.copyOf(snapshots);this.aliases=Map.copyOf(aliases);this.patchSignature=patchSignature;this.configSignature=configSignature;this.legacyConfig=legacyConfig;
        byMod=new IdentityHashMap<>();
        for(Input input:translated)byMod.put(input.mod,input);
    }

    static LegacyBabricRemapCache open(List<BabricBridge.BabricMod> mods,
            Map<BabricBridge.BabricMod,File> prepared,
            List<LegacyModScanner.ScanResult> legacy,String hierarchyIdentity) {
        if(prepared.isEmpty()||prepared.keySet().stream().allMatch(m->m.rawLibrary)
                ||Boolean.getBoolean("legacybridge.disableRemapCache")
                ||System.getProperty("legacybridge.dumpremapped")!=null)return null;
        try {
            FabricLoader loader=FabricLoader.getInstance();
            List<Path> runtime=LegacyRemapCache.runtimeInputs(loader);
            if(runtime==null)return null;
            return create(FabricPaths.gameDir().resolve("config/legacybridge/cache/remapped"),
                    loader.getEnvironmentType().name(),runtime,mods,prepared,legacy,hierarchyIdentity);
        }catch(Exception|LinkageError failure){
            Logger.warn("[babric remap cache] unavailable; using normal translation: "+failure);
            return null;
        }
    }

    static LegacyBabricRemapCache create(Path root,String side,List<Path> runtime,
            List<BabricBridge.BabricMod> mods,Map<BabricBridge.BabricMod,File> prepared,
            List<LegacyModScanner.ScanResult> legacy,String hierarchyIdentity)throws IOException {
        MessageDigest key=LegacyArchiveCache.newDigest();
        add(key,SCHEMA);add(key,side);add(key,hierarchyIdentity);
        add(key,System.getProperty("java.runtime.version",""));
        String patches=LegacyExternalPatches.remapSignature();
        boolean legacyConfig=legacy.stream().anyMatch(x->!x.modClassNames.isEmpty());
        String config=configSignature(legacyConfig);
        add(key,patches);add(key,config);
        Map<Path,String> known=new LinkedHashMap<>();
        Map<Path,Path> aliases=new LinkedHashMap<>();
        add(key,Integer.toString(runtime.size()));
        for(Path path:runtime)input(key,known,aliases,path);


        add(key,Integer.toString(legacy.size()));
        for(var source:legacy){
            input(key,known,aliases,source.jar.toPath());add(key,source.jar.getName());
            add(key,source.classRoot==null?"":source.classRoot);
            optional(key,known,aliases,source.parentJar);optional(key,known,aliases,source.dataArchive);
        }
        List<Input> translated=new ArrayList<>();
        add(key,Integer.toString(mods.size()));
        for(var m:mods){
            add(key,m.id==null?"":m.id);add(key,m.version==null?"":m.version);
            add(key,m.environment==null?"":m.environment);
            add(key,Boolean.toString(m.rawLibrary));add(key,Boolean.toString(m.intermediary));
            if(m.jar==null)throw new IOException("Missing Babric source archive");
            input(key,known,aliases,m.jar.toPath());add(key,m.jar.getName());
            optional(key,known,aliases,m.distribution);
            File normalized=prepared.get(m);
            if(normalized==null){add(key,"not-prepared");continue;}
            add(key,"prepared");input(key,known,aliases,normalized.toPath());
            List<String> listeners=new ArrayList<>(LegacyStationLookup.declaredClasses(m));
            Collections.sort(listeners);add(key,Integer.toString(listeners.size()));
            for(String listener:listeners)add(key,listener);
            if(!m.rawLibrary){
                String name=m.jar.getName();
                if(!safeName(name))throw new IOException("Invalid Babric archive basename");
                translated.add(new Input(m,name,translated.size()));
            }
        }
        if(translated.isEmpty())return null;
        Path directory=confined(root.resolve(SCHEMA).resolve(LegacyArchiveCache.hex(key.digest())),false);
        if(Files.isSymbolicLink(directory.resolve("complete")))throw new IOException("Unsafe Babric remap receipt");
        for(Input entry:translated){
            Path folder=confined(directory.resolve(Integer.toString(entry.index)),false);
            if(Files.isSymbolicLink(folder.resolve(entry.name)))throw new IOException("Unsafe Babric remap cache output");
        }
        return new LegacyBabricRemapCache(directory,translated,known,aliases,patches,config,legacyConfig);
    }




    private static String configSignature(boolean legacyConfig){
        if(!legacyConfig)return "no-legacy-entrypoints";
        MessageDigest digest=LegacyArchiveCache.newDigest();
        TreeSet<String> names=new TreeSet<>(ModLoader.props.stringPropertyNames());
        for(String name:names){add(digest,name);add(digest,ModLoader.props.getProperty(name,""));}
        return LegacyArchiveCache.hex(digest.digest());
    }

    private static boolean safeName(String name){
        return name!=null&&!name.isBlank()&&!name.equals(".")&&!name.equals("..")
                &&name.indexOf('/')<0&&name.indexOf('\\')<0&&name.indexOf(':')<0
                &&name.chars().noneMatch(c->c<32||c==127);
    }
    private static void optional(MessageDigest key,Map<Path,String> known,Map<Path,Path> aliases,File file)throws IOException{
        if(file==null){add(key,"absent");return;}
        add(key,"present");input(key,known,aliases,file.toPath());
    }
    private static void input(MessageDigest key,Map<Path,String> known,Map<Path,Path> aliases,Path path)throws IOException{
        Path absolute=path.toAbsolutePath().normalize();
        Path real=absolute.toRealPath();
        Path previous=aliases.putIfAbsent(absolute,real);
        if(previous!=null&&!previous.equals(real))throw new IOException("Remap source link changed during snapshot");
        String hash=known.get(real);
        if(hash==null){
            if(!Files.isRegularFile(real,LinkOption.NOFOLLOW_LINKS))throw new IOException("Non-archive remap input");
            hash=LegacyArchiveCache.fingerprint(real);known.put(real,hash);
        }
        add(key,absolute.toString());add(key,real.toString());add(key,hash);
    }
    private static void add(MessageDigest digest,String value){
        byte[] bytes=value.getBytes(StandardCharsets.UTF_8);int n=bytes.length;
        digest.update((byte)(n>>>24));digest.update((byte)(n>>>16));
        digest.update((byte)(n>>>8));digest.update((byte)n);digest.update(bytes);
    }
    private static Path confined(Path requested,boolean create)throws IOException{
        Path absolute=requested.toAbsolutePath().normalize(),cursor=absolute.getRoot();
        if(cursor==null)throw new IOException("Missing Babric remap cache root");
        for(Path component:absolute){
            cursor=cursor.resolve(component);
            if(!Files.exists(cursor,LinkOption.NOFOLLOW_LINKS)){
                if(!create)return absolute;
                try{Files.createDirectory(cursor);}catch(FileAlreadyExistsException ignored){}
            }
            if(Files.isSymbolicLink(cursor)||!Files.isDirectory(cursor,LinkOption.NOFOLLOW_LINKS)
                    ||!cursor.toRealPath().equals(cursor))
                throw new IOException("Unsafe Babric remap cache directory");
        }
        return absolute;
    }
    Path folder(BabricBridge.BabricMod mod)throws IOException {
        Input input=byMod.get(mod);
        if(input==null)throw new IOException("Untracked Babric remap output");
        Path folder=confined(directory.resolve(Integer.toString(input.index)),true);
        if(Files.isSymbolicLink(folder.resolve(input.name)))throw new IOException("Unsafe Babric remap cache output");
        return folder;
    }
    private Path output(Input input){return directory.resolve(Integer.toString(input.index)).resolve(input.name);}
    private boolean unchanged()throws IOException {
        if(!patchSignature.equals(LegacyExternalPatches.remapSignature())||!configSignature.equals(configSignature(legacyConfig)))return false;
        for(var alias:aliases.entrySet())if(!alias.getKey().toRealPath().equals(alias.getValue()))return false;
        for(var input:snapshots.entrySet()){
            Path path=input.getKey();
            if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)||!path.toRealPath().equals(path)
                    ||!input.getValue().equals(LegacyArchiveCache.fingerprint(path)))return false;
        }
        return true;
    }
    private static boolean validOutput(Path path)throws IOException{
        if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)||Files.size(path)>MAX_OUTPUT)return false;
        try(ZipFile zip=new ZipFile(path.toFile())){return zip.size()>0;}
    }
    Map<BabricBridge.BabricMod,File> read(){
        Path receipt=directory.resolve("complete");
        try{
            confined(directory,false);
            if(!Files.isRegularFile(receipt,LinkOption.NOFOLLOW_LINKS)||Files.size(receipt)!=65L*translated.size())return null;
            List<String> hashes=Files.readAllLines(receipt,StandardCharsets.US_ASCII);
            if(hashes.size()!=translated.size())return null;
            Map<BabricBridge.BabricMod,File> result=new IdentityHashMap<>();
            for(Input input:translated){
                Path output=output(input);confined(output.getParent(),false);
                String hash=hashes.get(input.index);
                if(!hash.matches("[a-f0-9]{64}")||!validOutput(output)
                        ||!hash.equals(LegacyArchiveCache.fingerprint(output)))return null;
                result.put(input.mod,output.toFile());
            }
            return unchanged()?result:null;
        }catch(IOException failure){return null;}
    }
    void commit(Map<BabricBridge.BabricMod,File> outputs){
        Path temp=null;
        try{
            if(!unchanged())return;
            StringBuilder manifest=new StringBuilder();
            for(Input input:translated){
                File actual=outputs.get(input.mod);Path output=output(input);
                if(actual==null||!actual.toPath().equals(output))return;
                confined(output.getParent(),false);
                if(!validOutput(output))return;
                manifest.append(LegacyArchiveCache.fingerprint(output)).append('\n');
            }
            confined(directory,true);
            if(Files.isSymbolicLink(directory.resolve("complete")))throw new IOException("Unsafe Babric remap receipt");
            temp=Files.createTempFile(directory,".complete-",".tmp");
            Files.writeString(temp,manifest,StandardCharsets.US_ASCII);
            LegacyArchiveCache.publish(temp,directory.resolve("complete"));
            Logger.info("[babric remap cache] committed "+translated.size()+" translated archives");
        }catch(IOException failure){
            Logger.warn("[babric remap cache] outputs loaded but receipt not committed: "+failure);
        }finally{
            if(temp!=null)try{Files.deleteIfExists(temp);}catch(IOException ignored){}
        }
    }
}
