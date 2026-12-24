package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;

                                                                              
public final class LegacyBlockModelMineFactory<T extends BlockLogic> extends BlockModelStandard<T> {
    private final net.minecraft.src.Block source;
    public LegacyBlockModelMineFactory(Block<T> block,net.minecraft.src.Block source){super(block);this.source=source;}
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
        int index=source.getBlockTextureFromSideAndMetadata(side.id,meta);
        IconCoordinate tex=LegacyTextureLookup.find("minefactory:block/legacy_render_tile_"+index);
        return tex==null?super.getBlockTextureFromSideAndMetadata(side,meta):tex;
    }
}
