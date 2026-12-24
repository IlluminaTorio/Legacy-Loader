package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.core.enums.HumanArmorShape;

public final class LegacyScubaHud {
 private static TextureBuffered texture;
 private static boolean warned;
 public static void render(Minecraft m){
  if(m.thePlayer==null||m.currentWorld==null||GameSettings.THIRD_PERSON_VIEW.value!=0)return;
  var helmet=m.thePlayer.inventory.armorItemInSlot(HumanArmorShape.HEAD);if(helmet==null)return;
  for(Object mod:BridgeRuntime.REGISTERED_MODS){
   Class<?> c=mod.getClass();if(!c.getName().equals("mod_Az_Scuba"))continue;
   try{
    if(!Boolean.TRUE.equals(c.getMethod("lb$nativeScubaHud").invoke(null)))continue;
    if(c.getField("overlayoff").getBoolean(null)||!c.getField("gotscubaoverlay").getBoolean(mod))return;
    var miner=c.getDeclaredField("MinerScuba");miner.setAccessible(true);
    if(helmet.getItem()!=c.getField("ScubaHat").get(null)&&helmet.getItem()!=miner.get(mod))return;
    if(texture==null){var owner=BridgeRuntime.ownerOfClass(c.getName());if(owner==null)return;var art=BridgeRuntime.textures().loadImageForModStrict(owner.id,"/misc/Az_scubahatblur.png");if(art==null)return;texture=new TextureBuffered(art,true,false,false);}
    int w=m.resolution.getScaledWidthScreenCoords(),h=m.resolution.getScaledHeightScreenCoords();
    GLRenderer.pushFrame();try{GLRenderer.enableState(State.BLEND);GLRenderer.disableState(State.DEPTH_TEST);GLRenderer.setDepthMask(false);GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);GLRenderer.setColor4f(1,1,1,1);texture.bind();var t=GLRenderer.getTessellator();t.startDrawingQuads();
      t.addVertexWithUV(0,h,-90,0,1);t.addVertexWithUV(w,h,-90,1,1);t.addVertexWithUV(w,0,-90,1,0);t.addVertexWithUV(0,0,-90,0,0);t.draw();
    }finally{GLRenderer.popFrame();}
    return;
   }catch(Exception|LinkageError e){if(!warned){warned=true;Logger.warn("[Scuba] native original overlay "+e);}}
  }
 }
}
