package com.legacybridge.client;

import com.legacybridge.*;
import com.legacybridge.bridge.LegacyEntityBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.camera.ICamera;
import net.minecraft.client.render.culling.CameraFrustum;
import net.minecraft.client.render.texture.TextureBuffered;
import org.lwjgl.opengl.GL11C;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.zip.CRC32;

                                                                      
                                                                        
                                                                       
                                                                    
public final class LegacyCCTVFeed{
 private static boolean rendering,failed;
 private static Object world;
 private static int previous=-1;
 private static long last;
 private static final Map<Integer,Long> hashes=new HashMap<>();
 private static final Set<Integer> captured=new HashSet<>();
 private LegacyCCTVFeed(){}
 public static boolean rendering(){return rendering;}
 public static synchronized long frameHash(int camera){return hashes.getOrDefault(camera,0L);}
 public static synchronized int capturedCount(){return captured.size();}
 public static void beforeWorld(WorldRenderer renderer,float delta){
  if(rendering||failed)return;
  Minecraft m=Minecraft.getMinecraft();if(m==null||m.currentWorld==null||m.thePlayer==null||m.activeCamera==null)return;
  Object entry=null;for(Object o:BridgeRuntime.REGISTERED_MODS)if(o.getClass().getName().equals("mod_CCTV")){entry=o;break;}
  if(entry==null)return;
  if(world!=m.currentWorld){world=m.currentWorld;previous=-1;last=0;hashes.clear();captured.clear();}
  Class<?> c=entry.getClass();ICamera original=m.activeCamera;
  try{
   int speed=Math.max(16,c.getField("camSpeed").getInt(null));long now=System.currentTimeMillis();if(now-last<speed)return;
   int index=((Number)c.getMethod("GetNextCam",int.class).invoke(null,previous)).intValue();
   if(index<0||index>=14)return;previous=index;last=now;
   boolean[] registered=(boolean[])c.getField("cctvRegistered").get(null);
   if(index!=13&&!registered[index])return;
   if(index!=13){
    double x=((double[])c.getField("cctvX").get(null))[index],y=((double[])c.getField("cctvY").get(null))[index],z=((double[])c.getField("cctvZ").get(null))[index];
    double yaw=((double[])c.getField("cctvYaw").get(null))[index],pitch=((double[])c.getField("cctvPitch").get(null))[index];
    if(!m.currentWorld.isChunkLoaded((int)Math.floor(x/16),(int)Math.floor(z/16)))return;
    double ox=((double[])c.getField("cctvOffsetX").get(null))[index],oy=((double[])c.getField("cctvOffsetY").get(null))[index],oz=((double[])c.getField("cctvOffsetZ").get(null))[index];
                                                                       
                                                                     
    m.activeCamera=new Fixed(x+.5+ox*.51,y+.5+oy*.51,z+.5+oz*.51,yaw,pitch);
   }
   rendering=true;
                                                                           
   renderer.renderWorld(delta,0L);
   int w=m.gameWindow.getWidthPixels(),h=m.gameWindow.getHeightPixels(),size=Math.min(w,h);
   if(size<1||size>4096)return;
   ByteBuffer pixels=ByteBuffer.allocateDirect(size*size*4);
   GL11C.glReadPixels((w-size)/2,(h-size)/2,size,size,GL11C.GL_RGBA,GL11C.GL_UNSIGNED_BYTE,pixels);
   int tile=c.getField("texTileSize").getInt(null),n=tile*4;
   if(tile!=16&&tile!=32)return;
   String path=(String)c.getField("TextureName").get(null);
   var texture=LegacyEntityBridge.resolveModTexture(path);
   if(!(texture instanceof TextureBuffered buffer))return;
   BufferedImage atlas=buffer.getBufferedImage();if(atlas==null||atlas.getWidth()!=tile*16||atlas.getHeight()!=tile*16)return;
   int[] output=new int[n*n];CRC32 crc=new CRC32();int seen=0,base=-1;
   for(int yy=0;yy<n;yy++)for(int xx=0;xx<n;xx++){
    int sx=Math.min(size-1,(int)((xx+.5)*size/n)),sy=Math.min(size-1,(int)((yy+.5)*size/n));
    int off=(sy*size+sx)*4,r=pixels.get(off)&255,g=pixels.get(off+1)&255,b=pixels.get(off+2)&255;
    int rgb=(r<<16)|(g<<8)|b;output[yy*n+xx]=0xff000000|rgb;crc.update(r);crc.update(g);crc.update(b);if(base<0)base=rgb;else if(rgb!=base)seen++;
   }
                                                                                 
   if(seen<4)return;
   int[][] slots=(int[][])c.getField("cctvIndex").get(null);
   for(int k=0;k<16;k++){
    int target=slots[index][k],tx=(target&15)*tile,ty=(target>>4)*tile;
    int sx=(3-k%4)*tile,sy=(k/4)*tile;
                                                                         
    for(int row=0;row<tile;row++)atlas.setRGB(tx,ty+row,tile,1,output,(sy+row)*n+sx,n);
   }
   buffer.init();synchronized(LegacyCCTVFeed.class){hashes.put(index,crc.getValue());if(captured.add(index))Logger.info("[CCTV] captured actual native camera "+index+" frame "+n+"x"+n+" crc="+crc.getValue());}
  }catch(Exception|LinkageError failure){
   failed=true;Logger.warn("[CCTV] native camera capture failed "+failure);
  }finally{m.activeCamera=original;rendering=false;}
 }
 private static final class Fixed implements ICamera{
  final double x,y,z,yaw,pitch;final CameraFrustum frustum=new CameraFrustum(this);
  Fixed(double a,double b,double c,double yrot,double xrot){x=a;y=b;z=c;yaw=yrot;pitch=xrot;}
  public void tick(){}
  public void applyGlTransformations(){}
  public boolean showPlayer(){return true;}
  public double getX(float p){return x;}public double getY(float p){return y;}public double getZ(float p){return z;}
  public double getXRot(float p){return pitch;}public double getYRot(float p){return yaw;}
  public double getFov(){return .4;}public CameraFrustum getFrustum(){return frustum;}
 }
}
