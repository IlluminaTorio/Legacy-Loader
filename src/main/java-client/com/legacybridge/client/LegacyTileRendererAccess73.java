package com.legacybridge.client;
import net.minecraft.client.render.TileEntityRenderDispatcher;
import net.minecraft.client.render.tileentity.TileEntityRenderer;
import net.minecraft.client.render.tileentity.TileEntityRendererFlag;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.entity.TileEntityFlag;
public interface LegacyTileRendererAccess73 {
    static void renderFlag(TileEntityRendererFlag renderer,TileEntityFlag flag,double x,double y,double z,float partial,boolean pole,float angle,float scale,TessellatorGeneral tess){
        renderer.doRender(tess,flag,x,y,z,partial,pole,angle,scale);
    }
    void legacybridge$setDispatcher73(TileEntityRenderDispatcher dispatcher);
    static void setDispatcher(TileEntityRenderer<?> renderer,TileEntityRenderDispatcher dispatcher){
        ((LegacyTileRendererAccess73)renderer).legacybridge$setDispatcher73(dispatcher);
    }
}
