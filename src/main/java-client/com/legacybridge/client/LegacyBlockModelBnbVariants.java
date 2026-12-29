package com.legacybridge.client;
import com.legacybridge.bridge.*;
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
import java.util.List;

public final class LegacyBlockModelBnbVariants<T extends BlockLogic> extends BlockModelGeneric<T>{
    private final String[] ids;
    private final LegacyStationModelArt.VariantArt art;
    private final net.minecraft.src.Block shim;
    private volatile StaticBlockModel[] variants;
    public LegacyBlockModelBnbVariants(Block<T> block,BlockModelData data,String[] ids,LegacyStationModelArt.VariantArt art,Object shim){
        super(block,data);this.ids=ids.clone();this.art=art;this.shim=(net.minecraft.src.Block)shim;
    }
    private synchronized StaticBlockModel[] resolve(){
        if(variants!=null)return variants;var result=new StaticBlockModel[ids.length];result[0]=staticModel;
        for(int i=1;i<ids.length;i++)try{
            Object data=BlockModelDispatcher.loadDataModel(ids[i]);if(data instanceof BlockModelData model)result[i]=model.asModel();
        }catch(RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] Original source variant failed "+ids[i]+": "+failure);}
        return variants=result;
    }
    private StaticBlockModel model(int index){
        var models=variants;if(models==null)models=resolve();return index>=0&&index<models.length?models[index]:null;
    }
    public LegacyStationModelArt.VariantArt sourceArt(){return art;}
    public String[] sourceModelIds(){return ids.clone();}
    public StaticBlockModel sourceModel(int index){return model(index);}
    public List<LegacyStationModelArt.ModelChoice> selection(WorldSource source,TilePosc pos){
        int ordinal=0;
        if(LegacyStationState.wideBlock(shim)){
            Object state=LegacyStationWorldState.getView(source,pos.x(),pos.y(),pos.z());
            ordinal=LegacyStationState.ordinalOf(shim,state);
        }else if(art.states().size()>1)ordinal=(source.getBlockData(pos)>>>4)&15;
        return art.selected(ordinal,LegacyStationModelArt.VariantArt.seed(pos.x(),pos.y(),pos.z()));
    }
    @Override public StaticBlockModel getModel(WorldSource source,TilePosc pos){
        for(var choice:selection(source,pos)){var selected=model(choice.model());if(selected!=null)return selected;}
        return staticModel;
    }
    @Override public StaticBlockModel getModelFromData(int data){
        int ordinal=LegacyStationState.wideBlock(shim)?0:(data>>>4)&15;
        for(var choice:art.selected(ordinal,42L)){var selected=model(choice.model());if(selected!=null)return selected;}
        return staticModel;
    }
    @Override public boolean renderAttached(TessellatorGeneral tess,WorldSource world,TilePosc pos,boolean cull,IconCoordinate override){
        boolean rendered=false;
        for(var choice:selection(world,pos)){
            var selected=model(choice.model());if(selected==null)continue;
            rendered|=selected.renderAttached(this,tess,world,pos,-choice.x(),-choice.y(),0,0,0,0,choice.uvlock(),cull,override);
        }
        return rendered;
    }
}
