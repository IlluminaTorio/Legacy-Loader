package com.legacybridge.client;

import com.legacybridge.bridge.LegacyStationBuildcraftGateArt;
import net.minecraft.client.render.item.model.ItemModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.*;
import java.util.*;
import org.joml.Matrix4f;

public final class LegacyStationGateItemModel extends ItemModelStandard {
    public LegacyStationGateItemModel(Item item){super(item);}
    public static List<IconCoordinate> coordinates(ItemStack stack){
        List<IconCoordinate> result=new ArrayList<>();
        for(var layer:LegacyStationBuildcraftGateArt.layers(stack)){
            var icon=coordinate(layer.nativeKey());if(icon==null)icon=coordinate(layer.firstFrameKey());
            if(icon==null)return List.of();result.add(icon);
        }
        return List.copyOf(result);
    }
    private static IconCoordinate coordinate(String key){
        var icon=LegacyTextureLookup.find(key);
        return icon!=null&&icon.width>0&&icon.width==icon.height&&icon.parentAtlas==TextureRegistry.worldAtlas?icon:null;
    }
    @Override public IconCoordinate getIcon(Entity entity,ItemStack stack){
        var layers=coordinates(stack);return layers.isEmpty()?super.getIcon(entity,stack):layers.get(0);
    }
    @Override protected void renderSingle(TessellatorGeneral tess,Entity entity,ItemStack stack,boolean items3d,byte light,int color,float partialTick,boolean mirror){
        var layers=coordinates(stack);
        if(layers.isEmpty()){super.renderSingle(tess,entity,stack,items3d,light,color,partialTick,mirror);return;}
        byte packed=itemfullBright?net.minecraft.core.util.helper.LightIndexHelper.lightIndex2i(15,15):light;
        var matrix=GLRenderer.modelM4f();var previous=new Matrix4f(matrix);
        try{
            renderCoordinate(tess,layers.get(0),packed,color,items3d,mirror);


            if(items3d)matrix.scale(1F,1F,1.05F);
            for(int i=1;i<layers.size();i++)renderCoordinate(tess,layers.get(i),packed,color,items3d,mirror);
        }finally{matrix.set(previous);}
    }
}
