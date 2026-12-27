package com.legacybridge.bridge;
import java.util.*;
import net.minecraft.core.world.World;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.generate.feature.WorldFeatureInterface;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.block.*;
public final class LegacyEarlyTerrain {
    private LegacyEarlyTerrain(){}
    private record Entry(WorldFeatureInterface feature,int inverse,float range,int count,List<Biome> biomes){}
    private static final List<Entry> features=new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final Set<Chunk> seen=Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final ThreadLocal<Boolean> active=ThreadLocal.withInitial(()->false);
    public static void register(Object unused,WorldFeatureInterface feature,int inverse,float range,int count,Biome[] biomes){
        if(inverse<1||count<0||count>256||range!=-1.0F)throw new IllegalArgumentException("Untranslated TerrainAPI feature distribution");
        List<Biome> b=List.of(biomes);
        for(Entry e:features)if(e.feature.getClass()==feature.getClass()&&e.inverse==inverse&&e.range==range&&e.count==count&&e.biomes.equals(b))return;
        features.add(new Entry(feature,inverse,range,count,b));
        com.legacybridge.Logger.info("[bta-early] Registered original TerrainAPI feature "+feature.getClass().getName()+" ("+count+" attempts / "+inverse+")");
    }
    public static boolean place(WorldFeatureInterface feature,World world,Random random,int x,int y,int z){return feature.place(world,random,new TilePos(x,y,z));}
    public static void scale(WorldFeatureInterface feature,double x,double y,double z){
        if(feature instanceof net.minecraft.core.world.generate.feature.WorldFeature f)f.init(x,y,z);
        else if(x!=1||y!=1||z!=1)throw new IllegalArgumentException("Untranslated native feature scaling");
    }
    public static boolean isFluid(Block<?> block){return block!=null&&block.getLogic() instanceof BlockLogicFluid;}
    public static boolean isDoor(Block<?> block){return block!=null&&block.getLogic() instanceof BlockLogicDoor;}
    public static boolean isLeaves(Block<?> block){return block!=null&&block.getLogic() instanceof BlockLogicLeavesBase;}
    public static void decorate(Chunk chunk){
        if(features.isEmpty()||active.get()||!seen.add(chunk))return;
        active.set(true);
        try{
            World w=chunk.world;int cx=chunk.pos.x,cz=chunk.pos.z;
            Random r=new Random(w.getRandomSeed()^(cx*341873128712L+cz*132897987541L)^0x4c4c3732L);
            Biome biome=w.getBlockBiome(new TilePos(cx*16+8,Math.max(1,chunk.getHeightValue(8,8)-1),cz*16+8));
            for(Entry e:features)if(e.biomes.contains(biome)&&r.nextInt(e.inverse)==0){
                for(int n=0;n<e.count;n++){
                    int x=cx*16+r.nextInt(16),z=cz*16+r.nextInt(16),y=w.getHeightValue(x,z);
                    try{e.feature.place(w,r,new TilePos(x,y,z));}catch(RuntimeException|LinkageError failure){features.remove(e);com.legacybridge.Logger.warn("[bta-early] original TerrainAPI feature "+e.feature.getClass().getName()+" failed: "+failure);break;}
                }
            }
        }finally{active.remove();}
    }
}
