package com.legacybridge.mixin;

import com.legacybridge.client.FutureClientTicks;
import com.legacybridge.client.LegacyForgeHud;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Minecraft.class,remap=false)
public abstract class FutureClientTickMixin {
    @Inject(method="runTick()V",at=@At("HEAD"),require=1)
    private void ll$clientStart(CallbackInfo ci){FutureClientTicks.client((Minecraft)(Object)this,true);}
    @Inject(method="runTick()V",at=@At("RETURN"),require=1)
    private void ll$clientEnd(CallbackInfo ci){FutureClientTicks.client((Minecraft)(Object)this,false);}



    @Inject(method="run()V",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/WorldRenderer;updateCameraAndRender(F)V"),require=1)
    private void ll$frameStart(CallbackInfo ci){
        if(FutureClientTicks.hasFrameHooks())LegacyForgeHud.futureFrame((Minecraft)(Object)this,true);
    }
    @Inject(method="run()V",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/WorldRenderer;updateCameraAndRender(F)V",shift=At.Shift.AFTER),require=1)
    private void ll$frameEnd(CallbackInfo ci){
        if(FutureClientTicks.hasFrameHooks())LegacyForgeHud.futureFrame((Minecraft)(Object)this,false);
    }
}
