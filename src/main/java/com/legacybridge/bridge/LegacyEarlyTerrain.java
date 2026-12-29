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
    public record TerrainContext(Biome biome,Random random,Chunk chunk,long chunkSeed){}
    private record SourceBiome(java.util.function.Function<TerrainContext,WorldFeatureInterface> sourceFactory,java.util.function.ToIntFunction<TerrainContext> sourceDensity,float start,float end){}
    private static final List<SourceBiome> sourceBiomes=new java.util.concurrent.CopyOnWriteArrayList<>();
    private record ManagedOre(String owner,Block<?> base,net.minecraft.core.world.generate.feature.WorldFeatureOre feature,it.unimi.dsi.fastutil.ints.Int2IntArrayMap variants,int size,int attempts,float start,float end){}
    private static final List<ManagedOre> managedOres=new java.util.concurrent.CopyOnWriteArrayList<>();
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
    public static void managedOre(Object original,String owner,Block<?> b,int size,int attempts,float end,boolean variants){
        managedOre(original,owner,b,size,attempts,0F,end,variants);
    }
    public static void managedOre(Object original,String owner,Block<?> b,int size,int attempts,float start,float end,boolean variants){
        if(original==null||b==null||owner==null||!owner.equals(b.namespaceId().namespace()))throw new IllegalArgumentException("Unproven historical managed ore owner");
        try{

            original.getClass().getMethod("addManagedOreFeature",String.class,Block.class,int.class,int.class,float.class,float.class,boolean.class).invoke(original,owner,b,size,attempts,start,end,variants);
            Object cfg=original.getClass().getField("config").get(original);String key=b.getKey();
            size=((Number)((Map<?,?>)cfg.getClass().getField("clusterSize").get(cfg)).get(key)).intValue();
            attempts=((Number)((Map<?,?>)cfg.getClass().getField("chancesPerChunk").get(cfg)).get(key)).intValue();
            start=((Number)((Map<?,?>)cfg.getClass().getField("verticalStartingRange").get(cfg)).get(key)).floatValue();
            end=((Number)((Map<?,?>)cfg.getClass().getField("verticalEndingRange").get(cfg)).get(key)).floatValue();
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Historical TerrainAPI config/registration unavailable",e);}
        registerManagedOre(owner,b,size,attempts,start,end,variants);
    }
    public static void registerManagedOre(String owner,Block<?> b,int size,int attempts,float start,float end,boolean variants){
        if(b==null||owner==null||!owner.equals(b.namespaceId().namespace()))throw new IllegalArgumentException("Unproven historical managed ore owner");
        if(size<1||size>256||attempts<0||attempts>256||!Float.isFinite(start)||!Float.isFinite(end)||start<0||end>1||start>end)throw new IllegalArgumentException("Invalid historical managed ore distribution");
        var map=new it.unimi.dsi.fastutil.ints.Int2IntArrayMap();
        Block<?>[] stones={Blocks.STONE,Blocks.BASALT,Blocks.LIMESTONE,Blocks.GRANITE};
        for(int i=0;i<stones.length;i++){Block<?> ore=variants?LegacyEarlyBlockApi.originalVariant(owner,b,i):b;if(ore==null)throw new IllegalStateException("Missing original stone-state ore "+owner+":"+b.getKey()+" +"+i);map.put(stones[i].id(),ore.id());}

        map.put(Blocks.NETHERRACK.id(),b.id());
        for(ManagedOre ore:managedOres)if(ore.base==b)return;
        managedOres.add(new ManagedOre(owner,b,new net.minecraft.core.world.generate.feature.WorldFeatureOre(map,size),map,size,attempts,start,end));
        com.legacybridge.Logger.info("[bta-early] original TerrainAPI managed ore "+b.getKey()+" size="+size+" attempts="+attempts+" range="+start+".."+end+" variants="+variants);
    }
    public static void registerSourceBiomeFeature(java.util.function.Function<TerrainContext,WorldFeatureInterface> sourceFactory,java.util.function.ToIntFunction<TerrainContext> sourceDensity,float start,float end){
        boolean surface=start==-1F||end==-1F;if(!surface&&(!Float.isFinite(start)||!Float.isFinite(end)||start<0||end>1||start>end))throw new IllegalArgumentException("Invalid historical biome feature range");
        sourceBiomes.add(new SourceBiome(Objects.requireNonNull(sourceFactory),Objects.requireNonNull(sourceDensity),start,end));
        com.legacybridge.Logger.info("[bta-early] registered original TerrainAPI biome callback range="+start+".."+end);
    }

    @SuppressWarnings({"rawtypes","unchecked"}) public static void managedBiome(Object receiver,java.util.function.Function factory,Object[] args,java.util.function.Function density,Object[] densityArgs,float end){managedBiome(receiver,factory,args,density,densityArgs,0F,end);}
    @SuppressWarnings({"rawtypes","unchecked"}) public static void managedBiome(Object receiver,java.util.function.Function factory,Object[] args,java.util.function.Function density,Object[] densityArgs,float start,float end){
        try{
            receiver.getClass().getMethod("addFeature",java.util.function.Function.class,Object[].class,java.util.function.Function.class,Object[].class,float.class,float.class).invoke(receiver,factory,args,density,densityArgs,start,end);
            ClassLoader l=receiver.getClass().getClassLoader();Class<?> p=Class.forName("useless.terrainapi.generation.Parameters",false,l),d=Class.forName("useless.terrainapi.generation.ChunkDecoratorAPI",false,l);
            var ctor=p.getConstructor(Biome.class,Random.class,Chunk.class,d,Object[].class);
            registerSourceBiomeFeature(ctx->{try{return (WorldFeatureInterface)factory.apply(ctor.newInstance(ctx.biome,ctx.random,ctx.chunk,null,args));}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}},ctx->{try{return ((Number)density.apply(ctor.newInstance(ctx.biome,ctx.random,ctx.chunk,null,densityArgs))).intValue();}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}},start,end);
        }catch(ReflectiveOperationException e){throw new IllegalStateException("Historical source biome callback registration failed",e);}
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
        if((features.isEmpty()&&managedOres.isEmpty()&&sourceBiomes.isEmpty())||active.get()||!seen.add(chunk))return;
        active.set(true);
        try{
            World w=chunk.world;int cx=chunk.pos.x,cz=chunk.pos.z;
            Random r=new Random(w.getRandomSeed()^(cx*341873128712L+cz*132897987541L)^0x4c4c3732L);
            Biome biome=w.getBlockBiome(new TilePos(cx*16+8,Math.max(1,chunk.getHeightValue(8,8)-1),cz*16+8));
            if(w.getWorldType()==net.minecraft.core.world.type.WorldTypes.OVERWORLD_DEFAULT){
                int min=w.getWorldType().getMinY(w),range=w.getWorldType().getMaxY(w)+1-min;
                Random sourceSeed=new Random(w.getRandomSeed());long sx=(sourceSeed.nextLong()/2L)*2L+1L,sz=(sourceSeed.nextLong()/2L)*2L+1L;
                long chunkSeed=(cx*sx+cz*sz)^w.getRandomSeed();Random authoredRandom=new Random(chunkSeed);
                for(ManagedOre ore:managedOres){int lo=(int)(ore.start*range),hi=(int)(ore.end*range);

                    try{for(int n=0;n<ore.attempts;n++){int x=cx*16+authoredRandom.nextInt(16),y=min+lo+(hi-lo<1?0:authoredRandom.nextInt(hi-lo)),z=cz*16+authoredRandom.nextInt(16);
                        ore.feature.place(w,authoredRandom,new TilePos(x,y,z));


                        if(ore.size==2){var centre=new TilePos(x+8,y+2,z+8);if(centre.y()>=min&&centre.y()<min+range){int stone=w.getBlockId(centre.x(),centre.y(),centre.z());if(ore.variants.containsKey(stone)){var target=Blocks.getBlock(ore.variants.get(stone));if(target!=Blocks.AIR)w.setBlockTypeDataRaw(centre,target,0);}}}}}
                    catch(RuntimeException|LinkageError failure){managedOres.remove(ore);com.legacybridge.Logger.warn("[bta-early] original managed ore "+ore.base.getKey()+" failed: "+failure);}
                }
                Biome originalBiome=w.getBlockBiome(new TilePos(cx*16+16,Math.max(min+1,chunk.getHeightValue(8,8)-1),cz*16+16));
                TerrainContext context=new TerrainContext(originalBiome,authoredRandom,chunk,chunkSeed);
                for(SourceBiome e:sourceBiomes)try{
                    int count=e.sourceDensity.applyAsInt(context);if(count<0||count>256)throw new IllegalArgumentException("Historical biome density outside bounded range");
                    boolean surface=e.start==-1F||e.end==-1F;int lo=(int)(e.start*range),hi=(int)(e.end*range);
                    for(int n=0;n<count;n++){int x=cx*16+authoredRandom.nextInt(16)+(surface?8:0),y,z;
                        if(surface){z=cz*16+authoredRandom.nextInt(16)+8;y=w.getHeightValue(x,z);}else{y=min+lo+(hi-lo<1?0:authoredRandom.nextInt(hi-lo));z=cz*16+authoredRandom.nextInt(16);}
                        WorldFeatureInterface feature=e.sourceFactory.apply(context);if(feature==null)throw new IllegalStateException("Original source feature factory returned null");feature.place(w,authoredRandom,new TilePos(x,y,z));
                    }
                }catch(RuntimeException|LinkageError failure){sourceBiomes.remove(e);com.legacybridge.Logger.warn("[bta-early] original TerrainAPI biome callback failed: "+failure);}
            }
            for(Entry e:features)if(e.biomes.contains(biome)&&r.nextInt(e.inverse)==0){
                for(int n=0;n<e.count;n++){
                    int x=cx*16+r.nextInt(16),z=cz*16+r.nextInt(16),y=w.getHeightValue(x,z);
                    try{e.feature.place(w,r,new TilePos(x,y,z));}catch(RuntimeException|LinkageError failure){features.remove(e);com.legacybridge.Logger.warn("[bta-early] original TerrainAPI feature "+e.feature.getClass().getName()+" failed: "+failure);break;}
                }
            }
        }finally{active.remove();}
    }
}
