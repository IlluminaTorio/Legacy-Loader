package com.legacybridge.client;
import java.util.Random;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;
public final class LegacyBlockModelNfcLooseMud<T extends BlockLogic> extends BlockModelGeneric<T>{
    private final String[] ids;private final StaticBlockModel[] variants=new StaticBlockModel[4];private final boolean[] resolved=new boolean[4];
    public LegacyBlockModelNfcLooseMud(Block<T> block,BlockModelData base,String[] ids){super(block,base);this.ids=ids.clone();resolved[0]=true;variants[0]=staticModel;}
    private synchronized StaticBlockModel variant(int i){if(!resolved[i]){resolved[i]=true;try{Object v=BlockModelDispatcher.loadDataModel(ids[i]);if(v instanceof BlockModelData m)variants[i]=m.asModel();}catch(RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] NFC loose mud model unavailable: "+failure);}}return variants[i]==null?staticModel:variants[i];}
    @Override public StaticBlockModel getModel(WorldSource source,TilePosc pos){var random=new Random((long)pos.x()+((long)pos.z()<<2));int index=0;for(int i=0;i<3;i++)if(random.nextBoolean())index++;if(random.nextInt(4)==0)index=0;return variant(index);}
    @Override public StaticBlockModel getModelFromData(int data){return staticModel;}
}
