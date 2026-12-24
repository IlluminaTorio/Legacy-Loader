package com.legacybridge;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import net.minecraft.src.ItemRecord;
                                                                                                         
public final class LegacyRecordBridge {
    private static final Map<Object,String> soundKeys=new IdentityHashMap<>();
    private LegacyRecordBridge(){}
    public static String soundKey(Object record){return soundKeys.get(record);}
    public static void writeAssets(Path assets){
        Map<String,Map<String,String>> events=new LinkedHashMap<>();
        for(var p:LegacyContentRegistry.items()) {
            if(!p.registered || !(p.shimItem instanceof ItemRecord record) || record.recordName==null || record.recordName.isBlank() || p.modId==null || !p.modId.matches("[a-z0-9_]+")) continue;
            String event="record."+LegacyContentRegistry.slugify(record.recordName), filename="record/"+LegacyContentRegistry.slugify(record.recordName)+".ogg";
            try {
                byte[] audio=null;
                for(var owner:LegacyModManager.loaded()) if(p.modId.equals(owner.id)) {
                    audio=readTrack(owner.jar,record.recordName);
                    if(audio==null && owner.parentJar!=null && !owner.parentJar.equals(owner.jar))audio=readTrack(owner.parentJar,record.recordName);
                    if(audio!=null)break;
                }
                if(audio==null)audio=readInstalledTrack(record.recordName);
                if(audio==null){Logger.warn("[records] source OGG not found for "+p.modId+":"+record.recordName);continue;}
                Path dir=assets.resolve(p.modId).resolve("sounds");Path output=dir.resolve(filename);Files.createDirectories(output.getParent());Files.write(output,audio);
                events.computeIfAbsent(p.modId,ignored->new LinkedHashMap<>()).put(event,filename);
                String key=p.modId+":"+event;soundKeys.put(record,key);if(p.btaItem!=null)soundKeys.put(p.btaItem,key);
                if("ItemAetherRecord".equals(record.getClass().getName()))LegacyContentRegistry.putTranslation(key,record.recordName);
                else if(p.display!=null)LegacyContentRegistry.putTranslation(key,p.display);
                Logger.info("[records] original audio "+key+" bytes="+audio.length);
            }catch(IOException|RuntimeException e){Logger.warn("[records] asset error "+p.modId+":"+record.recordName+" "+e);}
        }
        for(var e:events.entrySet())try{
            Path dir=assets.resolve(e.getKey()).resolve("sounds");StringBuilder out=new StringBuilder("{\n");boolean first=true;
            for(var track:e.getValue().entrySet()) {if(!first)out.append(",\n");first=false;out.append("\"").append(track.getKey()).append("\":{\"sounds\":[{\"name\":\"").append(track.getValue()).append("\",\"stream\":true,\"attenuation_distance\":64}]}");}
            Files.writeString(dir.resolve("sounds.json"),out.append("\n}\n").toString());
        }catch(IOException err){Logger.warn("[records] sound registry error "+err);}
    }
                                                                          
                                                                            
                                                    
    private static byte[] readInstalledTrack(String name)throws IOException{
        if(name==null||name.isBlank()||name.contains("/")||name.contains("\\"))return null;
        Path root=FabricPaths.gameDir().resolve("resources/mod/streaming");Path file=root.resolve(name+".ogg");
        if(!Files.isRegularFile(file)||Files.isSymbolicLink(file)||Files.size(file)>64L*1024*1024||Files.size(file)<4)return null;
        byte[] b=Files.readAllBytes(file);return b[0]=='O'&&b[1]=='g'&&b[2]=='g'&&b[3]=='S'?b:null;
    }
    private static byte[] readTrack(File archive,String name)throws IOException {
        if(archive==null||!archive.isFile()||name.contains("/")||name.contains("\\"))return null;
        try(ZipFile zip=new ZipFile(archive)){
            ZipEntry chosen=null;var list=zip.entries();
            String basename=(name+".ogg").toLowerCase(Locale.ROOT);
            while(list.hasMoreElements()) {ZipEntry e=list.nextElement();String n=e.getName().replace('\\','/').toLowerCase(Locale.ROOT);
                if(e.isDirectory()||e.getSize()<4||e.getSize()>64L*1024*1024||!n.endsWith("/"+basename)||!(n.contains("/streaming/")||n.contains("/records/")))continue;
                if(chosen!=null)return null;chosen=e;
            }
            if(chosen==null)return null;
            try(InputStream in=zip.getInputStream(chosen)){byte[] b=in.readNBytes(64*1024*1024+1);if(b.length>64*1024*1024||b.length<4||b[0]!='O'||b[1]!='g'||b[2]!='g'||b[3]!='S')return null;return b;}
        }
    }
}
