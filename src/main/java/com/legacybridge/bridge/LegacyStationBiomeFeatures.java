package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.LegacyBiomeResolver;
import com.legacybridge.Logger;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.WorldGenerator;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.pos.TilePos;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.*;



public final class LegacyStationBiomeFeatures {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String EVENT=API+"event.worldgen.biome.BiomeModificationEvent";
    private static final String SHA="aa6993603b48662860220630b1f25605a048582a9065fd9ceb6999c6f61efd9f";
    private static final long LENGTH=293351L;
    private static volatile Session active;
    private static final ThreadLocal<PlacementScope> DECORATING=new ThreadLocal<>();
    private record PlantPlacement(TilePos pos,net.minecraft.core.block.Block<?> nativeBlock,net.minecraft.src.Block sourceBlock,Method support){}
    private record PlacementScope(World world,Session session,List<PlantPlacement> plants){}
    private LegacyStationBiomeFeatures(){}
    private record SourceSpawn(BiomeGenBase biome,net.minecraft.core.enums.MobCategory category,net.minecraft.core.entity.SpawnListEntry entry,java.util.List<?> sourceList){}
    private record Hooks(Object bus,Method builder,Method post,Method build,Method biome,Method world){}
    private static final class Session {
        final ClassLoader source;
        final Map<BiomeGenBase,List<WorldGenerator>> features=new IdentityHashMap<>();
        final List<SourceSpawn> spawns=new ArrayList<>();
        final Set<Dimension> initialized=Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<WorldGenerator> failed=Collections.newSetFromMap(new IdentityHashMap<>());
        final Map<Chunk,List<PlantPlacement>> pendingPlants=new IdentityHashMap<>();
        final Map<Class<?>,Optional<Method>> supportMethods=new IdentityHashMap<>();
        boolean supportFailureLogged;
        volatile Hooks hooks;
        BiomeGenBase originalIce,splitIce;
        volatile boolean inactive;
        Session(ClassLoader source){this.source=source;}
        List<WorldGenerator> list(BiomeGenBase biome){
            Objects.requireNonNull(biome);return features.computeIfAbsent(biome,ignored->Collections.synchronizedList(new ArrayList<>()));
        }
    }
    private static boolean verified(ClassLoader source){
        if(!(source instanceof LegacyClassLoader)||!LegacyStationToolTransform.verifiedDistributionPresent())return false;
        LegacyModContainer owner=BridgeRuntime.ownerOfClass(EVENT);
        if(owner==null||owner.classLoader!=source||!"station-worldgen-api-v0".equals(owner.id)||!"babric".equals(owner.kind)
                ||owner.jar==null||owner.jar.length()!=LENGTH)return false;
        try(var in=Files.newInputStream(owner.jar.toPath())) {
            var digest=MessageDigest.getInstance("SHA-256");byte[] b=new byte[32768];long count=0;
            for(int n;(n=in.read(b))!=-1;){count+=n;if(count>LENGTH)return false;digest.update(b,0,n);}
            return count==LENGTH&&SHA.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    private static synchronized Session getSession(ClassLoader source){
        Session s=active;if(s!=null&&s.source==source)return s;
        if(!verified(source))return null;
        if(s!=null)throw new IllegalStateException("Another Station biome source is active");
        active=new Session(source);return active;
    }
    private static Session requireSource(Class<?> caller){Session s=getSession(caller.getClassLoader());if(s==null)throw new IllegalStateException("No reviewed original Station biome feature API");return s;}
    public static void add(BiomeGenBase biome,WorldGenerator feature,Class<?> caller){
        Session s=requireSource(caller);Objects.requireNonNull(feature);synchronized(s){
            List<WorldGenerator> list=s.list(biome);if(list.size()>=256)throw new IllegalStateException("Station biome feature limit");list.add(feature);
        }
    }


    @SuppressWarnings({"rawtypes","unchecked"})
    public static void addSpawn(BiomeGenBase biome,Class<?> type,int weight,int kind,Class<?> caller){
        Session s=requireSource(caller);Objects.requireNonNull(biome);Objects.requireNonNull(type);
        var category=switch(kind){case 0->net.minecraft.core.enums.MobCategory.MONSTER;case 1->net.minecraft.core.enums.MobCategory.CREATURE;case 2->net.minecraft.core.enums.MobCategory.WATER_CREATURE;default->throw new IllegalArgumentException("Unknown source biome spawn category");};
        if(weight<=0||weight>1_000_000||!net.minecraft.core.entity.Mob.class.isAssignableFrom(type)||!category.getBaseClass().isAssignableFrom(type)||java.lang.reflect.Modifier.isAbstract(type.getModifiers()))throw new IllegalArgumentException("Invalid original source biome spawn entry: "+type.getName()+" weight="+weight);
        var owner=BridgeRuntime.ownerOfClass(type.getName());
        if(type.getClassLoader()==s.source){if(owner==null||owner.classLoader!=s.source||!"babric".equals(owner.kind))throw new IllegalArgumentException("Unowned source biome entity: "+type.getName());}
        else if(net.minecraft.core.entity.EntityDispatcher.getInstance().entryForClass(type.asSubclass(net.minecraft.core.entity.Entity.class))==null)throw new IllegalArgumentException("Foreign unregistered biome entity: "+type.getName());
        var entry=new net.minecraft.core.entity.SpawnListEntry(type.asSubclass(net.minecraft.core.entity.Entity.class),weight);
        java.util.List sourceList=switch(kind){case 0->biome.spawnableMonsterList;case 1->biome.spawnableCreatureList;case 2->biome.spawnableWaterCreatureList;default->throw new AssertionError();};
        synchronized(s){if(s.spawns.size()>=256)throw new IllegalStateException("Station biome spawn registration limit");sourceList.add(entry);s.spawns.add(new SourceSpawn(biome,category,entry,sourceList));}
        Logger.info("[stationapi] Original source biome spawn "+biomeName(biome)+" / "+category+" "+type.getName()+" weight="+weight);
    }
    public static List<net.minecraft.core.entity.SpawnListEntry> spawnList(World world,net.minecraft.core.world.biome.Biome biome,net.minecraft.core.enums.MobCategory category,List<net.minecraft.core.entity.SpawnListEntry> input){
        Session s=active;if(s==null||world==null||biome==null||input==null)return input;
        Dimension dimension=world.getDimension();if(dimension!=Dimension.OVERWORLD&&dimension!=Dimension.NETHER)return input;



        String key=biome.getRegistryKey();if(key==null||!key.startsWith("minecraft:"))return input;
        BiomeGenBase family=key.startsWith("minecraft:nether.")?BiomeGenBase.hell:LegacyBiomeResolver.betaFamilyFor(biome);if(family==null||((family==BiomeGenBase.hell)!=(dimension==Dimension.NETHER)))return input;
        synchronized(s){
            List<net.minecraft.core.entity.SpawnListEntry> result=null;long total=0;for(var entry:input)if(entry!=null)total+=Math.max(0,entry.spawnFrequency);
            for(var rule:s.spawns){if(rule.category!=category||rule.biome!=family||net.minecraft.core.entity.EntityDispatcher.getInstance().entryForClass(rule.entry.entityClass)==null)continue;
                if(total+rule.entry.spawnFrequency>Integer.MAX_VALUE)continue;
                if(result==null)result=new ArrayList<>(input);result.add(rule.entry);total+=rule.entry.spawnFrequency;
            }
            return result==null?input:Collections.unmodifiableList(result);
        }
    }
    public static List<WorldGenerator> get(BiomeGenBase biome,Class<?> caller){Session s=requireSource(caller);synchronized(s){return s.list(biome);}}


    public static String biomeName(BiomeGenBase b){
        Objects.requireNonNull(b);
        if(b==BiomeGenBase.rainforest)return "Rainforest";if(b==BiomeGenBase.swampland)return "Swampland";
        if(b==BiomeGenBase.seasonalForest)return "Seasonal Forest";if(b==BiomeGenBase.forest)return "Forest";
        if(b==BiomeGenBase.savanna)return "Savanna";if(b==BiomeGenBase.shrubland)return "Shrubland";
        if(b==BiomeGenBase.taiga)return "Taiga";if(b==BiomeGenBase.desert)return "Desert";if(b==BiomeGenBase.plains)return "Plains";
        if(b==BiomeGenBase.tundra)return "Tundra";if(b==BiomeGenBase.iceDesert)return "Ice Desert";
        if(b==BiomeGenBase.hell)return "Hell";if(b==BiomeGenBase.sky)return "Sky";return b.biomeName;
    }
    static void prepare(ClassLoader source)throws ReflectiveOperationException{
        Session s=getSession(source);if(s==null)return;synchronized(s){
            if(s.hooks!=null)return;
            Class<?> type=Class.forName(EVENT,true,source),station=Class.forName(API+"StationAPI",true,source),base=Class.forName("net.mine_diver.unsafeevents.Event",true,source),bus=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
            if(type.getClassLoader()!=source)throw new IllegalStateException("Foreign source BiomeModificationEvent");
            Method builder=type.getMethod("builder");Class<?> b=builder.getReturnType();
            s.hooks=new Hooks(station.getField("EVENT_BUS").get(null),builder,bus.getMethod("post",base),b.getMethod("build"),b.getMethod("biome",BiomeGenBase.class),b.getMethod("world",World.class));




            if(BiomeGenBase.iceDesert!=null&&BiomeGenBase.iceDesert==BiomeGenBase.tundra){
                s.originalIce=BiomeGenBase.iceDesert;s.splitIce=new BiomeGenBase("Ice Desert",s.originalIce.btaBiome);BiomeGenBase.iceDesert=s.splitIce;
            }
            Logger.info("[stationapi] Original BiomeModificationEvent and biome feature API ready");
        }
    }
    static void release(ClassLoader source){
        Session s;synchronized(LegacyStationBiomeFeatures.class){s=active;if(s==null||s.source!=source)return;active=null;}
        synchronized(s){if(s.splitIce!=null&&BiomeGenBase.iceDesert==s.splitIce)BiomeGenBase.iceDesert=s.originalIce;for(var rule:s.spawns)rule.sourceList.removeIf(entry->entry==rule.entry);s.spawns.clear();s.features.clear();s.initialized.clear();s.failed.clear();s.pendingPlants.clear();s.supportMethods.clear();}
    }
    static boolean ready(){Session s=active;return s!=null&&s.hooks!=null&&!s.inactive;}


    static boolean loaded(World w,int x,int z){var scope=DECORATING.get();return w==null||!LegacyStationWorldGen.decorating(w)&&(scope==null||scope.world!=w)||w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16));}
    private static Optional<Method> supportMethod(Session s,Class<?> type){
        Optional<Method> known=s.supportMethods.get(type);if(known!=null)return known;
        Method found=null;for(Class<?> c=type;c!=null&&c.getClassLoader()==s.source;c=c.getSuperclass())try{
            Method m=c.getDeclaredMethod("canPlantOnTop",int.class);
            if(m.getReturnType()==boolean.class&&!java.lang.reflect.Modifier.isStatic(m.getModifiers())){m.setAccessible(true);found=m;}
            break;
        }catch(NoSuchMethodException absent){}
        known=Optional.ofNullable(found);s.supportMethods.put(type,known);return known;
    }


