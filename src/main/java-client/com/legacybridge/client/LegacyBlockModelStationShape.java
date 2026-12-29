package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.client.render.block.color.BlockColor;
import net.minecraft.client.render.block.color.BlockColorDispatcher;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;

public final class LegacyBlockModelStationShape<T extends BlockLogic> extends BlockModelGeneric<T>{
    private final String[] ids;
    private final StaticBlockModel[] variants=new StaticBlockModel[256];
    private final boolean[] resolved=new boolean[256];
    private final int inventoryOrdinal;
    public LegacyBlockModelStationShape(Block<T> block,BlockModelData base,String[] ids,int inventoryOrdinal){
        super(block,base);this.ids=ids.clone();this.inventoryOrdinal=inventoryOrdinal;variants[0]=staticModel;resolved[0]=true;
    }
    @Override public synchronized StaticBlockModel getModelFromData(int data){
        int raw=data&255;
        if(ids[raw]==null)return staticModel;
        if(!resolved[raw]){
            resolved[raw]=true;
            try{Object dataModel=BlockModelDispatcher.loadDataModel(ids[raw]);if(dataModel instanceof BlockModelData m)variants[raw]=m.asModel();}
            catch(RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] Authored shape model failed "+ids[raw]+": "+failure);}
        }
        return variants[raw]!=null?variants[raw]:staticModel;
    }
    @Override public void renderStandalone(TessellatorGeneral tessellator,int metadata,byte lightIndex){
        getModelFromData((inventoryOrdinal<<4)|(metadata&15)).renderStandalone(this,tessellator,0,0,0,metadata,lightIndex,(BlockColor)BlockColorDispatcher.getInstance().getDispatch(this.block));
    }
}
