package com.legacybridge.client;
import com.legacybridge.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.util.helper.Side;
import java.util.*;

                                                                              
                                                                  
public final class LegacyMultiMineClient{
 private static World world;
 private static Class<?> mod,settings,entry;
 private static List source;
 private static final LinkedHashMap<TilePos,Saved> saved=new LinkedHashMap<>();
 private static boolean failed;
 private record Saved(Block<?> block,int meta,float damage,Object original){}
 private LegacyMultiMineClient(){}
 public static boolean active(Minecraft m){
  if(failed||m==null||m.currentWorld==null||m.thePlayer==null||m.isMultiplayerWorld())return false;
  if(mod==null){
   for(Object o:BridgeRuntime.REGISTERED_MODS)if(o.getClass().getName().equals("mod_MultiMine")){mod=o.getClass();break;}
   if(mod==null)return false;
  }
  if(world!=m.currentWorld)try{
   world=m.currentWorld;saved.clear();source=(List)mod.getField("partiallyMinedBlocksList").get(null);source.clear();
   settings=Class.forName("AS_Settings_MultiMine",true,mod.getClassLoader());entry=Class.forName("AS_BlockWithDamage",true,mod.getClassLoader());settings.getMethod("InitSettings").invoke(null);
  }catch(Exception|LinkageError e){failed=true;Logger.warn("[MultiMine] original config/list unavailable "+e);return false;}
  return source!=null;
 }
 public static void save(Minecraft m,TilePosc pos,float progress){
  if(!active(m)||pos==null||progress<=0||progress>=1||!m.thePlayer.getGamemode().hasBlockBreakingAnimation())return;
  var block=world.getBlockType(pos);if(block==net.minecraft.core.block.Blocks.AIR)return;
  TilePos key=new TilePos(pos.x(),pos.y(),pos.z());
  try{
   remove(m,key);int cap=Math.max(1,settings.getField("maxDamagedBlocks").getInt(null));
   while(saved.size()>=cap)remove(m,saved.keySet().iterator().next());
   var hit=new HitResult.Tile(key,Side.TOP,new org.joml.Vector3d(key.x()+.5,key.y()+.5,key.z()+.5));
   Object original=entry.getConstructor(int.class,int.class,int.class,float.class,Object.class).newInstance(key.x(),key.y(),key.z(),progress,hit);
   saved.put(key,new Saved(block,world.getBlockData(key),progress,original));source.add(original);
  }catch(Exception e){Logger.warn("[MultiMine] save original record failed "+e);}
 }
 public static void remove(Minecraft m,TilePosc pos){
  if(!active(m)||pos==null)return;var old=saved.remove(new TilePos(pos.x(),pos.y(),pos.z()));if(old!=null)source.remove(old.original);
 }
 public static float restore(Minecraft m,TilePosc pos){
  if(!active(m)||pos==null)return 0;TilePos key=new TilePos(pos.x(),pos.y(),pos.z());Saved old=saved.get(key);
  if(old==null)return 0;remove(m,key);
  return world.getBlockType(key)==old.block&&world.getBlockData(key)==old.meta?old.damage:0;
 }
 public static float mineStrength(Minecraft m,float strength){
  if(!active(m)||strength>=1)return strength;
  try{return settings.getField("mineSpeedChanged").getBoolean(null)?strength*settings.getField("mineSpeed").getFloat(null):strength;}catch(Exception e){return strength;}
 }
 public static void render(Minecraft m,float delta){
  if(!active(m)||saved.isEmpty())return;
  var g=m.renderGlobal;float backup=g.destroyProgress;
  try{
   boolean repair=settings.getField("blockSelfRepair").getBoolean(null);float rate=repair?Math.max(0,settings.getField("blockSelfRepairRate").getFloat(null)):0;
   for(var e:new ArrayList<>(saved.entrySet())){
    var pos=e.getKey();var v=e.getValue();
    if(world.getBlockType(pos)!=v.block||world.getBlockData(pos)!=v.meta||v.damage<=0){remove(m,pos);continue;}
    float progress=v.damage-rate;
    if(progress<=0){remove(m,pos);continue;}
    if(rate>0){entry.getMethod("setDamage",float.class).invoke(v.original,progress);saved.put(pos,new Saved(v.block,v.meta,progress,v.original));}
    g.destroyProgress=progress;
    g.drawBlockBreaking(m.activeCamera,new HitResult.Tile(pos,Side.TOP,new org.joml.Vector3d(pos.x()+.5,pos.y()+.5,pos.z()+.5)),delta);
   }
  }catch(Exception e){Logger.warn("[MultiMine] native retained crack render failed "+e);}finally{g.destroyProgress=backup;}
 }
}
