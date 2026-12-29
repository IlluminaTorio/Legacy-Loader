package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
import java.lang.reflect.Method;

public final class LegacyBlockModelBnbAmetrine<T extends BlockLogic> extends BlockModelStandard<T>{
    private final String base;
    private final Method noise;
    public LegacyBlockModelBnbAmetrine(Block<T> block,net.minecraft.src.Block source,String base){
        super(block);this.base=base;setAllTextures(base);onRenderLayer(source.getRenderBlockPass());
        try{noise=source.getClass().getDeclaredMethod("getTypeAt",int.class,int.class,int.class);noise.setAccessible(true);}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Original ametrine noise unavailable",e);}
    }
    public int variant(int x,int y,int z){
        try{return Math.max(0,Math.min(15,((Number)noise.invoke(null,x,y,z)).intValue()));}
        catch(ReflectiveOperationException e){throw new IllegalStateException("Original ametrine texture callback",e);}
    }
    @Override public IconCoordinate getBlockTexture(WorldSource source,TilePosc pos,Side side){
        var icon=LegacyTextureLookup.find(base+"_noise"+variant(pos.x(),pos.y(),pos.z()));
        return icon!=null?icon:super.getBlockTexture(source,pos,side);
    }
}
