package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
public final class LegacySubmarineClient {
 private static KeyBinding key;
 public static boolean tick(Object original){
  if(!LegacySubmarineCompat.active())return true;
  try{
   if(key==null){
    key=GameSettings.getKeyBinding("key.divinghelm.dive");
    if(key==null){int defaultCode=46;                                        
     java.util.Set<Integer> used=new java.util.HashSet<>();for(KeyBinding k:GameSettings.getAllKeys())if(k.getInputDevice()==InputDevice.keyboard)used.add(k.getKeyCode());
     if(used.contains(defaultCode))for(int candidate:new int[]{47,45,21,34,35,36,37,49,50,64,65})if(!used.contains(candidate)){defaultCode=candidate;break;}
     key=GameSettings.register(new KeyBinding("key.divinghelm.dive").setDefault(InputDevice.keyboard,defaultCode));
    }
    LegacyContentRegistry.putTranslation("key.divinghelm.dive","Submarine: Dive");LegacyContentRegistry.putTranslation("key.divinghelm.dive.name","Submarine: Dive");LegacyContentRegistry.applyTranslationsPublic();
   }
   var m=Minecraft.getMinecraft();boolean diving=m!=null&&m.thePlayer!=null&&m.currentScreen==null&&m.thePlayer.vehicle!=null&&m.thePlayer.vehicle.getClass().getName().equals("EntitySubmarine")&&key.isPressed();original.getClass().getField("diving").setBoolean(null,diving);
  }catch(ReflectiveOperationException|RuntimeException e){Logger.warn("[Submarine] native input "+e);}
  return true;
 }
}
