package com.legacybridge.client;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;

   
                                                           
  
                                                          
                                                            
                                                                          
                                                                      
                                                                        
                                                                        
                                                                         
  
                                                                      
                                               
                                                                      
                                                                          
                                                                        
                                                             
   
public class LegacyBlockModelMulti<T extends BlockLogic> extends BlockModelGeneric<T> {

    private final StaticBlockModel[] models = new StaticBlockModel[16];
    private final String[] modelIds;
    private boolean resolved;
    private final String ic2WorldId;
    private final StaticBlockModel[][][] ic2WorldModels = new StaticBlockModel[16][6][2];
    private final boolean[][][] ic2WorldAttempted = new boolean[16][6][2];

    public LegacyBlockModelMulti(Block<T> block, BlockModelData baseModel, String[] modelIds) {
        this(block, baseModel, modelIds, null);
    }

    public LegacyBlockModelMulti(Block<T> block, BlockModelData baseModel, String[] modelIds, String ic2WorldId) {
        super(block, baseModel);
        this.modelIds = modelIds;
        this.ic2WorldId = ic2WorldId;
    }

    @Override
    public StaticBlockModel getModel(net.minecraft.core.world.WorldSource source, net.minecraft.core.world.pos.TilePosc pos) {
        StaticBlockModel itemModel = super.getModel(source,pos);
        if (ic2WorldId == null) return itemModel;
        try {
            Object tile = source.getTileEntity(pos);
            if (tile == null) return itemModel;
            int facing = tile.getClass().getField("facing").getInt(tile);
            if (facing<0 || facing>5) return itemModel;
            int active = tile.getClass().getField("active").getBoolean(tile) ? 1 : 0;
            int meta=source.getBlockData(pos)&15;
            StaticBlockModel world = ic2Model(meta, facing, active);
            return world != null ? world : itemModel;
        } catch(Throwable ignored) { return itemModel; }
    }

    private synchronized StaticBlockModel ic2Model(int meta, int facing, int active) {
        if(!ic2WorldAttempted[meta][facing][active]) {
            ic2WorldAttempted[meta][facing][active]=true;
            try {
                Object d=BlockModelDispatcher.loadDataModel(ic2WorldId+"_world_m"+meta+"_f"+facing+"_a"+active);
                if(d instanceof BlockModelData data) ic2WorldModels[meta][facing][active]=data.asModel();
            } catch(Throwable t) { com.legacybridge.Logger.warn("[client] IC2 world model failed: "+t); }
        }
        return ic2WorldModels[meta][facing][active];
    }

                                                                              
                                                                             
                                               
    private synchronized void resolve() {
        if (resolved) return;
        resolved = true;
        for (int meta = 0; meta < 16 && meta < modelIds.length; meta++) {
            String id = modelIds[meta];
            if (id == null) continue;
            try {
                Object data = BlockModelDispatcher.loadDataModel(id);
                if (data instanceof BlockModelData) {
                    models[meta] = ((BlockModelData) data).asModel();
                }
            } catch (Throwable t) {
                com.legacybridge.Logger.warn("[client] multi-meta model " + id + " failed: " + t);
            }
        }
    }

    @Override
    public StaticBlockModel getModelFromData(int data) {
        int meta = com.legacybridge.LegacyOreHostCompat.modelMeta(this.block,data);
        if (!resolved) resolve();
        StaticBlockModel m = models[meta];
        return m != null ? m : this.staticModel;
    }
}