    static void recordPlacement(World w,TilePos pos,net.minecraft.core.block.Block<?> block){
        PlacementScope scope=DECORATING.get();if(scope==null||scope.world!=w||scope.plants.size()>=4096)return;
        Session s=scope.session;
        try{
            Object token=block.getLogic();if(!(token instanceof net.minecraft.src.Block))token=com.legacybridge.LegacyContentRegistry.shimOf(block);
            if(!(token instanceof net.minecraft.src.Block plant)||plant.handle()!=block||!LegacyStationContent.namedBlock(plant)||plant.getClass().getClassLoader()!=s.source)return;
            var support=supportMethod(s,plant.getClass());if(support.isEmpty())return;
            int ground=LegacyEngineBridge.getBlockId(w,pos.x(),pos.y()-1,pos.z());
            if(Boolean.TRUE.equals(support.get().invoke(plant,ground)))scope.plants.add(new PlantPlacement(new TilePos(pos.x(),pos.y(),pos.z()),block,plant,support.get()));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){if(!s.supportFailureLogged){s.supportFailureLogged=true;Logger.warn("[stationapi] Source plant support observation unavailable: "+failure);}}
    }



    static void finish(Chunk chunk){
        Session s=active;if(s==null||chunk==null||chunk.world==null)return;
        List<PlantPlacement> list;synchronized(s){list=s.pendingPlants.remove(chunk);}if(list==null)return;
        World w=chunk.world;int removed=0;
        for(PlantPlacement p:list)try{
            if(!w.isChunkLoaded(Math.floorDiv(p.pos.x(),16),Math.floorDiv(p.pos.z(),16))||w.getBlockType(p.pos)!=p.nativeBlock)continue;
            int ground=LegacyEngineBridge.getBlockId(w,p.pos.x(),p.pos.y()-1,p.pos.z());
            if(Boolean.FALSE.equals(p.support.invoke(p.sourceBlock,ground))&&w.getBlockType(p.pos)==p.nativeBlock&&w.setBlockTypeDataRaw(p.pos,Blocks.AIR,0)){
                w.markBlockNeedsUpdate(p.pos);var actual=w.getChunk(p.pos);if(actual!=null)actual.isModified=true;removed++;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){if(!s.supportFailureLogged){s.supportFailureLogged=true;Logger.warn("[stationapi] Source plant post-decoration support check unavailable: "+failure);}}
        if(removed>0)Logger.info("[stationapi] Removed "+removed+" source plants invalidated by native decoration at "+chunk.pos);
    }
    private static List<BiomeGenBase> stock(Dimension dimension){
        if(dimension==Dimension.NETHER)return Arrays.asList(BiomeGenBase.hell);
        if(dimension!=Dimension.OVERWORLD)return List.of();

        return Arrays.asList(BiomeGenBase.rainforest,BiomeGenBase.swampland,BiomeGenBase.seasonalForest,BiomeGenBase.forest,BiomeGenBase.savanna,BiomeGenBase.shrubland,BiomeGenBase.taiga,BiomeGenBase.desert,BiomeGenBase.plains,BiomeGenBase.iceDesert,BiomeGenBase.tundra);
    }
    private static void register(Session s,World w)throws ReflectiveOperationException{
        Dimension dimension=w.getDimension();if(!s.initialized.add(dimension))return;Hooks h=s.hooks;
        String provider=dimension==Dimension.NETHER?"NetherBiomeProviderImpl":"OverworldBiomeProviderImpl";
        Class<?> type=Class.forName("net.modificationstation.stationapi.impl.worldgen."+provider,true,s.source);
        Object actual=type.getMethod("getInstance").invoke(null);Object found=type.getMethod("getBiomes").invoke(actual);
        if(!(found instanceof Collection<?> declared))throw new IllegalStateException("Original source biome provider returned no collection");
        int events=0,features=0;Set<BiomeGenBase> seen=Collections.newSetFromMap(new IdentityHashMap<>());
        for(BiomeGenBase b:stock(dimension)){
            if(b==null||!declared.contains(b)||!seen.add(b))continue;
            Object builder=h.builder.invoke(null);h.biome.invoke(builder,b);h.world.invoke(builder,w);Object event=h.build.invoke(builder);
            if(h.post.invoke(h.bus,event)!=event)throw new IllegalStateException("Unexpected source BiomeModificationEvent result");
            events++;features+=s.list(b).size();Logger.info("[stationapi] Original biome event "+biomeName(b)+" features="+s.list(b).size());
        }
        Logger.info("[stationapi] Original source biome feature registration in dimension "+dimension.id+": "+events+" stock biome events, "+features+" source feature registrations");
    }


    static void initialize(World w){
        Session s=active;if(s==null||s.hooks==null||s.inactive||w==null)return;
        Dimension dim=w.getDimension();if(dim!=Dimension.OVERWORLD&&dim!=Dimension.NETHER)return;
        synchronized(s){try{register(s,w);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){s.inactive=true;Logger.error("[stationapi] Original source biome initialization failed for native dimension "+dim.id,failure);}}
    }
    static void decorate(Chunk chunk)throws ReflectiveOperationException{
        Session s=active;if(s==null||s.hooks==null||s.inactive||chunk==null||chunk.world==null)return;
        World w=chunk.world;Dimension dim=w.getDimension();if(dim!=Dimension.OVERWORLD&&dim!=Dimension.NETHER)return;
        synchronized(s){
            try{register(s,w);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){s.inactive=true;throw failure;}
            int cx=chunk.pos.x,cz=chunk.pos.z,x=(cx<<4)|8,z=(cz<<4)|8;
            BiomeGenBase biome=LegacyBiomeResolver.betaFamilyFor(w.getBiomeProvider().getBiome(x+8,0,z+8));
            if(biome==null||!s.features.containsKey(biome))return;
            List<WorldGenerator> list=s.list(biome);List<WorldGenerator> snapshot;
            synchronized(list){if(list.isEmpty())return;if(list.size()>256)throw new IllegalStateException("Station biome feature limit");snapshot=new ArrayList<>(list);}




            for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)if(!w.isChunkLoaded(cx+dx,cz+dz))return;
            int y=w.getHeightValue(x,z);long seed=w.getRandomSeed();Random random=new Random(seed);
            long dx=(random.nextLong()>>1)<<1|1,dz=(random.nextLong()>>1)<<1|1;
            random.setSeed(((long)cx*dx+(long)cz*dz)^seed);
            List<PlantPlacement> plants=new ArrayList<>();DECORATING.set(new PlacementScope(w,s,plants));
            try{for(WorldGenerator feature:snapshot){
                if(feature==null||s.failed.contains(feature))continue;
                try{feature.generate(w,random,x,y,z);}catch(RuntimeException|LinkageError failure){
                    if(s.failed.add(feature))Logger.error("[stationapi] Original biome feature disabled: "+feature.getClass().getName()+": "+failure,failure);
                }
            }}finally{DECORATING.remove();if(!plants.isEmpty())s.pendingPlants.put(chunk,List.copyOf(plants));}
        }
    }
}
