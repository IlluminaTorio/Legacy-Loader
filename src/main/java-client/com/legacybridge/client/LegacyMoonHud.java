package com.legacybridge.client;
import com.legacybridge.LegacyMoonDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.texture.TextureBuffered;
public final class LegacyMoonHud{
 private static TextureBuffered icons;
 private LegacyMoonHud(){}
 public static void render(Minecraft m){
  if(m.thePlayer==null||!LegacyMoonDimension.lunar(m.thePlayer)||LegacyMoonDimension.sheltered(m.thePlayer))return;
  try{
   if(icons==null)try(var in=LegacyMoonHud.class.getResourceAsStream("/b173assets/gui/icons.png")){if(in==null)return;icons=new TextureBuffered(javax.imageio.ImageIO.read(in),false,false,false);}
   int air=LegacyMoonDimension.oxygen(m.thePlayer)*3;
   int full=(int)Math.ceil((air-2)*10d/300d),partial=(int)Math.ceil(air*10d/300d)-full;
   int w=m.resolution.getScaledWidthScreenCoords(),h=m.resolution.getScaledHeightScreenCoords();
   GLRenderer.pushFrame();try{GLRenderer.enableState(State.BLEND);GLRenderer.disableState(State.DEPTH_TEST);GLRenderer.setDepthMask(false);GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);GLRenderer.setColor4f(1,1,1,1);icons.bind();var t=GLRenderer.getTessellator();t.startDrawingQuads();
    for(int i=0;i<Math.max(0,full+partial);i++){double x=w/2-91+i*8,y=h-41,u=(i<full?16:25)/256d,v=18/256d; t.addVertexWithUV(x,y+9,-90,u,v+9/256d);t.addVertexWithUV(x+9,y+9,-90,u+9/256d,v+9/256d);t.addVertexWithUV(x+9,y,-90,u+9/256d,v);t.addVertexWithUV(x,y,-90,u,v);}t.draw();
   }finally{GLRenderer.popFrame();}
  }catch(Exception e){com.legacybridge.Logger.warn("[Moon] oxygen HUD "+e);}
 }
}
