package com.legacybridge;

import java.io.File;
import java.util.Map;
import java.util.zip.ZipFile;
import java.security.MessageDigest;
import java.util.HexFormat;




public final class LegacyPeacefulPackCompat {
 private static final String HASH="6384cd577ad740c58957fcfd1f61cf23822dd37671b38c8c3748c2d96ee968a6";
 private static final String ROOT="peacefulpack 1.7.3/PeacefulPack/";
 private static final String API="peacefulpack 1.7.3/ScotToolsv10.1/add-to-minecraft-jar/";
 private static final Map<String,String> CLASSES=Map.of("ScotTools.class","ede48f81a4a344f9cdc84ba1fdbcad8f7c587cec818adb6a6a11441cd8d04c9c","CanHarvest.class","aa4756f3b40fadbd8585d6eb6a40ee97a45ea1d04e0c398fb47ca98a0a206494");
 public static boolean verified(File jar,ZipFile zip,String root){
  if(!ROOT.equals(root)||jar.length()!=58392)return false;
  try{
   if(!HASH.equals(LegacyArchiveCache.fingerprint(jar.toPath())))return false;
   for(var e:CLASSES.entrySet()){var ent=zip.getEntry(API+e.getKey());if(ent==null||zip.getEntry(ROOT+e.getKey())!=null)return false;try(var in=zip.getInputStream(ent)){if(!e.getValue().equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()))))return false;}}
   return true;
  }catch(Exception e){return false;}
 }
 private static volatile net.minecraft.src.Block flax;
 public static boolean ownsFlax(net.minecraft.src.Block shim){
  if(shim==null||!"FlaxFlower".equals(shim.getClass().getName())||!(shim.getClass().getClassLoader() instanceof LegacyClassLoader))return false;
  if(shim==flax)return true;
  try{
   var owner=BridgeRuntime.owner(shim.getClass().getClassLoader());
   if(owner==null||!owner.active()||!"peacefulpack".equals(owner.id)||owner.jar==null)return false;
   try(var zip=LegacyArchiveLayout.open(owner.jar)){
    if(!verified(owner.jar,zip,owner.classRoot))return false;
    var cls=zip.getEntry(ROOT+"FlaxFlower.class");if(cls==null)return false;
    try(var in=zip.getInputStream(cls)){if(!"7f793cdad8582a02bd0026adc77ef6b46ee0cae3d89d542fc400d78c769ad318".equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(in.readAllBytes()))))return false;}
   }
   var row=LegacyContentRegistry.blockOf(shim);
   if(row==null||!row.registered||!owner.id.equals(row.modId)||row.shimBlock!=shim||Class.forName("mod_PeacefulPack",false,owner.classLoader).getField("FlaxFlower").get(null)!=shim)return false;
   flax=shim;return true;
  }catch(Exception|LinkageError failure){return false;}
 }
 public static String outputName(String name){if(name.startsWith(API)&&CLASSES.containsKey(name.substring(API.length())))return ROOT+name.substring(API.length());return null;}
}
