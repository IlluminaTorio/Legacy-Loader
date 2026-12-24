package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
                                                                          
                                                                               
public final class LegacyBlockModelCctvCamera<T extends BlockLogic> extends BlockModelStandard<T>{
 private final String base;
 public LegacyBlockModelCctvCamera(Block<T> block,String base){super(block);this.base=base;}
 private IconCoordinate texture(Side side,int front){return TextureRegistry.getTexture(base+(side.id==front?"_south":"_north"));}
 @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){var icon=texture(side,source.getBlockData(pos));return icon!=null?icon:super.getBlockTexture(source,pos,side);}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){var icon=texture(side,3);return icon!=null?icon:super.getBlockTextureFromSideAndMetadata(side,meta);}
}
