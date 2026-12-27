package com.legacybridge;

import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.projectile.ProjectileArrow;




public final class LegacyArrowRecoveryCompat {
 private static volatile boolean enabled;
 private LegacyArrowRecoveryCompat(){}
 public static boolean activate(LegacyModContainer c){
  if(c==null||!"jarmod".equals(c.kind)||c.jar==null)return false;
  try{
   if(Files.size(c.jar.toPath())!=5047||!"4741c893135c8d53034f65b40233f94f9a824d065e5d416f01ab152d365a6f77".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(c.jar.toPath())))))return false;
   if(c.displayName==null)c.displayName="Arrow Recovery v1";
   if(c.version==null||"?".equals(c.version))c.version="1";
   if(c.description==null)c.description="Allows some arrows fired by skeletons to be picked up.";
   enabled=true;Logger.info("[ArrowRecovery] exact original skeleton base edit activated (0.33 per native projectile)");return true;
  }catch(Exception e){Logger.warn("[ArrowRecovery] exact archive activation failed: "+e);return false;}
 }
 public static Entity onSkeletonFire(Entity entity){
  if(enabled&&entity instanceof ProjectileArrow arrow&&Math.random()<0.33d)arrow.setDoesArrowBelongToPlayer(true);
  return entity;
 }
}
