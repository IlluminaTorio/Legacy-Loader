package com.legacybridge;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;




public final class LegacySoundAssets {
    private static volatile Map<String,String> aliases = Map.of();
    private LegacySoundAssets() {}
    private record RegisteredSound(LegacyModContainer owner, String name, Path file){}
    private static final List<RegisteredSound> registered = new ArrayList<>();


    public static synchronized void registerMineColonySound(net.minecraft.client.Minecraft unused,String name,File file){
        var owner=BridgeRuntime.owner(null);
        if(owner==null||!owner.id.equals("minecolony")||name==null||!name.matches("newsound/damage/stone[1-8]\\.ogg")||file==null)return;
        Path expected=FabricPaths.gameDir().resolve("mods/minecolony").resolve(name.substring(name.lastIndexOf('/')+1)).toAbsolutePath().normalize();
        Path actual=file.toPath().toAbsolutePath().normalize();
        if(!actual.equals(expected)||!Files.isRegularFile(actual,LinkOption.NOFOLLOW_LINKS))return;
        var sound=new RegisteredSound(owner,name.substring("newsound/".length()),actual);
        if(!registered.contains(sound))registered.add(sound);
    }
    public static String nativeKey(String key) {
        return key == null || key.indexOf(':') >= 0 ? key : aliases.getOrDefault(key, key);
    }

