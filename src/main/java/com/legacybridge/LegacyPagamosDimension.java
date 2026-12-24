package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.World;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.biome.Biomes;
import net.minecraft.core.world.biome.provider.BiomeProvider;
import net.minecraft.core.world.biome.provider.BiomeProviderSingleBiome;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.*;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.type.*;
import net.minecraft.core.world.weather.Weathers;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.IChunkProvider;
import net.minecraft.src.WorldChunkManager;

                                                                                      
                                                                                     
public final class LegacyPagamosDimension {
    public static final int ID=106;
    private static volatile Dimension dimension;
    private static LegacyModContainer owner;
    private static ClassLoader loader;
    private static Block<?> portal;
    private static Biome nativeBiome;
    private static final WeakHashMap<World,WorldChunkManager> biomes=new WeakHashMap<>();
    private LegacyPagamosDimension(){}
    static Class<?> original(String n)throws ReflectiveOperationException{return Class.forName(n,true,loader);}
    private static Field declared(Class<?> cls,String n)throws ReflectiveOperationException{Field f=cls.getDeclaredField(n);f.setAccessible(true);return f;}
    public static boolean active(){return dimension!=null;}
    public static Dimension registeredDimension(){return dimension;}
    public static boolean isPortal(Block<?> b){return portal!=null&&b==portal;}
    public static int logicalDimension(int nativeId){return nativeId==ID?-2:nativeId;}
    private static Block<?> actualBlock(String name)throws ReflectiveOperationException{
        Object identity=original("mod_IceMod").getField(name).get(null);
        for(var e:LegacyContentRegistry.blocks())if(e.registered&&e.shimBlock==identity&&e.btaBlock instanceof Block<?> b)return b;
        throw new IllegalStateException("Pagamos missing original block "+name);
    }
    public static synchronized void register(){
        if(active())return;
        for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_IceMod")){owner=c;loader=m.getClass().getClassLoader();break;}
        if(loader==null)return;
        BridgeRuntime.pushOwner(owner);
        try{
            portal=actualBlock("portalice");original("ChunkProviderIce");original("WorldProviderIce");original("TeleporterIce");original("WorldChunkManagerIce");
            if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Pagamos native ID already occupied: "+ID);
            nativeBiome=Biomes.register("legacybridge:pagamos.iced_hell",new Biome("pagamos.iced_hell").withDebugColor(16772499).withBlockedWeathers(new net.minecraft.core.world.weather.Weather[]{Weathers.OVERWORLD_RAIN,Weathers.OVERWORLD_SNOW,Weathers.OVERWORLD_STORM,Weathers.OVERWORLD_FOG}));
            var type=WorldTypes.register("legacybridge:pagamos",new Type());var d=new Dimension("pagamos",Dimension.OVERWORLD,1f,null,type);Dimension.registerDimension(ID,d);dimension=d;
            LegacyContentRegistry.putTranslation("dimension.pagamos.name","Pagamos");
            Logger.info("[Pagamos] original IceMod provider linked to native persistent dimension "+ID);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Pagamos provider unavailable",e);}finally{BridgeRuntime.popOwner();}
    }
    public static synchronized WorldChunkManager originalBiomes(World world){
        if(!active()||world.getDimension()!=dimension)return null;
        return biomes.computeIfAbsent(world,w->{try{
            var b=(BiomeGenBase)original("mod_IceMod").getField("HellIce").get(null);
            return (WorldChunkManager)original("WorldChunkManagerIce").getConstructor(BiomeGenBase.class,double.class,double.class).newInstance(b,1d,0d);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Pagamos source biome missing",e);}});
    }
                                                                           
                                                                                  
    public static java.util.List<net.minecraft.core.entity.SpawnListEntry> spawnList(World world,net.minecraft.core.enums.MobCategory category){
        WorldChunkManager manager=originalBiomes(world);if(manager==null)return null;
        BiomeGenBase biome=manager.getBiomeGenAt(0,0);if(biome==null)return java.util.List.of();
        java.util.List<?> source=switch(category){case MONSTER->biome.spawnableMonsterList;case CREATURE->biome.spawnableCreatureList;case WATER_CREATURE->biome.spawnableWaterCreatureList;case AMBIENT->java.util.List.of();};
        java.util.List<net.minecraft.core.entity.SpawnListEntry> out=new java.util.ArrayList<>();
        if(source!=null)for(Object x:source)if(x instanceof net.minecraft.core.entity.SpawnListEntry e&&e.spawnFrequency>0&&e.entityClass!=null&&net.minecraft.core.entity.Mob.class.isAssignableFrom(e.entityClass)&&net.minecraft.core.entity.EntityDispatcher.getInstance().entryForClass(e.entityClass)!=null)out.add(e);
        return out;
    }
    private static float[] ramp(){float[] r=new float[32];for(int i=0;i<32;i++){float k=1f-Math.min(i,15)/15f;r[i]=(1f-k)/(k*3f+1f)*.9f+.1f;}return r;}
    private static final class Type extends WorldTypeEmpty{
        Type(){super(WorldType.Properties.of("pagamos").bounds(0,127,0).portalBounds(1,125).withCeiling().withNoAurora().brightnessRamp(ramp()));}
        @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w,new Provider(w));}
        @Override public BiomeProvider createBiomeProvider(World w){return new BiomeProviderSingleBiome(w,nativeBiome,1d,0d,1d);}
        @Override public Biome[] allBiomes(){return new Biome[]{nativeBiome};}
        @Override public float getCelestialAngle(World w,long tick,float partial){return .5f;}
    }
    private static final class Provider{
        final World world;final IChunkProvider source;final Random random;final Method shape,surface,caveGenerate;final Object caves;final int[] idMap=new int[256];
        Provider(World w){world=w;Arrays.fill(idMap,-1);BridgeRuntime.pushOwner(owner);try{
            Class<?> type=original("ChunkProviderIce");source=(IChunkProvider)type.getConstructor(World.class,long.class).newInstance(w,w.getRandomSeed());random=(Random)declared(type,"hellRNG").get(source);shape=type.getMethod("func_4059_a",int.class,int.class,byte[].class);surface=type.getMethod("func_4058_b",int.class,int.class,byte[].class);caves=declared(type,"field_4159_s").get(source);caveGenerate=caves.getClass().getMethod("generate",IChunkProvider.class,World.class,int.class,int.class,byte[].class);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original IceMod generator unavailable",e);}finally{BridgeRuntime.popOwner();}}
        synchronized ChunkGeneratorResult generate(Chunk c){BridgeRuntime.pushOwner(owner);try{
            int x=c.pos.x(),z=c.pos.z();random.setSeed(x*341873128712L+z*132897987541L);byte[] data=new byte[32768];shape.invoke(source,x,z,data);surface.invoke(source,x,z,data);caveGenerate.invoke(caves,source,world,x,z,data);
            var r=new ChunkGeneratorResult();for(int bx=0;bx<16;bx++)for(int bz=0;bz<16;bz++)for(int y=0;y<128;y++){
                int legacy=data[(bx*16+bz)*128+y]&255;if(legacy==0)continue;int id=idMap[legacy];if(id<0)id=idMap[legacy]=LegacyIdMap.blockBtaForOwner(owner.id,legacy);if(id==0||Blocks.getBlock(id)==null)throw new IllegalStateException("Pagamos unmapped terrain ID "+legacy);r.setBlock(bx,y,bz,id);
            }return r;
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Original Pagamos terrain failed",ex);}finally{BridgeRuntime.popOwner();}}
        synchronized void decorate(Chunk c){BridgeRuntime.pushOwner(owner);try{source.populate(source,c.pos.x(),c.pos.z());}finally{BridgeRuntime.popOwner();}}
    }
    private static final class Generator extends ChunkGenerator{
        private final Provider source;
        Generator(World w,Provider source){super(w,source::decorate);this.source=source;}
        @Override protected ChunkGeneratorResult doBlockGeneration(Chunk c){return source.generate(c);}
    }
                                                                           
                                                                            
    private static TilePos nearest(World w,Entity e,int radius){
        int ox=(int)Math.floor(e.x),oz=(int)Math.floor(e.z);TilePos query=new TilePos(0,0,0);TilePos best=null;double distance=Double.MAX_VALUE;
        for(int x=ox-radius;x<=ox+radius;x++)for(int z=oz-radius;z<=oz+radius;z++){
            if(!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))continue;
            for(int y=1;y<127;y++)if(isPortal(w.getBlockType(query.set(x,y,z)))&&!isPortal(w.getBlockType(query.set(x,y-1,z)))){
                double d=(x+.5-e.x)*(x+.5-e.x)+(y+.5-e.y)*(y+.5-e.y)+(z+.5-e.z)*(z+.5-e.z);
                if(d<distance){distance=d;best=new TilePos(x,y,z);}
            }
        }return best;
    }
    public static boolean teleport(World w,Entity e,Dimension old,Dimension target){
        if(!active()||(old!=dimension&&target!=dimension))return false;
        BridgeRuntime.pushOwner(owner);try{
                                                                                        
            w.getChunkFromChunkCoords(Math.floorDiv((int)Math.floor(e.x),16),Math.floorDiv((int)Math.floor(e.z),16));
            TilePos p=nearest(w,e,128);
            if(p==null){Object t=original("TeleporterIce").getConstructor().newInstance();Method create=t.getClass().getMethod("func_4108_c",World.class,Entity.class);create.invoke(t,w,e);p=nearest(w,e,32);}
            if(p==null)throw new IllegalStateException("Original Pagamos teleporter did not build a valid snow portal");
            int x=p.x(),y=p.y(),z=p.z();double xx=x+.5,zz=z+.5;
            if(isPortal(w.getBlockType(new TilePos(x-1,y,z))))xx-=.5;if(isPortal(w.getBlockType(new TilePos(x+1,y,z))))xx+=.5;
            if(isPortal(w.getBlockType(new TilePos(x,y,z-1))))zz-=.5;if(isPortal(w.getBlockType(new TilePos(x,y,z+1))))zz+=.5;
            e.moveTo(xx,y+.5,zz,e.yRot,0);e.xd=e.yd=e.zd=0;return true;
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Pagamos source portal travel failed",ex);}finally{BridgeRuntime.popOwner();}
    }
}
