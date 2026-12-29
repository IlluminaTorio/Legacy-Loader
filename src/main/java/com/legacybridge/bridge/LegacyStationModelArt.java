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
import java.util.LinkedHashMap;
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
    private record Layer(JsonArray elements,Map<String,String> textures,Boolean ambientOcclusion) {}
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
        Variant selected=variant(json(provider,new Id(namespace,path),"blockstates"),properties,namespace);
        if(selected==null)return null;Id model=selected.model;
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
            if(faces.size()<1||!Set.of(FACES).containsAll(faces.keySet()))return null;
            for(int i=0;i<FACES.length;i++) {
                JsonElement faceValue=faces.get(FACES[i]);if(faceValue==null)continue;if(!faceValue.isJsonObject())return null;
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
            var layers=art.get(i);if(layers.isEmpty())return null;
            BufferedImage first=layers.get(0).image;
            int width=first.getWidth(),height=first.getHeight();
            for(var layer:layers)if(layer.image.getWidth()!=width||layer.image.getHeight()!=height)return null;
            boolean emissions=layers.stream().anyMatch(Surface::emission);
            byte[] animation=LegacyStationAtlasManifest.animation(first);
            for(var layer:layers)if(!java.util.Arrays.equals(animation,LegacyStationAtlasManifest.animation(layer.image)))return null;
            if(layers.size()==1)images[i]=first;
            else{
                if(budget!=null)budget.reserve((long)width*height);
                BufferedImage out=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);
                var g=out.createGraphics();try{g.setComposite(AlphaComposite.SrcOver);for(var layer:layers)g.drawImage(layer.image,0,0,null);}finally{g.dispose();}
                images[i]=out;
                if(animation!=null)LegacyStationAtlasManifest.rememberAnimation(out,animation);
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
                masks[i]=mask;if(animation!=null)LegacyStationAtlasManifest.rememberAnimation(mask,animation);
            }
        }
        if(selected.rotation!=0){images=rotateFaces(images,selected.rotation,budget);masks=rotateFaces(masks,selected.rotation,budget);}
        return new Projection(images,masks);
    }
    private record Variant(Id model,int rotation){}
    private static Variant variant(JsonObject state,Map<String,String> properties,String namespace)throws IOException{
        if(state==null||!state.keySet().equals(Set.of("variants"))||!state.get("variants").isJsonObject())return null;
        JsonObject variants=state.getAsJsonObject("variants");if(variants.size()>1024||properties.isEmpty()&&!variants.keySet().equals(Set.of("")))return null;
        JsonObject selected=null;
        for(var entry:variants.entrySet()){
            var terms=new HashMap<String,String>();if(!entry.getKey().isEmpty())for(String assignment:entry.getKey().split(",",-1)){
                String[] pair=assignment.split("=",-1);if(pair.length!=2||pair[0].isEmpty()||pair[1].isEmpty()||terms.putIfAbsent(pair[0],pair[1])!=null)return null;
            }


            if(properties.entrySet().containsAll(terms.entrySet())){
                if(selected!=null)return null;
                if(entry.getValue().isJsonObject())selected=entry.getValue().getAsJsonObject();
                else if(namespace.equals("bnb")&&entry.getValue().isJsonArray()){
                    String model=null;JsonObject base=null;
                    for(var raw:entry.getValue().getAsJsonArray()){
                        if(!raw.isJsonObject())return null;var option=raw.getAsJsonObject();
                        if(!Set.of("model","x","y").containsAll(option.keySet())||!option.has("model")||!option.get("model").isJsonPrimitive())return null;
                        String id=option.get("model").getAsString();if(model==null)model=id;else if(!model.equals(id))return null;
                        int rx=option.has("x")?option.get("x").getAsInt():0,ry=option.has("y")?option.get("y").getAsInt():0;
                        if(!Set.of(0,90,180,270).contains(rx)||!Set.of(0,90,180,270).contains(ry))return null;
                        if(rx==0&&ry==0){if(base!=null)return null;base=new JsonObject();base.addProperty("model",id);}
                    }
                    if(base==null)return null;selected=base;
                }else return null;
            }
        }
        if(selected==null||!Set.of("model","y").containsAll(selected.keySet())||!selected.has("model")||!selected.get("model").isJsonPrimitive())return null;
        int y=0;if(selected.has("y")){var e=selected.get("y");if(!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isNumber())return null;y=e.getAsBigDecimal().intValueExact();if(y!=0&&y!=90&&y!=180&&y!=270)return null;}
        return new Variant(Id.parse(selected.get("model").getAsString(),namespace),y);
    }
    static List<String> variantKeys(String namespace,String path,LegacyBabricFabricContainer provider,List<Map<String,String>> properties)throws IOException{
        JsonObject blockState=json(provider,new Id(namespace,path),"blockstates");var keys=new ArrayList<String>(properties.size());
        for(var state:properties){Variant selected=variant(blockState,state,namespace);keys.add(selected==null?null:selected.model.namespace+":"+selected.model.path+"@"+selected.rotation);}return keys;
    }
    private static BufferedImage[] rotateFaces(BufferedImage[] images,int rotation,PixelBudget budget)throws IOException{
        BufferedImage[] result=new BufferedImage[6];int turns=rotation/90;


        int[] around={2,5,3,4};for(int c=0;c<4;c++)result[around[(c+turns)%4]]=images[around[c]];
        result[0]=rotateImage(images[0],(4-turns)%4,budget);result[1]=rotateImage(images[1],turns,budget);return result;
    }
    private static BufferedImage rotateImage(BufferedImage image,int turns,PixelBudget budget)throws IOException{
        if(image==null||turns==0)return image;int w=image.getWidth(),h=image.getHeight();if(budget!=null)budget.reserve((long)w*h);var rotated=new BufferedImage(turns%2==0?w:h,turns%2==0?h:w,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){int nx=turns==1?h-1-y:turns==2?w-1-x:y;int ny=turns==1?x:turns==2?h-1-y:w-1-x;rotated.setRGB(nx,ny,image.getRGB(x,y));}return rotated;
    }





    public record Geometry(JsonObject model,List<BufferedImage> art,int particleIndex) {
        public BufferedImage particle(){return art.get(particleIndex);}
        public JsonObject nativeModel(String id){
            JsonObject result=model.deepCopy(),textures=new JsonObject();
            for(int i=0;i<art.size();i++)textures.addProperty("a"+i,id+"_station_a"+i);
            for(String face:FACES)textures.addProperty("particle_"+face,"#a"+particleIndex);
            textures.addProperty("particle","#a"+particleIndex);
            result.add("textures",textures);return result;
        }
    }
    private static boolean finiteArray(JsonElement e,int length,double min,double max){
        if(e==null||!e.isJsonArray()||e.getAsJsonArray().size()!=length)return false;
        for(var item:e.getAsJsonArray()){if(!item.isJsonPrimitive()||!item.getAsJsonPrimitive().isNumber())return false;double n=item.getAsDouble();if(!Double.isFinite(n)||n<min||n>max)return false;}
        return true;
    }
    private static boolean bool(JsonElement e){return e!=null&&e.isJsonPrimitive()&&e.getAsJsonPrimitive().isBoolean();}
    private static Id resolveTexture(Layer layer,String name)throws IOException{
        var seen=new HashSet<String>();while(name.startsWith("#")){if(!seen.add(name)||seen.size()>32)return null;name=layer.textures.get(name.substring(1));if(name==null)return null;}
        return Id.parse(name,"minecraft");
    }
    private static int texIndex(LegacyBabricFabricContainer provider,Id id,Map<Id,Integer> indices,List<BufferedImage> images,PixelBudget budget)throws IOException{
        var old=indices.get(id);if(old!=null)return old;if(images.size()>=32)return -1;
        BufferedImage img=texture(provider,id,budget);if(img==null)return -1;int index=images.size();indices.put(id,index);images.add(img);return index;
    }
    static Geometry geometry(String namespace,String path,LegacyBabricFabricContainer provider,Map<String,String> properties,PixelBudget budget)throws IOException{
        Variant selected=variant(json(provider,new Id(namespace,path),"blockstates"),properties,namespace);
        if(selected==null||selected.rotation!=0)return null;
        return geometryModel(provider,selected.model,budget,false);
    }
    private static Geometry geometryModel(LegacyBabricFabricContainer provider,Id selected,PixelBudget budget,boolean extended)throws IOException{
        Layer layer=load(provider,selected,new HashSet<>(),0);
        if(layer==null||layer.elements==null||layer.elements.size()<1||layer.elements.size()>64)return null;
        var ids=new java.util.LinkedHashMap<Id,Integer>();var images=new ArrayList<BufferedImage>();var elements=new JsonArray();
        for(var value:layer.elements){
            if(!value.isJsonObject())return null;JsonObject src=value.getAsJsonObject();
            if(!(extended?Set.of("from","to","faces","rotation","shade","name"):Set.of("from","to","faces","rotation","shade")).containsAll(src.keySet())||(src.has("name")&&(!src.get("name").isJsonPrimitive()||!src.get("name").getAsJsonPrimitive().isString()))||!finiteArray(src.get("from"),3,-16,32)||!finiteArray(src.get("to"),3,-16,32)||!src.has("faces")||!src.get("faces").isJsonObject())return null;
            int flat=0;for(int a=0;a<3;a++){double from=src.getAsJsonArray("from").get(a).getAsDouble(),to=src.getAsJsonArray("to").get(a).getAsDouble();if(from>to)return null;if(from==to)flat++;}
            if(flat>1)return null;
            if(src.has("shade")&&!bool(src.get("shade")))return null;
            if(src.has("rotation")){
                if(!src.get("rotation").isJsonObject())return null;var rot=src.getAsJsonObject("rotation");
                if(!Set.of("origin","axis","angle","rescale").containsAll(rot.keySet())||!finiteArray(rot.get("origin"),3,-16,32)||!rot.has("axis")||!Set.of("x","y","z").contains(rot.get("axis").getAsString())||!rot.has("angle")||!rot.get("angle").isJsonPrimitive()||!rot.get("angle").getAsJsonPrimitive().isNumber()||(rot.has("rescale")&&!bool(rot.get("rescale"))))return null;
                double angle=rot.get("angle").getAsDouble();if(!Set.of(-45d,-22.5d,0d,22.5d,45d).contains(angle))return null;
            }
            JsonObject sourceFaces=src.getAsJsonObject("faces");if(sourceFaces.size()<1||sourceFaces.size()>6||!Set.of(FACES).containsAll(sourceFaces.keySet()))return null;
            JsonObject element=src.deepCopy(),faces=new JsonObject();element.remove("name");
            var emissive=new java.util.TreeMap<Integer,JsonObject>();
            for(var item:sourceFaces.entrySet()){
                if(!item.getValue().isJsonObject())return null;JsonObject face=item.getValue().getAsJsonObject();
                if(!(extended?Set.of("texture","uv","rotation","tintindex","cullface","emission"):Set.of("texture","uv","rotation","tintindex","cullface")).containsAll(face.keySet())||!face.has("texture")||!face.get("texture").isJsonPrimitive()||!face.get("texture").getAsJsonPrimitive().isString())return null;
                if(face.has("uv")&&!finiteArray(face.get("uv"),4,0,16))return null;
                if(face.has("cullface")&&!Set.of(FACES).contains(face.get("cullface").getAsString()))return null;
                if(face.has("rotation")&&!Set.of(0,90,180,270).contains(face.get("rotation").getAsBigDecimal().intValueExact()))return null;
                if(face.has("tintindex")&&!(extended?Set.of(-1,0,1,2,3):Set.of(-1,0)).contains(face.get("tintindex").getAsBigDecimal().intValueExact()))return null;
                Id id=resolveTexture(layer,face.get("texture").getAsString());if(id==null)return null;int index=texIndex(provider,id,ids,images,budget);if(index<0)return null;
                JsonObject copy=face.deepCopy();copy.addProperty("texture","#a"+index);
                double em=copy.has("emission")?copy.remove("emission").getAsDouble():0;
                if(!Double.isFinite(em)||em<0||em>1)return null;
                if(em==0)faces.add(item.getKey(),copy);
                else emissive.computeIfAbsent((int)Math.round(em*15),ignored->new JsonObject()).add(item.getKey(),copy);
            }
            if(faces.size()>0){element.add("faces",faces);elements.add(element);}
            for(var layerFaces:emissive.entrySet()){var lit=src.deepCopy();lit.remove("name");lit.add("faces",layerFaces.getValue());lit.addProperty("light_emission",layerFaces.getKey());elements.add(lit);}
        }


        int particle=0;String name=layer.textures.get("particle");if(name!=null&&!name.equals("#particle")){Id id=resolveTexture(layer,name);if(id==null)return null;particle=texIndex(provider,id,ids,images,budget);if(particle<0)return null;}
        if(images.isEmpty())return null;JsonObject model=new JsonObject();model.addProperty("ambientocclusion",layer.ambientOcclusion==null||layer.ambientOcclusion);model.add("elements",elements);
        return new Geometry(model,List.copyOf(images),particle);
    }
    public record ModelChoice(int model,int x,int y,int weight,boolean uvlock){}
    public record VariantArt(List<Geometry> models,List<List<List<ModelChoice>>> states,boolean multipart){
        public List<ModelChoice> selected(int ordinal,long seed){
            if(ordinal<0||ordinal>=states.size())ordinal=0;
            List<List<ModelChoice>> groups=states.get(ordinal);var result=new ArrayList<ModelChoice>();
            long selectionSeed=multipart?new java.util.Random(seed).nextLong():seed;
            for(var group:groups){
                if(group.isEmpty())continue;
                int total=0;for(var option:group)total+=option.weight;
                int raw=(int)new java.util.Random(selectionSeed).nextLong();int index=(int)(Math.abs((long)raw)%total);
                for(var choice:group){index-=choice.weight;if(index<0){result.add(choice);break;}}
            }
            return List.copyOf(result);
        }
        public static long seed(int x,int y,int z){long value=(long)x*3129871L^(long)z*116129781L^(long)y;value=value*value*42317861L+value*11L;return value>>16;}
    }
    private static boolean selectorMatches(JsonObject condition,Map<String,String> props){
        for(var e:condition.entrySet()){
            if(!e.getValue().isJsonPrimitive()||!e.getValue().getAsJsonPrimitive().isString())return false;
            String value=e.getValue().getAsString();var actual=props.get(e.getKey());if(actual==null)return false;
            boolean negate=value.startsWith("!");if(negate)value=value.substring(1);
            boolean matched=java.util.Arrays.asList(value.split("\\|",-1)).contains(actual);if(matched==negate)return false;
        }
        return true;
    }
    private static boolean variantMatches(String selector,Map<String,String> props){
        if(selector.isEmpty())return true;var seen=new HashSet<String>();
        for(String term:selector.split(",",-1)){
            String[] pair=term.split("=",-1);if(pair.length!=2||!seen.add(pair[0])||!java.util.Objects.equals(props.get(pair[0]),pair[1]))return false;
        }return true;
    }
    private static int quarter(JsonObject value,String axis){
        if(!value.has(axis))return 0;int degree=value.get(axis).getAsBigDecimal().intValueExact();
        if(!Set.of(0,90,180,270).contains(degree))throw new IllegalArgumentException("Invalid Station variant rotation");
        return degree/90;
    }
    private static List<ModelChoice> choices(JsonElement raw,String namespace,LegacyBabricFabricContainer provider,Map<Id,Integer> modelIds,List<Geometry> models,PixelBudget budget)throws IOException{
        JsonArray options;if(raw.isJsonArray())options=raw.getAsJsonArray();else {options=new JsonArray();options.add(raw);}
        if(options.size()==0||options.size()>128)return null;
        var result=new ArrayList<ModelChoice>();int sum=0;
        for(var entry:options){
            if(!entry.isJsonObject())return null;var obj=entry.getAsJsonObject();
            if(!Set.of("model","x","y","weight","uvlock").containsAll(obj.keySet())||!obj.has("model")||!obj.get("model").isJsonPrimitive()||!obj.get("model").getAsJsonPrimitive().isString())return null;
            if(obj.has("uvlock")&&!bool(obj.get("uvlock")))return null;
            int x=quarter(obj,"x"),y=quarter(obj,"y"),weight=obj.has("weight")?obj.get("weight").getAsBigDecimal().intValueExact():1;
            if(weight<1||weight>4096||(sum+=weight)>65536)return null;
            Id id=Id.parse(obj.get("model").getAsString(),namespace);Integer index=modelIds.get(id);
            if(index==null){if(models.size()>=256)return null;Geometry geometry=geometryModel(provider,id,budget,true);if(geometry==null)return null;index=models.size();models.add(geometry);modelIds.put(id,index);}
            result.add(new ModelChoice(index,x,y,weight,obj.has("uvlock")&&obj.get("uvlock").getAsBoolean()));
        }
        return List.copyOf(result);
    }
    static VariantArt variantArt(String namespace,String path,LegacyBabricFabricContainer provider,List<Map<String,String>> properties)throws IOException{
        if(properties.isEmpty()||properties.size()>512)return null;
        var state=json(provider,new Id(namespace,path),"blockstates");if(state==null)return null;
        boolean multipart=state.keySet().equals(Set.of("multipart"))&&state.get("multipart").isJsonArray();
        boolean variants=state.keySet().equals(Set.of("variants"))&&state.get("variants").isJsonObject();
        if(!multipart&&!variants)return null;
        var ids=new LinkedHashMap<Id,Integer>();var models=new ArrayList<Geometry>();var budget=new PixelBudget(16L*1024*1024);
        var byState=new ArrayList<List<List<ModelChoice>>>();
        if(variants){
            var declared=new LinkedHashMap<String,List<ModelChoice>>();var options=state.getAsJsonObject("variants");
            if(options.size()>1024)return null;
            for(var e:options.entrySet()){var list=choices(e.getValue(),namespace,provider,ids,models,budget);if(list==null)return null;declared.put(e.getKey(),list);}
            for(var props:properties){List<ModelChoice> selected=null;for(var row:declared.entrySet())if(variantMatches(row.getKey(),props)){if(selected!=null)return null;selected=row.getValue();}
                if(selected==null)return null;byState.add(List.of(selected));}
        }else{
            var parts=state.getAsJsonArray("multipart");if(parts.size()>128)return null;
            var conditions=new ArrayList<JsonObject>();var groups=new ArrayList<List<ModelChoice>>();
            for(var row:parts){if(!row.isJsonObject())return null;var object=row.getAsJsonObject();
                if(!Set.of("when","apply").containsAll(object.keySet())||!object.has("apply")||object.has("when")&&!object.get("when").isJsonObject())return null;
                var list=choices(object.get("apply"),namespace,provider,ids,models,budget);if(list==null)return null;
                conditions.add(object.has("when")?object.getAsJsonObject("when"):new JsonObject());groups.add(list);}
            for(var props:properties){var selected=new ArrayList<List<ModelChoice>>();for(int i=0;i<groups.size();i++)if(selectorMatches(conditions.get(i),props))selected.add(groups.get(i));byState.add(List.copyOf(selected));}
        }
        return models.isEmpty()?null:new VariantArt(List.copyOf(models),List.copyOf(byState),multipart);
    }
    public record ObjQuad(float[] data,int texture,boolean emissive){}
    public record ObjMesh(List<ObjQuad> quads,List<BufferedImage> art,int particle){public BufferedImage particleImage(){return art.get(particle);}}
    public record ObjArt(List<ObjMesh> meshes,List<List<ModelChoice>> states){
        public ModelChoice choose(int ordinal,long seed){
            if(ordinal<0||ordinal>=states.size())ordinal=0;
            var options=states.get(ordinal);int sum=0;for(var option:options)sum+=option.weight();
            if(sum==0)return null;int selected=(int)(Math.abs((long)(int)new java.util.Random(seed).nextLong())%sum);
            for(var option:options){selected-=option.weight();if(selected<0)return option;}return null;
        }
    }
    private static ObjMesh objMesh(LegacyBabricFabricContainer provider,Id model,PixelBudget budget)throws IOException{
        JsonObject json=json(provider,model,"models");if(json==null||!json.has("textures")||!json.get("textures").isJsonObject())return null;
        var textures=json.getAsJsonObject("textures");var map=new LinkedHashMap<String,Integer>();var indices=new LinkedHashMap<Id,Integer>();var images=new ArrayList<BufferedImage>();
        var emits=new HashMap<Integer,Boolean>();
        for(var e:textures.entrySet()){
            if(!e.getValue().isJsonPrimitive()||!e.getValue().getAsJsonPrimitive().isString())return null;
            Id id=Id.parse(e.getValue().getAsString(),model.namespace);int index=texIndex(provider,id,indices,images,budget);if(index<0)return null;
            map.put(e.getKey(),index);emits.put(index,id.path.endsWith("_e"));
        }
        Integer particle=map.get("particle");if(particle==null)return null;
        if(!json.has("obj")){if(json.has("elements"))return null;return new ObjMesh(List.of(),List.copyOf(images),particle);}
        if(!json.get("obj").isJsonPrimitive()||!json.get("obj").getAsJsonPrimitive().isString())return null;
        Id file=Id.parse(json.get("obj").getAsString(),model.namespace);var owner=providerFor(provider,file.namespace);
        if(owner==null)return null;var path=owner.findPath("assets/"+file.namespace+"/stationapi/models/"+file.path+".obj");
        if(path.isEmpty()||Files.size(path.get())>1024*1024)return null;
        float[] offset={0,0,0};if(json.has("offset")){if(!finiteArray(json.get("offset"),3,-2,2))return null;for(int i=0;i<3;i++)offset[i]=json.getAsJsonArray("offset").get(i).getAsFloat();}
        var verts=new ArrayList<float[]>();var uvs=new ArrayList<float[]>();var quads=new ArrayList<ObjQuad>();int material=-1;
        try(var r=Files.newBufferedReader(path.get(),StandardCharsets.UTF_8)){
            for(String line;(line=r.readLine())!=null;){
                line=line.trim();if(line.isEmpty()||line.startsWith("#"))continue;String[] a=line.split("\\s+");
                if(a[0].equals("v")){if(a.length!=4||verts.size()>=4096)return null;float[] v=new float[3];for(int i=0;i<3;i++){float f=Float.parseFloat(a[i+1]);if(!Float.isFinite(f)||f<-4||f>4)return null;v[i]=f+offset[i];}verts.add(v);}
                else if(a[0].equals("vt")){if(a.length!=3||uvs.size()>=4096)return null;float u=Float.parseFloat(a[1]),v=Float.parseFloat(a[2]);if(!Float.isFinite(u)||!Float.isFinite(v)||u<-1||u>2||v<-1||v>2)return null;uvs.add(new float[]{u,1-v});}
                else if(a[0].equals("usemtl")){if(a.length!=2||!map.containsKey(a[1]))return null;material=map.get(a[1]);}
                else if(a[0].equals("f")){
                    if(a.length!=5||material<0||quads.size()>=2048)return null;float[] data=new float[20];
                    for(int i=0;i<4;i++){var part=a[i+1].split("/",-1);if(part.length<2||part[0].isEmpty()||part[1].isEmpty())return null;
                        int vi=Integer.parseInt(part[0])-1,ui=Integer.parseInt(part[1])-1;if(vi<0||vi>=verts.size()||ui<0||ui>=uvs.size())return null;
                        System.arraycopy(verts.get(vi),0,data,i*5,3);System.arraycopy(uvs.get(ui),0,data,i*5+3,2);}
                    quads.add(new ObjQuad(data,material,emits.getOrDefault(material,false)));
                }else if(!Set.of("vn","o","s","g","mtllib").contains(a[0]))return null;
            }
        }
        return quads.isEmpty()?null:new ObjMesh(List.copyOf(quads),List.copyOf(images),particle);
    }
    static ObjArt bnbObjArt(String namespace,String path,LegacyBabricFabricContainer provider,List<Map<String,String>> properties)throws IOException{
        var state=json(provider,new Id(namespace,path),"blockstates");if(state==null||!state.keySet().equals(Set.of("variants"))||!state.get("variants").isJsonObject()||properties.isEmpty())return null;
        var variants=state.getAsJsonObject("variants");var models=new ArrayList<ObjMesh>();var ids=new LinkedHashMap<Id,Integer>();var budget=new PixelBudget(16L*1024*1024);
        var declared=new LinkedHashMap<String,List<ModelChoice>>();
        for(var e:variants.entrySet()){
            var raw=e.getValue();JsonArray options;if(raw.isJsonArray())options=raw.getAsJsonArray();else {options=new JsonArray();options.add(raw);}
            var group=new ArrayList<ModelChoice>();
            for(var option:options){if(!option.isJsonObject())return null;var obj=option.getAsJsonObject();if(!Set.of("model","y","weight").containsAll(obj.keySet())||!obj.has("model"))return null;
                int y=quarter(obj,"y"),weight=obj.has("weight")?obj.get("weight").getAsBigDecimal().intValueExact():1;if(weight<1||weight>4096)return null;
                Id id=Id.parse(obj.get("model").getAsString(),namespace);Integer index=ids.get(id);
                if(index==null){ObjMesh mesh=objMesh(provider,id,budget);if(mesh==null||models.size()>=32)return null;index=models.size();ids.put(id,index);models.add(mesh);}
                group.add(new ModelChoice(index,0,y,weight,false));
            }
            if(group.isEmpty())return null;declared.put(e.getKey(),List.copyOf(group));
        }
        var result=new ArrayList<List<ModelChoice>>();
        for(var props:properties){List<ModelChoice> selected=null;for(var row:declared.entrySet())if(variantMatches(row.getKey(),props)){if(selected!=null)return null;selected=row.getValue();}
            if(selected==null)return null;result.add(selected);}
        return models.stream().allMatch(m->m.quads.isEmpty())?null:new ObjArt(List.copyOf(models),List.copyOf(result));
    }
    static Projection bnbTexture(LegacyBabricFabricContainer provider,String slug)throws IOException{
        var image=texture(provider,new Id("bnb","block/"+slug),null);
        if(image==null)return null;return new Projection(new BufferedImage[]{image,image,image,image,image,image},new BufferedImage[6]);
    }
    static BufferedImage[] bnbAmetrine(LegacyBabricFabricContainer provider)throws IOException{
        var art=new BufferedImage[16];for(int i=0;i<art.length;i++){art[i]=texture(provider,new Id("bnb","block/ametrine_"+i),null);if(art[i]==null)return null;}return art;
    }
    static Projection bnbSandstone(LegacyBabricFabricContainer provider)throws IOException{
        var bottom=texture(provider,new Id("bnb","block/soul_sandstone_bottom"),null);
        var top=texture(provider,new Id("bnb","block/soul_sandstone_top"),null);
        var side=texture(provider,new Id("bnb","block/soul_sandstone_side"),null);
        return bottom==null||top==null||side==null?null:new Projection(new BufferedImage[]{bottom,top,side,side,side,side},new BufferedImage[6]);
    }
    private static boolean point(JsonElement e,int n) {
        if(e==null||!e.isJsonArray()||e.getAsJsonArray().size()!=3)return false;
        for(var c:e.getAsJsonArray())if(!c.isJsonPrimitive()||!c.getAsJsonPrimitive().isNumber()||c.getAsDouble()!=n)return false;
        return true;
    }
    private static Layer load(LegacyBabricFabricContainer provider,Id id,Set<Id> seen,int depth)throws IOException {
        if(depth>16||!seen.add(id))return null;
        if(id.namespace.equals("minecraft")&&id.path.equals("block/block"))return new Layer(null,Map.of(),null);
        JsonObject object=json(provider,id,"models");
        if(object==null)return null;
        Layer parent=new Layer(null,Map.of(),null);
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
        Boolean ao=parent.ambientOcclusion;if(object.has("ambientocclusion")){var a=object.get("ambientocclusion");if(!a.isJsonPrimitive()||!a.getAsJsonPrimitive().isBoolean())return null;ao=a.getAsBoolean();}
        return new Layer(elements,Map.copyOf(textures),ao);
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
                try(var in=Files.newInputStream(path.get())){
                    BufferedImage result=image(in,1024,budget);
                    if(result!=null&&result.getWidth()!=result.getHeight()){
                        byte[] animation=LegacyStationAtlasManifest.animationMetadata(owner,"assets/"+id.namespace+"/stationapi/textures/"+id.path+".png",result.getWidth(),result.getHeight());
                        if(animation!=null)LegacyStationAtlasManifest.rememberAnimation(result,animation);
                    }
                    return result;
                }
        }
        if(!id.namespace.equals("minecraft"))return null;
        try(var in=LegacyStationModelArt.class.getResourceAsStream("/assets/minecraft/textures/"+id.path+".png")){
            if(in!=null)return image(in,1024,budget);
        }


        String alias=switch(id.path){case "block/oak_log"->"block/log/oak_side";case "block/oak_log_top"->"block/log/oak_top";case "block/birch_log"->"block/log/birch_side";case "block/birch_log_top"->"block/log/birch_top";case "block/spruce_log"->"block/log/pine_side";case "block/spruce_log_top"->"block/log/pine_top";default->null;};
        if(alias==null)return null;try(var in=LegacyStationModelArt.class.getResourceAsStream("/assets/minecraft/textures/"+alias+".png")){return in==null?null:image(in,1024,budget);}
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
