package com.legacybridge.mixin;

import net.minecraft.client.render.item.model.ItemModelDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                                          
                                                                        
                                                                      
                                                                        
                                                                            
                                                                            
                                                                           
                                                         
  
                                                                          
                                                 
   
@Mixin(ItemModelDispatcher.class)
public class ItemModelDispatcherMixin {

        @Unique
        private final com.legacybridge.client.LegacyReloadGuard legacybridge$reloadGuard =
                        new com.legacybridge.client.LegacyReloadGuard();

        @Inject(method = "reload", at = @At("TAIL"))
        private void legacybridge$reapplyLegacyItemModels(CallbackInfo ci) {
                legacybridge$reloadGuard.run(() -> {
                        try {
                                com.legacybridge.bridge.Halplibe53Bridge.flushDeferredModels(
                                                "item", (Object) this);
                        } catch (RuntimeException | LinkageError ignored) {
                        }
                        try {
                                com.legacybridge.LegacyClientHooks.reapplyItemModels();
                        } catch (RuntimeException | LinkageError ignored) {
                                                                                                    
                        }
                });
        }
}
