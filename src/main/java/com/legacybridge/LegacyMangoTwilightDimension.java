package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.*;
import net.minecraft.core.enums.MobCategory;
import net.minecraft.core.world.*;
import net.minecraft.core.world.biome.*;
import net.minecraft.core.world.biome.provider.BiomeProvider;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.*;
import net.minecraft.core.world.pos.*;
import net.minecraft.core.world.type.*;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.WorldChunkManager;
import net.minecraft.src.IChunkProvider;




public final class LegacyMangoTwilightDimension {
 public static final int ID=7;
 private static volatile Dimension dimension;
 private static LegacyModContainer owner;
 private static ClassLoader loader;
 private static net.minecraft.core.block.Block<?> portal;
 private static Method lookup;
 private static final Map<BiomeGenBase,Biome> nativeBiomes=new IdentityHashMap<>();
 private static final WeakHashMap<World,SourceBiomeManager> managers=new WeakHashMap<>();
 public static Dimension registeredDimension(){return dimension;}
 public static boolean active(){return dimension!=null;}
 public static boolean isTwilight(World w){return w!=null&&w.getDimension()==dimension&&active();}
 public static boolean isPortal(net.minecraft.core.block.Block<?> b){return portal!=null&&b==portal;}
 private static Class<?> source(String n)throws ReflectiveOperationException{return Class.forName(n,true,loader);}
 private static Field field(Class<?> c,String n)throws ReflectiveOperationException{var f=c.getDeclaredField(n);f.setAccessible(true);return f;}
 private static BiomeGenBase originalBiome(double t,double h){try{return (BiomeGenBase)lookup.invoke(null,t,h);}catch(ReflectiveOperationException e){throw new IllegalStateException("Twilight biome lookup",e);}}
 public static void register(){
  if(active())return;
  for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_TwilightForest")){
   owner=c;loader=m.getClass().getClassLoader();break;
  }
  if(loader==null)return;
  BridgeRuntime.pushOwner(owner);
  try{

   try(var z=new java.util.zip.ZipFile(owner.jar)){
    var e=z.getEntry("mod_TwilightForest.class");if(e==null)return;
    String sha=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(LegacyArchiveLayout.readClass(z,e)));
    if(!sha.equals("c9734a8aa00f829b149af87bc90e1f6c21752ab4a699f47527fa92914ef8bf99"))return;
   }
   Object id=source("mod_TwilightForest").getField("portal").get(null);
   for(var p:LegacyContentRegistry.blocks())if(p.registered&&p.shimBlock==id&&p.btaBlock instanceof net.minecraft.core.block.Block<?> b){portal=b;break;}
   if(portal==null)throw new IllegalStateException("Missing original Twilight portal");
   Class<?> biome=source("TFBiomeGenBase");lookup=biome.getMethod("getBiomeFromLookup",double.class,double.class);
   for(String n:new String[]{"darkForest","twilightForest","twilightClearings","twilightHighland","twilightMushroom","twilightSwamp","twilightSnow","twilightGlacier","stream"}){
    BiomeGenBase b=(BiomeGenBase)biome.getField(n).get(null);
    if(b==null||nativeBiomes.containsKey(b))continue;
    Biome nativeB=new TwilightBiome("mango_twilight_"+n.toLowerCase(Locale.ROOT),b);
    nativeBiomes.put(b,Biomes.register("legacybridge:twilight."+n.toLowerCase(Locale.ROOT),nativeB));
    LegacyContentRegistry.putTranslation("biome.mango_twilight_"+n.toLowerCase(Locale.ROOT),b.biomeName);
   }
   source("ChunkProviderTwilightForest");source("TFTeleporter");source("WorldProviderTwilightForest");
   if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Twilight dimension 7 already occupied");
   var type=WorldTypes.register("legacybridge:twilight_forest",new Type());
   var d=new Dimension("twilight_forest",Dimension.OVERWORLD,1f,null,type);Dimension.registerDimension(ID,d);dimension=d;
   LegacyContentRegistry.putTranslation("dimension.twilight_forest.name","Twilight Forest");
   Logger.info("[Mango Twilight] original persistent dimension, "+nativeBiomes.size()+" climate biomes, ID "+ID);
  }catch(Exception|LinkageError e){throw new IllegalStateException("Twilight source linkage",e);}finally{BridgeRuntime.popOwner();}
 }
 private static final class TwilightBiome extends Biome {
  TwilightBiome(String name,BiomeGenBase b){
   super(name);spawnableMonsterList.clear();spawnableCreatureList.clear();spawnableWaterCreatureList.clear();spawnableAmbientCreatureList.clear();
   copySpawns(b.spawnableMonsterList,spawnableMonsterList);copySpawns(b.spawnableCreatureList,spawnableCreatureList);copySpawns(b.spawnableWaterCreatureList,spawnableWaterCreatureList);
  }
 }
 private static void copySpawns(List<?> src,List<SpawnListEntry> dst){
  if(src==null)return;for(Object o:src)if(o instanceof SpawnListEntry entry&&entry.entityClass!=null&&Mob.class.isAssignableFrom(entry.entityClass)&&entry.spawnFrequency>0)dst.add(entry);
 }
 public static synchronized WorldChunkManager originalBiomes(World w){return isTwilight(w)?managers.computeIfAbsent(w,x->new SourceBiomeManager(x.getRandomSeed())):null;}
 public static net.minecraft.src.WorldProvider originalProvider(World w){
  if(!isTwilight(w))return null;
  try{var p=(net.minecraft.src.WorldProvider)source("WorldProviderTwilightForest").getConstructor().newInstance();p.worldObj=w;p.worldType=ID;p.worldChunkMgr=originalBiomes(w);return p;}
  catch(ReflectiveOperationException e){throw new IllegalStateException("Twilight source provider",e);}
 }


 static final class SourceBiomeManager extends WorldChunkManager{
  final Object temp,humid,detail;final Method octaves;double[] d;
  SourceBiomeManager(long seed){super();try{

   Class<?> n=Class.forName("net.minecraft.src.NoiseGeneratorOctaves2");
   Constructor<?> ctor=n.getConstructor(Random.class,int.class);
   temp=ctor.newInstance(new Random(seed*9871),4);humid=ctor.newInstance(new Random(seed*39811),4);detail=ctor.newInstance(new Random(seed*543321),2);
   octaves=n.getMethod("func_4112_a",double[].class,double.class,double.class,int.class,int.class,double.class,double.class,double.class);
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Pinned Beta climate octave donor missing",e);}}
  private double[] sample(Object noise,double[] data,int x,int z,int width,int depth,double a,double b,double c){
   try{return (double[])octaves.invoke(noise,data,(double)x,(double)z,width,depth,a,b,c);}
   catch(ReflectiveOperationException e){throw new IllegalStateException("Beta climate donor",e);}
  }
  @Override public synchronized BiomeGenBase[] loadBlockGeneratorData(BiomeGenBase[] dest,int x,int z,int width,int depth){
   int n=width*depth;if(dest==null||dest.length<n)dest=new BiomeGenBase[n];
   temperature=sample(temp,temperature==null||temperature.length<n?null:temperature,x,z,width,depth,.02500000037252903,.02500000037252903,.25);
   humidity=sample(humid,humidity==null||humidity.length<n?null:humidity,x,z,width,depth,.05000000074505806,.05000000074505806,.3333333333333333);
   d=sample(detail,d==null||d.length<n?null:d,x,z,width,depth,.25,.25,.5882352941176471);
   for(int i=0;i<n;i++){double a=d[i]*1.1+.5,t=(temperature[i]*.15+.7)*.99+a*.01,h=(humidity[i]*.15+.5)*.998+a*.002;t=1-(1-t)*(1-t);temperature[i]=Math.max(0,Math.min(1,t));humidity[i]=Math.max(0,Math.min(1,h));dest[i]=originalBiome(temperature[i],humidity[i]);}
   return dest;
  }
  @Override public synchronized BiomeGenBase getBiomeGenAt(int x,int z){return loadBlockGeneratorData(null,x,z,1,1)[0];}
  @Override public synchronized BiomeGenBase[] getBiomesForCoords(int x,int z,int width,int depth){return loadBlockGeneratorData(null,x,z,width,depth);}
  @Override public synchronized double getTemperature(int x,int z){loadBlockGeneratorData(null,x,z,1,1);return temperature[0];}
  @Override public synchronized double getHumidity(int x,int z){loadBlockGeneratorData(null,x,z,1,1);return humidity[0];}
 }
 private static final class NativeBiomes extends BiomeProvider{
  private final SourceBiomeManager mgr;
  NativeBiomes(World w){super(w);mgr=(SourceBiomeManager)originalBiomes(w);}
  @Override public Biome lookupBiome(double t,double h,double v,double b){Biome result=nativeBiomes.get(originalBiome(t,h));if(result==null)throw new IllegalStateException("Unknown source Twilight biome");return result;}
  @Override public Biome[] getBiomes(Biome[] out,double[] temp,double[] hum,double[] var,int x,int y,int z,int sx,int sy,int sz){
   int n=sx*sy*sz;if(out==null||out.length<n)out=new Biome[n];
   synchronized(mgr){BiomeGenBase[] grid=mgr.loadBlockGeneratorData(null,x,z,sx,sz);for(int dz=0;dz<sz;dz++)for(int dx=0;dx<sx;dx++)for(int dy=0;dy<sy;dy++){
    int i=(dy*sz+dz)*sx+dx,k=dx*sz+dz;out[i]=nativeBiomes.get(grid[k]);if(temp!=null&&i<temp.length)temp[i]=mgr.temperature[k];if(hum!=null&&i<hum.length)hum[i]=mgr.humidity[k];if(var!=null&&i<var.length)var[i]=.5;
   }}return out;
  }
  private double[] climate(double[] out,int x,int z,int sx,int sz,boolean humid){int n=sx*sz;if(out==null||out.length<n)out=new double[n];synchronized(mgr){mgr.loadBlockGeneratorData(null,x,z,sx,sz);double[] source=humid?mgr.humidity:mgr.temperature;for(int dz=0;dz<sz;dz++)for(int dx=0;dx<sx;dx++)out[dz*sx+dx]=source[dx*sz+dz];}return out;}
  @Override public double[] getTemperatures(double[] out,int x,int z,int sx,int sz){return climate(out,x,z,sx,sz,false);}
  @Override public double[] getHumidities(double[] out,int x,int z,int sx,int sz){return climate(out,x,z,sx,sz,true);}
  @Override public double[] getVarieties(double[] out,int x,int z,int sx,int sz){if(out==null||out.length<sx*sz)out=new double[sx*sz];Arrays.fill(out,.5);return out;}
  @Override public double[] getBiomenesses(double[] out,int x,int y,int z,int sx,int sy,int sz){if(out==null||out.length<sx*sy*sz)out=new double[sx*sy*sz];Arrays.fill(out,.5);return out;}
 }
 private static final class Type extends WorldTypeEmpty{
  Type(){super(WorldType.Properties.of("twilight_forest").bounds(0,127,0).portalBounds(1,125).withNoAurora());}
  @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w,new Provider(w));}
  @Override public BiomeProvider createBiomeProvider(World w){return new NativeBiomes(w);}
  @Override public Biome[] allBiomes(){return nativeBiomes.values().toArray(Biome[]::new);}
  @Override public float getCelestialAngle(World w,long tick,float partial){return .25f;}
 }
 private static final class Provider{
  final World w;final IChunkProvider source;final Random random;final int[] map=new int[256];final Method shape,terraform,glacier,hills,surface;final Field grid;final List<Object> features=new ArrayList<>();final List<Method> featureCalls=new ArrayList<>();
  Provider(World w){this.w=w;Arrays.fill(map,-1);BridgeRuntime.pushOwner(owner);try{
   Class<?> c=source("ChunkProviderTwilightForest");source=(IChunkProvider)c.getConstructor(World.class,long.class).newInstance(w,w.getRandomSeed());random=(Random)field(c,"rand").get(source);grid=field(c,"biomesForGeneration");
   shape=c.getMethod("generateTerrain",int.class,int.class,byte[].class,BiomeGenBase[].class,double[].class);
   terraform=c.getMethod("terraform",int.class,int.class,byte[].class,BiomeGenBase[].class,double[].class,double[].class);
   glacier=c.getMethod("addGlaciers",int.class,int.class,byte[].class,BiomeGenBase[].class,double[].class);
   hills=c.getMethod("raiseHills",int.class,int.class,byte[].class);
   surface=c.getMethod("replaceBlocksForBiome",int.class,int.class,byte[].class,BiomeGenBase[].class,double[].class);
   for(String n:new String[]{"towerGenerator","courtyardGenerator","hedgeMazeGenerator","questGroveGenerator","caveGen","field_35390_x"}){Object o=field(c,n).get(source);features.add(o);featureCalls.add(o.getClass().getMethod("generate",IChunkProvider.class,World.class,int.class,int.class,byte[].class));}
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Twilight original generator linkage",e);}finally{BridgeRuntime.popOwner();}}
  synchronized ChunkGeneratorResult generate(Chunk c){BridgeRuntime.pushOwner(owner);try{
   int x=c.pos.x(),z=c.pos.z();random.setSeed(x*341873128712L+z*132897987541L);
   var m=originalBiomes(w);byte[] bytes=new byte[32768];BiomeGenBase[] b;double[] t,h;
   synchronized(m){b=m.loadBlockGeneratorData(null,x*16,z*16,16,16);t=m.temperature.clone();h=m.humidity.clone();}
   grid.set(source,b);shape.invoke(source,x,z,bytes,b,t);terraform.invoke(source,x,z,bytes,b,t,h);glacier.invoke(source,x,z,bytes,b,t);hills.invoke(source,x,z,bytes);surface.invoke(source,x,z,bytes,b,t);
   for(int i=0;i<features.size();i++)featureCalls.get(i).invoke(features.get(i),source,w,x,z,bytes);
   var r=new ChunkGeneratorResult();for(int bx=0;bx<16;bx++)for(int bz=0;bz<16;bz++)for(int y=0;y<128;y++){int legacy=bytes[(bx*16+bz)*128+y]&255;if(legacy==0)continue;int id=map[legacy];if(id<0)id=map[legacy]=LegacyIdMap.blockBtaForOwner(owner.id,legacy);if(id==0||Blocks.getBlock(id)==null)throw new IllegalStateException("Unmapped Twilight terrain ID "+legacy);r.setBlock(bx,y,bz,id);}
   return r;
  }catch(ReflectiveOperationException e){throw new IllegalStateException("Twilight original terrain callback failed",e);}finally{BridgeRuntime.popOwner();}}
  synchronized void decorate(Chunk c){BridgeRuntime.pushOwner(owner);try{source.populate(source,c.pos.x(),c.pos.z());}finally{BridgeRuntime.popOwner();}}
 }
 private static final class Generator extends ChunkGenerator{
  final Provider p;Generator(World w,Provider p){super(w,p::decorate);this.p=p;}
  @Override protected ChunkGeneratorResult doBlockGeneration(Chunk c){return p.generate(c);}
 }
 public static boolean teleport(World w,Entity e,Dimension old,Dimension target){
  if(!active()||(old!=dimension&&target!=dimension))return false;
  BridgeRuntime.pushOwner(owner);try{
   w.getChunkFromChunkCoords(Math.floorDiv((int)Math.floor(e.x),16),Math.floorDiv((int)Math.floor(e.z),16));
   Object t=source("TFTeleporter").getConstructor().newInstance();t.getClass().getMethod("func_4107_a",World.class,Entity.class).invoke(t,w,e);return true;
  }catch(ReflectiveOperationException ex){throw new IllegalStateException("Twilight original portal travel",ex);}finally{BridgeRuntime.popOwner();}
 }
}
