package com.legacybridge.bridge;




public final class LegacyStationAchievementStats {
 private LegacyStationAchievementStats(){}


 public static void registerNative(Object result,Object stat,int reservedRaw,int actualRaw){
  if(result!=stat||reservedRaw<0||reservedRaw!=actualRaw)throw new IllegalStateException("Original Station stat registration identity mismatch: requested holder="+reservedRaw+" actual="+actualRaw);
  if(stat instanceof net.minecraft.src.Achievement achievement){achievement.ll$stationRegisterNativeStat();return;}
  if(stat instanceof net.minecraft.src.StatBasic basic){basic.ll$stationRegisterNativeStat();return;}
  throw new IllegalArgumentException("Unreviewed source stat native registration identity");
 }
 public static int requestedRawId(Object stat){
  if(stat instanceof net.minecraft.src.Achievement achievement)return achievement.ll$stationRequestedRawId();
  if(stat instanceof net.minecraft.src.StatBasic basic)return basic.ll$stationRequestedRawId();
  throw new IllegalArgumentException("Unreviewed source stat constructor identity "+(stat==null?"null":stat.getClass().getName()));
 }
}
