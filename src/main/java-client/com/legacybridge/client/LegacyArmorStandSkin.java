package com.legacybridge.client;

import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureDownloaded;
import com.legacybridge.LegacyGuiBridge;

                                                                          
                                                                           
                                                                              
public final class LegacyArmorStandSkin {
 private static BufferedImage lastSource,lastCrop;
 private LegacyArmorStandSkin(){}
                                                                            
 public static synchronized BufferedImage cropDownloaded(TextureDownloaded texture){
  BufferedImage image=texture==null?null:texture.image;
  if(image==null||image.getWidth()<2||image.getHeight()<1||(long)image.getWidth()*image.getHeight()>4_194_304)return null;
  if(lastSource==image&&lastCrop!=null)return lastCrop;
  int height=Math.max(1,Math.min(image.getHeight(),image.getWidth()/2));
  lastSource=image;lastCrop=image.getSubimage(0,0,image.getWidth(),height);return lastCrop;
 }
 public static int getSkin(int mode){
  if(mode==0||mode<0||mode>4)return -1;
  if(mode==1)return LegacyGuiBridge.registerTexture("/title/black.png");
  if(mode==2)return LegacyGuiBridge.registerTexture("/mob/zombie.png");
  if(mode==3)try{
   var mc=Minecraft.getMinecraft();
   if(mc!=null&&mc.thePlayer!=null&&mc.textureManager!=null&&mc.thePlayer.skinURL!=null){
    var downloaded=mc.textureManager.downloadedTextures.get(mc.thePlayer.skinURL);
    var image=cropDownloaded(downloaded);
    if(image!=null){int id=LegacyDynamicTextures.allocate(image);if(id!=0)return id;}
   }
  }catch(RuntimeException|LinkageError ignored){}
  return LegacyGuiBridge.registerTexture("/mob/char.png");
 }
}
