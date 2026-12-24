package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.*;
import net.minecraft.core.block.*;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
                                                                          
                                                                         
public final class LegacyBlockModelE22Marker<T extends BlockLogic> extends BlockModelStandard<T> {
    private final String base;
    public LegacyBlockModelE22Marker(Block<T> block,String base){super(block);this.base=base;setAllTextures(base);}
    @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc pos){return false;}
    @Override public boolean shouldItemRender3d(){return false;}
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){return TextureRegistry.getTexture(base+"_m"+(~meta&15)+"_north");}
}
