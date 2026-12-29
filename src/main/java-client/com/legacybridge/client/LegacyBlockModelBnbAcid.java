package com.legacybridge.client;
import net.minecraft.client.render.block.model.BlockModelStandard;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;

public final class LegacyBlockModelBnbAcid<T extends BlockLogic> extends BlockModelStandard<T>{
    private final net.minecraft.src.Block source;
    public LegacyBlockModelBnbAcid(Block<T> block,net.minecraft.src.Block source){
        super(block);this.source=source;setAllTextures("bnb:block/sulphuric_acid_flowing");
        setTex("bnb:block/sulphuric_acid_still",Side.TOP,Side.BOTTOM);onRenderLayer(source.getRenderBlockPass());
    }
    @Override public boolean render(TessellatorGeneral tess,WorldSource world,TilePosc pos){
        return LegacyFluidRenderer.render(source,tess,world,new TilePos(pos),this);
    }
    @Override public boolean shouldItemRender3d(){return false;}
}
