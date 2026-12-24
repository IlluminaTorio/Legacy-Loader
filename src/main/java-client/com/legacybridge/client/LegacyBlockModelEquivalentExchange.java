package com.legacybridge.client;

import com.legacybridge.LegacyEquivalentExchangeCompat;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.IBlockAccess;

                                                                             
                                                                          
                                                      
public final class LegacyBlockModelEquivalentExchange<T extends BlockLogic> extends BlockModelStandard<T> {
    private final net.minecraft.src.Block shim;
    public LegacyBlockModelEquivalentExchange(Block<T> block,net.minecraft.src.Block shim){super(block);this.shim=shim;}
    private IconCoordinate sprite(int index){return TextureRegistry.getTexture("ee:block/legacy_render_tile_"+index);}
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
        var icon=sprite(shim.getBlockTextureFromSideAndMetadata(side.id,meta));
        return icon!=null?icon:super.getBlockTextureFromSideAndMetadata(side,meta);
    }
    @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
        int index;
        if("BlockObsAggregator".equals(shim.getClass().getName()))index=LegacyEquivalentExchangeCompat.obsidianFace(source.getTileEntity(pos),source.getBlockData(pos),side.id);
        else {
            IBlockAccess access=source instanceof IBlockAccess a?a:new LegacyBlockAccessView(source);
            index=shim.getBlockTexture(access,pos.x(),pos.y(),pos.z(),side.id);
        }
        var icon=sprite(index);
        return icon!=null?icon:super.getBlockTexture(source,pos,side);
    }
}
