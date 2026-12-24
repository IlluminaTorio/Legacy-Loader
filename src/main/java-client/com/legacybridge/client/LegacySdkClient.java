package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
                                                                                      
public final class LegacySdkClient{
 private static boolean animationWarned;
 private static LegacyModContainer lastOwner;
 private static net.minecraft.src.TextureFX lastFx;
 private static int frames;
 public static int frames(){return frames;}
 private static byte[] lastFrame;
 private static net.minecraft.client.render.texture.stitcher.IconCoordinate lastIcon;
 private static java.nio.ByteBuffer frameBuffer=java.nio.ByteBuffer.allocateDirect(1024);
                                                                             
                                                                         
 public static float telescopeFov(float nativeFov){
  var mc=Minecraft.getMinecraft();if(mc==null||mc.currentWorld==null||mc.thePlayer==null||mc.currentScreen!=null)return nativeFov;
  var owner=BridgeRuntime.ownerOfClass("mod_SdkUtility");if(owner==null||!owner.active())return nativeFov;
  try{
   var cls=Class.forName("mod_SdkUtility",false,owner.classLoader);var entry=LegacyContentRegistry.itemOf(cls.getField("itemTelescope").get(null));
   var item=mc.thePlayer.inventory.getCurrentItem();if(entry==null||item==null||item.getItem()!=entry.btaItem)return nativeFov;
   var f=cls.getDeclaredField("currentZoom");f.setAccessible(true);float zoom=f.getFloat(null);
   if(!(zoom>0&&zoom<=1))return nativeFov;
   return (float)Math.toDegrees(2*Math.atan(Math.tan(Math.toRadians(nativeFov/2))*zoom));
  }catch(ReflectiveOperationException|LinkageError bad){return nativeFov;}
 }
 private static int plaqueDraws;
 private static boolean plaqueWarned;
 public static int plaqueDraws(){return plaqueDraws;}
                                                                               
 public static boolean renderPlaque(Object renderer,net.minecraft.core.block.entity.TileEntity tile,net.minecraft.client.render.tessellator.TessellatorGeneral tess,double x,double y,double z,float partial){
  if(renderer==null||tile==null||!renderer.getClass().getName().equals("SdkTileEntityRendererPlaque")||!tile.getClass().getName().equals("SdkTileEntityPlaque"))return false;
  try{
   var legacy=(net.minecraft.src.TileEntity)tile;var st=(net.minecraft.src.ItemStack)tile.getClass().getField("itemStack").get(tile);
   if(st==null||legacy.worldObj==null||legacy.tilePos==null)return true;
   var core=st.toCore();if(core==null||core.getItem()==null)return true;
   var model=net.minecraft.client.render.item.model.ItemModelDispatcher.getInstance().getDispatch(core.getItem());if(model==null)return true;
   int meta=legacy.worldObj.getBlockData(legacy.tilePos);float angle=switch(meta){case 3->180;case 4->90;case 5->270;default->0;};
   var light=legacy.worldObj.getBlockType(legacy.tilePos).getLightIndex(legacy.worldObj,legacy.tilePos);
   net.minecraft.client.render.renderer.GLRenderer.pushFrame();try{
    net.minecraft.client.render.renderer.GLRenderer.setShader(net.minecraft.client.render.renderer.Shaders.ITEM);
    net.minecraft.client.render.renderer.GLRenderer.disableState(net.minecraft.client.render.renderer.State.CULL_FACE);
    net.minecraft.client.render.renderer.GLRenderer.enableState(net.minecraft.client.render.renderer.State.BLEND);
    net.minecraft.client.render.renderer.GLRenderer.setBlendFunc(net.minecraft.client.render.renderer.BlendFactor.SRC_ALPHA,net.minecraft.client.render.renderer.BlendFactor.ONE_MINUS_SRC_ALPHA);
    net.minecraft.client.render.renderer.GLRenderer.setColor4f(1,1,1,1);
    net.minecraft.client.render.renderer.GLRenderer.modelM4f().translate((float)x+.5f,(float)y+.8f,(float)z+.5f).rotateY((float)Math.toRadians(angle)).scale(.875f).translate(0,-.3125f,.5f).rotateY((float)Math.PI);
    model.render(tess,null,core,"legacybridge_sdk_plaque",false,1,light,partial,false);plaqueDraws++;
   }finally{net.minecraft.client.render.renderer.GLRenderer.popFrame();}
  }catch(Exception|LinkageError bad){if(!plaqueWarned){plaqueWarned=true;Logger.warn("[SDK] native plaque item "+bad);}}
  return true;
 }
 public static void tick(Minecraft mc){
  if(mc==null||mc.currentWorld==null||mc.thePlayer==null)return;
  var owner=BridgeRuntime.ownerOfClass("mod_SdkUtility");
  if(owner==null||!owner.active()||owner.baseMods.stream().noneMatch(o->o.getClass().getName().equals("mod_SdkUtility")))return;
  try{
   var cls=Class.forName("mod_SdkUtility",false,owner.classLoader);if(lastFx==null||lastOwner!=owner){
    var type=Class.forName("SdkTextureLightometerFX",true,owner.classLoader);lastFx=(net.minecraft.src.TextureFX)type.getConstructor(Minecraft.class).newInstance(mc);lastOwner=owner;}
   var fx=lastFx;
                                                                     
   fx.onTick();
   var item=LegacyContentRegistry.itemOf(cls.getField("itemLightometer").get(null));if(item==null||!item.registered)return;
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
   lastIcon=icon;lastFrame=rgba.clone();frames++;
  }catch(Exception|LinkageError failure){if(!animationWarned){animationWarned=true;Logger.warn("[SDK] native lightometer sprite "+failure);}}
 }

}
