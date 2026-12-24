package com.legacybridge.client;
import com.legacybridge.LegacyPainState;
import net.minecraft.client.Minecraft;
                                                                                 
public final class LegacyPainHud{
 private static int countdown=5,alpha=0,increase=1;
 public static void render(Minecraft mc){
  if(!LegacyPainState.active()||mc.thePlayer==null||mc.thePlayer.getHealth()<=0)return;
  if(!(mc.thePlayer instanceof LegacyPainState.MobAccess hurt)||!(mc.thePlayer instanceof LegacyPainState.PlayerAccess player))return;
  double pain=hurt.lb$pain();
  if(--countdown<=0){countdown=Math.max(1,5+(int)Math.round((20-pain)/4));alpha+=increase;if(Math.abs(alpha)==2)increase=-increase;}
  if(mc.thePlayer.getHealth()<=4&&pain<7&&!player.lb$adrenalineRush())pain=7;
  double a=pain<=5?0:(pain+alpha)/40;if(hurt.lb$hitTime()>0)a+=.11;
  int w=mc.resolution.getScaledWidthScreenCoords(),h=mc.resolution.getScaledHeightScreenCoords();
  if(a>0)gradient(mc,w,h,0xff0000,a);
  if(player.lb$adrenalineRush())gradient(mc,w,h,0xffff00,player.lb$adrenaline()<=10?player.lb$adrenaline()/125:.08);
 }
 private static void gradient(Minecraft mc,int w,int h,int rgb,double alpha){
  int argb=((int)Math.round(255*Math.max(0,Math.min(1,alpha)))<<24)|rgb;
  var gui=new net.minecraft.client.gui.Gui();
  gui.drawGradientRect(0,0,w,h,argb,0);gui.drawGradientRect(0,0,w,h,0,argb);
 }
}
