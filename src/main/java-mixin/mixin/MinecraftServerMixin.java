package com.legacybridge.mixin;

import com.legacybridge.LegacyTicker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

                                                              
                                                                          
                                                                              
@Mixin(targets = "net.minecraft.server.MinecraftServer")
public abstract class MinecraftServerMixin {
                                                                               
                                                                               
                                                                                
                                                                                
        @Redirect(method = "initWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/world/Dimension;getDimensionList()Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;"), require = 1)
        private it.unimi.dsi.fastutil.ints.Int2ObjectMap<net.minecraft.core.world.Dimension> lb$overworldFirst() {
                var registered = net.minecraft.core.world.Dimension.getDimensionList();
                if (!registered.containsKey(0)) return registered;
                var ordered = new it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap<net.minecraft.core.world.Dimension>();
                ordered.put(0, registered.get(0));
                for (int id : registered.keySet().toIntArray()) {
                        if (id != 0) ordered.put(id, registered.get(id));
                }
                return it.unimi.dsi.fastutil.ints.Int2ObjectMaps.unmodifiable(ordered);
        }
        @Shadow public abstract void initiateShutdown();
        @org.spongepowered.asm.mixin.Unique
        private boolean lb$startupBlockedBeforeInitialization;

                                                                         
                                                                              
        @Inject(method = "startServer()Z", at = @At("HEAD"), cancellable = true, require = 1)
        private void lb$checkSaveIds(CallbackInfoReturnable<Boolean> ci) {
                String reason = com.legacybridge.LegacyIdMap.worldLoadBlocker();
                if (reason == null) return;
                com.legacybridge.Logger.warn("[idmap] dedicated server not started: " + reason);
                lb$startupBlockedBeforeInitialization = true;
                initiateShutdown();
                ci.setReturnValue(false);
        }


                                                                               
                                                                           
        @Inject(method = "stopServer()V", at = @At("HEAD"), cancellable = true, require = 1)
        private void lb$skipUninitializedShutdown(CallbackInfo ci) {
                if (lb$startupBlockedBeforeInitialization) ci.cancel();
        }

        @Inject(method = "startServer()Z", at = @At("HEAD"), require = 1)
        private void lb$beforeGameStart(CallbackInfoReturnable<Boolean> ci) {
                                                                              
                                                                               
                                                            
                try {
                        com.legacybridge.bridge.LegacyBTA73Bridge.dispatchBeforeGameStart();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] beforeGameStart dispatch failed: " + t);
                }
        }

        @Inject(method = "startServer()Z", at = @At("RETURN"), require = 1)
        private void lb$afterGameStart(CallbackInfoReturnable<Boolean> ci) {
                if (!Boolean.TRUE.equals(ci.getReturnValue())) return;
                                                                             
                                                                      
                try {
                        com.legacybridge.bridge.LegacyEngineBridge.markServerInstance();
                } catch (Throwable ignored) {
                }
                                                                            
                                                                   
                try {
                        com.legacybridge.bridge.LegacyBTA73Bridge.runDeferredRecipes();
                        com.legacybridge.bridge.LegacyBTA73Bridge.dispatchAfterGameStart();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] afterGameStart dispatch failed: " + t);
                }
        }

        @Inject(method = "doTick()V", at = @At("TAIL"))
        private void lb$serverTick(CallbackInfo ci) {
                try {
                        LegacyTicker.onServerTick();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[Tick] dispatch failed: " + t);
                }
        }
}