    public static void registerNativeEvents() {
        for (String id : new TreeSet<>(aliases.values())) net.minecraft.core.sound.SoundTypes.register(id);
    }
    public static void writeAssets(Path assets) {
        Map<String,LinkedHashSet<String>> entries = new TreeMap<>();
        Map<String,String> mapping = new LinkedHashMap<>();
        Set<File> archives = new LinkedHashSet<>();
        for (var mod : LegacyModManager.loaded()) {
            if (!mod.active()) continue;
            if (mod.jar != null) archives.add(mod.jar);
            if (mod.parentJar != null) archives.add(mod.parentJar);
        }
        Path root=assets.resolve("legacybridge/sounds");
        Set<String> copied = new HashSet<>();
        var decoded=new Mp3Memo();
        int[] writes={0,0};
        for (File archive: archives) {
            if (!archive.isFile()) continue;
            try (ZipFile zip = new ZipFile(archive)) {
                var files=zip.entries();
                while (files.hasMoreElements()) {
                    ZipEntry f=files.nextElement();
                    if(f.isDirectory()||f.getSize()<12||f.getSize()>32L*1024*1024)continue;
                    String path=f.getName().replace('\\','/');
                    String lp=path.toLowerCase(Locale.ROOT);
                    String marker="resources/mod/sound/";
                    int at=lp.indexOf(marker);
                    if(at<0) {marker="resources/sound/";at=lp.indexOf(marker);}
                    if(at<0) {marker="resources/newsound/";at=lp.indexOf(marker);}



                    if(at<0) {
                        marker="resource files/mod/sound/";
                        at=lp.startsWith(marker)?0:lp.indexOf("/"+marker);
                        if(at>0 || (at==0&&!lp.startsWith(marker)))at++;
                    }
                    if(at<0) continue;
                    String relative=path.substring(at+marker.length());
                    try(InputStream in=zip.getInputStream(f)){
                        importSound(root,relative,in,entries,mapping,copied,decoded,writes);
                    }
                }
            }catch(IOException|RuntimeException ex){Logger.warn("[sounds] "+archive.getName()+": "+ex);}
        }



        for(String directory:List.of("resources/mod/sound","resources/sound","resources/newsound")){
            Path source=FabricPaths.gameDir().resolve(directory);
            if(!Files.isDirectory(source,LinkOption.NOFOLLOW_LINKS))continue;
            try(var walk=Files.walk(source)){
                for(Path f:walk.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)).sorted().toList()){
                    if(Files.size(f)<12||Files.size(f)>32L*1024*1024)continue;
                    try(InputStream in=Files.newInputStream(f)){
                        importSound(root,source.relativize(f).toString().replace('\\','/'),in,entries,mapping,copied,decoded,writes);
                    }
                }
            }catch(IOException|RuntimeException ex){Logger.warn("[sounds] "+directory+": "+ex);}
        }

        for(var sound:List.copyOf(registered)){
            if(!sound.owner().active())continue;
            try(InputStream in=Files.newInputStream(sound.file())){
                importSound(root,sound.name(),in,entries,mapping,copied,decoded,writes);
            }catch(IOException|RuntimeException ex){Logger.warn("[sounds] "+sound.name()+": "+ex);}
        }
        try{LegacyAudioEffectReuse.prune(root,copied);}catch(IOException|RuntimeException failure){
            Logger.warn("[sounds] stale effect pruning failed: "+failure);
        }
        if(entries.isEmpty()){aliases=Map.of();return;}
        try {
            Files.createDirectories(root);
            Path registry=root.resolve("sounds.json");
            JsonObject all=new JsonObject();
            if(Files.isRegularFile(registry))try(Reader r=Files.newBufferedReader(registry)){
                JsonElement e=JsonParser.parseReader(r);if(e.isJsonObject())all=e.getAsJsonObject();
            }

            all.keySet().removeIf(k->k.startsWith("legacy_effect."));
            for(var e:entries.entrySet()){
                JsonArray sounds=new JsonArray();for(String path:e.getValue())sounds.add(path);
                JsonObject event=new JsonObject();event.add("sounds",sounds);all.add(e.getKey(),event);
            }
            Files.writeString(registry,new GsonBuilder().setPrettyPrinting().create().toJson(all));
            LegacyContentRegistry.registerNamespace("legacybridge");
            aliases=Map.copyOf(mapping);
            Logger.info("[sounds] imported "+copied.size()+" exact AudioMod files and "+entries.size()+" native events; rewritten="+writes[0]+" unchanged="+writes[1]);
        }catch(IOException|RuntimeException ex){aliases=Map.of();Logger.warn("[sounds] native registry export failed: "+ex);}
    }


    private static final class Mp3Memo {
        private record Result(byte[] source,byte[] wav){}
        private final Map<String,Result> decoded=new HashMap<>();
        private long bytes;
        byte[] convert(byte[] source)throws IOException{
            String hash=LegacyArchiveCache.hex(LegacyArchiveCache.newDigest().digest(source));
            var previous=decoded.get(hash);
            if(previous!=null&&Arrays.equals(previous.source,source))return previous.wav;
            byte[] wav=LegacyMp3Decoder.toWav(source);
            long cost=(long)source.length+wav.length;
            if(cost+bytes<=16L*1024*1024){decoded.put(hash,new Result(source,wav));bytes+=cost;}
            return wav;
        }
    }
    private static void importSound(Path root,String relative,InputStream in,
            Map<String,LinkedHashSet<String>> entries,Map<String,String> mapping,Set<String> copied,Mp3Memo decoded,int[] writes)throws IOException {
        String lower=relative.toLowerCase(Locale.ROOT);
        if(!lower.matches("[a-z0-9_./ -]+\\.(ogg|wav|mp3)")||lower.contains("..")||lower.startsWith("/"))return;
        String name=relative.substring(0,relative.lastIndexOf('.')).replace('/','.');
        String event=name.replaceFirst("[0-9]+$","").trim();
        if(event.isBlank())return;
        String id="legacy_effect."+event.toLowerCase(Locale.ROOT).replace(' ','_');
        String filename="legacy_effect/"+lower.replace(' ','_');
        if(!copied.contains(filename)) {
            byte[] bytes=in.readNBytes(32*1024*1024+1);
            boolean ogg=bytes.length>=12&&bytes[0]=='O'&&bytes[1]=='g'&&bytes[2]=='g'&&bytes[3]=='S';
            boolean wav=bytes.length>=12&&bytes[0]=='R'&&bytes[1]=='I'&&bytes[2]=='F'&&bytes[3]=='F'&&bytes[8]=='W'&&bytes[9]=='A'&&bytes[10]=='V'&&bytes[11]=='E';
            if(bytes.length>32*1024*1024)return;
            if(!ogg&&!wav&&LegacyMp3Decoder.hasMp3Header(bytes)){
                try{bytes=decoded.convert(bytes);wav=true;Logger.info("[sounds] original MP3 decoded to native PCM WAV: "+relative+" bytes="+bytes.length);}
                catch(IOException failure){Logger.warn("[sounds] original MP3 could not decode: "+relative+" "+failure);return;}
            }
            if(!ogg&&!wav){Logger.warn("[sounds] unsupported original audio encoding: "+relative);return;}

            if(ogg&&!filename.endsWith(".ogg"))filename=filename.substring(0,filename.lastIndexOf('.'))+".ogg";
            if(wav&&!filename.endsWith(".wav"))filename=filename.substring(0,filename.lastIndexOf('.'))+".wav";
            Path out=root.resolve(filename).normalize();
            if(!out.startsWith(root.normalize()))return;
            if(LegacyAudioEffectReuse.writeExact(root,out,bytes))writes[0]++;else writes[1]++;copied.add(filename);
        }
        entries.computeIfAbsent(id,k->new LinkedHashSet<>()).add(filename);
        mapping.putIfAbsent(event,"legacybridge:"+id);
        mapping.putIfAbsent(name,"legacybridge:"+id);


        if(event.startsWith("atmos_hl.")||event.startsWith("matmos_hl."))mapping.putIfAbsent(name.replaceAll("[0-8]",""),"legacybridge:"+id);

    }

}
