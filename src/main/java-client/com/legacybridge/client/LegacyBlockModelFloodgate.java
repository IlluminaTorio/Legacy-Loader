package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import net.minecraft.src.IBlockAccess;
                                                                             
                                                                             
public class LegacyBlockModelFloodgate<T extends BlockLogic> extends BlockModelStandard<T> {
 private final net.minecraft.src.Block sourceBlock;
 public LegacyBlockModelFloodgate(Block<T> block,net.minecraft.src.Block legacy){super(block);sourceBlock=legacy;}
 private static IconCoordinate icon(int index){return TextureRegistry.getTexture("floodgate:block/legacy_render_tile_"+index);}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){var i=icon(sourceBlock.getBlockTextureFromSideAndMetadata(side.id,meta));return i!=null?i:super.getBlockTextureFromSideAndMetadata(side,meta);}
 @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){try{IBlockAccess access=source instanceof IBlockAccess a?a:new LegacyBlockAccessView(source);var i=icon(sourceBlock.getBlockTexture(access,pos.x(),pos.y(),pos.z(),side.id));if(i!=null)return i;}catch(RuntimeException|LinkageError ignored){}return getBlockTextureFromSideAndMetadata(side,source.getBlockData(pos));}
}
