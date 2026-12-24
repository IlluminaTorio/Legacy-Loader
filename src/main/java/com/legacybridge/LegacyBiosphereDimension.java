package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.*;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.*;
import net.minecraft.core.world.type.*;
import net.minecraft.core.world.biome.*;
import net.minecraft.core.world.biome.provider.BiomeProvider;
import net.minecraft.src.*;

                                                                        
                                                                             
public final class LegacyBiosphereDimension {
                                                                                            
    public static final int ID=4;
    private static volatile Dimension dimension;
    private static LegacyModContainer owner;
    private static ClassLoader loader;
    private static final Map<World,WorldChunkManager> weather=new WeakHashMap<>();
    private LegacyBiosphereDimension(){}
    static Class<?> original(String n)throws ReflectiveOperationException{return Class.forName(n,true,loader);}
    static void withOwner(Runnable r){BridgeRuntime.pushOwner(owner);try{r.run();}finally{BridgeRuntime.popOwner();}}
    public static boolean active(){return dimension!=null;}
    public static Dimension registeredDimension(){return dimension;}
    public static boolean isBiosphere(Dimension d){return d!=null&&d==dimension;}
    public static void register(){
        if(dimension!=null)return;
        for(var c:LegacyModManager.loaded())for(Object m:c.baseMods)if(m.getClass().getName().equals("mod_Biosphere")){owner=c;loader=m.getClass().getClassLoader();break;}
        if(loader==null)return;
        try{
            original("WorldProviderBiosphere"); original("BiosphereWeather"); original("BiosphereGen"); original("TeleporterBiosphere");
            if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Native dimension ID "+ID+" is occupied");
                                                                           
            if(BiomeGenBase.desert!=null){BiomeGenBase.desert.topBlock=12;BiomeGenBase.desert.fillerBlock=12;}
            var type=WorldTypes.register("legacybridge:biosphere",new Type());
            var d=new Dimension("biosphere",Dimension.OVERWORLD,1f,null,type);Dimension.registerDimension(ID,d);
            dimension=d;LegacyContentRegistry.putTranslation("dimension.biosphere.name","Biosphere");
            Logger.info("[Biosphere] original generator registered as native dimension "+ID+" (legacy SAPI 2)");
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Biosphere dimension registration failed",failure);}
    }
    static synchronized WorldChunkManager weather(World w){
        return weather.computeIfAbsent(w,key->{try{return (WorldChunkManager)original("BiosphereWeather").getConstructor(World.class).newInstance(w);}
            catch(ReflectiveOperationException e){throw new IllegalStateException(e);}});
    }
    public static WorldChunkManager originalBiomes(World w){return w!=null&&isBiosphere(w.getDimension())?weather(w):null;}
    public static boolean teleport(World w,Entity e,Dimension old,Dimension target){
        if(!isBiosphere(old)&&!isBiosphere(target))return false;
        withOwner(()->{try{
            Object teleporter=original("TeleporterBiosphere").getConstructor().newInstance();teleporter.getClass().getMethod("func_4107_a",World.class,Entity.class).invoke(teleporter,w,e);
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Original Biosphere teleporter failed",ex);}});
        return true;
    }
    private static final class Type extends WorldTypeEmpty{
        Type(){super(WorldType.Properties.of("biosphere").bounds(0,127,0).portalBounds(0,127).withNoFloor().withNoAurora().brightnessRamp(createLightRamp()));}
        @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w,new Provider(w));}
        @Override public BiomeProvider createBiomeProvider(World w){return new Climate(w);}
        @Override public Biome[] allBiomes(){return new Biome[]{Biomes.OVERWORLD_PLAINS,Biomes.OVERWORLD_FOREST,Biomes.OVERWORLD_DESERT,Biomes.OVERWORLD_TAIGA,Biomes.OVERWORLD_TUNDRA,Biomes.OVERWORLD_SWAMPLAND,Biomes.OVERWORLD_RAINFOREST,Biomes.OVERWORLD_SEASONAL_FOREST,Biomes.OVERWORLD_SHRUBLAND,Biomes.OVERWORLD_OUTBACK_GRASSY,Biomes.OVERWORLD_HELL};}
    }
    private record Sample(Biome biome,double t,double h){}
    private static Biome nativeBiome(BiomeGenBase b){
        return b!=null&&b.btaBiome instanceof Biome actual?actual:Biomes.OVERWORLD_PLAINS;
    }
    private static final class Climate extends BiomeProvider{
        Climate(World w){super(w);}
        private Sample sample(int x,int z){
            var original=weather(world);
            synchronized(original){
                var b=original.loadBlockGeneratorData(null,x,z,1,1)[0];
                return new Sample(nativeBiome(b),original.temperature[0],original.humidity[0]);
            }
        }
        @Override public Biome[] getBiomes(Biome[] result,double[] t,double[] h,double[] v,int x,int y,int z,int xs,int ys,int zs){
            if(result==null||result.length<xs*ys*zs)result=new Biome[xs*ys*zs];
            for(int dx=0;dx<xs;dx++)for(int dz=0;dz<zs;dz++){var s=sample(x+dx,z+dz);for(int dy=0;dy<ys;dy++)result[(dx*zs+dz)*ys+dy]=s.biome;}
            return result;
        }
        @Override public double[] getTemperatures(double[] a,int x,int z,int xs,int zs){if(a==null||a.length<xs*zs)a=new double[xs*zs];for(int dx=0;dx<xs;dx++)for(int dz=0;dz<zs;dz++)a[dx*zs+dz]=sample(x+dx,z+dz).t;return a;}
        @Override public double[] getHumidities(double[] a,int x,int z,int xs,int zs){if(a==null||a.length<xs*zs)a=new double[xs*zs];for(int dx=0;dx<xs;dx++)for(int dz=0;dz<zs;dz++)a[dx*zs+dz]=sample(x+dx,z+dz).h;return a;}
        @Override public double[] getVarieties(double[] a,int x,int z,int xs,int zs){if(a==null||a.length<xs*zs)a=new double[xs*zs];Arrays.fill(a,1);return a;}
        @Override public double[] getBiomenesses(double[] a,int x,int y,int z,int xs,int ys,int zs){if(a==null||a.length<xs*ys*zs)a=new double[xs*ys*zs];Arrays.fill(a,1);return a;}
        @Override public Biome lookupBiome(double t,double h,double altitude,double variety){return nativeBiome(BiomeGenBase.getBiomeFromLookup(t,h));}
    }
    private static final class Provider{
        final World world;final IChunkProvider source;final Method setRand,pre,cave;final Object caves;
        Provider(World w){world=w;try{
            Class<?> type=original("BiosphereGen");source=(IChunkProvider)type.getConstructor(World.class,long.class).newInstance(w,w.getRandomSeed());
            setRand=type.getMethod("setRand",int.class,int.class);pre=type.getMethod("preGenerateChunk",int.class,int.class,byte[].class);
            var f=type.getDeclaredField("caveGen");f.setAccessible(true);caves=f.get(source);
            cave=caves.getClass().getMethod("generate",IChunkProvider.class,World.class,int.class,int.class,byte[].class);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Biosphere generation linkage",e);}}
        synchronized ChunkGeneratorResult generate(Chunk chunk){
            var result=new ChunkGeneratorResult();withOwner(()->{try{
                int x=chunk.pos.x(),z=chunk.pos.z();byte[] raw=new byte[32768];setRand.invoke(source,x,z);pre.invoke(source,x,z,raw);cave.invoke(caves,source,world,x,z,raw);
                for(int bx=0;bx<16;bx++)for(int bz=0;bz<16;bz++)for(int by=0;by<128;by++){int id=raw[(bx*16+bz)*128+by]&255;if(id==0)continue;
                    int nativeId=LegacyIdMap.blockBtaForOwner(owner.id,id);if(nativeId==0||Blocks.getBlock(nativeId)==null)throw new IllegalStateException("Unmapped Biosphere block "+id);
                    result.setBlock(bx,by,bz,nativeId);}
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Biosphere terrain failed",e);}});
            return result;
        }
        synchronized void decorate(Chunk chunk){withOwner(()->source.populate(source,chunk.pos.x(),chunk.pos.z()));}
    }
    private static final class Generator extends ChunkGenerator{
        final Provider original;Generator(World w,Provider source){super(w,source::decorate);original=source;}
        @Override protected ChunkGeneratorResult doBlockGeneration(Chunk chunk){return original.generate(chunk);}
    }
}
