package com.legacybridge.client;
import com.legacybridge.LegacySandCastlesCompat;
import net.minecraft.core.block.*;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import net.minecraft.client.render.block.model.*;
import net.minecraft.client.render.texture.stitcher.*;
public final class LegacySandCastlesModels {
 public static void apply(){
  if(!LegacySandCastlesCompat.active())return;var dispatcher=BlockModelDispatcher.getInstance();if(dispatcher==null)return;
  Block sand=LegacySandCastlesCompat.block();BlockModelStandard model=new BlockModelStandard(sand){
   @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
    if(LegacySandCastlesCompat.wet(meta))return TextureRegistry.getTexture("legacybridge:block/sandcastles_wet");
    return super.getBlockTextureFromSideAndMetadata(side,meta);
   }
   @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc p,Side side){return getBlockTextureFromSideAndMetadata(side,source.getBlockData(p));}
  };
  model.setTex("minecraft:block/sand");dispatcher.addDispatch(sand,model);
 }
}
