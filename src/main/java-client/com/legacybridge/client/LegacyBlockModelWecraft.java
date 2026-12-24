package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.*;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import org.joml.primitives.AABBd;
                                                                         
                                                                            
public final class LegacyBlockModelWecraft<T extends BlockLogic> extends BlockModelStandard<T> {
 private final net.minecraft.src.Block source;
 private final boolean belt,head;
 public LegacyBlockModelWecraft(Block<T> block,net.minecraft.src.Block source){super(block);this.source=source;
  String name=source.getClass().getName();this.belt=name.equals("BlockWtConveyorBelt");this.head=name.equals("BlockWtDrillHead");
  if(belt)withCustomItemBounds(0,0,0,1,.5,1);
  if(name.equals("BlockWtGitter"))onRenderLayer(1);
 }
 public AABBd originalBounds(int meta){if(belt)return new AABBd(0,0,0,1,.5,1);if(head&&meta!=0)return new AABBd(.25,0,.25,.75,1,.75);return new AABBd(0,0,0,1,1,1);}
 @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc pos){return renderBlocks.renderStandardBlock(t,world,this,originalBounds(world.getBlockData(pos)),pos);}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
  int index=source.getBlockTextureFromSideAndMetadata(side.id,belt?meta&3:meta);
  IconCoordinate tex=LegacyTextureLookup.find("wecraft:block/legacy_render_tile_"+index);
  return tex!=null?tex:super.getBlockTextureFromSideAndMetadata(side,meta);
 }
}
