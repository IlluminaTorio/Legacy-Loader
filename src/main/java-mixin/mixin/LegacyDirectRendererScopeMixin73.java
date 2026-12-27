package com.legacybridge.mixin;
import com.legacybridge.client.LegacyDirectRenderer73;
import com.legacybridge.gl.LegacyGL11;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(value=EntityRendererDispatcher.class,remap=false)
public abstract class LegacyDirectRendererScopeMixin73 {
    @Redirect(method="renderEntityWithPosYaw",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/EntityRenderer;render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Entity;DDDFF)V"))
    private void legacybridge$renderDirect(EntityRenderer renderer,TessellatorGeneral tess,Entity entity,double x,double y,double z,float yaw,float tick){
        legacybridge$scoped(renderer,tess,entity,x,y,z,yaw,tick,false);
    }
    @Redirect(method="renderEntityPreviewWithPosYaw",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/entity/EntityRenderer;renderPreview(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Entity;DDDFF)V"))
    private void legacybridge$renderDirectPreview(EntityRenderer renderer,TessellatorGeneral tess,Entity entity,double x,double y,double z,float yaw,float tick){
        legacybridge$scoped(renderer,tess,entity,x,y,z,yaw,tick,true);
    }
    @Unique
    @SuppressWarnings({"rawtypes","unchecked"})
    private static void legacybridge$scoped(EntityRenderer renderer,TessellatorGeneral tess,Entity entity,double x,double y,double z,float yaw,float tick,boolean preview){
        if(!(renderer instanceof LegacyDirectRenderer73)){if(preview)renderer.renderPreview(tess,entity,x,y,z,yaw,tick);else renderer.render(tess,entity,x,y,z,yaw,tick);return;}
        try(var scope=LegacyGL11.isolateEntityRender()){
            LegacyGL11.glMatrixMode(LegacyGL11.GL_MODELVIEW);
            LegacyGL11.beginEntityDraw(tess,entity.world==null?(byte)-1:entity.getLightIndex(tick));
            try{if(preview)renderer.renderPreview(tess,entity,x,y,z,yaw,tick);else renderer.render(tess,entity,x,y,z,yaw,tick);}finally{LegacyGL11.endEntityDraw();}
        }
    }
}
