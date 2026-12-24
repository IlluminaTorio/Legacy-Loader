package com.legacybridge.mixin;
import com.legacybridge.client.LegacyAether101Visuals;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

                                                                         
                                                                             
@Mixin(value=EntityRendererDispatcher.class,remap=false)
public abstract class LegacyAether101VisibilityMixin {
    @Inject(method={"renderEntityWithPosYaw","renderEntityPreviewWithPosYaw"},at=@At("HEAD"),cancellable=true,require=2)
    private void aether101$cloak(TessellatorGeneral tess,Entity e,double x,double y,double z,float yaw,float pt,CallbackInfo ci){
        if(LegacyAether101Visuals.invisible(e))ci.cancel();
    }
}
