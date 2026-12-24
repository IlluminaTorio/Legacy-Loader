package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.texture.TextureBuffered;
                                                                          
                                                                     
public final class LegacyXieHud{
 private static TextureBuffered texture;
 private static boolean warned;
 private static int val(Class<?> c,String n)throws ReflectiveOperationException{return c.getField(n).getInt(null);}
 private static boolean flag(Class<?> c,String n)throws ReflectiveOperationException{return c.getField(n).getBoolean(null);}
 private static void rect(int x,int y,int u,int v,int w,int h){
  if(w<=0||h<=0)return;var t=GLRenderer.getTessellator();t.startDrawingQuads();
  t.addVertexWithUV(x,y+h,-90,u/256f,(v+h)/256f);t.addVertexWithUV(x+w,y+h,-90,(u+w)/256f,(v+h)/256f);t.addVertexWithUV(x+w,y,-90,(u+w)/256f,v/256f);t.addVertexWithUV(x,y,-90,u/256f,v/256f);t.draw();
 }
 public static void render(Minecraft m){
  if(m.thePlayer==null||m.currentWorld==null||m.currentScreen!=null||!LegacyXieCompat.hungerActive())return;
  try{
   var owner=BridgeRuntime.ownerOfClass("mod_XieHungerDisplay");if(owner==null||owner.baseMods.stream().noneMatch(o->o.getClass().getName().equals("mod_XieHungerDisplay")))return;
   var c=Class.forName("mod_XieHunger",false,owner.classLoader);
   if(texture==null){var im=BridgeRuntime.textures().loadImageForMod(owner.id,"/Xie/img/xiehunger.png");if(im==null)return;texture=new TextureBuffered(im,true,false,false);}
   int w=m.resolution.getScaledWidthScreenCoords(),h=m.resolution.getScaledHeightScreenCoords(),x=w/2-91,y=h-54-(m.thePlayer.isInWater()?9:0);
   boolean hunger=flag(c,"hungerEnabled"),thirst=flag(c,"thirstEnabled"),fatigue=flag(c,"fatigueEnabled");
   if(!hunger&&!thirst&&!fatigue)return;
   GLRenderer.pushFrame();try{
    GLRenderer.enableState(State.BLEND);GLRenderer.disableState(State.DEPTH_TEST);GLRenderer.setDepthMask(false);GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);GLRenderer.setColor4f(1,1,1,1);texture.bind();
    if(flag(c,"useBars")){
     if(hunger)for(int i=0;i<Math.min(20,val(c,"hunger"));i++)rect(x+4*i,y+(thirst?0:3)+(fatigue?0:3),8,0,4,3);
     if(thirst)for(int i=0;i<Math.min(20,val(c,"thirst"));i++)rect(x+4*i,y+3+(fatigue?0:3),12,0,4,3);
     if(fatigue){int count=Math.min(80,val(c,"fatigueScaled"));for(int i=0;i<count/4;i++)rect(x+4*i,y+6,16,0,4,3);if(count%4>0)rect(x+count/4*4,y+6,16,0,count%4,3);}
     if(flag(c,"dying"))rect(w/2-8,y+1,32,0,8,8);
    }else{
     int ix=w/2-8;
     if(hunger)rect(ix,y+8,val(c,"hungerState")*8,8,8,8);
     if(thirst)rect(ix+8,y+8,val(c,"thirstState")*8,16,8,8);
     if(fatigue)rect(ix+8,y,val(c,"fatigueState")*8,24,8,8);
     if(flag(c,"dying"))rect(ix,y,32,0,8,8);
    }
   }finally{GLRenderer.popFrame();}
  }catch(Exception|LinkageError failure){if(!warned){warned=true;Logger.warn("[xie] native HUD "+failure);}}
 }
}
