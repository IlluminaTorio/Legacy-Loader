package com.legacybridge.mixin;
import com.legacybridge.bridge.Legacy73ArmorSkin;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Mob;
import org.useless.dragonfly.models.entity.StaticEntityModel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(MobRenderer.class)
public abstract class Legacy73ArmorColorMixin {
    @Inject(method="render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Mob;DDDFF)V",at=@At(value="INVOKE",target="Lorg/useless/dragonfly/models/entity/StaticEntityModel;render()V",ordinal=0),locals=LocalCapture.CAPTURE_FAILHARD,require=1)
    private void lb$sourceArmorColor(TessellatorGeneral tess,Mob mob,double x,double y,double z,float yaw,float partial,CallbackInfo ci,int maxLayer,float alpha,boolean translucent,int layer,StaticEntityModel model){
        Legacy73ArmorSkin.Skin skin=Legacy73ArmorSkin.resolve(mob,layer);
        if(skin!=null){int c=skin.argb();GLRenderer.setColor4f((c>>>16&255)/255f,(c>>>8&255)/255f,(c&255)/255f,alpha*(c>>>24)/255f);}
    }
    @Inject(method="render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Mob;DDDFF)V",at=@At(value="INVOKE",target="Lorg/useless/dragonfly/models/entity/StaticEntityModel;render()V",ordinal=0,shift=At.Shift.AFTER),locals=LocalCapture.CAPTURE_FAILHARD,require=1)
    private void lb$restoreNativeColor(TessellatorGeneral tess,Mob mob,double x,double y,double z,float yaw,float partial,CallbackInfo ci,int maxLayer,float alpha,boolean translucent,int layer,StaticEntityModel model){
        if(Legacy73ArmorSkin.resolve(mob,layer)!=null)GLRenderer.setColor4f(1,1,1,alpha);
    }
}
