package com.legacybridge.bridge;
import com.legacybridge.*;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.ISaveHandler;
import net.minecraft.src.WorldChunkManager;
import net.minecraft.core.world.World;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.biome.Biomes;
import net.minecraft.core.world.biome.SurfaceProperties;
import net.minecraft.core.world.biome.provider.BiomeProvider;
import net.minecraft.core.world.weather.Weathers;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.SpawnListEntry;
import net.minecraft.core.enums.MobCategory;
import java.lang.reflect.Method;
import java.util.*;
public final class LegacyBnbBiomes {
    private static final Map<BiomeGenBase,Native> NATIVE=new IdentityHashMap<>();
    private static final Map<Biome,Native> REVERSE=new IdentityHashMap<>();
    private static final Map<String,String> TITLES=Map.ofEntries(
        Map.entry("falurian_forest","Falurian Forest"),
        Map.entry("falurian_grassland","Falurian Grassland"),
        Map.entry("pirozen_forest","Pirozen Forest"),Map.entry("pirozen_grassland","Pirozen Grassland"),
        Map.entry("chlorophate_forest","Chlorophate Forest"),Map.entry("chlorophate_grassland","Chlorophate Grassland"),
        Map.entry("gravel_shore","Gravel Shore"),Map.entry("obsidian_shore","Obsidian Shore"),Map.entry("lava_ocean","Lava Ocean"),
        Map.entry("lush_soul_biome","Lush Soul Biome"),Map.entry("glowstone_forest","Glowstone Forest"),
        Map.entry("medium_soul_biome","Soul Biome"),Map.entry("barren_soul_biome","Barren Soul Biome"),
        Map.entry("ametrine_cave","Ametrine Cave"),Map.entry("acid_terraces","Acid Terraces"),Map.entry("stone_garden","Stone Garden"),
        Map.entry("ashy_plains","Ashy Plains"),Map.entry("deep_nether","Deep Nether")
    );
    private static final class Native extends Biome{
        final BiomeGenBase source;
        Native(BiomeGenBase source,String slug){
            super("bnb."+slug);this.source=source;
            spawnableMonsterList.clear();spawnableCreatureList.clear();spawnableWaterCreatureList.clear();spawnableAmbientCreatureList.clear();
            copy(source.spawnableMonsterList,spawnableMonsterList);copy(source.spawnableCreatureList,spawnableCreatureList);copy(source.spawnableWaterCreatureList,spawnableWaterCreatureList);
            withPlacementDefaults(1,0,0);withBlockedWeathers(Weathers.OVERWORLD_RAIN,Weathers.OVERWORLD_SNOW,Weathers.OVERWORLD_STORM,Weathers.OVERWORLD_FOG);
            withSurfaceProperties(new SurfaceProperties.Builder().withTopBlock(Blocks.NETHERRACK).withFillerBlock(Blocks.NETHERRACK).build());
        }
        private static void copy(List<?> from,List<SpawnListEntry> target){for(Object x:from)if(x instanceof SpawnListEntry e)target.add(e);}
    }
    private LegacyBnbBiomes(){}
    public static BiomeProvider provider(World world){
        var owner=LegacyBnbTerrain.owner();if(owner==null||world==null||LegacyWorldBridge.isRemote(world))return null;
        return new Provider(world,owner);
    }
    private static synchronized void register(BiomeGenBase source,Class<?> sourceClass,WorldChunkManager manager){
        if(NATIVE.containsKey(source))return;
        String id=source.biomeName;if(id==null||!id.startsWith("bnb:"))throw new IllegalStateException("Unexpected original BNB biome identity "+id);
        String slug=id.substring(4);if(!TITLES.containsKey(slug))throw new IllegalStateException("Unknown original BNB biome "+id);
        Native nativeBiome=new Native(source,slug);
        nativeBiome.withDebugColor(LegacyStationBiomeRules.color(source,2,manager,0,0,sourceClass)&0xffffff);
        Biomes.register(id,nativeBiome);LegacyContentRegistry.putTranslation(nativeBiome.translationKey,TITLES.get(slug));
        NATIVE.put(source,nativeBiome);REVERSE.put(nativeBiome,nativeBiome);
    }
    public static synchronized Biome[] allBiomes(){return NATIVE.isEmpty()?null:NATIVE.values().stream().sorted(Comparator.comparing(Biome::getRegistryKey)).toArray(Biome[]::new);}
    static BiomeGenBase[] originalGrid(World world,int x,int z,int xs,int zs){
        if(!(world.getBiomeProvider() instanceof Provider p))return null;
        synchronized(LegacyBnbTerrain.class){BridgeRuntime.pushOwner(p.owner);try{
            LegacyBnbTerrain.prepare(world);return p.source.loadBlockGeneratorData(null,x,z,xs,zs);
        }finally{BridgeRuntime.popOwner();}}
    }
    static WorldChunkManager originalManager(net.minecraft.core.world.WorldSource input,net.minecraft.core.world.pos.TilePosc pos){
        World world=input instanceof World w?w:null;
        if(world==null&&input instanceof net.minecraft.core.world.chunk.ChunkCache cache)try{world=cache.getChunk(new net.minecraft.core.world.pos.ChunkPos(pos)).world;}catch(IndexOutOfBoundsException ignored){}
        if(world==null||!(world.getBiomeProvider() instanceof Provider provider))return null;
        LegacyBnbTerrain.prepare(world);return provider.source;
    }
    public static synchronized BiomeGenBase originalBiome(Biome biome){Native n=REVERSE.get(biome);return n==null?null:n.source;}
    private static synchronized Biome nativeOf(BiomeGenBase original){Native biome=NATIVE.get(original);return biome==null?Biomes.NETHER_CRAG:biome;}
    private static final class Provider extends BiomeProvider{
        final LegacyModContainer owner;final WorldChunkManager source;final Class<?> sourceClass;final Method query;final BiomeGenBase deep;
        Provider(World world,LegacyModContainer owner){
            super(world);this.owner=owner;
            synchronized(LegacyBnbTerrain.class){
                BridgeRuntime.pushOwner(owner);
                try{
                    if(!LegacyBnbTerrain.prepare(world))throw new IllegalStateException("Exact BNB map unavailable");
                    ClassLoader loader=owner.classLoader;sourceClass=Class.forName("paulevs.bnb.world.biome.BNBBiomes",true,loader);
                    Class<?> type=Class.forName("paulevs.bnb.world.biome.BNBBiomeSource",true,loader);
                    source=(WorldChunkManager)type.getConstructor(long.class,ISaveHandler.class).newInstance(world.getRandomSeed(),LegacyBnbTerrain.mapStorage(world));
                    query=type.getMethod("getBiome",int.class,int.class,int.class);
                    deep=(BiomeGenBase)sourceClass.getField("DEEP_NETHER").get(null);
                    for(Object b:(List<?>)sourceClass.getField("BIOMES").get(null))register((BiomeGenBase)b,sourceClass,source);
                    register(deep,sourceClass,source);
                }catch(ReflectiveOperationException e){throw new IllegalStateException("Original BNB biome provider",e);}finally{BridgeRuntime.popOwner();}
            }
        }
        @Override public Biome getBiome(int x,int y,int z){
            synchronized(LegacyBnbTerrain.class){BridgeRuntime.pushOwner(owner);
                try{LegacyBnbTerrain.prepare(world);return nativeOf((BiomeGenBase)query.invoke(source,x,y,z));}
                catch(ReflectiveOperationException e){throw new IllegalStateException("Original BNB biome query",e);}finally{BridgeRuntime.popOwner();}
            }
        }
        @Override public Biome[] getBiomes(Biome[] out,double[] temperatures,double[] humidities,double[] varieties,int x,int y,int z,int xs,int ys,int zs){
            int plane=Math.multiplyExact(xs,zs),size=Math.multiplyExact(plane,ys);if(out==null||out.length<size)out=new Biome[size];
            if(temperatures!=null)Arrays.fill(temperatures,0,Math.min(plane,temperatures.length),1);
            if(humidities!=null)Arrays.fill(humidities,0,Math.min(plane,humidities.length),0);
            if(varieties!=null)Arrays.fill(varieties,0,Math.min(plane,varieties.length),0);
            synchronized(LegacyBnbTerrain.class){BridgeRuntime.pushOwner(owner);
                try{
                    LegacyBnbTerrain.prepare(world);BiomeGenBase[] upper=y+ys>80?source.loadBlockGeneratorData(null,x,z,xs,zs):null;
                    for(int yy=0;yy<ys;yy++)for(int zz=0;zz<zs;zz++)for(int xx=0;xx<xs;xx++)out[yy*plane+zz*xs+xx]=nativeOf(y+yy<80?deep:upper[xx*zs+zz]);
                    return out;
                }finally{BridgeRuntime.popOwner();}
            }
        }
        private static double[] filled(double[] out,int n,double value){if(out==null||out.length<n)out=new double[n];Arrays.fill(out,0,n,value);return out;}
        @Override public double[] getTemperatures(double[] out,int x,int z,int xs,int zs){return filled(out,Math.multiplyExact(xs,zs),1);}
        @Override public double[] getHumidities(double[] out,int x,int z,int xs,int zs){return filled(out,Math.multiplyExact(xs,zs),0);}
        @Override public double[] getVarieties(double[] out,int x,int z,int xs,int zs){return filled(out,Math.multiplyExact(xs,zs),0);}
        @Override public double[] getBiomenesses(double[] out,int x,int y,int z,int xs,int ys,int zs){return filled(out,Math.multiplyExact(Math.multiplyExact(xs,zs),ys),1);}
        @Override public Biome lookupBiome(double t,double h,double altitude,double variety){return altitude<80.0/256.0?nativeOf(deep):Biomes.NETHER_CRAG;}
    }
}
