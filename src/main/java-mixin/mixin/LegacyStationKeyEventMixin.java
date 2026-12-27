package com.legacybridge.mixin;
import com.legacybridge.client.LegacyStationKeys;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Minecraft.class,remap=false)
public abstract class LegacyStationKeyEventMixin {
 @Inject(method="runTick()V",at=@At(value="INVOKE",target="Lorg/lwjgl/input/Keyboard;getEventKeyState()Z",ordinal=0),require=1)
 private void lb$stationGameKey(CallbackInfo ci){
   var m=(Minecraft)(Object)this;
   LegacyStationKeys.keyEvent(m.currentScreen!=null||m.currentWorld==null||m.thePlayer==null);
 }
}
