package com.legacybridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.biome.Biomes;
import net.minecraft.core.world.biome.provider.BiomeProvider;
import net.minecraft.core.world.biome.provider.BiomeProviderSingleBiome;
import net.minecraft.core.world.weather.Weathers;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import net.minecraft.core.world.generate.chunk.ChunkGeneratorResult;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.type.WorldType;
import net.minecraft.core.world.type.WorldTypeEmpty;
import net.minecraft.core.world.type.WorldTypes;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.IChunkProvider;
import net.minecraft.src.WorldChunkManager;



public final class LegacyAetherDimension {
    public static final int ID=3;
    private static volatile Dimension dimension;
    private static Biome nativeBiome;
    private static Field currentBossField;
    private static LegacyModContainer owner;
    private static ClassLoader loader;
    private static Block<?> portal;
    private static final WeakHashMap<World,WorldChunkManager> biomes=new WeakHashMap<>();
    private LegacyAetherDimension(){}
    private static Class<?> original(String n) throws ReflectiveOperationException {return Class.forName(n,true,loader);}
    private static void withOwner(Runnable task) {
        BridgeRuntime.pushOwner(owner);
        try{ task.run(); } finally {BridgeRuntime.popOwner();}
    }
    private static Field declared(Class<?> cls,String n)throws ReflectiveOperationException{
        Field f=cls.getDeclaredField(n);f.setAccessible(true);return f;
    }
    private static Block<?> actualBlock(String name)throws ReflectiveOperationException{
        Object identity=original("AetherBlocks").getField(name).get(null);
        for(var entry:LegacyContentRegistry.blocks()) if(entry.registered&&entry.shimBlock==identity&&entry.btaBlock instanceof Block<?> b)return b;
        throw new IllegalStateException("Aether missing original block "+name);
    }
    public static void register(){
        if(dimension!=null)return;
        for(var c:LegacyModManager.loaded()) for(Object m:c.baseMods) if(m.getClass().getName().equals("mod_Aether")){
            owner=c;loader=m.getClass().getClassLoader();break;
        }
        if(loader==null)return;
        try{
            portal=actualBlock("Portal");
            try{currentBossField=original("mod_Aether").getField("currentBoss");}
            catch(NoSuchFieldException absent){}

            Class<?> provider = original("WorldProviderAether"); original("WorldChunkManagerAether"); original("ChunkProviderAether");original("TeleporterAether");
            if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Native dimension ID 3 already belongs to another mod");
            Object descriptor = provider.getConstructor().newInstance();
            boolean respawn = (Boolean)provider.getMethod("canRespawnHere").invoke(descriptor);
            Method celestial = provider.getMethod("calculateCelestialAngle",long.class,float.class);


            nativeBiome=Biomes.register("legacybridge:aether",new AetherBiome()
                    .withDebugColor(0xC0C0FF).withPlacementDefaults(1f,0f,1f)
                    .withBlockedWeathers(Weathers.OVERWORLD_RAIN,Weathers.OVERWORLD_STORM,Weathers.OVERWORLD_SNOW,Weathers.OVERWORLD_FOG));
            LegacyContentRegistry.putTranslation("biome.aether","Aether");
            WorldType type=WorldTypes.register("legacybridge:aether",new Type(respawn, descriptor, celestial));
            Dimension nativeDim=new Dimension("aether",Dimension.OVERWORLD,1f,null,type);
            Dimension.registerDimension(ID,nativeDim);
            LegacyContentRegistry.putTranslation("dimension.aether.name","Aether");
            dimension=nativeDim;
            LegacyAetherCloudCompat.registerNetworkIdentity(owner,loader);
            System.out.println("[LegacyBridge] Aether original generator linked to native persistent dimension 3");
        }catch(Throwable failure){throw new IllegalStateException("Aether dimension registration failed",failure);}
    }
    public static void clearStaleBoss(World current){


        Field field=currentBossField;if(field==null)return;
        try{Object boss=field.get(null);
            if(boss instanceof Entity e&&(current==null||e.world!=current||e.isRemoved()||
                    (e instanceof net.minecraft.core.entity.Mob mob&&!mob.isAlive())))field.set(null,null);
        }catch(IllegalAccessException e){Logger.warn("[aether] stale boss HUD "+e);currentBossField=null;}
    }
    public static boolean active(){return dimension!=null;}
    public static boolean isAether(Dimension d){return d!=null&&d==dimension;}
    public static boolean isPortal(Block<?> b){return portal!=null&&portal==b;}

