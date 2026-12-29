package com.legacybridge.bridge;

import com.legacybridge.LegacyBabricFabricContainer;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

final class LegacyStationAtlasManifest {
    private static final String ROOT="/legacybridge/station-atlas/";
    private record Fingerprint(String entry,String sha){}
    private record ModManifest(List<Fingerprint> checks,Map<String,String> items,Map<String,String[]> blocks,Map<String,String[][]> metas,Map<String,Map<String,String[]>> states,Map<String,Map<Integer,String>> itemMetas){}
    private static final Map<String,ModManifest> MANIFESTS=load();
    private static final Map<File,Map<String,Boolean>> VERIFIED=new HashMap<>();
    private static final Map<BufferedImage,byte[]> ANIMATION=Collections.synchronizedMap(new WeakHashMap<>());
    private LegacyStationAtlasManifest(){}
    static byte[] animation(BufferedImage image){return ANIMATION.get(image);}
    static void rememberAnimation(BufferedImage image,byte[] meta){if(image!=null&&meta!=null)ANIMATION.put(image,meta);}
    static byte[] animationMetadata(LegacyBabricFabricContainer provider,String asset,int w,int h)throws IOException{
        if(w<1||h<w||h%w!=0||h/w>64)return null;
        var path=provider.findPath(asset+".mcmeta");if(path.isEmpty()||Files.size(path.get())>4096)return null;
        byte[] raw=Files.readAllBytes(path.get());var root=com.google.gson.JsonParser.parseString(new String(raw,StandardCharsets.UTF_8)).getAsJsonObject();
        var animation=root.getAsJsonObject("animation");if(animation==null)return null;
        if(animation.has("width")&&animation.get("width").getAsInt()!=w||animation.has("height")&&animation.get("height").getAsInt()!=w)return null;
        if(animation.has("frametime")&&(animation.get("frametime").getAsInt()<1||animation.get("frametime").getAsInt()>12000))return null;
        if(animation.has("frames")){
            var frames=animation.getAsJsonArray("frames");if(frames.size()<1||frames.size()>64)return null;
            for(var frame:frames){int index=frame.isJsonObject()?frame.getAsJsonObject().get("index").getAsInt():frame.getAsInt();if(index<0||index>=h/w)return null;if(frame.isJsonObject()&&frame.getAsJsonObject().has("time")&&(frame.getAsJsonObject().get("time").getAsInt()<1||frame.getAsJsonObject().get("time").getAsInt()>12000))return null;}
        }
        return raw;
    }

