package com.legacybridge.bridge;

import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.Logger;
import net.fabricmc.loader.api.FabricLoader;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.util.*;
import javax.imageio.ImageIO;





public final class LegacyStationLayeredItemArt {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String CLIENT=API+"client.";
    private static final Map<ClassLoader,Context> CONTEXTS=new IdentityHashMap<>();
    private LegacyStationLayeredItemArt(){}
    private static final class Context {
        Object colors; boolean initialized;
        int attempts;
        final Map<Object,BufferedImage> art=new IdentityHashMap<>();
        final Set<Object> absent=Collections.newSetFromMap(new IdentityHashMap<>());
    }
    public static synchronized void release(ClassLoader loader){CONTEXTS.remove(loader);}
    private static Class<?> type(ClassLoader loader,String name)throws ClassNotFoundException{return Class.forName(name,true,loader);}
    private static Object invoke(Object target,String method,Class<?>[] types,Object... args)throws ReflectiveOperationException{
        var m=target.getClass().getMethod(method,types);if(!m.canAccess(target))m.setAccessible(true);return m.invoke(target,args);
    }
    private static Object post(ClassLoader loader,Object event)throws ReflectiveOperationException{
        Object bus=type(loader,API+"StationAPI").getField("EVENT_BUS").get(null);
        return type(loader,"net.mine_diver.unsafeevents.EventBus").getMethod("post",type(loader,"net.mine_diver.unsafeevents.Event")).invoke(bus,event);
    }
    private static Object colorTable(ClassLoader loader,Context ctx)throws ReflectiveOperationException{
        if(ctx.initialized)return ctx.colors;
        ctx.initialized=true;
        Class<?> ic=type(loader,CLIENT+"color.item.ItemColors"),bc=type(loader,CLIENT+"color.block.BlockColors");
        Object colors=ic.getConstructor().newInstance(),block=bc.getConstructor().newInstance();
        Class<?> eventType=type(loader,CLIENT+"event.color.item.ItemColorsRegisterEvent");
        Object builder=eventType.getMethod("builder").invoke(null);
        invoke(builder,"itemColors",new Class<?>[]{ic},colors);
        invoke(builder,"blockColors",new Class<?>[]{bc},block);
        Object event=invoke(builder,"build",new Class<?>[0]);
        if(post(loader,event)!=event)return null;
        ctx.colors=colors;return colors;
    }
    public static synchronized BufferedImage project(net.minecraft.src.Item original,String namespace,String path,ClassLoader loader){
        if(original==null||loader==null)return null;
        Context ctx=CONTEXTS.computeIfAbsent(loader,ignored->new Context());
        if(ctx.art.containsKey(original))return ctx.art.get(original);
        if(ctx.absent.contains(original)||ctx.attempts>=512)return null;
        ctx.attempts++;ctx.absent.add(original);
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(loader);
        try{
            var authored=LegacyStationAuthoredItemArt.authored(namespace,path,loader,true);
            if(authored!=null){
                Object colors=colorTable(loader,ctx);
                if(colors!=null){
                    var getColor=colors.getClass().getMethod("getColor",net.minecraft.src.ItemStack.class,int.class);
                    var stack=new net.minecraft.src.ItemStack(original,1,0);int[] tint=new int[authored.layers().size()];
                    for(int i=0;i<tint.length;i++)tint[i]=((Number)getColor.invoke(colors,stack,i)).intValue();
                    var result=LegacyStationAuthoredItemArt.compose(authored,loader,tint);
                    if(result!=null){ctx.art.put(original,result);ctx.absent.remove(original);LegacyStationAuthoredItemArt.remember(original,loader);Logger.info("[stationapi] Original authored "+(authored.runtime()?"runtime":"static")+" generated item "+namespace+":"+path+" layers="+authored.layers());return result;}
                }
            }
            Class<?> id=type(loader,API+"util.Identifier");
            Object identifier=id.getMethod("of",String.class).invoke(null,namespace+":"+path);
            Class<?> eventType=type(loader,CLIENT+"event.render.model.PreLoadUnbakedModelEvent");
            Object builder=eventType.getMethod("builder").invoke(null);
            invoke(builder,"identifier",new Class<?>[]{id},identifier);
            Object event=invoke(builder,"build",new Class<?>[0]);
            if(post(loader,event)!=event)return null;
            Object modelLoader=eventType.getField("loader").get(event);
            if(modelLoader==null)return null;
            Class<?> loaderType=type(loader,CLIENT+"event.render.model.PreLoadUnbakedModelEvent$Loader");
            Object model=loaderType.getMethod("load",id).invoke(modelLoader,identifier);
            Class<?> modelType=type(loader,CLIENT+"render.model.json.JsonUnbakedModel");
            if(!modelType.isInstance(model)||!"minecraft:item/generated".equals(String.valueOf(modelType.getMethod("getParentId").invoke(model))))return null;
            if(!((List<?>)modelType.getMethod("getElements").invoke(model)).isEmpty()
                    ||!((List<?>)modelType.getMethod("getOverrides").invoke(model)).isEmpty())return null;
            Map<?,?> textures=(Map<?,?>)modelType.getMethod("getTextureMap").invoke(model);
            int layers=0;for(Object k:textures.keySet())if(k instanceof String s&&s.matches("layer[0-7]"))layers++;
            else if(!"particle".equals(k))return null;
            if(layers<1||layers>8)return null;
            Object colors=colorTable(loader,ctx);if(colors==null)return null;
            var getColor=colors.getClass().getMethod("getColor",net.minecraft.src.ItemStack.class,int.class);
            var stack=new net.minecraft.src.ItemStack(original,1,0);
            BufferedImage result=null;
            for(int layer=0;layer<layers;layer++){
                String key="layer"+layer;if(!textures.containsKey(key))return null;
                Object sprite=modelType.getMethod("resolveSprite",String.class).invoke(model,key);
                Object source=sprite.getClass().getField("texture").get(sprite);
                BufferedImage img=texture(String.valueOf(source));if(img==null)return null;
                if(result==null)result=new BufferedImage(img.getWidth(),img.getHeight(),BufferedImage.TYPE_INT_ARGB);
                if(result.getWidth()!=img.getWidth()||result.getHeight()!=img.getHeight())return null;
                int tint=((Number)getColor.invoke(colors,stack,layer)).intValue();
                BufferedImage tinted=new BufferedImage(img.getWidth(),img.getHeight(),BufferedImage.TYPE_INT_ARGB);
                for(int y=0;y<img.getHeight();y++)for(int x=0;x<img.getWidth();x++){
                    int argb=img.getRGB(x,y);
                    int r=((argb>>>16)&255)*((tint>>>16)&255)/255,g=((argb>>>8)&255)*((tint>>>8)&255)/255,b=(argb&255)*(tint&255)/255;
                    tinted.setRGB(x,y,(argb&0xff000000)|(r<<16)|(g<<8)|b);
                }
                var draw=result.createGraphics();try{draw.drawImage(tinted,0,0,null);}finally{draw.dispose();}
            }
            if(result!=null){ctx.art.put(original,result);ctx.absent.remove(original);Logger.info("[stationapi] original generated item-layer projection: "+namespace+":"+path);}
            return result;
        }catch(ReflectiveOperationException|java.io.IOException|RuntimeException|LinkageError failure){
            if(ctx.attempts<=3)Logger.warn("[stationapi] original item layer projection unsupported: "+namespace+":"+path+" "+failure);
            return null;
        }finally{Thread.currentThread().setContextClassLoader(previous);}
    }
    private static BufferedImage texture(String identifier){
        int colon=identifier.indexOf(':');if(colon<=0||colon!=identifier.lastIndexOf(':'))return null;
        String namespace=identifier.substring(0,colon),path=identifier.substring(colon+1);
        if(!namespace.matches("[a-z0-9_.-]+")||!path.matches("item/[A-Za-z0-9_./-]+")||path.length()>192)return null;
        for(String part:path.split("/",-1))if(part.isEmpty()||part.equals(".")||part.equals(".."))return null;
        var mod=FabricLoader.getInstance().getModContainer(namespace).orElse(null);
        if(!(mod instanceof LegacyBabricFabricContainer source))return null;
        try{
            var resource=source.findPath("assets/"+namespace+"/stationapi/textures/"+path+".png");
            if(resource.isEmpty()||Files.size(resource.get())>1<<20)return null;
            try(var in=Files.newInputStream(resource.get());var imageIn=ImageIO.createImageInputStream(in)){
                if(imageIn==null)return null;var readers=ImageIO.getImageReaders(imageIn);if(!readers.hasNext())return null;
                var reader=readers.next();try{reader.setInput(imageIn,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);
                    if(w<1||h<1||w>256||h>256)return null;return reader.read(0);}finally{reader.dispose();}
            }
        }catch(java.io.IOException|RuntimeException bad){return null;}
    }
}
