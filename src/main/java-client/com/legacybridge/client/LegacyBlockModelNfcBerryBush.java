package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
public final class LegacyBlockModelNfcBerryBush<T extends BlockLogic> extends BlockModelStandard<T>{
    private final String base;private final String[] ids;
    public LegacyBlockModelNfcBerryBush(Block<T> block,String base,String[] ids){super(block);this.base=base;this.ids=ids.clone();setAllTextures(base);}
    @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){int m=meta&15;if(m>=ids.length||ids[m]==null)m=0;String name=side==Side.BOTTOM?"down":side==Side.TOP?"up":side==Side.NORTH?"north":side==Side.SOUTH?"south":side==Side.WEST?"west":"east";var icon=LegacyTextureLookup.find(ids[m]+"_"+name);return icon==null?super.getBlockTextureFromSideAndMetadata(side,meta):icon;}
    @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc pos){int meta=world.getBlockData(pos);var top=getBlockTextureFromSideAndMetadata(Side.TOP,meta);var side=getBlockTextureFromSideAndMetadata(Side.NORTH,meta);var cross=getBlockTextureFromSideAndMetadata(Side.BOTTOM,meta);if(top==null||side==null||cross==null)return false;
        double x=pos.x(),y=pos.y(),z=pos.z();t.setLightmapCoord1i(block.getLightIndex(world,pos)&255);t.setColorOpaque3f(1,1,1);quad(t,top,new double[]{x,y+1,z,x,y+1,z+1,x+1,y+1,z+1,x+1,y+1,z},0,1,0);
        t.setColorOpaque3f(.8f,.8f,.8f);quad(t,side,new double[]{x+1,y+1,z,x+1,y,z,x,y,z,x,y+1,z},0,0,-1);quad(t,side,new double[]{x,y+1,z+1,x,y,z+1,x+1,y,z+1,x+1,y+1,z+1},0,0,1);
        t.setColorOpaque3f(.6f,.6f,.6f);quad(t,side,new double[]{x,y+1,z,x,y,z,x,y,z+1,x,y+1,z+1},-1,0,0);quad(t,side,new double[]{x+1,y+1,z+1,x+1,y,z+1,x+1,y,z,x+1,y+1,z},1,0,0);
        t.setColorOpaque3f(1,1,1);double a=.05,b=.95;quad(t,cross,new double[]{x+a,y+1,z+a,x+a,y,z+a,x+b,y,z+b,x+b,y+1,z+b},-.707f,0,.707f);quad(t,cross,new double[]{x+a,y+1,z+b,x+a,y,z+b,x+b,y,z+a,x+b,y+1,z+a},.707f,0,.707f);return true;
    }
    private static void quad(TessellatorGeneral t,IconCoordinate tex,double[] v,float nx,float ny,float nz){double u=tex.getIconUMin(),U=tex.getIconUMax(),lo=tex.getIconVMin(),hi=tex.getIconVMax();double[] us={u,u,U,U},vs={lo,hi,hi,lo};t.setNormal(nx,ny,nz);for(int i=0;i<4;i++)t.addVertexWithUV(v[i*3],v[i*3+1],v[i*3+2],us[i],vs[i]);t.setNormal(-nx,-ny,-nz);for(int i=3;i>=0;i--)t.addVertexWithUV(v[i*3],v[i*3+1],v[i*3+2],us[i],vs[i]);}
}
