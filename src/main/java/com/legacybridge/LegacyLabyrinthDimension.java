package com.legacybridge;

import java.lang.reflect.Method;
import java.util.WeakHashMap;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.chunk.*;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.type.*;

                                                                           
                                                                           
                                                                              
                                                                    
public final class LegacyLabyrinthDimension {
    public static final int ID=42;
    private static volatile Dimension dimension;
    private static LegacyModContainer owner;
    private static ClassLoader loader;
    private static Block<?> mazeWall,pitfallBlock;
    private static net.minecraft.src.Block pitfallShim;
    private static final net.minecraft.core.item.Item[] armor=new net.minecraft.core.item.Item[4];
    private record FireState(boolean immune,int ticks){}
    private static final WeakHashMap<net.minecraft.core.entity.player.Player,FireState> previousFire=new WeakHashMap<>();
    private static final WeakHashMap<World,Boolean> generated=new WeakHashMap<>();
    private LegacyLabyrinthDimension(){}
    static Class<?> original(String name)throws ReflectiveOperationException{return Class.forName(name,true,loader);}
    public static boolean active(){return dimension!=null;}
                                                                            
                                                                               
    public static void registerContentNames(){
        for(var c:LegacyModManager.loaded())for(var m:c.baseMods)if(c.active()&&"mod_labyrinths".equals(m.getClass().getName())){
            BridgeRuntime.pushOwner(c);
            try{
                Class<?> cls=m.getClass();
                for(var entry:java.util.Map.of("mazeWall","Maze Wall","pitfall","Pitfall","divineSword","Divine Sword","divineHoe","Divine Hoe").entrySet())
                    LegacyContentRegistry.addName(cls.getField(entry.getKey()).get(null),entry.getValue());
            }catch(ReflectiveOperationException e){Logger.warn("[Labyrinth] original name repair "+e);}
            finally{BridgeRuntime.popOwner();}
        }
    }
    public static boolean isPitfall(Object shim){
        if(!active()||shim==null||!"BlockPitfall".equals(shim.getClass().getName()))return false;
        var entry=LegacyContentRegistry.blockOf(shim);return entry!=null&&owner.id.equals(entry.modId);
    }

