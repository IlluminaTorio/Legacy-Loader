package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputDevice;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.Gui;
import java.util.*;
                                                                                              
public final class LegacyYatCClient {
 private static Object owner;
 private static final Map<String,KeyBinding> KEYS=new HashMap<>();
 public static void register(Object original){
  if(original==null||owner==original)return;owner=original;KEYS.clear();
  Set<Integer> used=new HashSet<>();for(KeyBinding b:GameSettings.getAllKeys())if(b.getInputDevice()==InputDevice.keyboard)used.add(b.getKeyCode());
  register(original,"KeyHandler","key.yatc.explode","Creeper: Explode",47,used);
  register(original,"KeyHandler1","key.yatc.vision","Creeper: Vision",45,used);
  register(original,"KeyHandlerBackpack","key.yatc.backpack","Creeper: Backpack",48,used);
  LegacyContentRegistry.putTranslation("container.yatc.backpack","Backpack");LegacyContentRegistry.applyTranslationsPublic();
 }
 private static void register(Object original,String field,String id,String name,int fallback,Set<Integer> used){
  try{Object o=original.getClass().getField(field).get(original);if(!(o instanceof net.minecraft.src.KeyBinding legacy))return;
   KeyBinding key=GameSettings.getKeyBinding(id);
   if(key==null){int code=legacy.keyCode;
    if(code<=0||used.contains(code)){code=fallback;if(used.contains(code)&&!field.equals("KeyHandlerBackpack"))for(int candidate:new int[]{47,45,21,34,35,36,37,49,50,64,65})if(!used.contains(candidate)){code=candidate;break;}}
    key=GameSettings.register(new KeyBinding(id).setDefault(InputDevice.keyboard,code));
   }
   KEYS.put(field,key);if(key.getInputDevice()==InputDevice.keyboard){legacy.keyCode=key.getKeyCode();used.add(legacy.keyCode);}
   LegacyContentRegistry.putTranslation(id,name);LegacyContentRegistry.putTranslation(id+".name",name);
  }catch(ReflectiveOperationException e){Logger.warn("[YAtC] native key "+field+" "+e);}
 }
 public static boolean down(Object original,String field){
  register(original);KeyBinding b=KEYS.get(field);if(b==null)return false;
  try{Object o=original.getClass().getField(field).get(original);if(o instanceof net.minecraft.src.KeyBinding k)k.keyCode=b.getInputDevice()==InputDevice.keyboard?b.getKeyCode():0;}catch(ReflectiveOperationException ignored){}
  return b.isPressed();
 }
 public static boolean gameplay(){var m=Minecraft.getMinecraft();return m!=null&&m.currentScreen==null;}
 public static boolean thirdPerson(){return GameSettings.THIRD_PERSON_VIEW.value!=0;}
 public static void hud(Minecraft m){
  if(m.thePlayer==null||!LegacyYatCCompat.active(m.thePlayer)||!LegacyYatCCompat.vision()||m.currentScreen!=null)return;
  int w=m.resolution.getScaledWidthScreenCoords(),y=m.resolution.getScaledHeightScreenCoords()-100,left=w/2-80,end=left+Math.max(0,160-LegacyYatCCompat.timer());
  Gui gui=new Gui();gui.drawStringCenteredShadow(m.font,"Creeper Vision",w/2,y,0xffffff);
  gui.drawGradientRect(left-1,y+10,left+161,y+16,0xaa000000,0xaa000000);
  if(end>left)gui.drawGradientRect(left,y+11,end,y+15,0xff05edff,0xff05edff);
 }
}
