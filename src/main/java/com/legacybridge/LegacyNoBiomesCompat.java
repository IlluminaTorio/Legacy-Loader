package com.legacybridge;
import java.lang.reflect.*;import java.util.*;
import net.minecraft.src.*;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.*;
                                                                         
                                                                             
public final class LegacyNoBiomesCompat{
 private static LegacyModContainer owner;
 private static Class<?> original;
 public static void register(){
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_noBiomesX"))try{
   var t=Class.forName("LegacyNoBiomesProvider",true,m.getClass().getClassLoader());original=t;owner=c;
   Logger.info("[NoBiomesX] exact old generator connected to native Beta world type");return;
  }catch(Exception e){Logger.warn("[NoBiomesX] source generator unavailable "+e);}
 }
 public static ChunkGenerator generator(World w){return original==null?null:new Generator(w,new Provider(w));}
 private static final class Provider{
  final World world;final IChunkProvider source;final Random random;final Method shape,surface,cave;final Object caves;
  final int[] ids=new int[256];
  Provider(World w){world=w;Arrays.fill(ids,-1);BridgeRuntime.pushOwner(owner);try{
   source=(IChunkProvider)original.getConstructor(World.class,long.class).newInstance(w,w.getRandomSeed());var f=original.getDeclaredField("j");f.setAccessible(true);random=(Random)f.get(source);
   shape=original.getMethod("a",int.class,int.class,byte[].class,BiomeGenBase[].class,double[].class);surface=original.getMethod("a",int.class,int.class,byte[].class,BiomeGenBase[].class);
   f=original.getDeclaredField("u");f.setAccessible(true);caves=f.get(source);cave=caves.getClass().getMethod("generate",IChunkProvider.class,World.class,int.class,int.class,byte[].class);
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original NoBiomesX terrain ABI",e);}finally{BridgeRuntime.popOwner();}}
  synchronized ChunkGeneratorResult generate(Chunk c){BridgeRuntime.pushOwner(owner);try{
   int x=c.pos.x(),z=c.pos.z();random.setSeed(x*341873128712L+z*132897987541L);
   var data=new byte[32768];var manager=com.legacybridge.bridge.LegacyEngineBridge.getWorldChunkManager(world);var bs=manager.loadBlockGeneratorData(null,x*16,z*16,16,16);
   shape.invoke(source,x,z,data,bs,manager.temperature);surface.invoke(source,x,z,data,bs);cave.invoke(caves,source,world,x,z,data);var out=new ChunkGeneratorResult();
   for(int bx=0;bx<16;bx++)for(int bz=0;bz<16;bz++)for(int y=0;y<128;y++){int old=data[(bx*16+bz)*128+y]&255;if(old==0)continue;int id=ids[old];if(id<0)id=ids[old]=LegacyIdMap.blockBtaForOwner(owner.id,old);if(id==0||Blocks.getBlock(id)==null)throw new IllegalStateException("NoBiomesX unmapped source block "+old);out.setBlock(bx,y,bz,id);}
   return out;
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original NoBiomesX native chunk",e);}finally{BridgeRuntime.popOwner();}}
  synchronized void decorate(Chunk c){BridgeRuntime.pushOwner(owner);try{source.populate(source,c.pos.x(),c.pos.z());}finally{BridgeRuntime.popOwner();}}
 }
 private static final class Generator extends ChunkGenerator{
  final Provider source;Generator(World w,Provider source){super(w,source::decorate);this.source=source;}
  @Override protected ChunkGeneratorResult doBlockGeneration(Chunk c){return source.generate(c);}
 }
}
