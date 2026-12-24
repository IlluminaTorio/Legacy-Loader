package com.legacybridge.client;

import net.minecraft.client.render.block.model.*;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.*;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.*;
import net.minecraft.src.ItemStack;

                                                                           
                                                                                 
public final class LegacySecretSwitchModel<T extends BlockLogic> extends BlockModelStandard<T>{
 public LegacySecretSwitchModel(Block<T> b){super(b);}
 @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc p,Side side){
  try{
   Object te=source.getTileEntity(p);if(te==null||!te.getClass().getName().equals("TileEntitySecretSwitch"))return super.getBlockTexture(source,p,side);
   Class<?> c=te.getClass();
   if(Boolean.TRUE.equals(c.getMethod("isEditing").invoke(te)))return super.getBlockTexture(source,p,side);
   Object value=c.getMethod("getSwitchBlock").invoke(te);
   Block<?> target=Blocks.STONE;int meta=0;
   if(value instanceof ItemStack old&&old.toCore()!=null&&old.toCore().getItem() instanceof ItemBlock<?> item){target=item.getBlock();meta=old.itemDamage;}
   if(target!=null){
    var dispatch=BlockModelDispatcher.getInstance().getDispatch(target);
    if(!(dispatch instanceof BlockModelStandard<?> model)||model==this)return super.getBlockTexture(source,p,side);
    if(Boolean.TRUE.equals(c.getMethod("hasBlock").invoke(te)))return model.getBlockTextureFromSideAndMetadata(side,meta);
    int d=c.getField("switchBlockDirection").getByte(te);int[][] offs=(int[][])c.getField("switchBlockDirectionOffsets").get(null);
    if(d>=0&&d<offs.length){var q=new TilePos(p.x()+offs[d][0],p.y()+offs[d][1],p.z()+offs[d][2]);if(source.getBlockType(q)==target)return model.getBlockTexture(source,q,side);}
    return model.getBlockTextureFromSideAndMetadata(side,meta);
   }
  }catch(Exception|LinkageError ignored){}
  return super.getBlockTexture(source,p,side);
 }
}
