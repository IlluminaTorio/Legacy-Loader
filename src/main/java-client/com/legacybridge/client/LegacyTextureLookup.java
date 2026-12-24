package com.legacybridge.client;

import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;

   
                                                                         
                                                                       
                                                                
   
public final class LegacyTextureLookup {
    private LegacyTextureLookup(){}
    public static IconCoordinate find(String id) {
        if(id==null||id.isEmpty())return null;
        try{
            if(!TextureRegistry.hasTexture(id))return null;
            var coordinate=TextureRegistry.getTexture(id);
            return coordinate!=null&&coordinate.getArea()>0?coordinate:null;
        }catch(RuntimeException|LinkageError unavailable){return null;}
    }
}
