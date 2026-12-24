package com.legacybridge.client;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.HashMap;
import net.minecraft.client.render.texture.Texture;
import net.minecraft.client.render.texture.TextureBuffered;

                                                                        
                                                                              
                                                                     
public final class LegacyDynamicTextures {
    private static final LinkedHashMap<BufferedImage,Entry> IMAGES=new LinkedHashMap<>(16,.75f,true);
    private static final HashMap<Integer,Entry> IDS=new HashMap<>();
    private static int next=1_500_000_000, pixels;
    private static final class Entry {final int id;final TextureBuffered texture;int[] rgba;
        Entry(int id,TextureBuffered t,int[] p){this.id=id;this.texture=t;this.rgba=p;}}
    private LegacyDynamicTextures(){}
    public static synchronized int allocate(BufferedImage image){
        if(image==null||image.getWidth()<=0||image.getHeight()<=0||(long)image.getWidth()*image.getHeight()>4_194_304)return 0;
        int[] data=image.getRGB(0,0,image.getWidth(),image.getHeight(),null,0,image.getWidth());
        Entry existing=IMAGES.get(image);
        if(existing!=null){if(!Arrays.equals(existing.rgba,data)){existing.texture.setupTexture(image);existing.rgba=data;}return existing.id;}
        while(!IMAGES.isEmpty()&&(IMAGES.size()>=64||pixels+data.length>8_388_608)){
            var it=IMAGES.entrySet().iterator();Entry old=it.next().getValue();it.remove();IDS.remove(old.id);pixels-=old.rgba.length;old.texture.delete();
        }
                                                                            
                                                                               
        Entry e=new Entry(next++,new TextureBuffered(image,false,false,false),data);IMAGES.put(image,e);IDS.put(e.id,e);pixels+=data.length;return e.id;
    }
    public static synchronized Texture resolve(int id){Entry e=IDS.get(id);return e==null?null:e.texture;}
}
