package com.legacybridge.client;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.Item;
import net.minecraft.client.render.block.model.BlockModelStandard;
import java.util.function.Function;
import com.legacybridge.bridge.*;
import net.minecraft.client.render.block.model.*;
import net.minecraft.client.render.block.color.BlockColorLeavesOak;
import net.minecraft.client.render.colorizer.Colorizers;
import net.minecraft.client.render.texture.stitcher.*;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePosc;
public final class LegacyEarlyBlockModels {
    private LegacyEarlyBlockModels(){}
    @SuppressWarnings({"rawtypes","unchecked"}) public static Object standard(Block<?> b,String texture){return new BlockModelStandard(b).withTextures(texture);}

    private static IconCoordinate token(Block<?> b,String owner,int n){String path=LegacyEarlyBlockTextures.path(owner,n);if(path!=null&&TextureRegistry.hasTexture(path))return TextureRegistry.getTexture(path);

        if(n==17+4*32)return BlockModelDispatcher.getInstance().getDispatch(Blocks.BLOCK_GOLD).getParticleTexture(Side.TOP,0);
        if(n==19+4*32)return BlockModelDispatcher.getInstance().getDispatch(Blocks.BLOCK_STEEL).getParticleTexture(Side.TOP,0);
        if(n==2+20*32&&TextureRegistry.hasTexture("minecraft:block/leaves/oak_fancy"))return TextureRegistry.getTexture("minecraft:block/leaves/oak_fancy");
        return BlockModelStandard.BLOCK_TEXTURE_MISSING;
    }
    public static Object legacyColor(LegacyEarlyBlockApi.ColorSpec source){
        try{return new BlockColorLeavesOak((net.minecraft.client.render.colorizer.Colorizer)Colorizers.class.getField(source.name()).get(null));}
        catch(ReflectiveOperationException e){throw new IllegalArgumentException("Unmapped old leaves color "+source.name(),e);}
    }
    public static Object legacy(Block<?> b,String owner,LegacyEarlyBlockApi.ModelSpec spec){
        int type=spec==null?0:spec.renderType();
        if(type==1){return new BlockModelCrossedSquares(b).setAllTextures(token(b,owner,LegacyEarlyBlockApi.textures(b)[0]));}
        if(type==27 || b.getLogic() instanceof LegacyEarlyBlockApi.Log){var model=new BlockModelAxisAligned(b);for(Side side:Side.sides)model.setTex(token(b,owner,LegacyEarlyBlockApi.textures(b)[side.id]),side);return model;}
        if(type==0){return new SourceModel(b,owner);}
        var callback=LegacyEarlyRenderCallbacks.callback(owner,type);if(callback!=null)return new CallbackModel(b,owner,callback);

        throw new UnsupportedOperationException("Historical render type "+type+" requires source callback adapter");
    }
    private static class SourceModel extends BlockModelStandard {
        final Block<?> source; final String owner; final int[] authored; final boolean rotateGui,staticRotatable;
        SourceModel(Block<?> b,String owner){super(b);source=b;this.owner=owner;authored=LegacyEarlyBlockApi.textures(b).clone();
            boolean rotatable=b.getLogic() instanceof LegacyEarlyBlockApi.Rotatable||b.getLogic() instanceof LegacyEarlyBlockApi.TileRotatable;
            boolean staticSelector=false;if(rotatable)try{Class<?> declarer=b.getLogic().getClass().getMethod("getBlockTextureFromSideAndMetadata",Side.class,int.class).getDeclaringClass();staticSelector=declarer==LegacyEarlyBlockApi.Rotatable.class||declarer==LegacyEarlyBlockApi.TileRotatable.class;}catch(ReflectiveOperationException ignored){}
            staticRotatable=staticSelector;rotateGui=staticSelector&&authored[2]!=authored[3]&&authored[2]!=authored[4]&&authored[2]!=authored[5];
            for(Side side:Side.sides)setTex(token(b,owner,authored[side.id]),side);}
        @Override public org.useless.dragonfly.DisplayPos getItemDisplayPos(String pos){
            var original=super.getItemDisplayPos(pos);

            if(rotateGui&&"gui".equals(pos))return new org.useless.dragonfly.DisplayPos(original.tx,original.ty,original.tz,original.rx,-45F,original.rz,original.sx,original.sy,original.sz);
            return original;
        }
        @Override public IconCoordinate getBlockTextureFromSideAndMetadata(Side side,int meta){
            if(staticRotatable){int at=6*meta+side.id;var map=net.minecraft.core.util.helper.Sides.orientationLookUpHorizontal;return token(source,owner,authored[at<0||at>=map.length?0:map[at]]);}
            if(source.getLogic() instanceof LegacyEarlyBlockApi.Logic logic)return token(source,owner,logic.getBlockTextureFromSideAndMetadata(side,meta));return token(source,owner,LegacyEarlyBlockApi.textures(source)[side.id]);}
        @Override public IconCoordinate getBlockTexture(WorldSource w,TilePosc p,Side side){if(source.getLogic() instanceof LegacyEarlyBlockApi.Logic logic)return token(source,owner,logic.getBlockTexture(w,p.x(),p.y(),p.z(),side));return super.getBlockTexture(w,p,side);}
    }
    private static final class CallbackModel extends SourceModel {
        final java.lang.reflect.Method callback;
        CallbackModel(Block<?> b,String owner,LegacyEarlyRenderCallbacks.Callback info){super(b,owner);try{var cls=Class.forName(info.className().replace('/','.'),false,b.getLogic().getClass().getClassLoader());var target=Class.forName(info.sourceBlockType().replace('/','.'),false,b.getLogic().getClass().getClassLoader());if(!target.isInstance(b.getLogic()))throw new IllegalStateException("Original source block type mismatch");callback=cls.getMethod(info.method(),LegacyEarlyRenderBlocks.class,WorldSource.class,target,int.class,int.class,int.class);if(!java.lang.reflect.Modifier.isStatic(callback.getModifiers()))throw new IllegalStateException("Not original static callback");}catch(ReflectiveOperationException e){throw new IllegalArgumentException("Original native render callback unavailable",e);}}
        @Override public boolean render(net.minecraft.client.render.tessellator.TessellatorGeneral tess,WorldSource world,TilePosc pos){try{return LegacyEarlyRenderBlocks.invoke(callback,new LegacyEarlyRenderBlocks(this,source,world,pos,tess,renderBlocks));}catch(ReflectiveOperationException e){throw new IllegalStateException("Original legacy renderer failed",e);}}
    }
    public static void queueItem(Block<?> b,Function<Item,?> f){com.legacybridge.bridge.Halplibe53Bridge.setBlockItemModel(b,()->f.apply(b.asItem()));}
}
