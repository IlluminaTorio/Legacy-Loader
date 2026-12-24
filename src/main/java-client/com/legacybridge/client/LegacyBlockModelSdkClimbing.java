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
                                                               
                                                                           
public final class LegacyBlockModelSdkClimbing<T extends BlockLogic> extends BlockModelStandard<T>{
 private final String sprite;private final boolean hook;
 public LegacyBlockModelSdkClimbing(Block<T> b,String sprite,boolean hook){super(b);this.sprite=sprite;this.hook=hook;}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){var i=LegacyTextureLookup.find(sprite);return i!=null?i:super.getBlockTextureFromSideAndMetadata(side,meta);}
 private void q(TessellatorGeneral t,double[][] a,double[] u,double[] v,boolean reverse){
  for(int i=0;i<4;i++){int j=reverse?3-i:i;t.addVertexWithUV(a[j][0],a[j][1],a[j][2],u[j],v[j]);}
 }
 @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc p){
  var icon=getBlockTextureFromSideAndMetadata(Side.TOP,0);if(icon==null)return false;
  int m=world.getBlockData(p);double x=p.x(),y=p.y(),z=p.z(),a=.05;
  double u=icon.getIconUMin(),U=icon.getIconUMax(),v=icon.getIconVMin(),V=icon.getIconVMax();
  t.setLightmapCoord1i(block.getLightIndex(world,p)&255);t.setColorOpaque3f(1,1,1);
  if(hook){if(m==2||m==5){double tmp=u;u=U;U=tmp;}if(m==2||m==4){double tmp=v;v=V;V=tmp;}
   t.setNormal(0,1,0);q(t,new double[][]{{x+1,y+.125,z+1},{x+1,y+.125,z},{x,y+.125,z},{x,y+.125,z+1}},new double[]{U,U,u,u},new double[]{V,v,v,V},false);return true;}
  double[][] vertices=switch(m){case 5->new double[][]{{x+a,y+1,z+1},{x+a,y,z+1},{x+a,y,z},{x+a,y+1,z}};case 4->new double[][]{{x+1-a,y+1,z+1},{x+1-a,y,z+1},{x+1-a,y,z},{x+1-a,y+1,z}};case 3->new double[][]{{x+1,y,z+a},{x+1,y+1,z+a},{x,y+1,z+a},{x,y,z+a}};case 2->new double[][]{{x+1,y,z+1-a},{x+1,y+1,z+1-a},{x,y+1,z+1-a},{x,y,z+1-a}};default->null;};
  if(vertices==null)return false;
  double[] us=m==4||m==5?new double[]{u,u,U,U}:new double[]{U,U,u,u};double[] vs=m==4||m==5?new double[]{v,V,V,v}:new double[]{V,v,v,V};
  q(t,vertices,us,vs,false);for(int i=0;i<4;i++)us[i]=u+U-us[i];q(t,vertices,us,vs,true);return true;
 }
 @Override public boolean shouldItemRender3d(){return false;}
}
