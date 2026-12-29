package com.legacybridge.bridge;
import com.legacybridge.*;
import java.util.*;
import java.util.function.Supplier;
import java.lang.reflect.*;
import net.minecraft.src.Block;
import net.minecraft.src.IChunkProvider;
import net.minecraft.src.WorldProvider;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.biome.Biomes;
import net.minecraft.core.world.biome.provider.BiomeProvider;
import net.minecraft.core.world.biome.provider.BiomeProviderSingleBiome;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.ChunkGenerator;
import net.minecraft.core.world.generate.chunk.ChunkGeneratorResult;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.type.WorldType;
import net.minecraft.core.world.type.WorldTypeEmpty;
import net.minecraft.core.world.type.WorldTypes;
public final class LegacyNfcCheeseland {
    public static final int ID=111;
    private static final String NFC="net.newfrontiercraft.nfc.",API="net.modificationstation.stationapi.api.";
    private static LegacyModContainer owner;
    private static volatile Dimension dimension;
    private static Supplier<?> factory;
    private static Method stateBlock,managerInit;
    private static net.minecraft.core.block.Block<?> burnt;
    private static net.minecraft.core.block.Block<?> portal;
    private static Constructor<?> forcer;
    private static Method createPortal;
    private static final ThreadLocal<Capture> CAPTURE=new ThreadLocal<>();
    private record Capture(World world,Chunk chunk,ChunkGeneratorResult result,IdentityHashMap<Object,Integer> ids){}
    private LegacyNfcCheeseland(){}
    public static Dimension registeredDimension(){return dimension;}
    public static boolean active(){return dimension!=null;}
    public static synchronized void register()throws ReflectiveOperationException{
        if(active())return;
        for(var candidate:LegacyModManager.loaded())if(candidate.active()&&LegacyNfcMaterialCompat.verifiedOwner(candidate)){owner=candidate;break;}
        if(owner==null)return;
        if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Cheeseland native dimension ID occupied");
        ClassLoader source=owner.classLoader;BridgeRuntime.pushOwner(owner);
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(source);
        try{
            var chunkType=Class.forName(NFC+"world.gen.dimension.CheeselandChunkSource",false,source);
            if(!Boolean.TRUE.equals(chunkType.getMethod("ll$nativeCheeselandAdapter").invoke(null)))throw new IllegalStateException("Original source Cheeseland adapter not installed");
            var providerType=Class.forName(NFC+"world.gen.dimension.CheeselandDimension",false,source);
            managerInit=providerType.getMethod("registerWorldChunkManager");
            var eventType=Class.forName(API+"event.registry.DimensionRegistryEvent",true,source);
            var station=Class.forName(API+"StationAPI",true,source);
            var base=Class.forName("net.mine_diver.unsafeevents.Event",true,source);
            var busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,source);
            var event=eventType.getConstructor().newInstance();var bus=station.getField("EVENT_BUS").get(null);
            if(busType.getMethod("post",base).invoke(bus,event)!=event)throw new IllegalStateException("Unexpected original Station dimension event");
            var registryType=Class.forName(API+"registry.DimensionRegistry",true,source);
            var identifierType=Class.forName(API+"util.Identifier",false,source);
            var id=Class.forName(NFC+"events.init.DimensionListener",true,source).getField("CHEESELANDS").get(null);
            if(!"nfc:cheeseland".equals(id.toString()))throw new IllegalStateException("Unexpected source Cheeseland identifier");
            var registry=registryType.getField("INSTANCE").get(null);var entry=registryType.getMethod("get",identifierType).invoke(registry,id);
            if(entry==null)throw new IllegalStateException("Original NFC dimension registration missing");
            if(!(registryType.getField("serialView").get(registry) instanceof Map<?,?> serial))throw new IllegalStateException("Original Station dimension numeric registry missing");
            if(serial.containsKey(ID)&&serial.get(ID)!=entry)throw new IllegalStateException("Source Station dimension ID "+ID+" already occupied");
            int originalId=((Number)entry.getClass().getMethod("getLegacyID").invoke(entry)).intValue();
            if(originalId!=ID)registryType.getMethod("remap",int.class,entry.getClass()).invoke(registry,ID,entry);
            factory=(Supplier<?>)entry.getClass().getField("factory").get(entry);
            if(!(factory.get() instanceof WorldProvider probe)||probe.getClass()!=providerType||probe.worldType!=ID)throw new IllegalStateException("Original NFC provider factory or numeric ID mismatch");
            stateBlock=Class.forName(API+"block.BlockState",false,source).getMethod("getBlock");
            Object burned=Class.forName(NFC+"events.init.BlockListener",true,source).getField("burntCheese").get(null);
            if(!(burned instanceof Block shim)||!LegacyStationContent.namedBlock(shim)||shim.handle()==null)throw new IllegalStateException("Original NFC terrain not registered");
            burnt=shim.handle();
            Object sourcePortal=Class.forName(NFC+"events.init.BlockListener",true,source).getField("cheesePortal").get(null);
            if(!(sourcePortal instanceof Block portalShim)||LegacyStationContent.authoredNfcPortalKind(portalShim)!=1||portalShim.handle()==null)throw new IllegalStateException("Original source cheese portal missing");
            portal=portalShim.handle();
            Class<?> typeForcer=Class.forName(NFC+"world.gen.dimension.CheeselandPortalForcer",false,source);
            forcer=typeForcer.getConstructor();createPortal=typeForcer.getMethod("func_4108_c",World.class,net.minecraft.core.entity.Entity.class);
            var type=WorldTypes.register("nfc:cheeseland",new Type());
            var d=new Dimension("cheeseland",Dimension.OVERWORLD,1f,null,type);Dimension.registerDimension(ID,d);dimension=d;
            LegacyContentRegistry.putTranslation("dimension.cheeseland.name","Cheeselands");
            Logger.info("[NFC] Original Station dimension "+id+" provider registered as native "+ID);
        }finally{Thread.currentThread().setContextClassLoader(previous);BridgeRuntime.popOwner();}
    }
    public static boolean isPortal(net.minecraft.core.block.Block<?> block){return active()&&portal==block;}
    public static boolean touchingPortal(net.minecraft.core.entity.player.Player p){
        if(!active()||p==null||p.world==null||p.vehicle!=null||p.passenger!=null||p.hasNoPhysics()||!p.isAlive())return false;
        Dimension d=p.world.getDimension();if(d!=dimension&&d!=Dimension.OVERWORLD)return false;
        for(int x=(int)Math.floor(p.bb.minX+1e-5);x<=(int)Math.floor(p.bb.maxX-1e-5);x++)
        for(int y=(int)Math.floor(p.bb.minY+1e-5);y<=(int)Math.floor(p.bb.maxY-1e-5);y++)
        for(int z=(int)Math.floor(p.bb.minZ+1e-5);z<=(int)Math.floor(p.bb.maxZ-1e-5);z++){
            var pos=new TilePos(x,y,z);
            if(pos.inBounds(p.world)&&p.world.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16))&&isPortal(p.world.getBlockType(pos)))return true;
        }
        return false;
    }
    public static int target(net.minecraft.core.entity.player.Player p){return p.world.getDimension()==dimension?Dimension.OVERWORLD.id:ID;}
    public static boolean invalidPortalSurface(int id){
        if(id<=0)return true;
        if(id<Block.blocksList.length&&Block.blocksList[id]!=null&&Block.blocksList[id].blockMaterial!=null)return !Block.blocksList[id].blockMaterial.isSolid();
        var nativeBlock=net.minecraft.core.block.Blocks.getBlock(id);return nativeBlock==null||!nativeBlock.getMaterial().isSolid();
    }
    private static TilePos nearest(World w,net.minecraft.core.entity.Entity e,int radius){
        int ox=(int)Math.floor(e.x),oz=(int)Math.floor(e.z),minY=Math.max(1,w.getWorldType().getMinPortalY()),maxY=Math.min(w.getHeightBlocks()-1,w.getWorldType().getMaxPortalY());
        TilePos pos=new TilePos(0,0,0),best=null;double bestD=Double.POSITIVE_INFINITY;
        for(int x=ox-radius;x<=ox+radius;x++)for(int z=oz-radius;z<=oz+radius;z++){
            if(!w.isChunkLoaded(Math.floorDiv(x,16),Math.floorDiv(z,16)))continue;
            for(int y=minY;y<=maxY;y++)if(isPortal(w.getBlockType(pos.set(x,y,z)))&&!isPortal(w.getBlockType(pos.set(x,y-1,z)))){
                double d=(x+.5-e.x)*(x+.5-e.x)+(y+.5-e.y)*(y+.5-e.y)+(z+.5-e.z)*(z+.5-e.z);
                if(d<bestD){bestD=d;best=new TilePos(x,y,z);}
            }
        }
        return best;
    }
    public static boolean teleport(World w,net.minecraft.core.entity.Entity e,Dimension old,Dimension target){
        if(!active()||!(old==dimension&&target==Dimension.OVERWORLD||old==Dimension.OVERWORLD&&target==dimension))return false;
        BridgeRuntime.pushOwner(owner);boolean before=w.noNeighborUpdate;
        try{
            int cx=Math.floorDiv((int)Math.floor(e.x),16),cz=Math.floorDiv((int)Math.floor(e.z),16);
            for(int z=cz-1;z<=cz+1;z++)for(int x=cx-1;x<=cx+1;x++)w.getChunkFromChunkCoords(x,z);
            TilePos p=nearest(w,e,128);
            if(p==null){Object original=forcer.newInstance();if(!Boolean.TRUE.equals(createPortal.invoke(original,w,e)))throw new IllegalStateException("Original Cheeseland teleporter could not create portal");p=nearest(w,e,32);}
            if(p==null)throw new IllegalStateException("Original Cheeseland teleporter did not build a valid portal");
            int x=p.x,y=p.y,z=p.z;double xx=x+.5,zz=z+.5;
            if(isPortal(w.getBlockType(new TilePos(x-1,y,z))))xx-=.5;if(isPortal(w.getBlockType(new TilePos(x+1,y,z))))xx+=.5;
            if(isPortal(w.getBlockType(new TilePos(x,y,z-1))))zz-=.5;if(isPortal(w.getBlockType(new TilePos(x,y,z+1))))zz+=.5;
            e.moveTo(xx,y+.5,zz,e.yRot,0);e.xd=e.yd=e.zd=0;return true;
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Original Cheeseland portal transfer failed",failure);}
        finally{w.noNeighborUpdate=before;BridgeRuntime.popOwner();}
    }
    public static Chunk chunk(World world,int x,int z){
        var capture=CAPTURE.get();
        if(capture==null||capture.world!=world||capture.chunk.pos.x()!=x||capture.chunk.pos.z()!=z)throw new IllegalStateException("Source Cheeseland allocation outside native generator");
        return capture.chunk;
    }
    public static void store(Chunk chunk,int x,int y,int z,Object sourceState){
        var capture=CAPTURE.get();if(capture==null||capture.chunk!=chunk)throw new IllegalStateException("Source Cheeseland state outside native chunk capture");
        if(x<0||x>=16||z<0||z>=16||y<0||y>=128)throw new IllegalArgumentException("Invalid original Cheeseland coordinate");
        Integer id=capture.ids.get(sourceState);
        if(id==null){
            try{
                if(!(stateBlock.invoke(sourceState) instanceof Block shim))throw new IllegalStateException("Unsupported source terrain state");
                boolean named=LegacyStationContent.namedBlock(shim);
                var actual=named?shim.handle():LegacyStationNativeStates.nativeOf(shim);
                if(actual==null||sourceState!=LegacyStationState.defaultState(shim)||named&&LegacyStationState.dataForState(shim,sourceState,0)!=0)throw new IllegalStateException("Unmapped original Cheeseland state");
                id=actual.id();capture.ids.put(sourceState,id);
            }catch(ReflectiveOperationException e){throw new IllegalStateException("Original Cheeseland block state",e);}
        }
        capture.result.setBlock(x,y,z,id);
    }
    private static boolean safeSurface(World w,int x,int y,int z){return y>0&&y<126&&w.getBlockType(new TilePos(x,y,z))==burnt&&w.isAirBlock(new TilePos(x,y+1,z))&&w.isAirBlock(new TilePos(x,y+2,z));}
    public static TilePos findSafeSurface(World w,int originX,int originZ){
        if(w==null||w.getDimension()!=dimension)return null;
        for(int radius=0;radius<=32;radius+=4)for(int dx=-radius;dx<=radius;dx+=4)for(int dz=-radius;dz<=radius;dz+=4){
            if(Math.abs(dx)!=radius&&Math.abs(dz)!=radius)continue;
            int x=originX+dx,z=originZ+dz;
            w.getChunkFromChunkCoords(Math.floorDiv(x,16),Math.floorDiv(z,16));
            for(int y=125;y>0;y--)if(safeSurface(w,x,y,z))return new TilePos(x,y,z);
        }
        return null;
    }
    private static final class Type extends WorldTypeEmpty{
        Type(){super(WorldType.Properties.of("cheeseland").bounds(0,127,0).portalBounds(1,125).withNoAurora().brightnessRamp(WorldTypeEmpty.createLightRamp()));}
        @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w,new Provider(w));}
        @Override public BiomeProvider createBiomeProvider(World w){return new BiomeProviderSingleBiome(w,Biomes.OVERWORLD_PLAINS,.67d,.69d,1d);}
        @Override public Biome[] allBiomes(){return new Biome[]{Biomes.OVERWORLD_PLAINS};}
        @Override public boolean isValidSpawn(World w,int x,int y,int z){return safeSurface(w,x,y,z);}
        @Override public void getInitialSpawnLocation(World w,Biome ignored){
            TilePos p=findSafeSurface(w,0,0);if(p==null)throw new IllegalStateException("No valid original Cheeseland surface spawn");
            w.getLevelData().getSpawnPos().set(p);
        }
    }
    private static final class Provider{
        final World world;final WorldProvider provider;final IChunkProvider source;
        Provider(World w){world=w;BridgeRuntime.pushOwner(owner);try{
            provider=(WorldProvider)factory.get();provider.worldObj=w;managerInit.invoke(provider);source=provider.getChunkProvider();
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original NFC dimension provider",e);}finally{BridgeRuntime.popOwner();}}
        synchronized ChunkGeneratorResult generate(Chunk c){
            if(CAPTURE.get()!=null)throw new IllegalStateException("Nested original Cheeseland generation");
            var capture=new Capture(world,c,new ChunkGeneratorResult(),new IdentityHashMap<>());CAPTURE.set(capture);BridgeRuntime.pushOwner(owner);
            try{if(source.provideChunk(c.pos.x(),c.pos.z())!=c)throw new IllegalStateException("Original Cheeseland source returned different chunk");return capture.result;}
            finally{BridgeRuntime.popOwner();CAPTURE.remove();}
        }
        synchronized void decorate(Chunk c){BridgeRuntime.pushOwner(owner);try{source.populate(source,c.pos.x(),c.pos.z());}finally{BridgeRuntime.popOwner();}}
    }
    private static final class Generator extends ChunkGenerator{
        private final Provider source;
        Generator(World w,Provider source){super(w,source::decorate);this.source=source;}
        @Override protected ChunkGeneratorResult doBlockGeneration(Chunk c){return source.generate(c);}
    }
}
