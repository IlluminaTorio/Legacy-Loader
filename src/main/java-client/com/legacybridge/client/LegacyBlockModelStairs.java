package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.*;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;

                                                                          
public class LegacyBlockModelStairs<T extends BlockLogic> extends BlockModelStandard<T> {
    public LegacyBlockModelStairs(Block<T> block){super(block);}
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){
        for(var box:net.minecraft.src.Block.lb$stairBoxes(world.getBlockData(pos)))
            renderBlocks.renderStandardBlock(tess,world,this,box,pos);
        return true;
    }
    @Override public void renderStandalone(TessellatorGeneral tess,int meta,byte light){
        tess.offsetTranslation(-.5,-.5,-.5);tess.startDrawingQuads();tess.setColor1i(getStandaloneTintColor(meta));
        for(var b:net.minecraft.src.Block.lb$stairBoxes(0)){
            tess.setNormal(0,-1,0);renderBlocks.renderBottomFace(tess,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.BOTTOM,meta));
            tess.setNormal(0,1,0);renderBlocks.renderTopFace(tess,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.TOP,meta));
            tess.setNormal(0,0,-1);renderBlocks.renderNorthFace(tess,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.NORTH,meta));
            tess.setNormal(0,0,1);renderBlocks.renderSouthFace(tess,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.SOUTH,meta));
            tess.setNormal(-1,0,0);renderBlocks.renderWestFace(tess,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.WEST,meta));
            tess.setNormal(1,0,0);renderBlocks.renderEastFace(tess,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.EAST,meta));
        }
        tess.draw();tess.offsetTranslation(.5,.5,.5);
    }
    @Override public boolean shouldItemRender3d(){return true;}
}
