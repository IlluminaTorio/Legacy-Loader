package com.legacybridge.client;
import com.legacybridge.LegacyScoreCompat;
import net.minecraft.client.Minecraft;

                                                                                
public final class LegacyScoreHud {
 private static boolean warned;
 private static java.lang.reflect.Field enabled,fr,popup,popValue;
 private static java.lang.reflect.Method draw,pop,key;
 public static void render(Minecraft m){
  if(m==null||m.thePlayer==null||m.currentScreen!=null||m.isMultiplayerWorld())return;
  Object original=LegacyScoreCompat.original();if(original==null)return;
  try{
   Class<?> c=original.getClass();
   if(draw==null){
    enabled=c.getDeclaredField("scoreEnabled");enabled.setAccessible(true);
    fr=c.getDeclaredField("fr");fr.setAccessible(true);
    popup=c.getField("popup");popValue=c.getField("popScore");
    draw=c.getMethod("drawScore",Minecraft.class);pop=c.getMethod("drawPopScore",int.class);key=c.getMethod("handleKey");
   }
   if(fr.get(null)==null)fr.set(null,m.font);
   key.invoke(original);
   if(enabled.getBoolean(original)){
    draw.invoke(original,m);
    if(popup.getBoolean(null))pop.invoke(original,popValue.getInt(null));
   }
  }catch(Exception|LinkageError e){if(!warned){warned=true;com.legacybridge.Logger.warn("[Score] native HUD "+e);}}
 }
}
