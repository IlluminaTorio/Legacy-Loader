package com.legacybridge.client;

import com.legacybridge.LegacyMultiuseDoorTextureCompat;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.BlockDoor;
import net.minecraft.src.IBlockAccess;






public final class LegacyBlockModelMultiuseDoor<T extends BlockLogic> extends LegacyBlockModelDoor<T> {
    private final BlockDoor shim;
    private final Object originalMod;
    private final java.lang.reflect.Method originalRenderer;
    private boolean warned;
    public LegacyBlockModelMultiuseDoor(Block<T> block,BlockDoor shim,String nsid,String[] variants){
        super(block,nsid,variants);this.shim=shim;
        Object mod=com.legacybridge.LegacyShapeRegistry.customModelMod(shim.getRenderType());
        java.lang.reflect.Method method=null;
        if(LegacyMultiuseDoorTextureCompat.ownsBlock(shim)&&mod!=null&&"mod_MultiuseDoors".equals(mod.getClass().getName()))try{
            method=mod.getClass().getMethod("RenderWorldBlock",net.minecraft.src.RenderBlocks.class,IBlockAccess.class,int.class,int.class,int.class,net.minecraft.src.Block.class,int.class);
        }catch(ReflectiveOperationException|LinkageError ignored){}
        originalMod=mod;originalRenderer=method;
    }
    private int sourceIcon(WorldSource world,TilePosc pos,Side side){
        var access=world instanceof IBlockAccess a?a:new LegacyBlockAccessView(world);
        return shim.getBlockTexture(access,pos.x(),pos.y(),pos.z(),side.id);
    }
    private IconCoordinate icon(int source,Side side,int meta){var i=LegacyTextureLookup.find("multiusedoors:block/legacy_render_tile_"+Math.abs(source));return i!=null?i:super.getBlockTextureFromSideAndMetadata(side,meta);}


    @Override public IconCoordinate getOverlayTexture(int meta){
        int index=LegacyMultiuseDoorTextureCompat.panelIcon(block.asItem(),meta);
        if(index>=0)return icon(index,Side.NORTH,meta);
        return super.getOverlayTexture(meta);
    }
    @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
        int type=LegacyMultiuseDoorTextureCompat.type(shim,source,pos);
        if(type<0)return super.getBlockTexture(source,pos,side);
        return icon(sourceIcon(source,pos,side),side,source.getBlockData(pos));
    }
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){
        int type=LegacyMultiuseDoorTextureCompat.type(shim,world,pos);
        if(type<0)return super.render(tess,world,pos);
        if(type%8>3){if(renderDiagonal(tess,world,pos))return true;return super.render(tess,world,pos);}
        tess.setLightmapCoord2i(15,15);tess.setColorOpaque3f(1,1,1);
        var bounds=block.getBoundsFromState(world,pos);int meta=world.getBlockData(pos);


        try{for(Side face:new Side[]{Side.BOTTOM,Side.TOP,Side.NORTH,Side.SOUTH,Side.WEST,Side.EAST}){
            int source=sourceIcon(world,pos,face);var tex=icon(source,face,meta);renderBlocks.flipTexture=source<0;
            switch(face){case BOTTOM->renderBlocks.renderBottomFace(tess,bounds,pos,tex);case TOP->renderBlocks.renderTopFace(tess,bounds,pos,tex);case NORTH->renderBlocks.renderNorthFace(tess,bounds,pos,tex);case SOUTH->renderBlocks.renderSouthFace(tess,bounds,pos,tex);case WEST->renderBlocks.renderWestFace(tess,bounds,pos,tex);case EAST->renderBlocks.renderEastFace(tess,bounds,pos,tex);default->{}}
        }}finally{renderBlocks.flipTexture=false;}
        return true;
    }




    private boolean renderDiagonal(TessellatorGeneral tess,WorldSource world,TilePosc pos){
        if(originalRenderer==null||net.minecraft.src.Tessellator.isLegacyTerrainCapture())return false;
        synchronized(shim){
            double x=shim.minX,y=shim.minY,z=shim.minZ,X=shim.maxX,Y=shim.maxY,Z=shim.maxZ;
            int emitted=0;
            try{
                int type=LegacyMultiuseDoorTextureCompat.type(shim,world,pos);
                if(type<0||type%8<=3)return false;
                int tile=Math.abs(sourceIcon(world,pos,Side.BOTTOM));


                for(Side side:new Side[]{Side.TOP,Side.NORTH,Side.SOUTH,Side.WEST,Side.EAST})if(Math.abs(sourceIcon(world,pos,side))!=tile)return false;
                var access=world instanceof IBlockAccess a?a:new LegacyBlockAccessView(world);
                net.minecraft.src.Tessellator.beginLegacyTerrain(tess,block.getLightIndex(world,pos)&255,"multiusedoors");
                net.minecraft.src.Tessellator.forceMultiuseDoorTile(tile);
                try(var light=com.legacybridge.LegacyTerrainLight.begin(access,pos.x(),pos.y(),pos.z())){
                    originalRenderer.invoke(originalMod,new net.minecraft.src.RenderBlocks(access),access,pos.x(),pos.y(),pos.z(),shim,shim.getRenderType());
                    emitted=net.minecraft.src.Tessellator.legacyTerrainQuads();
                }finally{if(emitted==0)emitted=net.minecraft.src.Tessellator.legacyTerrainQuads();net.minecraft.src.Tessellator.endLegacyTerrain();}
            }catch(Exception|LinkageError failure){if(!warned){warned=true;com.legacybridge.Logger.warn("[client] original Multi-use Doors diagonal callback: "+failure);}}
            finally{shim.lb$restoreSharedBounds(x,y,z,X,Y,Z);}
            if(emitted!=6&&!warned){warned=true;com.legacybridge.Logger.warn("[client] original Multi-use Doors diagonal emitted "+emitted+"/6 quads");}
            return emitted>0;
        }
    }
}
