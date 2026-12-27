package com.legacybridge.mixin;
import com.legacybridge.client.LegacyStationKeys;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.input.InputDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=KeyBinding.class,remap=false)
public abstract class LegacyStationNativeKeyMixin {
 @Inject(method="bind(Lnet/minecraft/client/input/InputDevice;I)Lnet/minecraft/client/option/KeyBinding;",at=@At("RETURN"),require=1)
 private void lb$stationRebind(InputDevice device,int code,CallbackInfoReturnable<KeyBinding> ci){LegacyStationKeys.sync((KeyBinding)(Object)this);}
 @Inject(method="unbind()Lnet/minecraft/client/option/KeyBinding;",at=@At("RETURN"),require=1)
 private void lb$stationUnbind(CallbackInfoReturnable<KeyBinding> ci){LegacyStationKeys.sync((KeyBinding)(Object)this);}
 @Inject(method="resetToDefault()Lnet/minecraft/client/option/KeyBinding;",at=@At("RETURN"),require=1)
 private void lb$stationReset(CallbackInfoReturnable<KeyBinding> ci){LegacyStationKeys.sync((KeyBinding)(Object)this);}

}
