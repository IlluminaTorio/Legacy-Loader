package com.legacybridge.client;

import com.legacybridge.AdvizeGateModels;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;

                                                                        
                                                                              
                                                                  
public final class LegacyBlockModelAdvizeGate<T extends BlockLogic> extends BlockModelGeneric<T>{
    private final String id;
    private final Block<T> legacyGate;
    private final StaticBlockModel[] states=new StaticBlockModel[81];
    private final boolean[] attempted=new boolean[81];

    public LegacyBlockModelAdvizeGate(Block<T> block,BlockModelData base,String id){super(block,base);this.legacyGate=block;this.id=id;}
    private int neighbour(WorldSource source,int x,int y,int z){
        Block<?> b=source.getBlockType(new TilePos(x,y,z));
        return b==legacyGate?2:b==Blocks.FENCE_PLANKS_OAK?1:0;
    }
    @Override public StaticBlockModel getModel(WorldSource source,TilePosc pos){
        int x=pos.x(),y=pos.y(),z=pos.z();
        int state=AdvizeGateModels.state(neighbour(source,x-1,y,z),neighbour(source,x+1,y,z),neighbour(source,x,y,z-1),neighbour(source,x,y,z+1));
        return model(state);
    }
    private synchronized StaticBlockModel model(int state){
        if(!attempted[state]){
            attempted[state]=true;
            try{Object data=BlockModelDispatcher.loadDataModel(id+"_gate_s"+state);
                if(data instanceof BlockModelData m)states[state]=m.asModel();
            }catch(Throwable e){com.legacybridge.Logger.warn("[advize-gates] world model "+id+"/"+state+" "+e);}
        }
        return states[state]==null?this.staticModel:states[state];
    }
}
