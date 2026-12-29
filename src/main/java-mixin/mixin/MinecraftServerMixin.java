package com.legacybridge.mixin;

import com.legacybridge.LegacyTestDriver;
import com.legacybridge.LegacyTicker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;




@Mixin(targets = "net.minecraft.server.MinecraftServer")
public abstract class MinecraftServerMixin {




        @ModifyVariable(method = "initWorld(Lnet/minecraft/core/world/save/ISaveFormat;Ljava/lang/String;J)V",
                at = @At("STORE"), index = 7, require = 1)
        private it.unimi.dsi.fastutil.objects.ObjectIterator<net.minecraft.core.world.Dimension> lb$overworldFirst(
                it.unimi.dsi.fastutil.objects.ObjectIterator<net.minecraft.core.world.Dimension> nativeOrder) {


                var ordered = new it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.core.world.Dimension>();
                nativeOrder.forEachRemaining(ordered::add);
                for (int i = 0; i < ordered.size(); i++) {
                        if (ordered.get(i).id == 0) {
                                if (i != 0) ordered.add(0, ordered.remove(i));
                                break;
                        }
                }
                return ordered.iterator();
        }


        @Inject(method = "initWorld", at = @At("HEAD"), require = 1)
        private void lb$earlyBlastAlloy(CallbackInfo ci) {
                com.legacybridge.LegacyIC2BlastAlloyCompat.flush();




                com.legacybridge.bridge.LegacyBTA73Bridge.dispatchTerrainFacade();
        }
        @Shadow public abstract void initiateShutdown();
        @Shadow public String argWorld;
        @org.spongepowered.asm.mixin.Unique
        private boolean lb$startupBlockedBeforeInitialization;



        @Inject(method = "startServer()Z", at = @At("HEAD"), cancellable = true, require = 1)
        private void lb$checkSaveIds(CallbackInfoReturnable<Boolean> ci) {
                String reason = com.legacybridge.LegacyIdMap.worldLoadBlocker();
                boolean idMapBlocker=reason!=null;
                if(reason==null) {




                        try {
                                String name=argWorld;
                                if(name==null){
                                        var props=new java.util.Properties();
                                        var file=java.nio.file.Path.of("server.properties");
                                        if(java.nio.file.Files.isRegularFile(file))try(var in=java.nio.file.Files.newInputStream(file)){props.load(in);}
                                        name=props.getProperty("level-name","world");
                                }
                                if(com.legacybridge.LegacyBetaWorldImport.needsImport(java.nio.file.Path.of(".").resolve(name)))
                                        reason="Raw Beta McRegion save '"+name+"' protected from in-place conversion. Import it in the BTA client first, then select the native -BTA copy as the server level.";
                        }catch(java.io.IOException|RuntimeException failure){
                                reason="Cannot safely inspect the selected server save: "+failure.getMessage();
                        }
                }
                if (reason == null) return;
                com.legacybridge.Logger.warn((idMapBlocker?"[idmap]":"[world-import]")+" dedicated server not started: " + reason);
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

        @Inject(method="startServer()Z",at=@At(value="INVOKE",target="Lnet/minecraft/server/MinecraftServer;initWorld(Lnet/minecraft/core/world/save/ISaveFormat;Ljava/lang/String;J)V",shift=At.Shift.BEFORE),require=1)
        private void lb$stationAfterNativeContentBeforeWorld(CallbackInfoReturnable<Boolean> ci){
            com.legacybridge.bridge.LegacyStationAfterContent.dispatch();
        }

        @Inject(method = "startServer()Z", at = @At("RETURN"), require = 1)
        private void lb$afterGameStart(CallbackInfoReturnable<Boolean> ci) {
                if (!Boolean.TRUE.equals(ci.getReturnValue())) return;


                try {
                        com.legacybridge.bridge.LegacyEngineBridge.markServerInstance();
                } catch (Throwable ignored) {
                }


                try {
                        com.legacybridge.bridge.LegacyStationRecipes.dispatch();
                        com.legacybridge.bridge.LegacyBTA73Bridge.runDeferredRecipes();
                        com.legacybridge.bridge.LegacyBTA73Bridge.dispatchAfterGameStart();
                        com.legacybridge.LegacyRecipeBridge.flush();
                        com.legacybridge.LegacyRecipeIngredientPatches.refresh();
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[bta73] afterGameStart dispatch failed: " + t);
                }
        }

        @Inject(method = "doTick()V", at = @At("TAIL"))
        private void lb$serverTick(CallbackInfo ci) {
                LegacyTestDriver.onServerTick(this);
                try {
                        LegacyTicker.onServerTick();
                        com.legacybridge.LegacyAetherServerTravel.tick((net.minecraft.server.MinecraftServer)(Object)this);
                        com.legacybridge.bridge.LegacyNfcPortalServer.tick((net.minecraft.server.MinecraftServer)(Object)this);
                } catch (Throwable t) {
                        com.legacybridge.Logger.warn("[Tick] dispatch failed: " + t);
                }
        }
}
