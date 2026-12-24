package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.block.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.*;
import net.minecraft.core.world.biome.*;
import net.minecraft.core.world.biome.provider.*;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.*;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.type.*;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.WorldChunkManager;
import net.minecraft.src.IChunkProvider;

                                                                         
                                                                         
public final class LegacyNamekDimension {
 private static LegacyModContainer owner;
 private static ClassLoader loader;
 private static final Map<Integer,Realm> realms=new LinkedHashMap<>();
 private static final Map<World,WorldChunkManager> biomes=new WeakHashMap<>();
 public static final int NAMEK=108, ICE=109, SKY=110;
 private record Realm(int id,int logical,String name,Block<?> portal,Biome biome,Dimension dimension){}
 private static Class<?> original(String n)throws ReflectiveOperationException{return Class.forName(n,true,loader);}
 private static Field declared(Class<?> c,String n)throws ReflectiveOperationException{var f=c.getDeclaredField(n);f.setAccessible(true);return f;}
 private static Object field(String c,String f)throws ReflectiveOperationException{return original(c).getField(f).get(null);}
 private static Block<?> block(String c,String f)throws ReflectiveOperationException{
  var obj=field(c,f);for(var e:LegacyContentRegistry.blocks())if(e.registered&&e.shimBlock==obj&&e.btaBlock instanceof Block<?> b)return b;
  throw new IllegalStateException("Namek missing original "+c+"."+f);
 }
 public static boolean active(){return !realms.isEmpty();}
 public static int portalId(Block<?> b){for(var r:realms.values())if(r.portal==b)return r.id;return 0;}
 public static boolean isPortal(Block<?> b){return portalId(b)!=0;}
 public static int logicalDimension(int id){var r=realms.get(id);return r==null?id:r.logical;}
 public static Collection<Dimension> dimensions(){return realms.values().stream().map(Realm::dimension).toList();}
 public static void register(){
  if(active())return;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_Namek")&&LegacyNamekCompat.isArchive(c)){owner=c;loader=m.getClass().getClassLoader();break;}
  if(loader==null)return;BridgeRuntime.pushOwner(owner);
  try{add(NAMEK,-2,"namek","mod_Namek","portalNamek");}
  catch(Throwable e){Logger.warn("[Namek] original provider unavailable "+e);}
  try{original("mod_Ice");add(ICE,-3,"iceworld","mod_Ice","portalIce");}
  catch(ClassNotFoundException ignored){}catch(Throwable e){Logger.warn("[Namek Ice] original provider unavailable "+e);}
  try{original("LegacyNamekSkyProvider");add(SKY,1,"skyworld","mod_Sky","portalSky");}
  catch(ClassNotFoundException ignored){}catch(Throwable e){Logger.warn("[Namek Sky] original provider unavailable "+e);}
  finally{BridgeRuntime.popOwner();}
 }
 private static void add(int id,int logical,String name,String mod,String portal)throws ReflectiveOperationException{
  if(Dimension.getDimensionList().containsKey(id))throw new IllegalStateException("Namek dimension ID occupied "+id);
  var b=block(mod,portal);var biome=Biomes.register("legacybridge:"+name,new Biome(name).withDebugColor(id==ICE?0xaaccee:id==NAMEK?0x4aa980:0x9bddee));
  var type=WorldTypes.register("legacybridge:"+name,new Type(id,name,biome));var dim=new Dimension(name,Dimension.OVERWORLD,8f,null,type);Dimension.registerDimension(id,dim);
  realms.put(id,new Realm(id,logical,name,b,biome,dim));LegacyContentRegistry.putTranslation("dimension."+name+".name",name);
  Logger.info("[Namek] native "+name+" dimension "+id+" source ID "+logical);
 }
 public static synchronized WorldChunkManager originalBiomes(World w){
  if(w==null||w.getDimension()==null)return null;var r=realms.get(w.getDimension().id);if(r==null)return null;
  return biomes.computeIfAbsent(w,key->{BridgeRuntime.pushOwner(owner);try{
   String suffix=r.id==NAMEK?"Namek":r.id==ICE?"Ice":"Sky";
   BiomeGenBase b=r.id==SKY?new BiomeGenBase("Sky",r.biome):(BiomeGenBase)original("BiomeGen"+suffix).getConstructor().newInstance();
   if(r.id==NAMEK)BiomeGenBase.namek=b;if(r.id==ICE)BiomeGenBase.ice=b;
   if(r.id==SKY){b.top1Block=(byte)((net.minecraft.src.Block)field("mod_Sky","skyGrass")).legacyId;b.filler1Block=(byte)((net.minecraft.src.Block)field("mod_Sky","skyDirt")).legacyId;}
   return (WorldChunkManager)original("WorldChunkManager"+suffix).getConstructor(BiomeGenBase.class,double.class,double.class).newInstance(b,1d,0d);
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Namek climate",e);}finally{BridgeRuntime.popOwner();}});
 }
 public static boolean ignite(net.minecraft.src.Block fire,World w,int x,int y,int z){
  if(!active()||!fire.getClass().getName().equals("BlockNamekFire"))return false;
  BridgeRuntime.pushOwner(owner);try{
   for(int id:new int[]{ICE,SKY}){var r=realms.get(id);if(r==null)continue;String mod=id==ICE?"mod_Ice":"mod_Sky",suffix=id==ICE?"Ice":"Sky";
    Object source=field(mod,"portal"+suffix);
    if(Boolean.TRUE.equals(source.getClass().getMethod("tryToCreatePortal"+suffix,World.class,int.class,int.class,int.class).invoke(source,w,x,y,z)))return true;
   }
   return false;
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Namek secondary portal ignition",e);}finally{BridgeRuntime.popOwner();}
 }
 private static float[] ramp(int id){float base=id==ICE?.1f:.05f;float[] r=new float[32];for(int i=0;i<32;i++){float k=1f-Math.min(i,15)/15f;r[i]=(1f-k)/(k*3f+1f)*(1-base)+base;}return r;}
 private static final class Type extends WorldTypeEmpty{
  final int id;final Biome biome;
  Type(int id,String name,Biome b){super(props(id,name));this.id=id;biome=b;}
  private static WorldType.Properties props(int id,String name){var p=WorldType.Properties.of(name).bounds(0,127,0).portalBounds(1,125).withNoAurora().brightnessRamp(ramp(id));return id==ICE?p.withCeiling():p;}
  @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w,new Provider(w,id));}
  @Override public BiomeProvider createBiomeProvider(World w){return new BiomeProviderSingleBiome(w,biome,1d,0d,1d);}
  @Override public Biome[] allBiomes(){return new Biome[]{biome};}
  @Override public float getCelestialAngle(World w,long tick,float partial){if(id==ICE)return .5f;float f=((tick%24000L)+partial)/24000f-.25f;if(f<0)f+=1;if(f>1)f-=1;float q=1f-(float)((Math.cos(f*Math.PI)+1)/2);return f+(q-f)/3f;}
 }
 private static final class Provider{
  final World world;final int id;final IChunkProvider source;final Random random;final Method shape,surface,caveGenerate;final Object caves;final int[] map=new int[256];
  Provider(World w,int id){this.world=w;this.id=id;Arrays.fill(map,-1);BridgeRuntime.pushOwner(owner);try{
    var t=original(id==NAMEK?"ChunkProviderNamek":id==ICE?"ChunkProviderIce":"LegacyNamekSkyProvider");source=(IChunkProvider)t.getConstructor(World.class,long.class).newInstance(w,w.getRandomSeed());
    random=(Random)declared(t,id==NAMEK?"namRng":id==ICE?"iceRNG":"skyRng").get(source);
    if(id==ICE){shape=t.getMethod("func_4059_a",int.class,int.class,byte[].class);surface=t.getMethod("func_4058_b",int.class,int.class,byte[].class);}
    else{shape=t.getMethod(id==NAMEK?"func_4959_a":"a",int.class,int.class,byte[].class,BiomeGenBase[].class,double[].class);surface=t.getMethod(id==NAMEK?"func_4958_b":"func_7271_a",int.class,int.class,byte[].class,BiomeGenBase[].class);}
    caves=declared(t,id==NAMEK?"field_9902_u":id==ICE?"field_4759_s":"field_7276_u").get(source);
    caveGenerate=caves.getClass().getMethod("generate",IChunkProvider.class,World.class,int.class,int.class,byte[].class);
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Namek terrain provider "+id,e);}finally{BridgeRuntime.popOwner();}}
  synchronized ChunkGeneratorResult generate(Chunk c){BridgeRuntime.pushOwner(owner);try{
   int x=c.pos.x(),z=c.pos.z();random.setSeed(x*341873128712L+z*132897987541L);byte[] data=new byte[32768];
   if(id==ICE){shape.invoke(source,x,z,data);surface.invoke(source,x,z,data);}
   else{var manager=originalBiomes(world);var bs=manager.loadBlockGeneratorData(null,x*16,z*16,16,16);shape.invoke(source,x,z,data,bs,manager.temperature);surface.invoke(source,x,z,data,bs);}
   caveGenerate.invoke(caves,source,world,x,z,data);var out=new ChunkGeneratorResult();
   for(int bx=0;bx<16;bx++)for(int bz=0;bz<16;bz++)for(int y=0;y<128;y++){int legacy=data[(bx*16+bz)*128+y]&255;if(legacy==0)continue;int nativeId=map[legacy];if(nativeId<0)nativeId=map[legacy]=LegacyIdMap.blockBtaForOwner(owner.id,legacy);if(nativeId==0||Blocks.getBlock(nativeId)==null)throw new IllegalStateException("Unmapped original Namek block "+legacy);out.setBlock(bx,y,bz,nativeId);}
   return out;
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Namek terrain generation "+id,e);}finally{BridgeRuntime.popOwner();}}
  synchronized void decorate(Chunk c){BridgeRuntime.pushOwner(owner);try{source.populate(source,c.pos.x(),c.pos.z());}finally{BridgeRuntime.popOwner();}}
 }
 private static final class Generator extends ChunkGenerator{
  final Provider source;Generator(World w,Provider source){super(w,source::decorate);this.source=source;}
  @Override protected ChunkGeneratorResult doBlockGeneration(Chunk c){return source.generate(c);}
 }
 private static TilePos nearest(World w,Entity e,Block<?> portal,int radius){
  int ox=(int)Math.floor(e.x),oz=(int)Math.floor(e.z);TilePos query=new TilePos(0,0,0),best=null;double distance=Double.MAX_VALUE;
  for(int x=ox-radius;x<=ox+radius;x++)for(int z=oz-radius;z<=oz+radius;z++){
   if(!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))continue;
   for(int y=1;y<127;y++)if(w.getBlockType(query.set(x,y,z))==portal&&w.getBlockType(query.set(x,y-1,z))!=portal){double d=(x+.5-e.x)*(x+.5-e.x)+(y+.5-e.y)*(y+.5-e.y)+(z+.5-e.z)*(z+.5-e.z);if(d<distance){distance=d;best=new TilePos(x,y,z);}}
  }return best;
 }
 public static boolean teleport(World w,Entity e,Dimension old,Dimension target){
  if(old==null||target==null)return false;var r=realms.get(target.id);if(r==null)r=realms.get(old.id);if(r==null)return false;
  BridgeRuntime.pushOwner(owner);try{
   w.getChunkFromChunkCoords(Math.floorDiv((int)Math.floor(e.x),16),Math.floorDiv((int)Math.floor(e.z),16));var pos=nearest(w,e,r.portal,128);
   if(pos==null){String suffix=r.id==NAMEK?"Namek":r.id==ICE?"Ice":"Sky";Object t=original("Teleporter"+suffix).getConstructor().newInstance();t.getClass().getMethod("func_4108_c",World.class,Entity.class).invoke(t,w,e);pos=nearest(w,e,r.portal,32);}
   if(pos==null)throw new IllegalStateException("Original "+r.name+" teleporter did not build frame");
   int x=pos.x(),y=pos.y(),z=pos.z();double xx=x+.5,zz=z+.5;
   if(w.getBlockType(new TilePos(x-1,y,z))==r.portal)xx-=.5;if(w.getBlockType(new TilePos(x+1,y,z))==r.portal)xx+=.5;
   if(w.getBlockType(new TilePos(x,y,z-1))==r.portal)zz-=.5;if(w.getBlockType(new TilePos(x,y,z+1))==r.portal)zz+=.5;
   e.moveTo(xx,y+.5,zz,e.yRot,0);e.xd=e.yd=e.zd=0;return true;
  }catch(ReflectiveOperationException ex){throw new IllegalStateException("Original Namek portal travel failed",ex);}finally{BridgeRuntime.popOwner();}
 }
}
