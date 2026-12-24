package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;

                                                                                
public final class LegacyBlockModelCurtain<T extends BlockLogic> extends BlockModelGeneric<T> {
    private final String id;
    private final StaticBlockModel[] worldModels=new StaticBlockModel[16];
    private final boolean[] attempted=new boolean[16];

    public LegacyBlockModelCurtain(Block<T> block,BlockModelData base,String id){super(block,base);this.id=id;}

    @Override public StaticBlockModel getModel(WorldSource source,TilePosc pos){
        return worldModel(source.getBlockData(pos)&15);
    }
    private synchronized StaticBlockModel worldModel(int meta){
        if(!attempted[meta]){
            attempted[meta]=true;
            try {
                Object model=BlockModelDispatcher.loadDataModel(id+"_curtain_m"+meta);
                if(model instanceof BlockModelData data) worldModels[meta]=data.asModel();
            }catch(Throwable t){com.legacybridge.Logger.warn("[curtains] world model "+id+"/"+meta+" "+t);}
        }
        StaticBlockModel result=worldModels[meta];
        return result==null?this.staticModel:result;
    }
    @Override public boolean renderAttached(TessellatorGeneral tess,WorldSource world,TilePosc pos,boolean cullFaces,IconCoordinate override){
                                                                              
        if((world.getBlockData(pos)&15)>=12)return false;
        return super.renderAttached(tess,world,pos,cullFaces,override);
    }
}
