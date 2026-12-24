package com.legacybridge.client;
import net.minecraft.core.world.World;
                                                                          
                                                                               
public final class LegacyLightnikRender {
 private static volatile float amount;private static volatile boolean enabled;
 private LegacyLightnikRender(){}
 public static void publish(float setting,boolean active){amount=Math.max(-1f,Math.min(1.1f,setting));enabled=active;}
 public static boolean active(){return enabled&&amount!=0;}
 public static void adjust(World world,int[] rgb){if(world==null||!active()||rgb==null||rgb.length!=256)return;float setting=amount;
  for(int i=0;i<256;i++){if(setting>1f){int level=Math.max(i&15,Math.max(0,i/16-world.skyDarken));int val=level<7?51:255;rgb[i]=0xff000000|val<<16|val<<8|val;}
   else{int color=rgb[i],r=channel(color>>16&255,setting),g=channel(color>>8&255,setting),b=channel(color&255,setting);rgb[i]=0xff000000|r<<16|g<<8|b;}}
 }
 private static int channel(int v,float setting){return Math.max(0,Math.min(255,Math.round(setting>=0?v+(255-v)*setting:v+v*setting)));}
}
