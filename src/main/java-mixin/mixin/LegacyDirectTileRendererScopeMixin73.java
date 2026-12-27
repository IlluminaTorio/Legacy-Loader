package com.legacybridge.mixin;
import com.legacybridge.client.LegacyDirectRenderer73;
import com.legacybridge.gl.LegacyGL11;
import net.minecraft.client.render.TileEntityRenderDispatcher;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tileentity.TileEntityRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.block.entity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(value=TileEntityRenderDispatcher.class,remap=false)
public abstract class LegacyDirectTileRendererScopeMixin73 {
    @Redirect(method="renderTileEntity",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/tileentity/TileEntityRenderer;doRender(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/block/entity/TileEntity;DDDF)V"))
    @SuppressWarnings({"rawtypes","unchecked"})
    private void legacybridge$renderDirectTile(TileEntityRenderer renderer,TessellatorGeneral tess,TileEntity tile,double x,double y,double z,float tick){
        if(!(renderer instanceof LegacyDirectRenderer73)){renderer.doRender(tess,tile,x,y,z,tick);return;}
        try(var scope=LegacyGL11.isolateEntityRender()){
            LegacyGL11.glMatrixMode(LegacyGL11.GL_MODELVIEW);
            LegacyGL11.beginEntityDraw(tess,GLRenderer.getLightIndex());
            try{renderer.doRender(tess,tile,x,y,z,tick);}finally{LegacyGL11.endEntityDraw();}
        }
    }
}
