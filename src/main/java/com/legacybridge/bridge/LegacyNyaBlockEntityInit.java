package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.Logger;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.ChunkTilePosc;
import net.minecraft.core.world.pos.TilePos;
import java.lang.reflect.*;
import java.util.*;
import java.nio.file.Files;
import java.security.MessageDigest;
import net.minecraft.src.Block;





public final class LegacyNyaBlockEntityInit{
 private static final String IFACE="net.danygames2014.nyalib.block.BlockEntityInit", STATE="net.modificationstation.stationapi.api.block.BlockState";
 private static final String SOURCE_SHA="bd5af47758439df669ed6011c731ba4bdbf978a166bf3446b65782fbb5a69a54";
 private record Hook(Method init){}
 private static final ClassValue<Hook> hooks=new ClassValue<>(){
  @Override protected Hook computeValue(Class<?> type){
   if(!(type.getClassLoader() instanceof LegacyClassLoader source))return new Hook(null);
   try{
    Class<?> api=Class.forName(IFACE,false,source);
    if(api.getClassLoader()!=source||!api.isInterface()||!api.isAssignableFrom(type))return new Hook(null);
    var owner=BridgeRuntime.ownerOfClass(IFACE);if(owner==null||!owner.id.equals("nyalib-block")||owner.classLoader!=source||owner.jar==null||owner.jar.length()!=33737)return new Hook(null);
    byte[] bytes=Files.readAllBytes(owner.jar.toPath());if(bytes.length!=33737||!SOURCE_SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))))return new Hook(null);
    Class<?> state=Class.forName(STATE,false,source);if(state.getClassLoader()!=source)return new Hook(null);
    Method init=api.getMethod("init",state);if(init.getReturnType()!=void.class)return new Hook(null);
    return new Hook(init);
   }catch(ReflectiveOperationException|java.io.IOException|java.security.GeneralSecurityException|LinkageError failure){return new Hook(null);}
  }
 };
 private static final ThreadLocal<Set<TileEntity>> inflight=ThreadLocal.withInitial(()->Collections.newSetFromMap(new IdentityHashMap<>()));
 private static final ClassValue<java.util.concurrent.atomic.AtomicBoolean> logged=new ClassValue<>(){@Override protected java.util.concurrent.atomic.AtomicBoolean computeValue(Class<?> c){return new java.util.concurrent.atomic.AtomicBoolean();}};
 private LegacyNyaBlockEntityInit(){}
 public static void inserted(Chunk chunk,ChunkTilePosc local,TileEntity tile){
  if(chunk==null||local==null||tile==null||tile.worldObj!=chunk.world)return;
  Hook hook=hooks.get(tile.getClass());if(hook.init==null)return;
  var active=inflight.get();if(!active.add(tile))return;
  var sourceOwner=BridgeRuntime.ownerOfClass(tile.getClass().getName());if(sourceOwner!=null)BridgeRuntime.pushOwner(sourceOwner);
  try{
   var physical=chunk.getBlock(local);if(physical==null)return;
   var pos=new TilePos(chunk.pos,local);
   if(!tile.tilePos.equals(pos))throw new IllegalStateException("Native tile coordinates changed before original NyaLib init");
   Object shim=physical.getLogic();if(!(shim instanceof Block))shim=LegacyContentRegistry.shimOf(physical);
   Object state=shim instanceof Block named&&LegacyStationContent.namedBlock(named)&&LegacyStationState.wideBlock(named)?
      LegacyStationState.stateAtOrdinal(named,LegacyWideStationState.ordinalInChunk(chunk,local,physical)):
      LegacyStationNativeStates.state(chunk.world,pos,physical,chunk.getBlockData(local));
   if(state==null||!hook.init.getParameterTypes()[0].isInstance(state))throw new IllegalStateException("Original physical Station block state unavailable");
   hook.init.invoke(tile,state);
  }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
   Throwable cause=failure instanceof InvocationTargetException&&failure.getCause()!=null?failure.getCause():failure;
   if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;
   if(logged.get(tile.getClass()).compareAndSet(false,true))Logger.error("[stationapi] Original NyaLib tile init failed: "+tile.getClass().getName(),cause);
  }finally{if(sourceOwner!=null)BridgeRuntime.popOwner();active.remove(tile);if(active.isEmpty())inflight.remove();}
 }
}
