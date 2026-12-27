package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;

public final class LegacyBlockModelCrop<T extends BlockLogic> extends BlockModelStandard<T> {
 private final String base; private final String[] variants;
 public LegacyBlockModelCrop(Block<T> block,String base,String[] variants){super(block);this.base=base;this.variants=variants;setAllTextures(base);}
 @Override public boolean shouldItemRender3d(){return false;}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){String id=variants!=null&&variants.length>(meta&15)?variants[meta&15]:null;var i=LegacyTextureLookup.find(id==null?base:id);if(i==null&&id!=null)i=LegacyTextureLookup.find(id+"_down");return i==null?super.getBlockTextureFromSideAndMetadata(side,meta):i;}
 @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc pos){var icon=getBlockTextureFromSideAndMetadata(Side.BOTTOM,world.getBlockData(pos));if(icon==null)return false;return draw(t,world,pos,block,icon);}
 public static boolean draw(TessellatorGeneral t,WorldSource world,TilePosc pos,Block<?> b,IconCoordinate i){
  t.setLightmapCoord1i(b.getLightIndex(world,pos)&255); t.setColorOpaque3f(1,1,1);
  double x=pos.x(),y=pos.y()-.0625,z=pos.z(),u=i.getIconUMin(),U=i.getIconUMax(),v=i.getIconVMin(),V=i.getIconVMax();
  for(double q:new double[]{.25,.75}){
   if(q<.5){plane(t,x+q,z,x+q,z+1,y,u,U,v,V);plane(t,x,z+q,x+1,z+q,y,u,U,v,V);}
   else{plane(t,x+q,z+1,x+q,z,y,u,U,v,V);plane(t,x+1,z+q,x,z+q,y,u,U,v,V);}
  }return true;
 }
 private static void plane(TessellatorGeneral t,double x,double z,double X,double Z,double y,double u,double U,double v,double V){
  t.addVertexWithUV(x,y+1,z,u,v);t.addVertexWithUV(x,y,z,u,V);t.addVertexWithUV(X,y,Z,U,V);t.addVertexWithUV(X,y+1,Z,U,v);
  t.addVertexWithUV(X,y+1,Z,u,v);t.addVertexWithUV(X,y,Z,u,V);t.addVertexWithUV(x,y,z,U,V);t.addVertexWithUV(x,y+1,z,U,v);
 }
}
