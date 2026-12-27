package com.legacybridge.client;

import java.lang.reflect.Method;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Tessellator;




public final class LegacyBlockModelBuildCraftMarker<T extends BlockLogic> extends BlockModelStandard<T> {
    private static final String ATLAS="buildcraftcore:block/legacy_render_tile_57";
    private final net.minecraft.src.Block original;
    private final Object core;
    private Method render;
    private boolean warned;
    public LegacyBlockModelBuildCraftMarker(Block<T> block,net.minecraft.src.Block original,Object core){
        super(block);this.original=original;this.core=core;setAllTextures(ATLAS);
    }
    @Override public boolean shouldItemRender3d(){return false;}
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
        IconCoordinate icon=LegacyTextureLookup.find(ATLAS);
        return icon==null?super.getBlockTextureFromSideAndMetadata(side,meta):icon;
    }
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){
        if(core==null)return false;
        int meta=world.getBlockData(pos);if(meta<0||meta>5)return false;
        synchronized(original){
            try {
                if(render==null)render=core.getClass().getMethod("renderMarkerWithMeta",net.minecraft.src.Block.class,double.class,double.class,double.class,int.class);
                Tessellator.beginLegacyTerrain(tess,block.getLightIndex(world,pos)&255,"buildcraftcore");
                Tessellator.instance.setColorOpaque_F(1f,1f,1f);
                render.invoke(core,original,(double)pos.x(),(double)pos.y(),(double)pos.z(),meta);
                return Tessellator.legacyTerrainQuads()>0;
            } catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                if(!warned){warned=true;com.legacybridge.Logger.warn("[client] original BuildCraft marker render: "+failure);}
                return false;
            } finally {Tessellator.endLegacyTerrain();}
        }
    }
}
