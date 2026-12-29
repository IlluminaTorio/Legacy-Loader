package com.legacybridge.bridge;

import com.google.gson.*;
import com.legacybridge.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import java.awt.image.BufferedImage;
import java.awt.AlphaComposite;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;
import javax.imageio.ImageIO;

public final class LegacyStationAuthoredItemArt {
    private static final String API="net.modificationstation.stationapi.api.util.Identifier";
    private static final String OVERRIDES="net.danygames2014.nyalib.registry.JsonOverrideRegistry";
    private static final Set<Object> PROJECTED=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Map<Object,ClassLoader> OWNERS=new IdentityHashMap<>();
    private LegacyStationAuthoredItemArt(){}
    record Model(List<String> layers,boolean runtime){}
    public static synchronized boolean projected(Object item){return PROJECTED.contains(item);}
    public static synchronized void release(ClassLoader loader){OWNERS.entrySet().removeIf(e->{if(e.getValue()!=loader)return false;PROJECTED.remove(e.getKey());return true;});}
    static synchronized void remember(Object item,ClassLoader loader){PROJECTED.add(item);OWNERS.put(item,loader);}
    static Model authored(String namespace,String path,ClassLoader loader,boolean runtime)throws ReflectiveOperationException,IOException{
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT||!safeNamespace(namespace)||!safePath(path))return null;
        var provider=provider(namespace,loader);if(provider==null)return null;
        JsonObject model=null;Map<?,?> override=Map.of();boolean live=false;
        if(runtime&&LegacyNyaFluidLifecycle.verified(loader)){
            var registry=Class.forName(OVERRIDES,false,loader);var ids=Class.forName(API,false,loader);
            if(registry.getClassLoader()!=loader||ids.getClassLoader()!=loader)throw new IOException("Foreign original Nya model registry");
            var owner=BridgeRuntime.ownerOfClass(OVERRIDES);
            if(owner==null||!owner.active()||!"nyalib-templates".equals(owner.id)||owner.classLoader!=loader)throw new IOException("Foreign original Nya model provider");
            var id=ids.getMethod("of",String.class).invoke(null,namespace+":item/"+path+"#inventory");
            var models=(Map<?,?>)registry.getField("modelOverrides").get(null);
            var textures=(Map<?,?>)registry.getField("modelTextureOverrides").get(null);
            if(models.size()>16384||textures.size()>16384)throw new IOException("Oversized source runtime model registry");
            Object value=models.get(id);
            if(value instanceof String json){if(json.length()>65536)throw new IOException("Oversized original source runtime item model");model=JsonParser.parseString(json).getAsJsonObject();live=true;}
            Object texture= textures.get(id);if(texture instanceof Map<?,?> m){if(m.size()>32)throw new IOException("Oversized source runtime item textures");override=m;}else if(texture!=null)throw new IOException("Malformed source runtime item textures");
        }
        if(model==null){
            var file=provider.findPath("assets/"+namespace+"/stationapi/models/item/"+path+".json");
            if(file.isEmpty()||Files.size(file.get())>65536)return null;
            try(var in=Files.newBufferedReader(file.get())){model=JsonParser.parseReader(in).getAsJsonObject();}
        }
        if(!Set.of("parent","textures","display","credit","format_version","ambientocclusion").containsAll(model.keySet())||!model.has("parent")||!model.has("textures"))return null;
        String parent=model.get("parent").getAsString();
        if(!Set.of("item/generated","minecraft:item/generated","item/handheld","minecraft:item/handheld").contains(parent))return null;
        var raw=model.getAsJsonObject("textures");if(raw.size()<1||raw.size()>9)return null;
        Map<String,String> layers=new HashMap<>();
        for(var e:raw.entrySet()){
            if(!e.getKey().matches("layer[0-7]|particle")||!e.getValue().isJsonPrimitive()||!e.getValue().getAsJsonPrimitive().isString())return null;
            layers.put(e.getKey(),e.getValue().getAsString());
        }
        for(var e:override.entrySet()){
            if(!(e.getKey() instanceof String key)||!layers.containsKey(key)||e.getValue()==null)return null;
            layers.put(key,e.getValue().toString());
        }
        var result=new ArrayList<String>();int count=layers.size()-(layers.containsKey("particle")?1:0);
        if(count<1||count>8)return null;
        for(int i=0;i<count;i++){
            String id=layers.get("layer"+i);if(id==null)return null;
            Set<String> seen=new HashSet<>();
            while(id.startsWith("#")){if(!seen.add(id)||seen.size()>8)return null;id=layers.get(id.substring(1));if(id==null)return null;}
            if(!id.contains(":"))id="minecraft:"+id;
            if(image(id,loader)==null)return null;
            result.add(id);
        }
        return new Model(List.copyOf(result),live);
    }
    static BufferedImage compose(Model model,ClassLoader loader,int[] tint)throws IOException{
        if(model==null||tint.length!=model.layers.size())return null;
        BufferedImage result=null;
        for(int i=0;i<tint.length;i++){
            var source=image(model.layers.get(i),loader);if(source==null)return null;
            if(tint.length==1&&(tint[i]&0xffffff)==0xffffff)return source;
            if(result==null)result=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_ARGB);
            if(result.getWidth()!=source.getWidth()||result.getHeight()!=source.getHeight())return null;
            var img=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_ARGB);int c=tint[i];
            for(int y=0;y<img.getHeight();y++)for(int x=0;x<img.getWidth();x++){
                int a=source.getRGB(x,y);
                img.setRGB(x,y,(a&0xff000000)|(((a>>>16&255)*(c>>>16&255)/255)<<16)|(((a>>>8&255)*(c>>>8&255)/255)<<8)|((a&255)*(c&255)/255));
            }
            var g=result.createGraphics();try{g.setComposite(AlphaComposite.SrcOver);g.drawImage(img,0,0,null);}finally{g.dispose();}
        }
        return result;
    }
    public static BufferedImage flatBlockItem(String namespace,String path,ClassLoader loader){
        try{
            var model=authored(namespace,path,loader,false);
            if(model==null||model.layers.size()!=1)return null;


            return compose(model,loader,new int[]{-1});
        }catch(ReflectiveOperationException|IOException|RuntimeException|LinkageError failure){return null;}
    }
    private static LegacyBabricFabricContainer provider(String namespace,ClassLoader loader){
        var mod=FabricLoader.getInstance().getModContainer(namespace).orElse(null);
        return mod instanceof LegacyBabricFabricContainer source&&source.legacyContainer().active()&&source.legacyContainer().classLoader==loader?source:null;
    }
    private static boolean safeNamespace(String ns){return ns!=null&&ns.matches("[a-z0-9_.-]+");}
    private static boolean safePath(String p){return p!=null&&p.length()<=192&&p.matches("[a-z0-9_./-]+")&&Arrays.stream(p.split("/",-1)).noneMatch(s->s.isEmpty()||s.equals(".")||s.equals(".."));}
    private static BufferedImage image(String identifier,ClassLoader loader)throws IOException{
        int colon=identifier.indexOf(':');if(colon<1||colon!=identifier.lastIndexOf(':'))return null;
        String ns=identifier.substring(0,colon),path=identifier.substring(colon+1);
        if(!safeNamespace(ns)||!safePath(path)||!(path.startsWith("item/")||path.startsWith("block/")))return null;
        var provider=provider(ns,loader);if(provider==null)return null;
        var file=provider.findPath("assets/"+ns+"/stationapi/textures/"+path+".png");if(file.isEmpty()||Files.size(file.get())>1<<20)return null;
        try(var in=Files.newInputStream(file.get());var i=ImageIO.createImageInputStream(in)){
            if(i==null)return null;var readers=ImageIO.getImageReaders(i);if(!readers.hasNext())return null;var reader=readers.next();
            try{reader.setInput(i,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);if(w<1||h<1||w>256||h>256||w!=h)return null;return reader.read(0);}finally{reader.dispose();}
        }
    }
}