    public static boolean touchingPortal(Player p){
        if(p==null||p.world==null||p.vehicle!=null||p.passenger!=null||p.hasNoPhysics())return false;
        for(int x=(int)Math.floor(p.bb.minX+1e-5);x<=(int)Math.floor(p.bb.maxX-1e-5);x++)
        for(int y=(int)Math.floor(p.bb.minY+1e-5);y<=(int)Math.floor(p.bb.maxY-1e-5);y++)
        for(int z=(int)Math.floor(p.bb.minZ+1e-5);z<=(int)Math.floor(p.bb.maxZ-1e-5);z++){
            var pos=new TilePos(x,y,z);
            if(pos.inBounds(p.world)&&p.world.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16))&&isPortal(p.world.getBlockType(pos)))return true;
        }
        return false;
    }
    public static Dimension registeredDimension(){return dimension;}
    public static synchronized WorldChunkManager originalBiomes(World world){
        if(!isAether(world.getDimension()))return null;
        return biomes.computeIfAbsent(world,w->{
            try {
                return (WorldChunkManager)original("WorldChunkManagerAether").getConstructor(double.class).newInstance(1d);
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Aether biome manager unavailable",e);}
        });
    }
    private static final ThreadLocal<Boolean> VOID_RETURN = ThreadLocal.withInitial(()->false);
    public static void beginVoidReturn(){VOID_RETURN.set(true);}
    public static void endVoidReturn(){VOID_RETURN.remove();}
    public static double safeFallArrivalY(World world,double x,double z){
        int surface=world.getHeightValue((int)Math.floor(x),(int)Math.floor(z));
        return Math.max(127d, surface+64d);
    }

    public static boolean teleport(World world, Entity entity, Dimension oldDim, Dimension newDim){
        if(!isAether(oldDim)&&!isAether(newDim))return false;
        if(VOID_RETURN.get()&&isAether(oldDim)&&newDim==Dimension.OVERWORLD){



            entity.moveTo(entity.x,safeFallArrivalY(world,entity.x,entity.z),entity.z,entity.yRot,0f);
            return true;
        }
        withOwner(()->{
            try {
                Object teleporter=original("TeleporterAether").getConstructor().newInstance();
                teleporter.getClass().getMethod("func_4107_a",World.class,Entity.class).invoke(teleporter,world,entity);
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Aether teleporter failed",e);}
        });
        return true;
    }
    public static Biome nativeBiome(){return nativeBiome;}
    private static final class AetherBiome extends Biome {
        AetherBiome(){super("aether");spawnableMonsterList.clear();spawnableCreatureList.clear();spawnableWaterCreatureList.clear();spawnableAmbientCreatureList.clear();}
        @Override public int getSkyColor(float temperature){return 0xC0C0FF;}
    }
    private static final class Type extends WorldTypeEmpty{
        private static WorldType.Properties properties(boolean respawn) {
            WorldType.Properties p = WorldType.Properties.of("aether").bounds(0,127,0).portalBounds(0,127).withNoFloor().withNoAurora();
            if (respawn) p.allowRespawn();
            return p;
        }
        private final Object descriptor;
        private final Method celestial;
        private boolean celestialWarning;
        Type(boolean respawn,Object descriptor,Method celestial){
            super(properties(respawn).brightnessRamp(createLightRamp()));
            this.descriptor=descriptor;this.celestial=celestial;
        }
        @Override public ChunkGenerator createChunkGenerator(World world){return new Generator(world,new Provider(world));}
        @Override public BiomeProvider createBiomeProvider(World world){return new BiomeProviderSingleBiome(world,nativeBiome,1d,0d,1d);}
        @Override public Biome[] allBiomes(){return new Biome[]{nativeBiome};}
        @Override public float getCelestialAngle(World world,long tick,float partialTick){


            try{return ((Number)celestial.invoke(descriptor,tick,partialTick)).floatValue();}
            catch(ReflectiveOperationException|RuntimeException ex){
                if(!celestialWarning){celestialWarning=true;Logger.warn("[aether] original celestial callback unavailable: "+ex);}
                return 0f;
            }
        }
    }
    private static final class Provider{
        final World world;
        final IChunkProvider provider;
        final Method shape,surface;
        final Random random;
        final Object caves;
        final Method caveGenerate;
        final int[] nativeIds=new int[256];
        Provider(World world){
            this.world=world;
            java.util.Arrays.fill(nativeIds,-1);
            try{
                Class<?> cls=original("ChunkProviderAether");
                provider=(IChunkProvider)cls.getConstructor(World.class,long.class).newInstance(world,world.getRandomSeed());
                shape=cls.getMethod("func_28071_a",int.class,int.class,byte[].class,BiomeGenBase[].class,double[].class);
                surface=cls.getMethod("func_28072_a",int.class,int.class,byte[].class,BiomeGenBase[].class);
                random=(Random)declared(cls,"random").get(provider);
                caves=declared(cls,"mapGenCaves").get(provider);
                caveGenerate=caves.getClass().getMethod("generate",IChunkProvider.class,World.class,int.class,int.class,byte[].class);
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Aether ChunkProvider linkage failed",e);}
        }
        synchronized void decorate(Chunk chunk){
            withOwner(()->provider.populate(provider,chunk.pos.x(),chunk.pos.z()));
        }
        synchronized ChunkGeneratorResult generate(Chunk chunk){
            int x=chunk.pos.x(),z=chunk.pos.z();
            ChunkGeneratorResult result=new ChunkGeneratorResult();
            withOwner(()->{
                try{
                    WorldChunkManager manager=originalBiomes(world);
                    if(manager==null)throw new IllegalStateException("Missing Aether biome manager");
                    BiomeGenBase[] grid=manager.loadBlockGeneratorData(null,x*16,z*16,16,16);
                    random.setSeed(x*341873128712L+z*132897987541L);
                    byte[] data=new byte[32768];
                    shape.invoke(provider,x,z,data,grid,manager.temperature);
                    surface.invoke(provider,x,z,data,grid);
                    caveGenerate.invoke(caves,provider,world,x,z,data);
                    for(int bx=0;bx<16;bx++)for(int bz=0;bz<16;bz++)for(int by=0;by<128;by++){
                        int legacy=data[(bx*16+bz)*128+by]&255;
                        if(legacy==0)continue;
                        int nativeId=nativeIds[legacy];
                        if(nativeId<0){
                            int resolved=LegacyIdMap.blockBtaForOwner(owner.id,legacy);
                            nativeId=nativeIds[legacy]=(resolved!=0&&Blocks.getBlock(resolved)!=null)?resolved:0;
                        }
                        if(nativeId==0)throw new IllegalStateException("Unmapped Aether terrain block "+legacy);
                        result.setBlock(bx,by,bz,nativeId);
                    }
                }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Aether terrain generation failed",e);}
            });
            return result;
        }
    }
    private static final class Generator extends ChunkGenerator{
        private final Provider original;
        Generator(World world,Provider original){super(world,original::decorate);this.original=original;}
        @Override protected ChunkGeneratorResult doBlockGeneration(Chunk chunk){return original.generate(chunk);}
    }
}
