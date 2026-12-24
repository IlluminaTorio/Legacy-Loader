package com.legacybridge.client;
import com.legacybridge.*;
import com.legacybridge.bridge.LegacyEntityBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.gui.hud.component.HudComponentHotbar;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.core.util.helper.LightIndexHelper;
import net.minecraft.core.entity.player.Player;

                                                                           
                                                                          
public final class LegacyE22AmmoHud {
 private LegacyE22AmmoHud(){}
 public static volatile int[] lastLayout;
 private static void rect(String path,int x,int y,int u,int v,int w,int h){
  var texture=LegacyEntityBridge.resolveModTexture(path);if(texture==null)return;texture.bind();
  var t=GLRenderer.getTessellator();t.startDrawingQuads();
  t.addVertexWithUV(x,y+h,-90,u/256d,(v+h)/256d);
  t.addVertexWithUV(x+w,y+h,-90,(u+w)/256d,(v+h)/256d);
  t.addVertexWithUV(x+w,y,-90,(u+w)/256d,v/256d);
  t.addVertexWithUV(x,y,-90,u/256d,v/256d);t.draw();
 }
 public static void render(HudComponentHotbar bar,int width,int height,float pt){
  if(!LegacyE22Compat.active())return;Minecraft mc=Minecraft.getMinecraft();if(mc==null||mc.thePlayer==null)return;
  Player p=mc.thePlayer;var owner=BridgeRuntime.ownerOfClass("mod_ExpandInv");if(owner==null)return;
  if(!forge.MinecraftForge.hasHudHandlers())return;
  int bx=bar.getLayout().getComponentX(bar,width),by=bar.getLayout().getComponentY(bar,height);
  boolean vertical=GameSettings.VERTICAL_HOT_BAR.value;
  int x=vertical?bx:bx+188,y=vertical?by+188:by;
  if(!vertical&&x+21>width)x=bx-22;
                                                                  
                                                                      
                                                                      
                                                            
  if(vertical&&y+22>height){y=by+165;x=bx+23;if(x+21>width)x=bx-22;}
  lastLayout=new int[]{bx,by,x,y,bar.getTrueXSize(),bar.getTrueYSize(),width,height};
  int oldColor=GLRenderer.getColor();boolean depth=GLRenderer.isStateEnabled(State.DEPTH_TEST),blend=GLRenderer.isStateEnabled(State.BLEND);boolean oldMask=GLRenderer.getDepthMask();
  GLRenderer.pushFrame();BridgeRuntime.pushOwner(owner);
  try{
   GLRenderer.setColor4f(1,1,1,1);GLRenderer.disableState(State.DEPTH_TEST);GLRenderer.setDepthMask(false);GLRenderer.enableState(State.BLEND);
   rect("/2BY2PACK/gui/ammo.png",x,y,0,0,21,22);
   var inv=net.minecraft.src.InventoryPlayer.viewOf(p);var st=inv.specialInventory[3];
   if(st!=null&&st.toCore()!=null){
    var core=st.toCore();var model=ItemModelDispatcher.getInstance().getDispatch(core.getItem());var t=GLRenderer.getTessellator();
    GLRenderer.enableState(State.DEPTH_TEST);GLRenderer.setDepthMask(true);Lighting.enableInventoryLight();
    try{model.renderGui(t,p,core,x+2,y+3,LightIndexHelper.lightIndex2i(15,15),pt);model.renderItemOverlayIntoGUI(t,mc.font,mc.textureManager,core,x+2,y+3,null,1f);}
    finally{Lighting.disable();GLRenderer.disableState(State.DEPTH_TEST);GLRenderer.setDepthMask(false);}
   }
   var shield=inv.specialInventory[2];
   if(shield!=null&&shield.getItem()!=null){var c=Class.forName("E22_ItemShield",false,LegacyClassLoader.sharedOrNull());
    if(Boolean.TRUE.equals(c.getMethod("IsShieldEnabled",Player.class).invoke(null,p))){double wear=(double)c.getMethod("getShieldUses",Player.class).invoke(null,p);if(wear>0)rect("/2BY2PACK/gui/icons.png",x+6,y-10,wear>.66?70:wear>.33?61:52,9,9,9);}
   }
  }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){if(lastError==null){lastError=failure.toString();Logger.warn("[E22 hud] "+lastError);}}
  finally{BridgeRuntime.popOwner();if(depth)GLRenderer.enableState(State.DEPTH_TEST);else GLRenderer.disableState(State.DEPTH_TEST);if(blend)GLRenderer.enableState(State.BLEND);else GLRenderer.disableState(State.BLEND);GLRenderer.setDepthMask(oldMask);GLRenderer.setColor1i(oldColor);GLRenderer.popFrame();}
 }
 private static volatile String lastError;
}
