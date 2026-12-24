package com.legacybridge.bridge;

import com.legacybridge.Logger;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.LightIndexHelper;
import java.lang.reflect.*;
import java.util.*;

                                                                         
                                                                         
                                                                               
public final class LegacyDynamicLightCompat {
 private static volatile Snapshot snapshot=new Snapshot(null,List.of());
 private static volatile Snapshot helmetSnapshot=new Snapshot(null,List.of());
 private static volatile boolean installed;
 private static final long[] frames=new long[60];
 private static int frameIndex,frameCount;private static long lastFrame;
 private static long total;
 private static boolean warned;
 private record Light(int x,int y,int z,int brightness,int range,float[] cache){
  float at(TilePosc p){int dx=p.x()-x+brightness,dy=p.y()-y+brightness,dz=p.z()-z+brightness;
    if(dx<0||dy<0||dz<0||dx>=range||dy>=range||dz>=range)return 0;
    int index=dx*range*range+dy*range+dz;return index>=cache.length?0:cache[index];}
  boolean same(Light b){return x==b.x&&y==b.y&&z==b.z&&brightness==b.brightness&&range==b.range&&Arrays.equals(cache,b.cache);}
 }
 private record Snapshot(World world,List<Light> lights){}
 private LegacyDynamicLightCompat(){}
 public static void frame(){
  if(!installed)return;
  long now=System.nanoTime();
  if(lastFrame!=0){long dt=now-lastFrame;total-=frames[frameIndex];frames[frameIndex]=dt;total+=dt;frameIndex=(frameIndex+1)%frames.length;if(frameCount<frames.length)frameCount++;}
  lastFrame=now;
 }
                                                                                 
 public static long frameAverage(){return frameCount<60?23333333L:total/frameCount;}
 private static Object field(Object o,Class<?> c,String name)throws ReflectiveOperationException{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}
                                                                         
 public static void publish(World world,Object mod){
  installed=true;
  Snapshot old=snapshot;
  try {
   Class<?> a=Class.forName("PlayerTorchArray",false,mod.getClass().getClassLoader());
   List<Light> lights=new ArrayList<>();
   if(world!=null&&!((Boolean)field(null,a,"disableAllLights"))){
    Object[] arr=((List<?>)field(null,a,"torchArray")).toArray();
    for(Object torch:arr){
     if(torch==null)continue;Class<?> c=torch.getClass();
     if(!Boolean.TRUE.equals(c.getMethod("isTorchActive").invoke(torch)))continue;
     int x=(Integer)field(torch,c,"iX"),y=(Integer)field(torch,c,"iY"),z=(Integer)field(torch,c,"iZ");
     int b=(Integer)field(torch,c,"torchBrightness"),r=(Integer)field(torch,c,"range");
     float[] cache=(float[])field(torch,c,"cache");
     if(b<=0||b>15||r<1||r>31||cache==null)continue;
     lights.add(new Light(x,y,z,b,r,cache.clone()));
    }
   }
   boolean equal=old.world==world&&old.lights.size()==lights.size();
   if(equal)for(int i=0;i<lights.size();i++)if(!old.lights.get(i).same(lights.get(i))){equal=false;break;}
   if(equal)return;
   snapshot=new Snapshot(world,List.copyOf(lights));
   if(old.world==world&&world!=null)for(Light t:old.lights)dirty(world,t);
   if(world!=null)for(Light t:lights)dirty(world,t);
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){if(!warned){warned=true;Logger.warn("[dynamiclights] original torch snapshot failed: "+e);}}
 }
                                                                                
 public static void publishMinerHelmet(World world,Object mod){
  Snapshot old=helmetSnapshot;
  try{
   Class<?> c=Class.forName("PlayerTorch",false,mod.getClass().getClassLoader());List<Light> lights=new ArrayList<>();
   if(world!=null&&Boolean.TRUE.equals(c.getMethod("isTorchActive").invoke(null))){
    int x=(Integer)field(null,c,"iX"),y=(Integer)field(null,c,"iY"),z=(Integer)field(null,c,"iZ");
    int b=(Integer)field(null,c,"torchBrightness"),r=(Integer)field(null,c,"range");float[] cache=(float[])field(null,c,"cache");
    if(b>0&&b<=15&&r==b*2+1&&cache!=null&&cache.length==r*r*r)lights.add(new Light(x,y,z,b,r,cache.clone()));
   }
   boolean same=old.world==world&&old.lights.size()==lights.size()&&(lights.isEmpty()||old.lights.get(0).same(lights.get(0)));
   if(same)return;helmetSnapshot=new Snapshot(world,List.copyOf(lights));
   if(old.world==world&&world!=null)for(Light t:old.lights)dirty(world,t);
   if(world!=null)for(Light t:lights)dirty(world,t);
  }catch(ReflectiveOperationException|RuntimeException|LinkageError e){if(!warned){warned=true;Logger.warn("[MinerHelmet] original source light snapshot failed: "+e);}}
 }
 private static void dirty(World w,Light t){
  int b=t.brightness+1;
  w.markBlocksDirty(new TilePos(t.x-b,Math.max(0,t.y-b),t.z-b),new TilePos(t.x+b,t.y+b,t.z+b));
 }
 public static float sourceLight(World world,TilePosc p){
  Snapshot s=snapshot,h=helmetSnapshot;float v=0;
  if(s.world==world)for(Light t:s.lights)v=Math.max(v,t.at(p));if(h.world==world)for(Light t:h.lights)v=Math.max(v,t.at(p));return Math.min(15,Math.max(0,v));
 }
 public static byte applyIndex(World world,TilePosc p,byte normal){
  float value=sourceLight(world,p);int level=Math.min(15,(int)Math.ceil(value));
  return level>LightIndexHelper.blockLightFromIndex(normal)?LightIndexHelper.setBlockLight(normal,level):normal;
 }
 public static float applyBrightness(World world,TilePosc p,float normal){
  float value=sourceLight(world,p);if(value<=0)return normal;
  float[] ramp=world.getWorldType().getBrightnessRamp();int lo=(int)Math.floor(value),hi=(int)Math.ceil(value);
  return Math.max(normal,ramp[lo]+(ramp[hi]-ramp[lo])*(value-lo));
 }
}
