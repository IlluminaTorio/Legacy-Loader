package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBd;

                                                                           
                                                                          
                                                                           
public final class LegacyBlockModelCastleGate<T extends BlockLogic> extends BlockModelStandard<T> {
    public LegacyBlockModelCastleGate(Block<T> block){super(block);}
    public static AABBd shape(int data){
        int m=data&15;if(m>=12)return null;double y=(m&4)!=0?.5:0;
        return switch(m&3){case 0->new AABBd(.125,y,0,.25,1,1);case 1->new AABBd(0,y,.125,1,1,.25);case 2->new AABBd(.75,y,0,.875,1,1);default->new AABBd(0,y,.75,1,1,.875);};
    }
    @Override public boolean render(TessellatorGeneral t,WorldSource source,TilePosc pos){
        AABBd b=shape(source.getBlockData(pos));return b!=null&&renderBlocks.renderStandardBlock(t,source,this,b,pos);
    }
    @Override public void renderStandalone(TessellatorGeneral t,int meta,byte light){
        AABBd b=shape(0);t.offsetTranslation(-.5,-.5,-.5);t.startDrawingQuads();t.setColor1i(getStandaloneTintColor(0));
        t.setNormal(0,-1,0);renderBlocks.renderBottomFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.BOTTOM,0));
        t.setNormal(0,1,0);renderBlocks.renderTopFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.TOP,0));
        t.setNormal(0,0,-1);renderBlocks.renderNorthFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.NORTH,0));
        t.setNormal(0,0,1);renderBlocks.renderSouthFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.SOUTH,0));
        t.setNormal(-1,0,0);renderBlocks.renderWestFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.WEST,0));
        t.setNormal(1,0,0);renderBlocks.renderEastFace(t,b,0,0,0,getBlockTextureFromSideAndMetadata(Side.EAST,0));
        t.draw();t.offsetTranslation(.5,.5,.5);
    }
    @Override public boolean shouldItemRender3d(){return true;}
}
