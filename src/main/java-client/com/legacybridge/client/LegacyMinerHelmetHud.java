package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.*;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.core.enums.HumanArmorShape;
import net.minecraft.core.item.ItemStack;
import java.util.*;

public final class LegacyMinerHelmetHud {
 private static final Map<Class<?>,TextureBuffered> TEXTURES=new HashMap<>();
 private static final Set<Class<?>> WARNED=new HashSet<>();
 private LegacyMinerHelmetHud(){}
 public static void render(Minecraft mc){
  if(mc.thePlayer==null||mc.currentWorld==null||GameSettings.THIRD_PERSON_VIEW.value!=0)return;
  ItemStack helmet=mc.thePlayer.inventory.armorItemInSlot(HumanArmorShape.HEAD);if(helmet==null)return;
  for(Object mod:BridgeRuntime.REGISTERED_MODS){
   Class<?> c=mod.getClass();String name=c.getName();boolean dynamic=name.equals("mod_MinerHelmet_Dynamic");
   if(!dynamic&&!name.equals("mod_MinerHelmet"))continue;
   try{
    if(!Boolean.TRUE.equals(c.getMethod("lb$nativeMinerHud").invoke(null)))continue;
    if(!c.getField("helmetoverlay").getBoolean(mod))continue;
    if(dynamic?c.getField("overlayoff").getBoolean(null):c.getField("lightoff").getBoolean(null)||!c.getField("EnableOverlay").getBoolean(null))continue;
    boolean matches=false;
    for(String f:new String[]{"MinerLeather","MinerIron","MinerGold","MinerDiamond","MinerChain","CustomHelmet"})if(c.getField(f).get(null)==helmet.getItem()){matches=true;break;}
    if(!matches)continue;
    TextureBuffered tex=TEXTURES.get(c);
    if(tex==null){
      LegacyModContainer owner=BridgeRuntime.ownerOfClass(name);if(owner==null)continue;
      var art=BridgeRuntime.textures().loadImageForModStrict(owner.id,"/misc/MH_lampblur.png");if(art==null)continue;
      tex=new TextureBuffered(art,true,false,false);TEXTURES.put(c,tex);
    }
    int w=mc.resolution.getScaledWidthScreenCoords(),h=mc.resolution.getScaledHeightScreenCoords();
    GLRenderer.pushFrame();try{GLRenderer.enableState(State.BLEND);GLRenderer.disableState(State.DEPTH_TEST);GLRenderer.setDepthMask(false);GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);GLRenderer.setColor4f(1,1,1,1);tex.bind();var t=GLRenderer.getTessellator();t.startDrawingQuads();
      t.addVertexWithUV(0,h,-90,0,1);t.addVertexWithUV(w,h,-90,1,1);t.addVertexWithUV(w,0,-90,1,0);t.addVertexWithUV(0,0,-90,0,0);t.draw();
    }finally{GLRenderer.popFrame();}
    return;
   }catch(Exception|LinkageError e){if(WARNED.add(c))Logger.warn("[MinerHelmet] native HUD failed: "+e);}
  }
 }
}