    private static List<String[]> rows(String resource,int width){
        List<String[]> out=new ArrayList<>();
        try(var raw=LegacyStationAtlasManifest.class.getResourceAsStream(ROOT+resource)){
            if(raw==null)return out;
            try(var in=new BufferedReader(new InputStreamReader(raw,StandardCharsets.UTF_8))){
                String line;int n=0;while((line=in.readLine())!=null&&n++<8192){String[] f=line.split("\\t",-1);if(f.length==width)out.add(f);}
            }
        }catch(IOException ignored){}return out;
    }
    private static boolean safe(String v){return v!=null&&v.length()<=256&&v.matches("[a-zA-Z0-9_./-]+")&&Arrays.stream(v.split("/",-1)).noneMatch(s->s.isEmpty()||s.equals(".")||s.equals(".."));}
    private static Map<String,ModManifest> load(){
        Map<String,List<Fingerprint>> checks=new LinkedHashMap<>();
        for(String[] f:rows("verified.tsv",3))if(safe(f[0])&&safe(f[1])&&f[2].matches("[0-9a-f]{64}"))checks.computeIfAbsent(f[0],x->new ArrayList<>()).add(new Fingerprint(f[1],f[2]));
        Map<String,ModManifest> out=new HashMap<>();
        for(var e:checks.entrySet()){
            String owner=e.getKey();Map<String,String> items=new HashMap<>();Map<String,String[]> blocks=new HashMap<>();Map<String,String[][]> metas=new HashMap<>();Map<String,Map<String,String[]>> states=new HashMap<>();Map<String,Map<Integer,String>> itemMetas=new HashMap<>();
            for(String[] f:rows(owner+"-item-textures.tsv",3))if(owner.equals(f[0])&&safe(f[1])&&safe(f[2]))items.put(f[1],f[2]);
            for(String[] f:rows(owner+"-block-textures.tsv",8))if(owner.equals(f[0])&&safe(f[1])&&Arrays.stream(f,2,8).allMatch(LegacyStationAtlasManifest::safe))blocks.put(f[1],Arrays.copyOfRange(f,2,8));
            for(String[] f:rows(owner+"-block-meta-textures.tsv",9))if(owner.equals(f[0])&&safe(f[1])&&Arrays.stream(f,3,9).allMatch(LegacyStationAtlasManifest::safe)){
                try{int i=Integer.parseInt(f[2]);if(i>=0&&i<16)metas.computeIfAbsent(f[1],x->new String[16][])[i]=Arrays.copyOfRange(f,3,9);}catch(NumberFormatException ignored){}
            }
            for(String[] f:rows(owner+"-block-state-textures.tsv",9))if(owner.equals(f[0])&&safe(f[1])&&f[2].length()<=128&&f[2].matches("[a-z0-9_]+=[a-z0-9_-]+(,[a-z0-9_]+=[a-z0-9_-]+)*")&&Arrays.stream(f,3,9).allMatch(LegacyStationAtlasManifest::safe))states.computeIfAbsent(f[1],x->new HashMap<>()).put(f[2],Arrays.copyOfRange(f,3,9));
            for(String[] f:rows(owner+"-item-meta-textures.tsv",4))if(owner.equals(f[0])&&safe(f[1])&&safe(f[3])){
                try{int i=Integer.parseInt(f[2]);if(i>=0&&i<16)itemMetas.computeIfAbsent(f[1],x->new HashMap<>()).put(i,f[3]);}catch(NumberFormatException ignored){}
            }
            out.put(owner,new ModManifest(List.copyOf(e.getValue()),Map.copyOf(items),Map.copyOf(blocks),Map.copyOf(metas),Map.copyOf(states),Map.copyOf(itemMetas)));
        }
        return Map.copyOf(out);
    }
    private static synchronized boolean verified(String owner,File jar){
        ModManifest m=MANIFESTS.get(owner);if(m==null||jar==null||m.checks.isEmpty())return false;
        Map<String,Boolean> map=VERIFIED.computeIfAbsent(jar,f->new HashMap<>());Boolean prior=map.get(owner);if(prior!=null)return prior;
        boolean ok=false;
        try(var archive=new ZipFile(jar)){
            ok=true;for(Fingerprint f:m.checks){var entry=archive.getEntry(f.entry);if(entry==null||entry.getSize()<0||entry.getSize()>(4L<<20)){ok=false;break;}
                try(var in=archive.getInputStream(entry)){String digest=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()));if(!f.sha.equals(digest)){ok=false;break;}}
            }
        }catch(Exception failure){ok=false;}
        map.put(owner,ok);return ok;
    }
    static Map<Integer,BufferedImage> itemMetaArt(String owner,String path,File jar,LegacyBabricFabricContainer provider){
        ModManifest m=MANIFESTS.get(owner);if(m==null||!verified(owner,jar))return Map.of();Map<Integer,String> paths=m.itemMetas.get(path);if(paths==null||!paths.containsKey(0))return Map.of();
        Map<Integer,BufferedImage> result=new LinkedHashMap<>();
        try{for(var e:new TreeMap<>(paths).entrySet()){
            String value=e.getValue();BufferedImage image=null;
            if(value.startsWith("beta-terrain/")){
                int index=Integer.parseInt(value.substring("beta-terrain/".length()));if(index<0||index>255)return Map.of();
                try(var in=LegacyStationAtlasManifest.class.getResourceAsStream("/b173assets/terrain.png")){if(in==null)return Map.of();BufferedImage sheet=ImageIO.read(in);if(sheet==null||sheet.getWidth()!=256||sheet.getHeight()!=256)return Map.of();image=sheet.getSubimage(index%16*16,index/16*16,16,16);}
            }else if(value.startsWith("item/")){
                var asset=provider.findPath("assets/"+owner+"/stationapi/textures/"+value+".png");if(asset.isEmpty()||Files.size(asset.get())>(1<<20))return Map.of();
                try(var in=Files.newInputStream(asset.get());var imageIn=ImageIO.createImageInputStream(in)){if(imageIn==null)return Map.of();var readers=ImageIO.getImageReaders(imageIn);if(!readers.hasNext())return Map.of();var reader=readers.next();try{reader.setInput(imageIn,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);if(w<1||w>256||w!=h)return Map.of();image=reader.read(0);}finally{reader.dispose();}}
            }
            if(image==null)return Map.of();result.put(e.getKey(),image);
        }}catch(IOException|RuntimeException failure){return Map.of();}
        return Map.copyOf(result);
    }
    static String itemPath(String owner,String path,File jar){ModManifest m=MANIFESTS.get(owner);return m!=null&&verified(owner,jar)?m.items.get(path):null;}
    static LegacyStationModelArt.Projection blockArt(String owner,String path,File jar,LegacyBabricFabricContainer provider){
        ModManifest m=MANIFESTS.get(owner);if(m==null||!verified(owner,jar))return null;
        String[] faces=m.blocks.get(path);if(faces==null)return null;
        BufferedImage[] color=loadFaces(owner,faces,provider,new HashMap<>());return color==null?null:new LegacyStationModelArt.Projection(color,new BufferedImage[6]);
    }
    static BufferedImage[][] metaArt(String owner,String path,File jar,LegacyBabricFabricContainer provider){
        ModManifest m=MANIFESTS.get(owner);if(m==null||!verified(owner,jar))return null;
        String[][] faces=m.metas.get(path);if(faces==null||faces[0]==null)return null;
        Map<String,BufferedImage> cache=new HashMap<>();BufferedImage[][] result=new BufferedImage[16][];
        for(int i=0;i<16;i++)if(faces[i]!=null){result[i]=loadFaces(owner,faces[i],provider,cache);if(result[i]==null)return null;}
        return result;
    }
    static boolean hasStateArt(String owner,String path,File jar){ModManifest m=MANIFESTS.get(owner);return m!=null&&verified(owner,jar)&&m.states.containsKey(path);}
    static LegacyStationModelArt.Projection[] stateArts(String owner,String path,File jar,LegacyBabricFabricContainer provider,List<Map<String,String>> layout){
        ModManifest m=MANIFESTS.get(owner);if(m==null||!verified(owner,jar)||layout.isEmpty()||layout.size()>256)return null;
        Map<String,String[]> states=m.states.get(path);if(states==null)return null;
        Map<String,BufferedImage> cache=new HashMap<>();LegacyStationModelArt.Projection[] result=new LegacyStationModelArt.Projection[layout.size()];
        for(int i=0;i<layout.size();i++){
            String key=new TreeMap<>(layout.get(i)).entrySet().stream().map(e->e.getKey()+"="+e.getValue()).collect(java.util.stream.Collectors.joining(","));
            String[] faces=states.get(key);if(faces==null)return null;
            BufferedImage[] color=loadFaces(owner,faces,provider,cache);if(color==null)return null;
            result[i]=new LegacyStationModelArt.Projection(color,new BufferedImage[6]);
        }
        return result;
    }
    static int metaMask(String owner,String path,File jar){ModManifest m=MANIFESTS.get(owner);if(m==null||!verified(owner,jar))return 0;String[][] faces=m.metas.get(path);if(faces==null)return 0;int mask=0;for(int i=0;i<faces.length;i++)if(faces[i]!=null)mask|=1<<i;return mask;}
    static boolean hasBlockArt(String owner,String path,File jar){ModManifest m=MANIFESTS.get(owner);return m!=null&&verified(owner,jar)&&m.blocks.containsKey(path);}
    static boolean hasMetaArt(String owner,String path,File jar){ModManifest m=MANIFESTS.get(owner);return m!=null&&verified(owner,jar)&&m.metas.containsKey(path);}
    private static BufferedImage[] loadFaces(String owner,String[] faces,LegacyBabricFabricContainer provider,Map<String,BufferedImage> cache){
        BufferedImage[] color=new BufferedImage[6];
        try{for(int i=0;i<6;i++){
            if(cache.containsKey(faces[i])){color[i]=cache.get(faces[i]);continue;}
            if(faces[i].startsWith("beta-terrain/")){
                int index=Integer.parseInt(faces[i].substring("beta-terrain/".length()));if(index<0||index>255)return null;
                try(var in=LegacyStationAtlasManifest.class.getResourceAsStream("/b173assets/terrain.png")){
                    if(in==null)return null;var sheet=ImageIO.read(in);if(sheet==null||sheet.getWidth()!=256||sheet.getHeight()!=256)return null;
                    color[i]=sheet.getSubimage(index%16*16,index/16*16,16,16);cache.put(faces[i],color[i]);continue;
                }
            }
            String assetPath="assets/"+owner+"/stationapi/textures/block/"+faces[i]+".png";var asset=provider.findPath(assetPath);
            if(asset.isEmpty()||Files.size(asset.get())>(1<<20))return null;
            try(var in=Files.newInputStream(asset.get());var imageIn=ImageIO.createImageInputStream(in)){
                if(imageIn==null)return null;var readers=ImageIO.getImageReaders(imageIn);if(!readers.hasNext())return null;var reader=readers.next();
                try{reader.setInput(imageIn,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);if(w<1||h<1||w>256||h>16384)return null;byte[] animation=w==h?null:animationMetadata(provider,assetPath,w,h);if(w!=h&&animation==null)return null;color[i]=reader.read(0);if(animation!=null)ANIMATION.put(color[i],animation);cache.put(faces[i],color[i]);}finally{reader.dispose();}
            }
        }}catch(IOException|RuntimeException failure){return null;}
        return color;
    }
}
