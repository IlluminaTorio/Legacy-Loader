package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyBnbBoat;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



@Mixin(value=Player.class,remap=false)public abstract class LegacyBnbBoatPlayerMixin {
 @Inject(method="lavaHurt()V",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceRiderLava(CallbackInfo ci){if(LegacyBnbBoat.rider((Player)(Object)this))ci.cancel();}
 @Inject(method="fireHurt()V",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceRiderFire(CallbackInfo ci){if(LegacyBnbBoat.rider((Player)(Object)this))ci.cancel();}
}
