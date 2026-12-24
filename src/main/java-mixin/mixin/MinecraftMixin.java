package com.legacybridge.mixin;

import com.legacybridge.LegacyClientHooks;
import com.legacybridge.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

   
                                                                                
  
                                                                              
                                                                               
                                                                                
                                                                              
                                                                             
                                                                    
   
@Mixin(targets = "net.minecraft.client.Minecraft")
public abstract class MinecraftMixin {
    @org.spongepowered.asm.mixin.Shadow public net.minecraft.client.gui.Screen currentScreen;
    @org.spongepowered.asm.mixin.Shadow public abstract void displayScreen(net.minecraft.client.gui.Screen screen);

       
                                                                            
                                                                         
                                                                               
                                                                              
                                                                            
                                                                              
                                                               
       
    private static net.minecraft.client.Minecraft a;

    @Inject(method = "startGame()V", at = @At("HEAD"), require = 1)
    private void lb$beforeStartGame(CallbackInfo ci) {
                                                                                 
                                                                         
                                                                              
                                                                     
        try {
            com.legacybridge.bridge.LegacyBTA73Bridge.dispatchBeforeGameStart();
        } catch (Throwable t) {
            Logger.warn("[bta73] beforeGameStart dispatch failed: " + t);
        }
    }

    @Inject(method = "startGame()V", at = @At("TAIL"), require = 1)
    private void lb$afterStartGame(CallbackInfo ci) {
                                                                      
                                                                         
                                                                             
                                                        
        try {
            com.legacybridge.bridge.LegacyBTA73Bridge.dispatchAfterGameStart();
        } catch (Throwable t) {
            Logger.warn("[bta73] afterGameStart dispatch failed: " + t);
        }
        try {
            LegacyClientHooks.apply();
        } catch (Throwable t) {
            Logger.error("[client] post-boot wiring failed", t);
        }
    }

    @Inject(method = "<init>*", at = @At("RETURN"), require = 1)
    private void lb$initLegacyAlias(CallbackInfo ci) {
        try {
            a = (net.minecraft.client.Minecraft) (Object) this;
        } catch (Throwable ignored) {
        }
    }

    @Inject(method="run()V",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Renderer;beginRenderGame(F)V"),require=1)
    private void legacy$dynamicLightFrame(CallbackInfo ci){com.legacybridge.bridge.LegacyDynamicLightCompat.frame();}

                                                                              
                                                                          
                                                            
    @Inject(method = "runTick()V", at = @At("TAIL"), require = 1)
    private void lb$gameTick(CallbackInfo ci) {
        try {
            com.legacybridge.LegacyTicker.onClientTick();
        } catch (Throwable t) {
            Logger.warn("[Tick] client dispatch failed: " + t);
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private String lb$saveBlocked;

                                                                          
                                                                       
    @Inject(method = "runTick()V", at = @At("HEAD"), require = 1)
    private void lb$showSaveBlocker(CallbackInfo ci) {
        String reason = lb$saveBlocked;
        if (reason == null) return;
        lb$saveBlocked = null;
        net.minecraft.client.gui.Screen parent = currentScreen;
        if (parent == null) parent = new net.minecraft.client.gui.ScreenMainMenu();
        displayScreen(new net.minecraft.client.gui.popup.PopupBuilder(parent, 255)
                .withLabelLiteral("LegacyBridge stopped world loading", 0xFFFFAA55)
                .withMessageBox("id-map-recovery", 106, reason, 43)
                .withLabelLiteral("Your world has not been opened.")
                .withButtonGroup("ok", new String[]{"Back"}, new int[]{0})
                .closeOnEsc(0).closeOnEnter(0).build());
    }

                                                                              
                                                                     
    @Inject(method = "runTick()V", at = @At("HEAD"), require = 1)
    private void lb$frameBeat(CallbackInfo ci) {
        com.legacybridge.LegacyWatchdog.frameBeat();
    }

                                                                             
    @Inject(method = {
            "createAndStartWorld(Lnet/minecraft/core/world/settings/WorldConfiguration;)V",
            "startWorld(Ljava/lang/String;)V"
    }, at = @At("HEAD"), cancellable = true, require = 2)
    private void lb$armWatchdog(CallbackInfo ci) {
        String reason = com.legacybridge.LegacyIdMap.worldLoadBlocker();
        if (reason != null) {
            Logger.warn("[idmap] client world start blocked: " + reason);
            lb$saveBlocked = reason;
            ci.cancel();
            return;
        }
        try {
            com.legacybridge.LegacyWatchdog.armWorldLoad();
        } catch (Throwable ignored) {
        }
    }

                                                                        
                                                                          
                                                                      
                                                                         
                                                                        
                                                                            
                                                                         
                                                                     
                                     
      
                                                                            
                                                                           
                                                                           
                                                                         
                                                                             
                                                              
    @Inject(method = "checkBoundInputs(Lnet/minecraft/client/input/InputDevice;)Z",
                    at = @At("HEAD"), cancellable = true, require = 0)
    private void lb$squelchGuidebookInLegacyVehicle(net.minecraft.client.input.InputDevice device,
                    org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
        try {
            net.minecraft.client.Minecraft self = (net.minecraft.client.Minecraft) (Object) this;
            Object playerObj = self.getClass().getField("thePlayer").get(self);
            if (!(playerObj instanceof net.minecraft.core.entity.player.Player)) return;
            net.minecraft.core.entity.player.Player player =
                            (net.minecraft.core.entity.player.Player) playerObj;
            Object vehicle = player.getClass().getField("vehicle").get(player);
            if (vehicle == null) return;
            if (!com.legacybridge.bridge.LegacyEntityBridge.isLegacyEntity(vehicle)) return;
            if (net.minecraft.client.option.GameSettings.KEY_GUIDEBOOK.isPressEvent(device)) {
                Logger.info("[input] guidebook key consumed: player riding legacy "
                                + vehicle.getClass().getName());
                cir.setReturnValue(Boolean.TRUE);
            }
        } catch (Throwable t) {
            Logger.warn("[input] guidebook suppression failed: " + t);
        }
    }
}
