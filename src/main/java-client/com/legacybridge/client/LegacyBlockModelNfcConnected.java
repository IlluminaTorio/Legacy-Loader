package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelDispatcher;
import net.minecraft.client.render.block.model.generic.BlockModelGeneric;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.block.color.BlockColor;
import net.minecraft.client.render.block.color.BlockColorDispatcher;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.useless.dragonfly.data.block.BlockModelData;
import org.useless.dragonfly.models.block.StaticBlockModel;
public final class LegacyBlockModelNfcConnected<T extends BlockLogic> extends BlockModelGeneric<T>{
    private final String[] ids;private final StaticBlockModel[] variants=new StaticBlockModel[256];private final boolean[] resolved=new boolean[256];private final int kind,wrenched;private final Block<?> companion;
    public LegacyBlockModelNfcConnected(Block<T> block,BlockModelData base,String[] ids,int kind,Block<?> companion,Object original){super(block,base);this.ids=ids.clone();this.kind=kind;this.companion=companion;variants[0]=staticModel;resolved[0]=true;int weld=-1;if(kind==1&&original instanceof net.minecraft.src.Block b){var states=com.legacybridge.bridge.LegacyStationState.modelStates(b);for(int i=0;i<states.size();i++)if("true".equals(states.get(i).get("wrenched")))weld=i;}wrenched=weld;}
    private synchronized StaticBlockModel variant(int i){if(i<0||i>=ids.length||ids[i]==null)return staticModel;if(!resolved[i]){resolved[i]=true;try{Object v=BlockModelDispatcher.loadDataModel(ids[i]);if(v instanceof BlockModelData m)variants[i]=m.asModel();}catch(RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] NFC connected model unavailable: "+failure);}}return variants[i]==null?staticModel:variants[i];}
    @Override public StaticBlockModel getModelFromData(int raw){return variant(kind==1?(raw&7)*32:raw&7);}
    @Override public StaticBlockModel getModel(WorldSource source,TilePosc pos){int raw=source.getBlockData(pos);var west=new TilePos(pos.x()-1,pos.y(),pos.z());var east=new TilePos(pos.x()+1,pos.y(),pos.z());var north=new TilePos(pos.x(),pos.y(),pos.z()-1);var south=new TilePos(pos.x(),pos.y(),pos.z()+1);
        if(kind==2){boolean down=companion!=null&&(source.getBlockType(west)==companion&&source.getBlockType(east)==companion||source.getBlockType(north)==companion&&source.getBlockType(south)==companion);return variant((raw&7)+(down?8:0));}
        boolean welded=wrenched>=0&&raw>>>4==wrenched;int mask=0;if(connects(source,west,welded))mask|=1;if(connects(source,east,welded))mask|=2;if(connects(source,north,welded))mask|=4;if(connects(source,south,welded))mask|=8;boolean above=source.getBlockType(new TilePos(pos.x(),pos.y()+1,pos.z()))!=Blocks.AIR;
        return variant((raw&7)*32+mask+(above&&(mask==3||mask==12)?16:0));
    }
    private boolean connects(WorldSource source,TilePosc pos,boolean welded){var neighbor=source.getBlockType(pos);return neighbor!=null&&(neighbor==block||neighbor==companion||welded&&source.isBlockOpaqueCube(pos));}
    @Override public void renderStandalone(TessellatorGeneral tessellator,int meta,byte lightIndex){variant(kind==1?(meta&7)*32+16:16).renderStandalone(this,tessellator,0,0,0,meta,lightIndex,(BlockColor)BlockColorDispatcher.getInstance().getDispatch(this.block));}
}
