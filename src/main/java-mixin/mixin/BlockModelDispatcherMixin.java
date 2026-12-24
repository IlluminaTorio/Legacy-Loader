package com.legacybridge.mixin;

import net.minecraft.client.render.block.model.BlockModelDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                                            
                                                                           
                                                                       
                                                                         
                                                                      
                                                                         
                                                             
                                                                           
                
   
@Mixin(BlockModelDispatcher.class)
public class BlockModelDispatcherMixin {

        @Unique
        private final com.legacybridge.client.LegacyReloadGuard legacybridge$reloadGuard =
                        new com.legacybridge.client.LegacyReloadGuard();

        @Inject(method = "reload", at = @At("TAIL"))
        private void legacybridge$reapplyLegacyModels(CallbackInfo ci) {
                legacybridge$reloadGuard.run(() -> {
                        try {
                                com.legacybridge.bridge.Halplibe53Bridge.flushDeferredModels(
                                                "block", (Object) this);
                        } catch (RuntimeException | LinkageError ignored) {
                        }
                        try {
                                com.legacybridge.LegacyClientHooks.reapplyBlockModels();
                        } catch (RuntimeException | LinkageError ignored) {
                                                                                                    
                        }
                });
        }
}
