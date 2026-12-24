package com.legacybridge.client;
import com.legacybridge.Logger;
import com.legacybridge.gl.LegacyGL11;
import net.minecraft.client.render.item.model.ItemModelDispatcher;
import net.minecraft.client.render.renderer.*;
import net.minecraft.core.entity.Mob;
                                                                                     
public final class LegacyVillagerClient{
 private static boolean warned;
 private static long heldDraws;
 public static long heldDraws(){return heldDraws;}
 public static boolean matches(Object entity){return entity!=null&&entity.getClass().getName().equals("EntityVillager");}
 public static void held(Mob mob,net.minecraft.src.ItemStack legacy){if(legacy!=null)heldCore(mob,legacy.toCore());}
 public static void heldCore(Mob mob,net.minecraft.core.item.ItemStack stack){
  if(!matches(mob))return;
  renderOriginalHeld(mob,stack);
 }
                                                                               
 public static void renderOriginalHeld(Mob mob,net.minecraft.core.item.ItemStack stack){
  if(mob==null||stack==null||stack.getItem()==null)return;
  try{
   var model=ItemModelDispatcher.getInstance().getDispatch(stack.getItem());var t=LegacyGL11.activeEntityTess;
   if(model==null||t==null)return;
   GLRenderer.pushFrame();try{
    GLRenderer.setShader(Shaders.ITEM);GLRenderer.enableState(State.BLEND);GLRenderer.disableState(State.CULL_FACE);
    GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA,BlendFactor.ONE_MINUS_SRC_ALPHA);GLRenderer.setColor4f(1,1,1,1);
                                                                         
                                                                               
    model.render(t,mob,stack,matches(mob)?"legacybridge_villager_hand":"legacybridge_original_hand",true,1,mob.getLightIndex(0),0,false);heldDraws++;
   }finally{GLRenderer.popFrame();}
  }catch(Exception|LinkageError failure){if(!warned){warned=true;Logger.warn("[entity] original held-item render "+failure);}}
 }
}
