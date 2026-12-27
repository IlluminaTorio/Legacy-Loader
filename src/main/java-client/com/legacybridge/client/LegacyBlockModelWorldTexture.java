package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Block;


public final class LegacyBlockModelWorldTexture<T extends BlockLogic> extends BlockModelStandard<T> {
 private final Block original; private final String ownerId;
 public LegacyBlockModelWorldTexture(net.minecraft.core.block.Block<T> block,Block original,String ownerId,String nsid,boolean faces){
  super(block);this.original=original;this.ownerId=ownerId;setAllTextures(nsid);
  if(faces){String[] names={"down","up","north","south","west","east"};for(int i=0;i<6;i++)setTex(nsid+"_"+names[i],Side.fromId(i));}
 }
 private IconCoordinate raw(int index){return index<0?null:LegacyTextureLookup.find(ownerId+":block/legacy_world_tile_"+index);}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){try{var i=raw(original.getBlockTextureFromSideAndMetadata(side.id,meta));if(i!=null)return i;}catch(RuntimeException|LinkageError ignored){}return super.getBlockTextureFromSideAndMetadata(side,meta);}
 @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
  var owner=BridgeRuntime.ownerOfClass(original.getClass().getName());if(owner!=null)BridgeRuntime.pushOwner(owner);
  try{var access=new LegacyWorldSourceAccess(source);int index=original.getBlockTexture(access,pos.x(),pos.y(),pos.z(),side.id);
   index=NetherCraftCompat.chestWorldTexture(original,source,pos,side.id,index);
   var i=raw(index);if(i!=null)return i;
  }catch(RuntimeException|LinkageError ignored){}finally{if(owner!=null)BridgeRuntime.popOwner();}
  return super.getBlockTexture(source,pos,side);
 }
}
