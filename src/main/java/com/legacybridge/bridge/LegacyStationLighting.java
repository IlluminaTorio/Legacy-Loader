package com.legacybridge.bridge;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

public final class LegacyStationLighting {
    private static volatile boolean[] dynamic;
    private static final class Scratch {int id,x,y,z;}
    private static final ThreadLocal<Scratch> POSITION=ThreadLocal.withInitial(Scratch::new);
    private LegacyStationLighting(){}
    public static synchronized void register(int id){
        boolean[] current=dynamic;
        if(current==null)current=new boolean[net.minecraft.core.block.Blocks.lightEmission.length];
        if(id<0||id>=current.length)throw new IllegalArgumentException("Invalid Station dynamic emission ID");
        if(current[id])return;
        current=current.clone();current[id]=true;dynamic=current;
    }
    private static boolean active(int id){boolean[] values=dynamic;return values!=null&&id>=0&&id<values.length&&values[id];}
    public static int capture(World world,int x,int y,int z){
        int id=world.getBlockId(x,y,z);
        if(active(id)){Scratch p=POSITION.get();p.id=id;p.x=x;p.y=y;p.z=z;}
        return id;
    }
    public static int emission(int[] stock,int id,World world){
        if(!active(id))return stock[id];
        Scratch p=POSITION.get();if(p.id!=id)return stock[id];
        return emission(stock,id,world,p.x,p.y,p.z);
    }
    public static int emission(int[] stock,int id,World world,int x,int y,int z){
        int fallback=stock[id];if(!active(id))return fallback;
        return LegacyStationState.nativeEmission(id,world.getBlockData(new TilePos(x,y,z)),fallback);
    }
}
