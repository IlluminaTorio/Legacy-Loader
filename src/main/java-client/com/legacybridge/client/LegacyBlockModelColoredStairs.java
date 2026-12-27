package com.legacybridge.client;

import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;


public class LegacyBlockModelColoredStairs<T extends BlockLogic> extends LegacyBlockModelStairs<T> {
    private final String textureNsid;
    private String sourceWoodNsid;
    private String sourceWoodTexture(){
        if(sourceWoodNsid==null)sourceWoodNsid=com.legacybridge.LegacyColoredWoodCompat.stairWoodTexture(block);
        return sourceWoodNsid;
    }
    public LegacyBlockModelColoredStairs(Block<T> block,String textureNsid) {
        super(block); this.textureNsid=textureNsid;
    }
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int color) {
        String wood=sourceWoodTexture();



        IconCoordinate tex=null;
        if(wood!=null){String id=wood+"_m"+(color&15)+"_north";
            if(TextureRegistry.hasTexture(id)){var registered=TextureRegistry.getTexture(id);if(registered!=null&&id.equals(registered.namespaceId.toString()))tex=registered;}
        }
        if(tex==null)tex=LegacyTextureLookup.find(textureNsid+"_m"+(color&15)+"_north");
        if(tex==null)tex=LegacyTextureLookup.find(textureNsid);
        return tex==null?super.getBlockTextureFromSideAndMetadata(side,color):tex;
    }
    @Override public IconCoordinate getOverlayTexture(int color){
        return sourceWoodTexture()!=null?getBlockTextureFromSideAndMetadata(Side.NORTH,color):super.getOverlayTexture(color);
    }
    @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side) {
        Object tile=source.getTileEntity(pos);
        try {
            if(tile!=null && tile.getClass().getName().equals("TileEntityColoredStairs"))
                return getBlockTextureFromSideAndMetadata(side,tile.getClass().getField("color").getInt(tile));
        } catch(ReflectiveOperationException ignored) {}
        return super.getBlockTextureFromSideAndMetadata(side,0);
    }
}
