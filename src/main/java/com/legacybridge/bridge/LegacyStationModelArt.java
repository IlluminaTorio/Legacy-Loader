package com.legacybridge.bridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.legacybridge.LegacyBabricFabricContainer;
import java.awt.AlphaComposite;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;

public final class LegacyStationModelArt {
    private static final String[] FACES={"down","up","north","south","west","east"};
    private record Id(String namespace,String path) {
        static Id parse(String value,String defaultNamespace)throws IOException {
            String[] p=value.split(":",-1);
            if(p.length>2)throw new IOException("Malformed Station resource ID");
            String ns=p.length==2?p[0]:defaultNamespace, path=p[p.length-1];
            if(!ns.matches("[a-z0-9_.-]+")||!path.matches("[a-z0-9_./-]+")||path.length()>160)
                throw new IOException("Malformed Station resource ID "+value);
            for(String part:path.split("/",-1))if(part.isEmpty()||part.equals(".")||part.equals(".."))
                throw new IOException("Malformed Station resource path "+value);
            return new Id(ns,path);
        }
    }
    private record Layer(JsonArray elements,Map<String,String> textures) {}
    private record Surface(BufferedImage image,boolean emission) {}
    public record Projection(BufferedImage[] color,BufferedImage[] emission) {}
    static final class PixelBudget {
        private long remaining;
        PixelBudget(long pixels){remaining=pixels;}
        void reserve(long pixels)throws IOException{
            if(pixels<0||pixels>remaining)throw new IOException("Original Station state model pixel budget exceeded");
            remaining-=pixels;
        }
    }
    private LegacyStationModelArt(){}

