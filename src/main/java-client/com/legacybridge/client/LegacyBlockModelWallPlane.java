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
                                                                            
                                                                          
public class LegacyBlockModelWallPlane<T extends BlockLogic> extends BlockModelStandard<T> {
 private final String sprite;
 public LegacyBlockModelWallPlane(Block<T> b,String sprite){super(b);this.sprite=sprite;}
 @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){var i=LegacyTextureLookup.find(sprite);return i!=null?i:super.getBlockTextureFromSideAndMetadata(side,meta);}
 @Override public boolean render(TessellatorGeneral t,WorldSource world,TilePosc p){var icon=getBlockTextureFromSideAndMetadata(Side.BOTTOM,0);if(icon==null)return false;
  int m=world.getBlockData(p);double x=p.x(),y=p.y(),z=p.z(),a=.05;double u=icon.getIconUMin(),U=icon.getIconUMax(),v=icon.getIconVMin(),V=icon.getIconVMax();
  t.setLightmapCoord1i(block.getLightIndex(world,p)&255);t.setColorOpaque3f(1,1,1);
  switch(m){case 5:t.addVertexWithUV(x+a,y+1,z+1,u,v);t.addVertexWithUV(x+a,y,z+1,u,V);t.addVertexWithUV(x+a,y,z,U,V);t.addVertexWithUV(x+a,y+1,z,U,v);break;
   case 4:t.addVertexWithUV(x+1-a,y,z+1,U,V);t.addVertexWithUV(x+1-a,y+1,z+1,U,v);t.addVertexWithUV(x+1-a,y+1,z,u,v);t.addVertexWithUV(x+1-a,y,z,u,V);break;
   case 3:t.addVertexWithUV(x+1,y,z+a,U,V);t.addVertexWithUV(x+1,y+1,z+a,U,v);t.addVertexWithUV(x,y+1,z+a,u,v);t.addVertexWithUV(x,y,z+a,u,V);break;
   case 2:t.addVertexWithUV(x+1,y+1,z+1-a,u,v);t.addVertexWithUV(x+1,y,z+1-a,u,V);t.addVertexWithUV(x,y,z+1-a,U,V);t.addVertexWithUV(x,y+1,z+1-a,U,v);break;
   default:return false;}return true;
 }
 @Override public boolean shouldItemRender3d(){return false;}
}
