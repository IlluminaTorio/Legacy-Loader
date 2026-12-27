package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;







public final class LegacyRemovalMetadata {
    private LegacyRemovalMetadata(){}
    private record Frame(World world,int x,int y,int z,Block<?> removed,int oldData,
                         Block<?> replacement,int replacementData,Frame previous){}
    private static final ThreadLocal<Frame> CONTEXT=new ThreadLocal<>();
    public static void run(World world,TilePosc pos,Block<?> removed,int data,Runnable action){
        Frame previous=CONTEXT.get();
        Frame next=new Frame(world,pos.x(),pos.y(),pos.z(),removed,data,
                world.getBlockType(pos),world.getBlockData(pos),previous);
        CONTEXT.set(next);
        try{action.run();}
        finally{if(previous==null)CONTEXT.remove();else CONTEXT.set(previous);}
    }
    public static Integer read(WorldSource world,TilePosc pos,Block<?> current,int data){
        for(Frame f=CONTEXT.get();f!=null;f=f.previous()){
            if(f.world()==world&&f.x()==pos.x()&&f.y()==pos.y()&&f.z()==pos.z()){


                return current==f.replacement()&&data==f.replacementData()
                        ? LegacyVanillaVariants.worldMetadata(f.removed(),f.oldData()):null;
            }
        }
        return null;
    }
}
