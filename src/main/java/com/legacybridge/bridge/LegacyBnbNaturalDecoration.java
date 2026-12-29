package com.legacybridge.bridge;
import com.legacybridge.*;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.chunk.Chunk;
import net.minecraft.core.world.pos.TilePos;
import java.lang.reflect.Method;
import java.util.*;

final class LegacyBnbNaturalDecoration {
    private static final int[][] HORIZONTAL={{0,1},{-1,0},{0,-1},{1,0}};
    private static final int[][] SIDES={{0,-1,0},{0,1,0},{0,0,-1},{0,0,1},{-1,0,0},{1,0,0}};
    private static final List<int[]> ASH_OFFSETS=makeOffsets();
    private static final Map<LegacyModContainer,Source> SOURCES=new WeakHashMap<>();
    private static final Set<World> REPORTED=Collections.newSetFromMap(new WeakHashMap<>());
    private record Source(Block deep,Block mycorrum,Block sulphuric,Block ash,Block ashLayer,Block cover,
        Object rack,Object hardened,Object mossy,Object mossyHard,Object sulphurified,Object ashDefault,Object layerProperty,
        BiomeGenBase ashy,Method getBlock,Method air,Method opaque,Method with,Method structure){}
    private LegacyBnbNaturalDecoration(){}
    private static List<int[]> makeOffsets(){
        var list=new ArrayList<int[]>();for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++){
            if(x==0&&z==0)continue;int layer=Math.round((1-(float)Math.sqrt(x*x+z*z)/2)*3+.5f);if(layer<0)continue;
            list.add(new int[]{x,z,Math.min(layer,2)});
        }list.sort(Comparator.comparingInt(v->v[0]*v[0]+v[1]*v[1]));return List.copyOf(list);
    }
    private static Source source(LegacyModContainer owner)throws ReflectiveOperationException{
        var old=SOURCES.get(owner);if(old!=null)return old;
        ClassLoader cl=owner.classLoader;Class<?> blocks=Class.forName("paulevs.bnb.block.BNBBlocks",true,cl),properties=Class.forName("paulevs.bnb.block.property.BNBBlockProperties",true,cl),biomes=Class.forName("paulevs.bnb.world.biome.BNBBiomes",true,cl);
        Class<?> state=Class.forName("net.modificationstation.stationapi.api.block.BlockState",true,cl),prop=Class.forName("net.modificationstation.stationapi.api.state.property.Property",true,cl);
        Block deep=block(blocks,"DEEP_MYCORRUM"),mycorrum=block(blocks,"NETHERRACK_MYCORRUM"),sulphuric=block(blocks,"SULPHURIC_NETHERRACK"),ash=block(blocks,"ASH_BLOCK"),ashLayer=block(blocks,"ASH_LAYER"),cover=block(blocks,"NETHER_MOSS_COVER");
        var result=new Source(deep,mycorrum,sulphuric,ash,ashLayer,cover,
            LegacyStationState.defaultState(Block.netherrack),LegacyStationState.defaultState(block(blocks,"HARDENED_NETHERRACK")),
            LegacyStationState.defaultState(block(blocks,"MOSSY_NETHERRACK")),LegacyStationState.defaultState(block(blocks,"MOSSY_HARDENED_NETHERRACK")),
            LegacyStationState.defaultState(block(blocks,"SULPHURIFIED_NETHERRACK")),LegacyStationState.defaultState(ashLayer),
            properties.getField("LAYER").get(null),(BiomeGenBase)biomes.getField("ASHY_PLAINS").get(null),state.getMethod("getBlock"),state.getMethod("isAir"),state.getMethod("isOpaque"),state.getMethod("with",prop,Comparable.class),cover.getClass().getMethod("getStructureState",World.class,int.class,int.class,int.class));
        SOURCES.put(owner,result);return result;
    }
    private static Block block(Class<?> type,String field)throws ReflectiveOperationException{return (Block)type.getField(field).get(null);}
    private static Block getBlock(Source s,Object state)throws ReflectiveOperationException{return (Block)s.getBlock.invoke(state);}
    private static boolean air(Source s,Object state)throws ReflectiveOperationException{return Boolean.TRUE.equals(s.air.invoke(state));}
    private static boolean solid(Block block){return block.renderAsNormalBlock()&&block.isOpaqueCube()&&block.blockMaterial.getIsSolid();}
    private static boolean solid(Source s,Object state)throws ReflectiveOperationException{return solid(getBlock(s,state));}
    private static Object get(World world,int x,int y,int z){return LegacyStationWorldState.get(world,x,y,z);}
    private static boolean set(World world,int x,int y,int z,Object state){return LegacyStationWorldState.set(world,x,y,z,state,false)!=null;}
    static void decorate(Chunk chunk,LegacyModContainer owner,BiomeGenBase[] grid){
        World world=chunk.world;int cx=chunk.pos.x,cz=chunk.pos.z,x0=(cx<<4)|8,z0=(cz<<4)|8;
        try{
            Source source=source(owner);var rng=new Random(world.getRandomSeed());long dx=(rng.nextLong()>>1<<1)|1L,dz=(rng.nextLong()>>1<<1)|1L;
            rng.setSeed((long)cx*dx+(long)cz*dz^world.getRandomSeed());int[] counts=new int[4];
            LegacyStationWorldGen.withSourcePlacement(world,()->{
                try{
                    TilePos pos=new TilePos();
                    for(int dx1=0;dx1<16;dx1++)for(int dz1=0;dz1<16;dz1++){
                        int x=x0+dx1,z=z0+dz1;boolean ashBiome=grid[dx1*16+dz1]==source.ashy;
                        for(int y=0;y<world.getHeightBlocks();y++){
                            pos.set(x,y,z);var actual=world.getBlockType(pos);
                            if(actual==source.deep.handle()){placeMoss(source,world,rng,x,y,z,source.hardened,source.mossyHard,counts);continue;}
                            if(y<80)continue;
                            if(actual==source.mycorrum.handle()){placeMoss(source,world,rng,x,y,z,source.rack,source.mossy,counts);continue;}
                            if(actual==source.sulphuric.handle()){placeSulphur(source,world,x,y,z,counts);continue;}
                            if(!ashBiome||!world.isAirBlock(new TilePos(x,y+1,z)))continue;
                            Object state=get(world,x,y,z);
                            if(getBlock(source,state).renderAsNormalBlock())placeAsh(source,world,state,x,y,z,counts);
                        }
                    }
                }catch(ReflectiveOperationException failure){throw new IllegalStateException("Original BNB additional decoration API",failure);}
            });
            if(REPORTED.add(world))Logger.info("[BNB] Original additional terrain rules moss="+counts[0]+" covers="+counts[1]+" sulphur="+counts[2]+" ash="+counts[3]);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.error("[BNB] Original additional terrain decoration failed at "+cx+","+cz+": "+failure,failure);
        }
    }
    private static void placeMoss(Source s,World w,Random random,int x,int y,int z,Object mask,Object moss,int[] counts)throws ReflectiveOperationException{
        boolean skip=random.nextInt(32)>0;
        if(!skip){var center=LegacyBnbBiomes.originalGrid(w,x,z,1,1)[0];boolean same=true;
            for(var side:HORIZONTAL)if(LegacyBnbBiomes.originalGrid(w,x+(side[0]<<2),z+(side[1]<<2),1,1)[0]!=center){same=false;break;}skip=same;}
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int dy=-1;dy<=1;dy++){
            int wx=x+dx,wy=y+dy,wz=z+dz;Object above=get(w,wx,wy+1,wz);
            if(!air(s,above)&&Boolean.TRUE.equals(s.opaque.invoke(above)))continue;
            if(get(w,wx,wy,wz)==mask&&set(w,wx,wy,wz,moss))counts[0]++;
            if(skip)continue;
            for(var side:SIDES){if(random.nextInt(3)>0)continue;
                int px=wx+side[0],py=wy+side[1],pz=wz+side[2];if(!air(s,get(w,px,py,pz)))continue;
                Object state=s.structure.invoke(s.cover,w,px,py,pz);if(state!=null&&set(w,px,py,pz,state))counts[1]++;
            }
        }
    }
    private static void placeSulphur(Source s,World w,int x,int y,int z,int[] counts){
        for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=2;dz++)for(int dy=-1;dy<=1;dy++)
            if(get(w,x+dx,y+dy,z+dz)==s.rack&&set(w,x+dx,y+dy,z+dz,s.sulphurified))counts[2]++;
    }
    private static void placeAsh(Source s,World w,Object state,int x,int y,int z,int[] counts)throws ReflectiveOperationException{
        if(getBlock(s,state)==s.ash){
            int count=0;for(var side:HORIZONTAL){
                Object other=get(w,x+side[0],y,z+side[1]);boolean support=solid(s,other);
                if(getBlock(s,other)==s.ashLayer||support)count++;if(!support)count--;
            }
            if(count<3){Object layer=s.with.invoke(s.ashDefault,s.layerProperty,Math.max(count,0));if(set(w,x,y,z,layer))counts[3]++;return;}
        }
        y++;
        for(var offset:ASH_OFFSETS){Object other=get(w,x+offset[0],y,z+offset[1]);if(!solid(s,other))continue;
            Object layer=s.with.invoke(s.ashDefault,s.layerProperty,offset[2]);if(set(w,x,y,z,layer))counts[3]++;return;
        }
    }
}
