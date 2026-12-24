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
                                                                              
                                                                               
                                                                            
public final class LegacyBlockModelMagicChest<T extends BlockLogic> extends BlockModelStandard<T> {
 private final net.minecraft.src.Block sourceBlock;
 public LegacyBlockModelMagicChest(Block<T> block,net.minecraft.src.Block legacy){super(block);sourceBlock=legacy;}
 private static IconCoordinate icon(int index){return TextureRegistry.getTexture("easychest:block/legacy_render_tile_"+index);}
 public int sourceFace(WorldSource source,TilePosc pos,Side side){
  IBlockAccess access=new LegacyBlockAccessView(source);
  return sourceBlock.getBlockTexture(access,pos.x(),pos.y(),pos.z(),side.id);
 }
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
  var i=icon(sourceBlock.getBlockTextureFromSideAndMetadata(side.id,meta));return i!=null?i:super.getBlockTextureFromSideAndMetadata(side,meta);
 }
 @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
  try{var i=icon(sourceFace(source,pos,side));if(i!=null)return i;}catch(RuntimeException|LinkageError ignored){}
  return getBlockTextureFromSideAndMetadata(side,source.getBlockData(pos));
 }
}
