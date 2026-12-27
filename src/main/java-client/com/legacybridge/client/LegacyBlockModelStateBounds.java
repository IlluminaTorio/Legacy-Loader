package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import org.joml.primitives.AABBdc;





public final class LegacyBlockModelStateBounds<T extends BlockLogic> extends BlockModelStandard<T> {
    private static final String[] FACES={"down","up","north","south","west","east"};
    private final net.minecraft.src.Block original;
    private final String base;
    private final String[] variants;
    private final boolean faces;
    public LegacyBlockModelStateBounds(Block<T> block,net.minecraft.src.Block original,String base,boolean faces,String[] variants){
        super(block);this.original=original;this.base=base;this.faces=faces;this.variants=variants==null?null:variants.clone();
        setAllTextures(base);
        if(faces)for(int i=0;i<6;i++)setTex(base+"_"+FACES[i],Side.fromId(i));
        if(original.getRenderBlockPass()==1)onRenderLayer(1);
    }
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
        int i=side.id,m=meta&15;
        if(i>=0&&i<6&&variants!=null&&m<variants.length&&variants[m]!=null){
            var tex=LegacyTextureLookup.find(variants[m]+"_"+FACES[i]);
            if(tex!=null)return tex;
        }
        if(i>=0&&i<6&&faces){
            var tex=LegacyTextureLookup.find(base+"_"+FACES[i]);if(tex!=null)return tex;
        }
        return super.getBlockTextureFromSideAndMetadata(side,meta);
    }
    @Override public AABBdc getBlockBoundsForItemRender(){
        var box=original.lb$originalInventoryBounds();return box!=null?box:super.getBlockBoundsForItemRender();
    }
}
