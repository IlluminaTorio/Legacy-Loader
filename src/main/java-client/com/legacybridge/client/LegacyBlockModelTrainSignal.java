package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

                                                                     
                                                                       
                                                                           
                                                                           
public class LegacyBlockModelTrainSignal<T extends BlockLogic> extends BlockModelStandard<T> {
    private final String sprite;
    public LegacyBlockModelTrainSignal(Block<T> block, String sprite) {
        super(block);
        this.sprite = sprite;
    }

    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side, int data) {
        IconCoordinate icon = LegacyTextureLookup.find(sprite);
        return icon != null ? icon : super.getBlockTextureFromSideAndMetadata(side, data);
    }

                                                                            
                                                                            
                                                                         
                                                               
    public static double[][] vertices(int data) {
        if (data == 4 || data == 5) {
            return new double[][] {{.4,2,1},{.4,0,1},{.4,0,0},{.4,2,0}};
        }
        return new double[][] {{0,2,.4},{0,0,.4},{1,0,.4},{1,2,.4}};
    }

    @Override public boolean render(TessellatorGeneral t, WorldSource world, TilePosc pos) {
        IconCoordinate icon = getBlockTextureFromSideAndMetadata(Side.BOTTOM, world.getBlockData(pos));
        if (icon == null) return false;
        double u=icon.getIconUMin(), U=icon.getIconUMax(), v=icon.getIconVMin(), V=icon.getIconVMax();
        double[][] xyz=vertices(world.getBlockData(pos));
        double[][] uv={{u,v},{u,V},{U,V},{U,v}};
        t.setLightmapCoord1i(block.getLightIndex(world,pos)&255);
        t.setColorOpaque3f(1,1,1);
        for (int i=0;i<4;i++) vertex(t,pos,xyz[i],uv[i]);
        for (int i=3;i>=0;i--) vertex(t,pos,xyz[i],uv[i]);
        return true;
    }
    private static void vertex(TessellatorGeneral t,TilePosc pos,double[] p,double[] uv) {
        t.addVertexWithUV(pos.x()+p[0],pos.y()+p[1],pos.z()+p[2],uv[0],uv[1]);
    }
    @Override public boolean shouldItemRender3d() { return false; }
}
