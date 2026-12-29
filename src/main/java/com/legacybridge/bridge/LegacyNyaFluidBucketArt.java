package com.legacybridge.bridge;

import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.Logger;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;
import javax.imageio.ImageIO;

public final class LegacyNyaFluidBucketArt {
    private static final String P="net.danygames2014.nyalib.";
    private static final String NS="nyalib-fluid";
    private static final String MODEL="assets/nyalib-fluid/stationapi/models/item/fluid_bucket.json";
    private static final String OVERLAY="assets/nyalib-fluid/stationapi/textures/item/bucket_fluid_overlay.png";
    private static final Set<net.minecraft.src.Item> PROJECTED=Collections.newSetFromMap(new IdentityHashMap<>());
    private LegacyNyaFluidBucketArt(){}
    public static boolean projected(Object item){synchronized(PROJECTED){return PROJECTED.contains(item);}}
    public static void release(ClassLoader loader){synchronized(PROJECTED){PROJECTED.removeIf(item->item.getClass().getClassLoader()==loader);}}
    public static BufferedImage project(net.minecraft.src.Item original,ClassLoader source){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.CLIENT||original==null||original.getClass().getClassLoader()!=source||!original.getClass().getName().equals("net.modificationstation.stationapi.api.template.item.TemplateBucketItem")||!LegacyNyaFluidLifecycle.verified(source))return null;
        try{
            Class<?> listener=Class.forName(P+"init.fluid.ItemListener",true,source),fluid=Class.forName(P+"fluid.Fluid",true,source);
            if(listener.getClassLoader()!=source||fluid.getClassLoader()!=source)return null;
            Object entries=listener.getField("bucketFluids").get(null);
            if(!(entries instanceof Map<?,?> map)||map.size()>128)return null;
            Object f=null;
            for(var e:map.entrySet())if(e.getKey()==original){f=e.getValue();break;}
            if(!fluid.isInstance(f)||f.getClass().getClassLoader()!=source||!Boolean.TRUE.equals(fluid.getMethod("automaticBucketRegistrationEnabled").invoke(f))||fluid.getMethod("getBucketItem").invoke(f)!=original)return null;


            Object value=fluid.getMethod("getColor").invoke(f);
            if(!(value instanceof Number n))return null;
            int color=n.intValue()&0xffffff;
            var provider=FabricLoader.getInstance().getModContainer(NS).orElse(null);
            if(!(provider instanceof LegacyBabricFabricContainer c)||c.legacyContainer().classLoader!=source)return null;
            var model=c.findPath(MODEL).orElseThrow();var overlay=c.findPath(OVERLAY).orElseThrow();
            if(Files.size(model)>4096||Files.size(overlay)>1048576)return null;
            JsonObject json=JsonParser.parseString(Files.readString(model)).getAsJsonObject();
            if(!Set.of("parent","textures").equals(json.keySet())||!Set.of("item/generated","minecraft:item/generated").contains(json.get("parent").getAsString()))return null;
            JsonObject layers=json.getAsJsonObject("textures");
            if(!Set.of("layer0","layer1").equals(layers.keySet())||!"minecraft:item/bucket".equals(layers.get("layer0").getAsString())||!"nyalib-fluid:item/bucket_fluid_overlay".equals(layers.get("layer1").getAsString()))return null;
            BufferedImage base;
            try(var in=LegacyNyaFluidBucketArt.class.getResourceAsStream("/gui/items.png")){
                if(in==null)return null;
                byte[] raw=in.readNBytes(65536);
                if(!"545699e0c5f655c1e1876bb9f2fa5d93c4fd514dae3802d1cea43ae0003343f3".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw))))return null;
                try(var r=new java.io.ByteArrayInputStream(raw)){
                    BufferedImage sheet=ImageIO.read(r);if(sheet==null||sheet.getWidth()!=256||sheet.getHeight()!=256)return null;
                    base=sheet.getSubimage(10*16,4*16,16,16);
                }
            }
            BufferedImage overlayImage;
            try(var in=Files.newInputStream(overlay);var imageIn=ImageIO.createImageInputStream(in)){
                if(imageIn==null)return null;var readers=ImageIO.getImageReaders(imageIn);if(!readers.hasNext())return null;
                var reader=readers.next();try{reader.setInput(imageIn,true,true);if(reader.getWidth(0)!=16||reader.getHeight(0)!=16)return null;overlayImage=reader.read(0);}finally{reader.dispose();}
            }
            if(overlayImage==null)return null;
            BufferedImage tinted=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB),output=new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
            for(int y=0;y<16;y++)for(int x=0;x<16;x++){
                int argb=overlayImage.getRGB(x,y);
                int r=((argb>>>16)&255)*((color>>>16)&255)/255,g=((argb>>>8)&255)*((color>>>8)&255)/255,b=(argb&255)*(color&255)/255;
                tinted.setRGB(x,y,(argb&0xff000000)|(r<<16)|(g<<8)|b);
            }
            var graphics=output.createGraphics();
            try{graphics.drawImage(base,0,0,null);graphics.drawImage(tinted,0,0,null);}finally{graphics.dispose();}
            Logger.info("[stationapi] Original Nya source bucket artwork projected "+fluid.getMethod("getIdentifier").invoke(f));
            synchronized(PROJECTED){PROJECTED.add(original);}
            return output;
        }catch(ReflectiveOperationException|java.io.IOException|java.security.GeneralSecurityException|RuntimeException|LinkageError failure){
            Logger.warn("[stationapi] Original source automatic bucket artwork unavailable: "+failure);return null;
        }
    }
}
