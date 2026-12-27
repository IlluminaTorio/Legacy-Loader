package com.legacybridge.mixin;
import com.legacybridge.client.LegacyStationKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(targets="net.minecraft.client.gui.Screen",remap=false)
public abstract class LegacyStationGuiKeyEventMixin {
 @Inject(method="updateEvents()V",at=@At(value="INVOKE",target="Lorg/lwjgl/input/Keyboard;getEventKeyState()Z",ordinal=0),require=1)
 private void lb$stationGuiKey(CallbackInfo ci){LegacyStationKeys.keyEvent(true);}
}
