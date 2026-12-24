package com.legacybridge.mixin;

import com.legacybridge.LegacyEntityRegistry;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EntityRendererDispatcher.class})
public class EntityRendererDispatcherMixin {
    @Inject(method="renderEntityWithPosYaw",at=@At("TAIL"))
    private void lb$petsOverlay(net.minecraft.client.render.tessellator.TessellatorGeneral tess,Entity entity,double x,double y,double z,float yaw,float partialTick,CallbackInfo ci){
        com.legacybridge.client.LegacyPetsOverlay.render((EntityRendererDispatcher)(Object)this,tess,entity,x,y,z);
    }

    @Inject(method={"reload()V"}, at={@At(value="TAIL")})
    private void lb$reapplyRenderers(CallbackInfo callbackInfo) {
        try {
            com.legacybridge.bridge.Halplibe53Bridge.flushDeferredModels(
                            "entity", (Object) this);
        } catch (Throwable ignored) {
        }
        LegacyEntityRegistry.applyRenderers();
    }

    @Inject(method={"onWorldChanged(Lnet/minecraft/core/world/World;)V"}, at={@At(value="TAIL")})
    private void lb$reapplyRenderersWorld(World world, CallbackInfo callbackInfo) {
        LegacyEntityRegistry.applyRenderers();
    }

                                                                           
                                                                          
                                                                           
                                                                          
                                                                           
                                                                            
                                                                         
                                                                           
    @Inject(method={"getRenderer(Lnet/minecraft/core/entity/Entity;)Lnet/minecraft/client/render/entity/EntityRenderer;"},
                    at={@At(value="HEAD")}, cancellable=true)
    private void lb$resolveLegacyRenderer(Entity entity, CallbackInfoReturnable<EntityRenderer> cir) {
        if (entity == null) return;
        try {
            EntityRenderer r = (EntityRenderer) LegacyEntityRegistry.resolveRendererFor(entity.getClass());
            if (r != null) {
                                                                                
                                                                                  
                                                                             
                LegacyEntityRegistry.ensureInited(r, entity.getClass(),
                                (EntityRendererDispatcher) (Object) this);
                cir.setReturnValue(r);
            }
        } catch (Throwable ignored) {
        }
    }
}
