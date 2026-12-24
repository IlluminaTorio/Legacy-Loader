package com.legacybridge;
import java.io.File;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
                                                                     
                                                                       
                                                                        
public final class LegacyPremiumWoodCompat {
 private static final Set<String> LEAVES=Set.of("BlockMoreLeaves","BlockMoreLeaves2","BlockLeavesApple");
 private static final Set<String> DOORS=Set.of("BlockDoorBirch","BlockDoorSpruce","BlockDoorMagic","BlockDoorMaple","BlockDoorSilver","BlockDoorPurple","BlockDoorTiger","BlockDoorWillow");
 private static final ConcurrentHashMap<File,Boolean> verified=new ConcurrentHashMap<>();
 public static boolean original(){
  var owner=BridgeRuntime.ownerOfClass("mod_BetterWood");
  return owner!=null&&owner.jar!=null&&"betterwood".equals(owner.id)&&verified.computeIfAbsent(owner.jar,f->{
   try{return "853f34868d3024055c41880cee695ae9703264747fd3b3ccbae0e7bf8792de64".equals(LegacyArchiveCache.fingerprint(f.toPath()));}
   catch(Exception e){return false;}
  });
 }
 public static boolean leaves(String id,Object shim){return "betterwood".equals(id)&&shim!=null&&LEAVES.contains(shim.getClass().getName())&&original();}
 public static boolean planks(String id,Object shim){return "betterwood".equals(id)&&shim!=null&&"BlockPurplePlanks".equals(shim.getClass().getName())&&original();}
 public static boolean privateArt(String id,Object shim){return leaves(id,shim)||planks(id,shim)||"betterwood".equals(id)&&shim!=null&&DOORS.contains(shim.getClass().getName())&&original();}
}
