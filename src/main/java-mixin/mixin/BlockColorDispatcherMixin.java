package com.legacybridge.mixin;

import net.minecraft.client.render.block.color.BlockColorDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                                               
                                                                
                                                                              
                                                                           
                                                                             
                                                                                
  
                                                                        
                                                                           
                                                   
   
@Mixin(BlockColorDispatcher.class)
public class BlockColorDispatcherMixin {

        @Unique
        private final com.legacybridge.client.LegacyReloadGuard legacybridge$reloadGuard =
                        new com.legacybridge.client.LegacyReloadGuard();

        @Inject(method = "reload", at = @At("TAIL"))
        private void legacybridge$reapplyLegacyTints(CallbackInfo ci) {
                legacybridge$reloadGuard.run(() -> {
                        try {
                                com.legacybridge.bridge.Halplibe53Bridge.flushDeferredModels(
                                                "blockcolor", (Object) this);
                        } catch (RuntimeException | LinkageError ignored) {
                        }
                        try {
                                com.legacybridge.LegacyClientHooks.reapplyBlockColors();
                        } catch (RuntimeException | LinkageError ignored) {
                                                                                                    
                        }
                });
        }
}
