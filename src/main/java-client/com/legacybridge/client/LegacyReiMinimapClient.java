package com.legacybridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.world.World;
import net.minecraft.core.entity.player.Player;

                                                                                       
public final class LegacyReiMinimapClient {
 public static boolean multiplayer(Object player) {
  Minecraft mc=Minecraft.getMinecraft();
  return mc!=null&&mc.isMultiplayerWorld();
 }
 public static Object field(Object o,String name){
  if(o==null||name==null)return null;
  if(o instanceof World w&&name.equals("worldInfo"))return w.getLevelData();
  if(o instanceof net.minecraft.core.world.save.LevelData d&&name.equals("levelName"))return d.getWorldName();
  if(o instanceof Player p&&name.equals("dimension")&&p.world!=null)return p.world.dimension.id;
  return null;
 }
 private static Object original;
 private static java.lang.reflect.Method onTick;
 private static boolean warned;
 public static boolean owns(Object mod){
  if(original!=null)return original==mod;
  try{
   Class<?> c=Class.forName("reifnsk.minimap.ReiMinimap",false,mod.getClass().getClassLoader());
   if(!Boolean.TRUE.equals(c.getMethod("lb$nativeReiHud").invoke(null)))return false;
   onTick=mod.getClass().getMethod("OnTickInGame",Minecraft.class);original=mod;return true;
  }catch(Exception|LinkageError ignored){return false;}
 }
 public static void render(Minecraft m){
  if(m.currentWorld==null||m.thePlayer==null)return;
  if(original==null)for(Object mod:com.legacybridge.BridgeRuntime.REGISTERED_MODS)
   if(mod.getClass().getName().equals("mod_ReiMinimap")&&owns(mod))break;
  if(original==null)return;
  try{onTick.invoke(original,m);}
  catch(Exception|LinkageError e){if(!warned){warned=true;com.legacybridge.Logger.warn("[Rei] original HUD frame "+e);}}
 }
}