    public static BufferedImage[] fullCube(String namespace,String path,LegacyBabricFabricContainer provider)throws IOException {
        Projection projection=projectCube(namespace,path,provider);return projection==null?null:projection.color;
    }
    public static Projection projectCube(String namespace,String path,LegacyBabricFabricContainer provider)throws IOException {
        return projectCube(namespace,path,provider,Map.of());
    }
    public static Projection projectCube(String namespace,String path,LegacyBabricFabricContainer provider,Map<String,String> properties)throws IOException {
        return projectCube(namespace,path,provider,properties,null);
    }
    static Projection projectCube(String namespace,String path,LegacyBabricFabricContainer provider,Map<String,String> properties,PixelBudget budget)throws IOException {
        Id model;
        JsonObject state=json(provider,new Id(namespace,path),"blockstates");
        if(state==null)return null;
        if(!state.keySet().equals(Set.of("variants"))||!state.get("variants").isJsonObject())return null;
        JsonObject variants=state.getAsJsonObject("variants");
        if(variants.size()>64||properties.isEmpty()&&!variants.keySet().equals(Set.of("")))return null;
        JsonObject variant=null;
        for(var entry:variants.entrySet()) {
            var parsed=new HashMap<String,String>();
            if(!entry.getKey().isEmpty())for(String assignment:entry.getKey().split(",",-1)) {
                String[] pair=assignment.split("=",-1);
                if(pair.length!=2||pair[0].isEmpty()||pair[1].isEmpty()||parsed.putIfAbsent(pair[0],pair[1])!=null)return null;
            }
            if(parsed.equals(properties)) {
                if(variant!=null||!entry.getValue().isJsonObject())return null;
                variant=entry.getValue().getAsJsonObject();
            }
        }
        if(variant==null)return null;
        if(!variant.keySet().equals(Set.of("model"))||!variant.get("model").isJsonPrimitive())return null;
        model=Id.parse(variant.get("model").getAsString(),namespace);
        Layer resolved=load(provider,model,new HashSet<>(),0);
        if(resolved==null||resolved.elements==null||resolved.elements.size()<1||resolved.elements.size()>8)return null;
        List<List<Surface>> art=new ArrayList<>(6);
        for(int i=0;i<6;i++)art.add(new ArrayList<>());
        Map<Id,BufferedImage> cache=new HashMap<>();
        for(JsonElement entry:resolved.elements) {
            if(!entry.isJsonObject())return null;
            JsonObject element=entry.getAsJsonObject();
            if(!Set.of("from","to","faces").containsAll(element.keySet())||!point(element.get("from"),0)||!point(element.get("to"),16)
                    ||!element.has("faces")||!element.get("faces").isJsonObject())return null;
            JsonObject faces=element.getAsJsonObject("faces");
            if(!faces.keySet().equals(Set.of(FACES)))return null;
            for(int i=0;i<FACES.length;i++) {
                JsonElement faceValue=faces.get(FACES[i]);if(!faceValue.isJsonObject())return null;
                JsonObject face=faceValue.getAsJsonObject();
                if(!Set.of("texture","cullface","emission").containsAll(face.keySet())||!face.has("texture")
                    ||(face.has("cullface")&&!FACES[i].equals(face.get("cullface").getAsString())))return null;
                double emission=face.has("emission")?face.get("emission").getAsDouble():0;
                if(emission!=0&&emission!=1)return null;
                String name=face.get("texture").getAsString();
                Set<String> seen=new HashSet<>();
                while(name.startsWith("#")) {
                    if(!seen.add(name)||seen.size()>32)return null;
                    name=resolved.textures.get(name.substring(1));if(name==null)return null;
                }
                Id texture=Id.parse(name,"minecraft");
                BufferedImage image=cache.get(texture);
                if(image==null){
                    image=texture(provider,texture,budget);
                    if(image==null)throw new IOException("Missing original Station model texture "+texture.namespace+":"+texture.path);
                    cache.put(texture,image);
                }
                art.get(i).add(new Surface(image,emission==1));
            }
        }
        BufferedImage[] images=new BufferedImage[6],masks=new BufferedImage[6];
        for(int i=0;i<6;i++) {
            var layers=art.get(i);
            BufferedImage first=layers.get(0).image;
            int width=first.getWidth(),height=first.getHeight();
            for(var layer:layers)if(layer.image.getWidth()!=width||layer.image.getHeight()!=height)return null;
            boolean emissions=layers.stream().anyMatch(Surface::emission);
            if(layers.size()==1)images[i]=first;
            else{
                if(budget!=null)budget.reserve((long)width*height);
                BufferedImage out=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
                var g=out.createGraphics();try{g.setComposite(AlphaComposite.SrcOver);for(var layer:layers)g.drawImage(layer.image,0,0,null);}finally{g.dispose();}
                images[i]=out;
            }
            if(emissions) {
                if(budget!=null)budget.reserve((long)width*height);
                BufferedImage mask=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
                for(int y=0;y<height;y++)for(int x=0;x<width;x++){
                    boolean lit=false;
                    for(var layer:layers){
                        int alpha=layer.image.getRGB(x,y)>>>24;
                        if(alpha!=0&&alpha!=255)return null;
                        if(alpha==255)lit=layer.emission;
                    }
                    mask.setRGB(x,y,lit?0xffff0000:0xff000000);
                }
                masks[i]=mask;
            }
        }
        return new Projection(images,masks);
    }
    private static boolean point(JsonElement e,int n) {
        if(e==null||!e.isJsonArray()||e.getAsJsonArray().size()!=3)return false;
        for(var c:e.getAsJsonArray())if(!c.isJsonPrimitive()||!c.getAsJsonPrimitive().isNumber()||c.getAsDouble()!=n)return false;
        return true;
    }
    private static Layer load(LegacyBabricFabricContainer provider,Id id,Set<Id> seen,int depth)throws IOException {
        if(depth>16||!seen.add(id))return null;
        if(id.namespace.equals("minecraft")&&id.path.equals("block/block"))return new Layer(null,Map.of());
        JsonObject object=json(provider,id,"models");
        if(object==null)return null;
        Layer parent=new Layer(null,Map.of());
        if(object.has("parent")){
            String name=object.get("parent").getAsString();
            parent=load(provider,Id.parse(name,"minecraft"),seen,depth+1);
            if(parent==null)return null;
        }
        Map<String,String> textures=new HashMap<>(parent.textures);
        if(object.has("textures")){
            if(!object.get("textures").isJsonObject())return null;
            for(var e:object.getAsJsonObject("textures").entrySet()) {
                if(!e.getValue().isJsonPrimitive()||!e.getValue().getAsJsonPrimitive().isString())return null;
                textures.put(e.getKey(),e.getValue().getAsString());
            }
        }
        if(textures.size()>128)return null;
        JsonArray elements=object.has("elements")?object.getAsJsonArray("elements"):parent.elements;
        return new Layer(elements,Map.copyOf(textures));
    }
    private static LegacyBabricFabricContainer providerFor(LegacyBabricFabricContainer source,String namespace) {
        if(source.getMetadata().getId().equals(namespace))return source;
        String mod=namespace.equals("minecraft")?"station-renderer-api-v0":namespace;
        return FabricLoader.getInstance().getModContainer(mod).filter(LegacyBabricFabricContainer.class::isInstance)
                .map(LegacyBabricFabricContainer.class::cast).orElse(null);
    }
    private static JsonObject json(LegacyBabricFabricContainer provider,Id id,String kind)throws IOException {
        var owner=providerFor(provider,id.namespace);if(owner==null)return null;
        var path=owner.findPath("assets/"+id.namespace+"/stationapi/"+kind+"/"+id.path+".json");
        if(path.isEmpty())return null;
        if(Files.size(path.get())>65536)throw new IOException("Oversized Station model");
        try(var in=Files.newBufferedReader(path.get(),StandardCharsets.UTF_8)){
            var e=JsonParser.parseReader(in);return e.isJsonObject()?e.getAsJsonObject():null;
        }
    }
    private static BufferedImage texture(LegacyBabricFabricContainer source,Id id,PixelBudget budget)throws IOException {
        var owner=providerFor(source,id.namespace);
        if(owner!=null){
            var path=owner.findPath("assets/"+id.namespace+"/stationapi/textures/"+id.path+".png");
            if(path.isPresent()&&Files.size(path.get())<=4L<<20)
                try(var in=Files.newInputStream(path.get())){return image(in,1024,budget);}
        }
        if(!id.namespace.equals("minecraft"))return null;
        try(var in=LegacyStationModelArt.class.getResourceAsStream("/assets/minecraft/textures/"+id.path+".png")){
            return in==null?null:image(in,1024,budget);
        }
    }
    static BufferedImage image(InputStream in,int max)throws IOException {return image(in,max,null);}
    private static BufferedImage image(InputStream in,int max,PixelBudget budget)throws IOException {
        try(var input=ImageIO.createImageInputStream(in)){
            if(input==null)return null;var readers=ImageIO.getImageReaders(input);if(!readers.hasNext())return null;
            var reader=readers.next();try{reader.setInput(input,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);
                if(w<1||h<1||w>max||h>max)return null;if(budget!=null)budget.reserve((long)w*h);return reader.read(0);
            }finally{reader.dispose();}
        }
    }
}
