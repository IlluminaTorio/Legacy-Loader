package com.legacybridge;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.Random;
import javax.imageio.ImageIO;
                                                                          
                                                                                  
public final class LegacyMoonTextures {
 private static BufferedImage strip;
 private static float[] SIN=new float[65536];
 static{for(int i=0;i<65536;i++)SIN[i]=(float)Math.sin(i*Math.PI*2/65536);}
 private static float sin(float v){return SIN[(int)(v*10430.378f)&65535];}
 private static synchronized BufferedImage frames(){if(strip!=null)return strip;
  strip=new BufferedImage(16,512,BufferedImage.TYPE_INT_ARGB);Random random=new Random(100L);
  for(int i=0;i<32;i++)for(int j=0;j<16;j++)for(int k=0;k<16;k++){
   float f=0;for(int n=0;n<2;n++){
    float f4=(j-n*8)/16f*2f,f5=(k-n*8)/16f*2f;
    if(f4< -1)f4+=2;if(f4>=1)f4-=2;if(f5< -1)f5+=2;if(f5>=1)f5-=2;
    float f6=f4*f4+f5*f5,f7=(float)Math.atan2(f5,f4)+(i/32f*(float)Math.PI*2f-f6*10f+n*2)*(n*2-1);
    f7=(sin(f7)+1f)/2f;f+=(f7/(f6+1f))*.5f;
   }
   f+=random.nextFloat()*.1f;int b=(int)(f*100+155),r=(int)(f*f*200+55),g=(int)(f*f*f*f*255),a=(int)(f*100+155);
   strip.setRGB(j,i*16+k,(a&255)<<24|(r&255)<<16|(g&255)<<8|(b&255));
  }return strip;
 }
 public static BufferedImage firstFrame(){return frames().getSubimage(0,0,16,16);}
 public static void write(File root){for(var e:LegacyContentRegistry.blocks())if(e.registered&&e.modId.equals("moondimension")&&e.shimBlock.getClass().getName().equals("BlockMoonPortal"))try{
  File path=new File(root,e.modId+"/textures/block/"+e.slug+".png");path.getParentFile().mkdirs();ImageIO.write(frames(),"png",path);
  Files.writeString(new File(path.getPath()+".mcmeta").toPath(),"{\"animation\":{\"frametime\":1}}\n");Logger.info("[Moon] original stock 32-frame portal animation");
 }catch(Exception ex){Logger.warn("[Moon] portal art write failed "+ex);}}
}
