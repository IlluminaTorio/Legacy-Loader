package com.legacybridge.client;

import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.enums.LeavesQuality;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.core.block.*;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.*;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;

public final class LegacyBlockModelNfcEnvironment<T extends BlockLogic> extends BlockModelGeneric<T>{
    private final String alternativeId;
    private final int environment;
    private final Object source;
    private volatile StaticBlockModel alternative;
    private volatile boolean attempted;
    private volatile Boolean fancy;
    public LegacyBlockModelNfcEnvironment(Block<T> block,BlockModelData base,String alternativeId,int environment,Object source){
        super(block,base);this.alternativeId=alternativeId;this.environment=environment;this.source=source;
        if(environment==2)syncLeaves();
    }
    private synchronized StaticBlockModel alternate(){
        if(!attempted){attempted=true;try{Object value=BlockModelDispatcher.loadDataModel(alternativeId);if(value instanceof BlockModelData m)alternative=m.asModel();}
        catch(RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] NFC environment model unavailable "+alternativeId+": "+failure);}}
        return alternative!=null?alternative:staticModel;
    }
    private void syncLeaves(){
        boolean target=GameSettings.LEAVES_QUALITY.value!=LeavesQuality.FAST;
        if(fancy!=null&&fancy==target)return;
        synchronized(this){if(fancy!=null&&fancy==target)return;fancy=target;
            try{source.getClass().getMethod("setGraphicsLevel",boolean.class).invoke(source,target);}
            catch(ReflectiveOperationException|RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] Source NFC leaves quality unavailable: "+failure);}
        }
    }
    @Override public StaticBlockModel getModelFromData(int data){
        if(environment==2){syncLeaves();if(GameSettings.LEAVES_QUALITY.value==LeavesQuality.FAST)return alternate();}
        return staticModel;
    }
    @Override public StaticBlockModel getModel(WorldSource source,TilePosc pos){
        if(environment==1){
            var above=source.getBlockType(new TilePos(pos.x(),pos.y()+1,pos.z()));
            if(above!=null&&(above.getMaterial()==Blocks.LAYER_SNOW.getMaterial()||above.getMaterial()==Blocks.BLOCK_SNOW.getMaterial()))return alternate();
        }
        return getModelFromData(source.getBlockData(pos));
    }
    @Override public boolean cullSide(WorldSource source,TilePosc pos,Direction direction){
        if(environment!=2)return super.cullSide(source,pos,direction);
        syncLeaves();if(direction==null)return false;
        TilePos other=pos.add(direction,new TilePos());
        var neighbor=source.getBlockType(other);
        if(GameSettings.LEAVES_QUALITY.value!=LeavesQuality.FANCY)return neighbor==this.block||source.isBlockOpaqueCube(other);
        if(neighbor==this.block)return false;
        return super.cullSide(source,pos,direction);
    }
}
