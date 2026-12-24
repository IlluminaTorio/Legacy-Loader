package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelTransparent;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;

                                                                          
                                                                                
public final class LegacyBlockModelTransparentMulti<T extends BlockLogic> extends BlockModelTransparent<T> {
    private static final String[] FACE={"down","up","north","south","west","east"};
    private final String base;
    private final String[] modelIds;
    public LegacyBlockModelTransparentMulti(Block<T> block,String base,int layer) {
        this(block,base,layer,null);
    }
    public LegacyBlockModelTransparentMulti(Block<T> block,String base,int layer,String[] ids) {
        super(block,false);
        this.base=base;
        this.modelIds=ids==null?null:ids.clone();
        setAllTextures(base);
        onRenderLayer(layer);
    }
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta) {
        int m=meta&15;
        if(side.id>=0 && side.id<FACE.length && (modelIds==null||m<modelIds.length&&modelIds[m]!=null)) {
            IconCoordinate result=LegacyTextureLookup.find((modelIds==null?base+"_m"+m:modelIds[m])+"_"+FACE[side.id]);
            if(result!=null)return result;
        }
        if(side.id>=0&&side.id<FACE.length){
            var face=LegacyTextureLookup.find(base+"_"+FACE[side.id]);if(face!=null)return face;
        }
        var original=LegacyTextureLookup.find(base);if(original!=null)return original;
        return super.getBlockTextureFromSideAndMetadata(side,meta);
    }
}
