package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelCrossedSquares;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;

                                                                                  
public class LegacyBlockModelCrossMulti<T extends BlockLogic> extends BlockModelCrossedSquares<T> {
    private final String[] textureIds;
    private final String baseTexture;

    public LegacyBlockModelCrossMulti(Block<T> block, String baseTexture, String[] textureIds) {
        super(block);
        this.baseTexture = baseTexture;
        this.textureIds = textureIds != null ? textureIds.clone() : new String[0];
    }

    @Override
    public IconCoordinate getBlockTextureFromSideAndMetadata(Side side, int metadata) {
        String id = choose(textureIds, baseTexture, metadata);
        IconCoordinate coordinate = lookup(id);
        if (coordinate == null && baseTexture != null && !baseTexture.equals(id)) {
            coordinate = lookup(baseTexture);
        }
                                                                                            
        return coordinate != null ? coordinate : super.getBlockTextureFromSideAndMetadata(side, metadata);
    }

    private static IconCoordinate lookup(String id) {
        if (id == null) return null;
        try {
            return LegacyTextureLookup.find(id);
        } catch (RuntimeException | LinkageError unavailableTexture) {
                                                                                           
            return null;
        }
    }

    static String choose(String[] variants, String base, int metadata) {
        int i = metadata & 15;
        if (variants == null || i >= variants.length || variants[i] == null) return base;
        return variants[i];
    }
}
