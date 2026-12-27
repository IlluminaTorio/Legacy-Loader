package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;

public final class LegacyBlockModelStationState<T extends BlockLogic> extends BlockModelGeneric<T> {
    private final String[] ids;
    private volatile StaticBlockModel[] variants;
    public LegacyBlockModelStationState(Block<T> block,BlockModelData base,String[] ids){super(block,base);this.ids=ids.clone();}
    private synchronized StaticBlockModel[] resolve(){
        if(variants!=null)return variants;
        var result=new StaticBlockModel[ids.length];result[0]=staticModel;
        for(int i=1;i<ids.length;i++)try {
            Object data=BlockModelDispatcher.loadDataModel(ids[i]);
            if(data instanceof BlockModelData model)result[i]=model.asModel();
        }catch(RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] State model failed "+ids[i]+": "+failure);}
        return variants=result;
    }
    @Override public StaticBlockModel getModelFromData(int data){
        var models=variants;if(models==null)models=resolve();int ordinal=(data>>>4)&15;
        return ordinal<models.length&&models[ordinal]!=null?models[ordinal]:staticModel;
    }
}