    public static Dimension registeredDimension(){return dimension;}
    public static synchronized void register(){
        if(active())return;
        for(var c:LegacyModManager.loaded())for(var m:c.baseMods)
            if("mod_labyrinths".equals(m.getClass().getName())&&c.active()){owner=c;loader=m.getClass().getClassLoader();break;}
        if(loader==null)return;
        BridgeRuntime.pushOwner(owner);
        try{
            original("WorldProviderLabyrinth");original("ChunkProviderLabyrinth");original("MazeGenerator");original("TeleporterLabyrinth");
            Object identity=original("mod_labyrinths").getField("mazeWall").get(null);
            var entry=LegacyContentRegistry.blockOf(identity);
            if(entry==null||!(entry.btaBlock instanceof Block<?> b))throw new IllegalStateException("Labyrinth maze wall unregistered");
            mazeWall=b;
            Object trap=original("mod_labyrinths").getField("pitfall").get(null);
            var trapEntry=LegacyContentRegistry.blockOf(trap);
            if(trapEntry!=null&&trap instanceof net.minecraft.src.Block sb&&trapEntry.btaBlock instanceof Block<?> bb){pitfallShim=sb;pitfallBlock=bb;}
            String[] fields={"divineHelmet","divineChest","divineLegs","divineBoots"};
            for(int i=0;i<fields.length;i++){
                var a=LegacyContentRegistry.itemOf(original("mod_labyrinths").getField(fields[i]).get(null));
                if(a!=null&&a.btaItem instanceof net.minecraft.core.item.Item item)armor[i]=item;
            }
            if(Dimension.getDimensionList().containsKey(ID))throw new IllegalStateException("Native dimension ID 42 is already occupied");
            var type=WorldTypes.register("legacybridge:labyrinth",new Type());
            var d=new Dimension("labyrinth",Dimension.OVERWORLD,1f,null,type);Dimension.registerDimension(ID,d);dimension=d;
            LegacyContentRegistry.putTranslation("dimension.labyrinth.name","Labyrinth");
            Logger.info("[Labyrinth] registered original persistent dimension 42");
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Original Labyrinth provider missing",failure);}
        finally{BridgeRuntime.popOwner();}
    }
    private static final class Type extends WorldTypeEmpty{
        Type(){super(WorldType.Properties.of("labyrinth").bounds(0,127,0).portalBounds(1,125).withNoAurora().brightnessRamp(createLightRamp()));}
        @Override public ChunkGenerator createChunkGenerator(World w){return new Generator(w);}
    }
    static Object provider(World w)throws ReflectiveOperationException{
        return original("ChunkProviderLabyrinth").getConstructor(World.class).newInstance(w);
    }
    static Method terrainMethod(Object provider)throws ReflectiveOperationException{
        Method m=provider.getClass().getDeclaredMethod("generateTerrain",int.class,int.class,byte[].class);m.setAccessible(true);return m;
    }
    private static final class Generator extends ChunkGenerator{
        final Object provider;final Method terrain;
        Generator(World w){super(w,c->{});BridgeRuntime.pushOwner(owner);try{provider=provider(w);terrain=terrainMethod(provider);}
            catch(ReflectiveOperationException e){throw new IllegalStateException("Labyrinth terrain init",e);}finally{BridgeRuntime.popOwner();}}
        @Override protected synchronized ChunkGeneratorResult doBlockGeneration(Chunk c){
            BridgeRuntime.pushOwner(owner);try{
                byte[] raw=new byte[32768];
                                                                                
                                                                               
                terrain.invoke(provider,0,0,raw);
                var result=new ChunkGeneratorResult();
                int[] ids=new int[256];java.util.Arrays.fill(ids,-1);
                for(int x=0;x<16;x++)for(int z=0;z<16;z++)for(int y=0;y<128;y++){
                    int legacy=raw[(x*16+z)*128+y]&255;if(legacy==0)continue;
                    if(ids[legacy]<0)ids[legacy]=LegacyIdMap.blockBtaForOwner(owner.id,legacy);
                    if(ids[legacy]==0||Blocks.getBlock(ids[legacy])==null)throw new IllegalStateException("Unmapped labyrinth terrain "+legacy);
                    result.setBlock(x,y,z,ids[legacy]);
                }
                return result;
            }catch(ReflectiveOperationException failure){throw new IllegalStateException("Original Labyrinth terrain failed",failure);}
            finally{BridgeRuntime.popOwner();}
        }
    }
    public static synchronized void ensureMaze(World w){
        if(!active()||w.getDimension()!=dimension||generated.containsKey(w))return;
        BridgeRuntime.pushOwner(owner);try{
                                                                                  
            w.getChunkFromChunkCoords(0,0);
            if(w.getBlockType(new TilePos(0,65,0))==mazeWall){generated.put(w,Boolean.TRUE);return;}
            for(int x=0;x<=6;x++)for(int z=-1;z<=6;z++)w.getChunkFromChunkCoords(x,z);
            var original=provider(w);
                                                                       
            terrainMethod(original).invoke(original,-1,-1,new byte[32768]);
            if(w.getBlockType(new TilePos(0,65,0))!=mazeWall)throw new IllegalStateException("Source maze did not place its origin marker");
            generated.put(w,Boolean.TRUE);
            Logger.info("[Labyrinth] original 99x99 maze placed with reward rooms and traps");
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Original Labyrinth maze failed",failure);}
        finally{BridgeRuntime.popOwner();}
    }
                                                                     
                                                                            
                                                                            
    public static void tickPlayer(net.minecraft.core.entity.player.Player p){
        if(!active()||p==null||p.world==null)return;
        if(!p.world.isClientSide&&pitfallShim!=null&&pitfallBlock!=null){
            TilePos foot=new TilePos((int)Math.floor(p.x),(int)Math.floor(p.y-.05),(int)Math.floor(p.z));
            if(p.world.getBlockType(foot)==pitfallBlock&&p.y>=foot.y()+.8&&p.y<=foot.y()+1.1&&p.yd<=0.01){
                BridgeRuntime.pushOwner(owner);
                try{pitfallShim.onEntityWalking(p.world,foot.x(),foot.y(),foot.z(),p);}
                finally{BridgeRuntime.popOwner();}
            }
        }
                                                                           
                                                                                
        boolean full=true;
        var slots=new net.minecraft.core.enums.HumanArmorShape[]{net.minecraft.core.enums.HumanArmorShape.HEAD,net.minecraft.core.enums.HumanArmorShape.CHEST,net.minecraft.core.enums.HumanArmorShape.LEGS,net.minecraft.core.enums.HumanArmorShape.BOOTS};
        for(int i=0;i<4;i++){var st=p.getItemInArmorSlot(slots[i]);if(armor[i]==null||st==null||st.getItem()!=armor[i]){full=false;break;}}
        synchronized(previousFire){
            if(full){
                previousFire.putIfAbsent(p,new FireState(com.legacybridge.bridge.LegacyEntityBridge.fireImmune(p),p.fireImmuneTicks));
                com.legacybridge.bridge.LegacyEntityBridge.fireImmune(p,true);p.fireImmuneTicks=1000;
            }else{
                var old=previousFire.remove(p);
                if(old!=null){com.legacybridge.bridge.LegacyEntityBridge.fireImmune(p,old.immune);p.fireImmuneTicks=old.ticks;}
            }
        }
    }

    public static boolean teleport(World w,Entity e,Dimension old,Dimension target){
        if(!active()||(old!=dimension&&target!=dimension))return false;
        if(target==dimension){
            ensureMaze(w);
                                                                           
                                                                               
            w.getChunkFromChunkCoords(3,-1);
            e.moveTo(50.0,w.getHeightValue(50,-10)+2,-10.0,e.yRot,0);
        }else{
                                                                     
                                                                     
            w.getChunkFromChunkCoords(3,-1);
            e.moveTo(50.0,w.getHeightValue(50,-10)+2,-10.0,e.yRot,0);
        }
        e.xd=e.yd=e.zd=0;
        return true;
    }
}
