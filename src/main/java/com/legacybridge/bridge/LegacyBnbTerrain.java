package com.legacybridge.bridge;
import com.legacybridge.*;
import net.minecraft.src.Block;
import net.minecraft.src.ISaveHandler;
import net.minecraft.core.world.World;
import net.minecraft.core.world.generate.chunk.ChunkGeneratorResult;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.security.*;
import java.lang.reflect.*;
public final class LegacyBnbTerrain {
    private static final String GENERATOR="paulevs/bnb/world/BNBWorldGenerator";
    private static final String DATA_MAP="paulevs/bnb/world/map/DataMap";
    private static final Set<String> AUDIO=Set.of(
        "assets/bnb/stationapi/sounds/ambient/bamboo_forest.ogg",
        "assets/bnb/stationapi/sounds/ambient/deep_dark.ogg",
        "assets/bnb/stationapi/sounds/ambient/grasslands.ogg",
        "assets/bnb/stationapi/sounds/ambient/lava_sea.ogg",
        "assets/bnb/stationapi/sounds/ambient/nether_bog.ogg",
        "assets/bnb/stationapi/sounds/ambient/nether_forest.ogg",
        "assets/bnb/stationapi/sounds/music/conner_crow_bravais.ogg",
        "assets/bnb/stationapi/sounds/music/conner_crow_glowstone_lullaby.ogg",
        "assets/bnb/stationapi/sounds/music/conner_crow_phlogiston.ogg",
        "assets/bnb/stationapi/sounds/music/conner_crow_vendel.ogg",
        "assets/bnb/stationapi/sounds/sound/break/moss1.ogg",
        "assets/bnb/stationapi/sounds/sound/break/moss2.ogg",
        "assets/bnb/stationapi/sounds/sound/break/moss3.ogg",
        "assets/bnb/stationapi/sounds/sound/break/moss4.ogg",
        "assets/bnb/stationapi/sounds/sound/break/moss5.ogg",
        "assets/bnb/stationapi/sounds/sound/break/nylium1.ogg",
        "assets/bnb/stationapi/sounds/sound/break/nylium2.ogg",
        "assets/bnb/stationapi/sounds/sound/break/nylium3.ogg",
        "assets/bnb/stationapi/sounds/sound/break/nylium4.ogg",
        "assets/bnb/stationapi/sounds/sound/break/nylium5.ogg",
        "assets/bnb/stationapi/sounds/sound/break/nylium6.ogg",
        "assets/bnb/stationapi/sounds/sound/effect/compass_link.ogg",
        "assets/bnb/stationapi/sounds/sound/step/moss1.ogg",
        "assets/bnb/stationapi/sounds/sound/step/moss2.ogg",
        "assets/bnb/stationapi/sounds/sound/step/moss3.ogg",
        "assets/bnb/stationapi/sounds/sound/step/moss4.ogg",
        "assets/bnb/stationapi/sounds/sound/step/moss5.ogg",
        "assets/bnb/stationapi/sounds/sound/step/moss6.ogg",
        "assets/bnb/stationapi/sounds/sound/step/nylium1.ogg",
        "assets/bnb/stationapi/sounds/sound/step/nylium2.ogg",
        "assets/bnb/stationapi/sounds/sound/step/nylium3.ogg",
        "assets/bnb/stationapi/sounds/sound/step/nylium4.ogg",
        "assets/bnb/stationapi/sounds/sound/step/nylium5.ogg",
        "assets/bnb/stationapi/sounds/sound/step/nylium6.ogg",
        "assets/bnb/stationapi/sounds/weather/drizzle.ogg",
        "assets/bnb/stationapi/sounds/weather/lava_rain.ogg");
    private static final Map<File,Boolean> VERIFIED=new WeakHashMap<>();
    private static final Map<LegacyModContainer,Boolean> OWNERS=new WeakHashMap<>();
    private static Context context;
    private record Context(java.lang.ref.WeakReference<World> world,LegacyModContainer owner,Class<?> generator,Method getMap,Method prepare,Method getRegion,Method isLand,Method fill,Method fix,Object featureMap,Object[] cells,Object noise,int stone,int bedrock,int lava){}
    private LegacyBnbTerrain(){}
    public static synchronized boolean verified(File f){return f!=null&&VERIFIED.computeIfAbsent(f,LegacyBnbTerrain::canonical);}
    private static boolean canonical(File file){
        if(!Files.isRegularFile(file.toPath(),LinkOption.NOFOLLOW_LINKS)||file.length()<1||file.length()>128L*1024*1024)return false;
        try(var zip=new java.util.zip.ZipFile(file)){
            var entries=new TreeMap<String,java.util.zip.ZipEntry>();var seen=new HashSet<String>();
            for(var e:Collections.list(zip.entries())){if(!seen.add(e.getName())||seen.size()>4096)return false;if(!e.isDirectory()&&!AUDIO.contains(e.getName()))entries.put(e.getName(),e);}
            if(entries.size()!=1524)return false;var digest=MessageDigest.getInstance("SHA-256");long total=0;
            for(var row:entries.entrySet()){
                var e=row.getValue();long size=e.getSize();if(size<0||size>(8L<<20)||(total+=size)>(16L<<20))return false;
                byte[] name=row.getKey().getBytes(java.nio.charset.StandardCharsets.UTF_8);digest.update(ByteBuffer.allocate(4).putInt(name.length).array());digest.update(name);digest.update(ByteBuffer.allocate(8).putLong(size).array());
                try(var in=zip.getInputStream(e)){byte[] b=new byte[65536];long read=0;for(int n;(n=in.read(b))!=-1;){read+=n;if(read>size)return false;digest.update(b,0,n);}if(read!=size)return false;}
            }
            return total==2372765&&"a714eb92cd2414d12821c440d71d71fb6442fcf2898432e7c8612280e12a9625".equals(HexFormat.of().formatHex(digest.digest()));
        }catch(IOException|GeneralSecurityException ex){return false;}
    }
    static synchronized LegacyModContainer owner(){
        for(var c:LegacyModManager.loaded())if(c.active()&&"bnb".equals(c.id)&&"babric".equals(c.kind)&&OWNERS.computeIfAbsent(c,m->verified(m.jar)))return c;
        return null;
    }
    private static Method method(Class<?> type,String name,Class<?>... params)throws ReflectiveOperationException{var m=type.getDeclaredMethod(name,params);m.setAccessible(true);return m;}
    private static Object field(Class<?> type,String name)throws ReflectiveOperationException{var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(null);}
    private static Class<?> source(ClassLoader loader,String name)throws ClassNotFoundException{return Class.forName(name,true,loader);}
    private static int blockId(Object state)throws ReflectiveOperationException{
        Object value=state.getClass().getMethod("getBlock").invoke(state);if(!(value instanceof Block block))throw new IllegalStateException("Source BNB state not a legacy block");
        var actual=LegacyStationNativeStates.nativeOf(block);if(actual==null||state!=LegacyStationState.defaultState(block))throw new IllegalStateException("Unknown source BNB native state");return actual.id();
    }
    static ISaveHandler mapStorage(World world){
        File mapFile=new FutureSaveHandler(world).getMapFile("ll-bnb-scope");
        return (ISaveHandler)Proxy.newProxyInstance(ISaveHandler.class.getClassLoader(),new Class<?>[]{ISaveHandler.class},(proxy,called,args)->{
            if(called.getName().equals("getMapFile")&&called.getParameterCount()==1&&"ll-bnb-scope".equals(args[0]))return mapFile;
            if(called.getDeclaringClass()==Object.class)return switch(called.getName()){case "toString"->"BNB map storage";case "hashCode"->System.identityHashCode(proxy);case "equals"->proxy==args[0];default->throw new UnsupportedOperationException(called.getName());};
            throw new UnsupportedOperationException("BNB source map storage "+called.getName());
        });
    }
    private static Context create(World world,LegacyModContainer owner)throws ReflectiveOperationException{
        ClassLoader loader=owner.classLoader;Class<?> gen=source(loader,"paulevs.bnb.world.BNBWorldGenerator");
        ISaveHandler storage=mapStorage(world);
        method(gen,"updateData",ISaveHandler.class,long.class).invoke(null,storage,world.getRandomSeed());
        Method getMap=method(gen,"getMapCopy");Object terrainMap=getMap.invoke(null);
        Class<?> feature=source(loader,"paulevs.bnb.world.terrain.ChunkTerrainMap");
        Object features=((List<?>)field(gen,"FEATURE_MAPS")).get(0);
        Class<?> cell=source(loader,"paulevs.bnb.world.terrain.CrossInterpolationCell");
        Class<?> noise=source(loader,"paulevs.bnb.noise.PerlinNoise");
        Object[] cells=new Object[16];for(int i=0;i<16;i++)cells[i]=cell.getConstructor(int.class).newInstance(8);
        Method getRegion=method(terrainMap.getClass(),"getRegion",int.class,int.class);
        return new Context(new java.lang.ref.WeakReference<>(world),owner,gen,getMap,method(feature,"prepare",int.class,int.class),getRegion,method(getRegion.getReturnType(),"isLand"),method(gen,"fillBlocksData",int.class,int.class,int.class,byte[].class,cell,feature,boolean[].class,noise),method(gen,"fixGenerationErrors",byte[][].class),features,cells,noise.getConstructor().newInstance(),blockId(field(gen,"NETHERRACK")),blockId(field(gen,"BEDROCK")),blockId(field(gen,"LAVA")));
    }
    static synchronized boolean prepare(World world){
        var owner=owner();if(owner==null)return false;
        BridgeRuntime.pushOwner(owner);
        try{
            Context c=context;
            if(c==null||c.world.get()!=world||c.owner!=owner)context=create(world,owner);
            return true;
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Original BNB terrain map initialization",e);}finally{BridgeRuntime.popOwner();}
    }
    public static synchronized ChunkGeneratorResult original(World w,int cx,int cz){
        var owner=owner();if(owner==null)throw new IllegalStateException("Exact BNB source not active");
        BridgeRuntime.pushOwner(owner);
        try{
            Context c=context;
            if(c==null||c.world.get()!=w||c.owner!=owner){c=create(w,owner);context=c;}
            Object terrainMap=c.getMap.invoke(null);
            int x=cx<<4,z=cz<<4;byte[][] blocks=new byte[16][4096];boolean[] ocean=new boolean[256];
            c.prepare.invoke(c.featureMap,x,z);
            for(int i=0;i<256;i++){Object region=c.getRegion.invoke(terrainMap,x|(i&15),z|(i>>4));ocean[i]=!Boolean.TRUE.equals(c.isLand.invoke(region));}
            for(int y=0;y<16;y++)c.fill.invoke(null,x,z,y,blocks[y],c.cells[y],c.featureMap,ocean,c.noise);
            c.fix.invoke(null,(Object)blocks);
            var result=new ChunkGeneratorResult();
            for(int section=0;section<16;section++)for(int i=0;i<4096;i++){
                int id=switch(blocks[section][i]){case 0,1->0;case 2->c.stone;case 3->c.lava;case 4->c.bedrock;default->throw new IllegalStateException("Unknown exact BNB terrain code");};
                if(id!=0)result.setBlock(i&15,(section<<4)|(i>>8),i>>4&15,id);
            }
            return result;
        }catch(ReflectiveOperationException ex){throw new IllegalStateException("Original BNB terrain generation failed",ex);}finally{BridgeRuntime.popOwner();}
    }
    public static ChunkGeneratorResult generateIfActive(World world,int cx,int cz){
        if(owner()==null)return null;
        return original(world,cx,cz);
    }
    public static byte[] transform(byte[] raw){
        var reader=new ClassReader(raw);String name=reader.getClassName();if(!name.equals(GENERATOR)&&!name.equals(DATA_MAP))return raw;
        var node=new ClassNode();reader.accept(node,0);int changed=0;
        for(var m:node.methods)for(var inst:m.instructions.toArray()){
            if(name.equals(GENERATOR)&&m.name.equals("<clinit>")&&inst instanceof MethodInsnNode call&&call.owner.equals("java/lang/Thread")&&call.name.equals("start")&&call.desc.equals("()V")){
                m.instructions.set(call,new InsnNode(Opcodes.POP));changed++;
            }
            if(name.equals(DATA_MAP)&&m.name.equals("setData")&&inst instanceof LdcInsnNode literal&&"".equals(literal.cst)){
                var next=inst.getNext();while(next!=null&&next.getOpcode()<0)next=next.getNext();
                if(next instanceof MethodInsnNode call&&call.name.equals("getMapFile")&&call.desc.equals("(Ljava/lang/String;)Ljava/io/File;")){literal.cst="ll-bnb-scope";changed++;}
            }
        }
        if(changed!=1)throw new IllegalStateException("Unexpected original BNB adapter "+name+" "+changed);
        var writer=new ClassWriter(0);node.accept(writer);return writer.toByteArray();
    }
}
