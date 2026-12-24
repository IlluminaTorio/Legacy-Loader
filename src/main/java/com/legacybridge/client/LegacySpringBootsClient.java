package com.legacybridge.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.entity.player.Player;
import com.legacybridge.LegacySpringBootsCompat;

public final class LegacySpringBootsClient {
 private static java.lang.reflect.Method jump;
 private static boolean warned;
 public static boolean tick(Minecraft m){
  var p=m.thePlayer;if(p==null||p.input==null)return true;int boots=LegacySpringBootsCompat.boots(p);if(boots==0)return true;
  try{
   if(jump==null){jump=Player.class.getDeclaredMethod("jump");jump.setAccessible(true);}
   if(boots==317&&p.horizontalCollision&&p.input.moveForward>0&&p.onGround)jump.invoke(p);
   if(boots==313){
    if(p.input.jump&&p.yd>0&&p.y<127.0)jump.invoke(p);
    p.fallDistance=0;if(!p.onGround)p.walkDist=p.walkDistO;
   }
  }catch(Exception e){if(!warned){warned=true;com.legacybridge.Logger.warn("[SpringBoots] source jump adapter "+e);}}
  return true;
 }
}
