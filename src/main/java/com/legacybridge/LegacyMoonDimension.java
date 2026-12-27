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



public final class LegacyMoonDimension {
    public static final int ID=107;
    private static volatile Dimension dimension;
    private static LegacyModContainer owner;
    private static ClassLoader loader;
    private static Block<?> portal;
    private static Biome nativeBiome;
    private static final WeakHashMap<World,WorldChunkManager> biomes=new WeakHashMap<>();
    private LegacyMoonDimension(){}
    static Class<?> original(String n)throws ReflectiveOperationException{return Class.forName(n,true,loader);}
    private static Field declared(Class<?> cls,String n)throws ReflectiveOperationException{Field f=cls.getDeclaredField(n);f.setAccessible(true);return f;}
    public static boolean active(){return dimension!=null;}
    public static Dimension registeredDimension(){return dimension;}
    public static boolean isPortal(Block<?> b){return portal!=null&&b==portal;}
    public static int logicalDimension(int nativeId){return nativeId==ID?2:nativeId;}
    private static Block<?> actualBlock(String name)throws ReflectiveOperationException{
        Object identity=original("mod_MoonDimension").getField(name).get(null);
        for(var e:LegacyContentRegistry.blocks())if(e.registered&&e.shimBlock==identity&&e.btaBlock instanceof Block<?> b)return b;
        throw new IllegalStateException("Moon missing original block "+name);
    }
    public static synchronized void register(){
        if(active())return;
        for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(m.getClass().getName().equals("mod_MoonDimension")){owner=c;loader=m.getClass().getClassLoader();break;}
        if(loader==null)return;
        BridgeRuntime.pushOwner(owner);
        try{
            portal=actualBlock("mPort");original("ChunkProviderMoon");original("WorldProviderMoon");original("TeleporterMoon");original("WorldChunkManagerMoon");
            if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Moon native ID already occupied: "+ID);
            nativeBiome=Biomes.register("legacybridge:moon.lunar",new Biome("moon.lunar").withDebugColor(11184810).withBlockedWeathers(new net.minecraft.core.world.weather.Weather[]{Weathers.OVERWORLD_RAIN,Weathers.OVERWORLD_SNOW,Weathers.OVERWORLD_STORM,Weathers.OVERWORLD_FOG}));
            var type=WorldTypes.register("legacybridge:moon",new Type());var d=new Dimension("moon",Dimension.OVERWORLD,1f,null,type);Dimension.registerDimension(ID,d);dimension=d;
            LegacyContentRegistry.putTranslation("dimension.moon.name","Moon");
            Logger.info("[Moon] original MoonDimension provider linked to native persistent dimension "+ID);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Moon provider unavailable",e);}finally{BridgeRuntime.popOwner();}
    }
    public static synchronized WorldChunkManager originalBiomes(World world){
        if(!active()||world.getDimension()!=dimension)return null;
        return biomes.computeIfAbsent(world,w->{try{
            var b=(BiomeGenBase)original("mod_MoonDimension").getField("moonBiome").get(null);
            return (WorldChunkManager)original("WorldChunkManagerMoon").getConstructor(BiomeGenBase.class,double.class,double.class).newInstance(b,0.5d,0d);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Moon source biome missing",e);}});
    }


    public static java.util.List<net.minecraft.core.entity.SpawnListEntry> spawnList(World world,net.minecraft.core.enums.MobCategory category){
        WorldChunkManager manager=originalBiomes(world);if(manager==null)return null;
        BiomeGenBase biome=manager.getBiomeGenAt(0,0);if(biome==null)return java.util.List.of();
        java.util.List<?> source=switch(category){case MONSTER->biome.spawnableMonsterList;case CREATURE->biome.spawnableCreatureList;case WATER_CREATURE->biome.spawnableWaterCreatureList;case AMBIENT->java.util.List.of();};
        java.util.List<net.minecraft.core.entity.SpawnListEntry> out=new java.util.ArrayList<>();
        if(source!=null)for(Object x:source)if(x instanceof net.minecraft.core.entity.SpawnListEntry e&&e.spawnFrequency>0&&e.entityClass!=null&&net.minecraft.core.entity.Mob.class.isAssignableFrom(e.entityClass)&&net.minecraft.core.entity.EntityDispatcher.getInstance().entryForClass(e.entityClass)!=null)out.add(e);
        return out;
    }
    private static final Map<net.minecraft.core.entity.player.Player,Integer> oxygen=new WeakHashMap<>();
    public static boolean lunar(net.minecraft.core.entity.Entity e){return e!=null&&e.world!=null&&active()&&e.world.getDimension()==dimension;}
    public static boolean sheltered(net.minecraft.core.entity.player.Player p){
        if(!lunar(p))return false;
        BridgeRuntime.pushOwner(owner);try{
            return Boolean.TRUE.equals(original("mod_MoonDimension").getMethod("inTent",World.class,int.class,int.class,int.class)
                .invoke(null,p.world,(int)p.x,(int)p.y-1,(int)p.z));
        }catch(ReflectiveOperationException e){Logger.warn("[Moon] original tent query "+e);return false;}finally{BridgeRuntime.popOwner();}
    }
    public static synchronized int oxygen(net.minecraft.core.entity.player.Player p){return oxygen.getOrDefault(p,100);}
    public static synchronized void playerTick(net.minecraft.core.entity.player.Player p){
        if(p==null)return;if(!lunar(p)){oxygen.remove(p);return;}
        if(!p.isAlive()){oxygen.remove(p);return;}if(sheltered(p))return;
        int air=oxygen.getOrDefault(p,100);
        BridgeRuntime.pushOwner(owner);try{
            var fields=new String[]{"mHelm","mJacket","mPants","mBoots"};
            var slots=new net.minecraft.core.enums.HumanArmorShape[]{net.minecraft.core.enums.HumanArmorShape.HEAD,net.minecraft.core.enums.HumanArmorShape.CHEST,net.minecraft.core.enums.HumanArmorShape.LEGS,net.minecraft.core.enums.HumanArmorShape.BOOTS};
            boolean suit=true;for(int i=0;i<4;i++){var st=p.getItemInArmorSlot(slots[i]);Object item=original("mod_MoonDimension").getField(fields[i]).get(null);var registered=LegacyContentRegistry.itemOf(item);Object actual=registered==null?item:registered.btaItem;if(st==null||st.getItem()!=actual){suit=false;break;}}
            if(suit)air=100;
        }catch(ReflectiveOperationException e){Logger.warn("[Moon] original suit query "+e);}finally{BridgeRuntime.popOwner();}
        air--;com.legacybridge.bridge.LegacyEntityBridge.legacySetAir(p,3*air);
        if(air==-5){air=0;for(int i=0;i<8;i++)p.hurt(null,2,net.minecraft.core.util.helper.DamageType.GENERIC);}
        oxygen.put(p,air);
    }
    private static float[] ramp(){float[] r=new float[32];for(int i=0;i<32;i++){float k=1f-Math.min(i,15)/15f;r[i]=(1f-k)/(k*3f+1f)*.9f+.1f;}return r;}
    private static final class Type extends WorldTypeEmpty{
        Type(){super(WorldType.Properties.of("moon").bounds(0,127,0).portalBounds(1,125).withNoAurora().brightnessRamp(ramp()));}
        @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w,new Provider(w));}
        @Override public BiomeProvider createBiomeProvider(World w){return new BiomeProviderSingleBiome(w,nativeBiome,0.5d,0d,1d);}
        @Override public Biome[] allBiomes(){return new Biome[]{nativeBiome};}
        @Override public float getCelestialAngle(World w,long tick,float partial){return .5f;}
    }
    private record MangoArrays(Chunk chunk,byte[] low,byte[] high){}
    private static final ThreadLocal<MangoArrays> mangoArrays=new ThreadLocal<>();
    public static byte[] mangoLow(Chunk c){var a=mangoArrays.get();if(a==null||a.chunk()!=c)throw new IllegalStateException("Mango Moon array outside generation scope");return a.low();}
    public static byte[] mangoHigh(Chunk c){var a=mangoArrays.get();if(a==null||a.chunk()!=c)throw new IllegalStateException("Mango Moon array outside generation scope");return a.high();}
    private static final class Provider{
        final World world;final IChunkProvider source;final Random random;final Method shape,caveGenerate;final Object caves;final int[] idMap=new int[65536];final boolean mango;
        Provider(World w){world=w;Arrays.fill(idMap,-1);BridgeRuntime.pushOwner(owner);try{
            Class<?> type=original("ChunkProviderMoon");source=(IChunkProvider)type.getConstructor(World.class,long.class).newInstance(w,w.getRandomSeed());random=(Random)declared(type,"moonRand").get(source);caves=declared(type,"caveGen").get(source);
            boolean extended=false;Method sh;
            try{sh=type.getMethod("generateTerrain",int.class,int.class,byte[].class);}catch(NoSuchMethodException absent){sh=type.getMethod("generateTerrain",int.class,int.class,Chunk.class);extended=true;}
            shape=sh;mango=extended;caveGenerate=caves.getClass().getMethod("generate",IChunkProvider.class,World.class,int.class,int.class,extended?Chunk.class:byte[].class);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original MoonDimension generator unavailable",e);}finally{BridgeRuntime.popOwner();}}
        synchronized ChunkGeneratorResult generate(Chunk c){BridgeRuntime.pushOwner(owner);try{
            int x=c.pos.x(),z=c.pos.z();random.setSeed(x*341873128712L+z*132897987541L);byte[] data=new byte[32768],high=mango?new byte[32768]:null;
            if(mango){mangoArrays.set(new MangoArrays(c,data,high));try{shape.invoke(source,x,z,c);caveGenerate.invoke(caves,source,world,x,z,c);}finally{mangoArrays.remove();}}
            else{shape.invoke(source,x,z,data);caveGenerate.invoke(caves,source,world,x,z,data);}
            var r=new ChunkGeneratorResult();for(int bx=0;bx<16;bx++)for(int bz=0;bz<16;bz++)for(int y=0;y<128;y++){
                int i=(bx*16+bz)*128+y;int legacy=(data[i]&255)|(high==null?0:(high[i]&255)<<8);if(legacy==0)continue;int id=idMap[legacy];if(id<0)id=idMap[legacy]=LegacyIdMap.blockBtaForOwner(owner.id,legacy);if(id==0||Blocks.getBlock(id)==null)throw new IllegalStateException("Moon unmapped terrain ID "+legacy);r.setBlock(bx,y,bz,id);
            }return r;
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Original Moon terrain failed",ex);}finally{BridgeRuntime.popOwner();}}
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
            if(p==null){Object t=original("TeleporterMoon").getConstructor().newInstance();Method create=t.getClass().getMethod("func_4108_c",World.class,Entity.class);create.invoke(t,w,e);p=nearest(w,e,32);}
            if(p==null)throw new IllegalStateException("Original Moon teleporter did not build a valid cheese portal");
            int x=p.x(),y=p.y(),z=p.z();double xx=x+.5,zz=z+.5;
            if(isPortal(w.getBlockType(new TilePos(x-1,y,z))))xx-=.5;if(isPortal(w.getBlockType(new TilePos(x+1,y,z))))xx+=.5;
            if(isPortal(w.getBlockType(new TilePos(x,y,z-1))))zz-=.5;if(isPortal(w.getBlockType(new TilePos(x,y,z+1))))zz+=.5;
            e.moveTo(xx,y+.5,zz,e.yRot,0);e.xd=e.yd=e.zd=0;return true;
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Moon source portal travel failed",ex);}finally{BridgeRuntime.popOwner();}
    }
}
