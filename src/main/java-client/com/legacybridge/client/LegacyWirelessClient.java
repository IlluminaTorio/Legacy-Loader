package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.block.entity.TileEntity;
                                                                               
public final class LegacyWirelessClient{
 private static boolean warned,animationWarned,snifferWarned;
 private static int snifferFrames;
 public static int snifferFrames(){return snifferFrames;}
 private static byte[] lastFrame;
 private static net.minecraft.client.render.texture.stitcher.IconCoordinate lastIcon;
 private static java.nio.ByteBuffer frameBuffer=java.nio.ByteBuffer.allocateDirect(1024);
 public static void tick(Minecraft mc){
  if(mc==null||mc.currentWorld==null||mc.thePlayer==null)return;
  var owner=BridgeRuntime.ownerOfClass("mod_WirelessTriangulator");
  if(owner==null||!owner.active()||owner.baseMods.stream().noneMatch(o->o.getClass().getName().equals("mod_WirelessTriangulator")))return;
  try{
   var cls=Class.forName("mod_WirelessTriangulator",false,owner.classLoader);var fx=(net.minecraft.src.TextureFX)cls.getField("tex").get(null);if(fx==null)return;
                                                                     
   fx.onTick();
   var item=LegacyContentRegistry.itemOf(cls.getField("itemTriang").get(null));if(item==null||!item.registered)return;
   var icon=net.minecraft.client.render.texture.stitcher.TextureRegistry.getTexture(item.modId+":item/"+item.slug);
   if(icon==null||icon.width<=0||icon.height<=0||icon.width>256||icon.height>256)return;
   var atlas=icon.parentAtlas;var tex=atlas.layerTextureMap.get("color");if(tex==null||!tex.isGenerated())return;
   var image=atlas.layerImageMap.get("color");if(image==null)return;
   byte[] rgba=fx.imageData;if(rgba==null||rgba.length!=1024)return;
   int[] argb=new int[icon.width*icon.height];boolean changed=lastIcon!=icon||!java.util.Arrays.equals(lastFrame,rgba);
   for(int y=0;y<icon.height;y++)for(int x=0;x<icon.width;x++){
    int q=((y*16/icon.height)*16+x*16/icon.width)*4;
    argb[y*icon.width+x]=((rgba[q+3]&255)<<24)|((rgba[q]&255)<<16)|((rgba[q+1]&255)<<8)|(rgba[q+2]&255);
   }
   if(!changed){
                                                                    
    changed=image.getRGB(icon.iconX,icon.iconY)!=argb[0]||image.getRGB(icon.iconX+icon.width/2,icon.iconY+icon.height/2)!=argb[icon.width*(icon.height/2)+icon.width/2];
   }
   if(!changed)return;
   int bytes=argb.length*4;if(frameBuffer.capacity()<bytes)frameBuffer=java.nio.ByteBuffer.allocateDirect(bytes);
   frameBuffer.clear();for(int p:argb){frameBuffer.put((byte)(p>>16));frameBuffer.put((byte)(p>>8));frameBuffer.put((byte)p);frameBuffer.put((byte)(p>>24));}frameBuffer.flip();
   image.setRGB(icon.iconX,icon.iconY,icon.width,icon.height,argb,0,icon.width);
   int prev=org.lwjgl.opengl.GL41.glGetInteger(org.lwjgl.opengl.GL41.GL_TEXTURE_BINDING_2D);
   try{tex.bind();org.lwjgl.opengl.GL41.glTexSubImage2D(org.lwjgl.opengl.GL41.GL_TEXTURE_2D,0,icon.iconX,icon.iconY,icon.width,icon.height,org.lwjgl.opengl.GL41.GL_RGBA,org.lwjgl.opengl.GL41.GL_UNSIGNED_BYTE,frameBuffer);if(atlas.hasMipmaps())org.lwjgl.opengl.GL41.glGenerateMipmap(org.lwjgl.opengl.GL41.GL_TEXTURE_2D);}
   finally{org.lwjgl.opengl.GL41.glBindTexture(org.lwjgl.opengl.GL41.GL_TEXTURE_2D,prev);}
   lastIcon=icon;lastFrame=rgba.clone();
  }catch(Exception|LinkageError failure){if(!animationWarned){animationWarned=true;Logger.warn("[wireless] native triangulator sprite "+failure);}}
 }

                                                                                        
 public static void drawFrequencies(int originX,int originY){
  try{
   var owner=BridgeRuntime.ownerOfClass("RedstoneEther");if(owner==null)return;
   var type=Class.forName("RedstoneEther",false,owner.classLoader);var ether=type.getMethod("getInstance").invoke(null);
   var loaded=(java.util.Map<?,?>)type.getMethod("getLoadedFrequencies").invoke(ether);var query=type.getMethod("getFreqState",Object.class);
   var active=new java.util.BitSet(10000);for(Object key:loaded.keySet())if(key instanceof Integer f&&f>=0&&f<10000&&Boolean.TRUE.equals(query.invoke(ether,key)))active.set(f);
   GLRenderer.pushFrame();try{
    GLRenderer.enableState(net.minecraft.client.render.renderer.State.BLEND);
    GLRenderer.setShader(net.minecraft.client.render.renderer.Shaders.COLOR);
    GLRenderer.setBlendFunc(net.minecraft.client.render.renderer.BlendFactor.SRC_ALPHA,net.minecraft.client.render.renderer.BlendFactor.ONE_MINUS_SRC_ALPHA);
    GLRenderer.setColor4f(1,1,1,1);
    var t=GLRenderer.getTessellator();t.startDrawingQuads();
    for(int f=0;f<10000;f++){
     int x=originX+(f%125)*2,y=originY+(f/125)*2;
     t.setColor1i(active.get(f)?0xff00ff00:0xffff0000);
     t.addVertex(x+1,y,0);t.addVertex(x,y,0);t.addVertex(x,y+1,0);t.addVertex(x+1,y+1,0);
    }
    t.draw();snifferFrames++;
   }finally{GLRenderer.popFrame();}
  }catch(Exception|LinkageError failure){if(!snifferWarned){snifferWarned=true;Logger.warn("[wireless] sniffer render "+failure);}}
 }
 public static boolean render(Object source,TileEntity tile,double x,double y,double z){
  if(source==null||tile==null||!source.getClass().getName().equals("TileEntityRedstoneWirelessRenderer")||!tile.getClass().getName().startsWith("TileEntityRedstoneWireless"))return false;
  try{
   var mc=Minecraft.getMinecraft();if(mc==null||mc.font==null)return true;
   String freq=String.valueOf(tile.getClass().getMethod("getFreq").invoke(tile));
   for(int side=0;side<4;side++){
    GLRenderer.pushFrame();try{
     float xx=(float)x+(side==1?1.01f:side==3?-.01f:.5f);
     float zz=(float)z+(side==0?1.01f:side==2?-.01f:.5f);
     GLRenderer.modelM4f().translate(xx,(float)y+1.5f,zz).rotateY((float)Math.toRadians(90*side)).scale(.01f,-.01f,.01f);
     GLRenderer.setDepthMask(false);GLRenderer.globalSetLightEnabled(false);
     mc.font.render(freq,-mc.font.stringWidth(freq)/2,50).setColor(0x000000).call();
    }finally{GLRenderer.setDepthMask(true);GLRenderer.globalSetLightEnabled(true);GLRenderer.popFrame();}
   }
  }catch(Exception|LinkageError failure){if(!warned){warned=true;Logger.warn("[wireless] native frequency text "+failure);}}
  return true;
 }
}
