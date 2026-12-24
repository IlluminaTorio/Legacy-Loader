package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
                                                                              
public final class LegacyBlockModelBookShelf<T extends BlockLogic> extends BlockModelStandard<T> {
 private final String base;
 private static final String[] FACES={"down","up","north","south","west","east"};
 public LegacyBlockModelBookShelf(Block<T> block,String base){super(block);this.base=base;setAllTextures(base);}
 private IconCoordinate icon(int stage,Side side){return TextureRegistry.getTexture(base+"_m"+stage+"_"+FACES[side.id]);}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){var i=icon(0,side);return i!=null?i:super.getBlockTextureFromSideAndMetadata(side,meta);}
 @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
  int stage=0;try{Object tile=source.getTileEntity(pos);if(tile!=null&&tile.getClass().getName().equals("wkShelfEntity")){int n=tile.getClass().getField("contCount").getInt(tile);stage=n>=16?5:n>=12?4:n>=9?3:n>=5?2:n>=1?1:0;}}catch(Exception ignored){}
  var i=icon(stage,side);return i!=null?i:getBlockTextureFromSideAndMetadata(side,0);
 }
}
