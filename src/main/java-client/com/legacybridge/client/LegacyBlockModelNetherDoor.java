package com.legacybridge.client;

import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.BlockDoor;
import net.minecraft.src.IBlockAccess;
import org.joml.primitives.AABBdc;





public final class LegacyBlockModelNetherDoor<T extends BlockLogic> extends LegacyBlockModelDoor<T> {
    private final BlockDoor shim;
    private static final Side[] FACES={Side.BOTTOM,Side.TOP,Side.NORTH,Side.SOUTH,Side.WEST,Side.EAST};
    public LegacyBlockModelNetherDoor(Block<T> block,BlockDoor shim,String nsid,String[] variants){super(block,nsid,variants);this.shim=shim;}
    @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
        return getBlockTextureFromSideAndMetadata(side,source.getBlockData(pos));
    }
    @Override protected boolean shouldFlipTexture(Side face,int meta){return shim.getBlockTextureFromSideAndMetadata(face.id,meta)<0;}
    private static TilePosc lightPos(TilePosc p,AABBdc b,Side face){
        return switch(face){
            case BOTTOM->b.minY()>0?p:new TilePos(p.x(),p.y()-1,p.z());
            case TOP->b.maxY()<1?p:new TilePos(p.x(),p.y()+1,p.z());
            case NORTH->b.minZ()>0?p:new TilePos(p.x(),p.y(),p.z()-1);
            case SOUTH->b.maxZ()<1?p:new TilePos(p.x(),p.y(),p.z()+1);
            case WEST->b.minX()>0?p:new TilePos(p.x()-1,p.y(),p.z());
            case EAST->b.maxX()<1?p:new TilePos(p.x()+1,p.y(),p.z());
            default->p;
        };
    }
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){
        AABBdc bounds=block.getBoundsFromState(world,pos);int meta=world.getBlockData(pos);
        IBlockAccess access=world instanceof IBlockAccess a?a:new LegacyBlockAccessView(world);
        try{for(Side face:FACES){
            int signed=shim.getBlockTexture(access,pos.x(),pos.y(),pos.z(),face.id);
            IconCoordinate tex=getBlockTextureFromSideAndMetadata(face,meta);
            renderBlocks.flipTexture=signed<0;
            tess.setLightmapCoord1i(block.getLightIndex(world,lightPos(pos,bounds,face))&255);
            float shade=switch(face){case BOTTOM->.5f;case TOP->1f;case NORTH,SOUTH->.8f;case WEST,EAST->.6f;default->1f;};
            tess.setColorOpaque3f(shade,shade,shade);
            switch(face){case BOTTOM->renderBlocks.renderBottomFace(tess,bounds,pos,tex);case TOP->renderBlocks.renderTopFace(tess,bounds,pos,tex);case NORTH->renderBlocks.renderNorthFace(tess,bounds,pos,tex);case SOUTH->renderBlocks.renderSouthFace(tess,bounds,pos,tex);case WEST->renderBlocks.renderWestFace(tess,bounds,pos,tex);case EAST->renderBlocks.renderEastFace(tess,bounds,pos,tex);default->{}}
        }}finally{renderBlocks.flipTexture=false;}
        return true;
    }
}
