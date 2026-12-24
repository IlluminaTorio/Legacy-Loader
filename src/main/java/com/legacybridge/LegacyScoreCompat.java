package com.legacybridge;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import java.lang.reflect.Method;

                                                                      
                                                                      
public final class LegacyScoreCompat {
 private static Object mod;
 private static Method scoreFor;
 private static boolean scanned;
 private static void resolve(){
  scanned=true;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_score"))try{
   String sha=LegacyArchiveCache.fingerprint(c.jar.toPath());
   if(!sha.equals("1986f5559825e33551812e5a4bace8f1c2d27f316af9fb77cc8314694b22f783")&&!sha.equals("3ea14582ebca00e79407237bed2a32ecabb5242f6fd4db88f16d87a4fe60cf78")&&!sha.equals("0ed9ac9dee7a784bbab5b547114b7bbead0a07e144bf3e9b8ae6e0778db5dc85"))continue;
   Class<?> f=Class.forName("ScoreFile",true,m.getClass().getClassLoader());
   scoreFor=f.getMethod("getScoreFromName",String.class);mod=m;return;
  }catch(Exception e){Logger.warn("[Score] original config bridge "+e);}
 }
 public static Object original(){if(!scanned)resolve();return mod;}
 public static void award(Player p,Entity entity,int defaultScore){
  if(!(entity instanceof Mob)||entity instanceof Player||p.world==null||p.world.isClientSide)return;
  if(!scanned)resolve();if(mod==null||scoreFor==null)return;
  String name=entity.getClass().getSimpleName();
  if(name.startsWith("Mob"))name=name.substring(3);
  if(name.equals("ZombiePigman")||name.equals("Pigman"))name="PigZombie";
  if(name.equals("SpiderCave"))name="Spider";
  try{
   int value=((Number)scoreFor.invoke(null,name)).intValue();
   p.score+=value-defaultScore;
   if(value!=0){
    var cl=mod.getClass();cl.getField("popScore").setInt(null,value);cl.getField("pstart").setLong(null,System.currentTimeMillis());cl.getField("popup").setBoolean(null,true);
   }
  }catch(Exception e){Logger.warn("[Score] original source death callback "+e);}
 }
}
