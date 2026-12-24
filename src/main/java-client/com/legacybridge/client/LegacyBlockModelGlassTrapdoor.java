package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBd;

                                                                                    
public class LegacyBlockModelGlassTrapdoor<T extends BlockLogic> extends BlockModelStandard<T> {
  public LegacyBlockModelGlassTrapdoor(Block<T> block){super(block);}
  static AABBd shape(int data){
    double f=.1875;
    if((data&4)==0)return new AABBd(0,0,0,1,f,1);
    return switch(data&3){case 0->new AABBd(0,0,1-f,1,1,1);case 1->new AABBd(0,0,0,1,1,f);case 2->new AABBd(1-f,0,0,1,1,1);default->new AABBd(0,0,0,f,1,1);};
  }
  @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc pos){return renderBlocks.renderStandardBlock(t,world,this,shape(world.getBlockData(pos)),pos);}
  @Override public void renderStandalone(TessellatorGeneral t,int meta,byte light){
    AABBd b=new AABBd(0,.40625,0,1,.59375,1);
    t.offsetTranslation(-.5,-.5,-.5);t.startDrawingQuads();t.setColor1i(getStandaloneTintColor(meta));
    t.setNormal(0,-1,0);renderBlocks.renderBottomFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.BOTTOM,meta));
    t.setNormal(0,1,0);renderBlocks.renderTopFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.TOP,meta));
    t.setNormal(0,0,-1);renderBlocks.renderNorthFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.NORTH,meta));
    t.setNormal(0,0,1);renderBlocks.renderSouthFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.SOUTH,meta));
    t.setNormal(-1,0,0);renderBlocks.renderWestFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.WEST,meta));
    t.setNormal(1,0,0);renderBlocks.renderEastFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.EAST,meta));
    t.draw();t.offsetTranslation(.5,.5,.5);
  }
  @Override public boolean shouldItemRender3d(){return true;}
}
