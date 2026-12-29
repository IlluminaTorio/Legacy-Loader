package com.legacybridge.client;

import com.legacybridge.bridge.LegacyNyaFluidVisuals;
import net.minecraft.client.render.block.model.BlockModelFluid;
import net.minecraft.client.render.texture.stitcher.TextureRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicFluid;

public final class LegacyNyaFluidModels {
    private LegacyNyaFluidModels(){}
    @SuppressWarnings({"rawtypes","unchecked"})
    public static Object make(Block<?> block){
        var visual=LegacyNyaFluidVisuals.of(block);
        if(visual==null||!(block.getLogic() instanceof BlockLogicFluid))return null;
        String still=choose(visual.stillKey(),visual.staticStillKey()),flow=choose(visual.flowKey(),visual.staticFlowKey());
        if(still==null||flow==null)return null;
        return new BlockModelFluid((Block)block,still,flow);
    }
    private static String choose(String preferred,String firstFrame){
        if(square(preferred))return preferred;
        return square(firstFrame)?firstFrame:null;
    }
    private static boolean square(String key){
        if(key==null||!TextureRegistry.hasTexture(key))return false;
        var c=TextureRegistry.getTexture(key);
        return c!=null&&c.getArea()>0&&c.width>0&&c.width==c.height&&c.parentAtlas==TextureRegistry.worldAtlas;
    }
}
