package com.legacybridge.client;

import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;

                                                                           
public final class LegacyBlockModelSourceStairs<T extends BlockLogic> extends LegacyBlockModelStairs<T> {
    private final net.minecraft.src.Block legacy;
    private final String rawNamespace;
    public LegacyBlockModelSourceStairs(Block<T> block, net.minecraft.src.Block legacy) {
        super(block);this.legacy=legacy;this.rawNamespace=block.namespaceId().namespace();
    }
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta) {
        int idx=legacy.getBlockTextureFromSideAndMetadata(side.id,meta);
        IconCoordinate tex=LegacyTextureLookup.find(rawNamespace+":block/legacy_render_tile_"+idx);
        return tex!=null?tex:super.getBlockTextureFromSideAndMetadata(side,meta);
    }
}
