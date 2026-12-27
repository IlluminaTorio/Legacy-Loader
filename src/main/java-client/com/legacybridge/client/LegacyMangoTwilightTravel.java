package com.legacybridge.client;
import com.legacybridge.LegacyMangoTwilightDimension;
import net.minecraft.client.Minecraft;
public final class LegacyMangoTwilightTravel{
 public static void use(Minecraft m,int target){
  if(!LegacyMangoTwilightDimension.active()||m==null||m.currentWorld==null||m.thePlayer==null||m.isMultiplayerWorld()||!m.thePlayer.isAlive()||(target!=0&&target!=7)||m.thePlayer.dimension==target)return;
  m.usePortal(target,null);
 }
}
