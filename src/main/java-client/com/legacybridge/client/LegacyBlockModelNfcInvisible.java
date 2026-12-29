package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
public final class LegacyBlockModelNfcInvisible<T extends BlockLogic> extends BlockModelStandard<T>{
    private final String[] ids;
    public LegacyBlockModelNfcInvisible(Block<T> block,String base,String[] ids){super(block);this.ids=ids.clone();setAllTextures(base);}
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){return false;}
    @Override public boolean shouldItemRender3d(){return false;}
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){int m=meta&15;if(m>=ids.length||ids[m]==null)m=0;var icon=LegacyTextureLookup.find(ids[m]+"_down");return icon==null?super.getBlockTextureFromSideAndMetadata(side,meta):icon;}
}
