package com.legacybridge.mixin;

import com.legacybridge.LegacyAlchemyArmorCompat;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=Player.class, remap=false)
public abstract class LegacyAlchemyPlayerMixin {
    @Unique private int lb$alchemyInjuredTicks;

    @Inject(method="tick", at=@At("HEAD"), require=1)
    private void lb$alchemyTick(CallbackInfo ci) {
        lb$alchemyInjuredTicks = LegacyAlchemyArmorCompat.tick((Player)(Object)this, lb$alchemyInjuredTicks);
    }

                                                                     
    @Inject(method="causeFallDamage", at=@At(value="INVOKE", target="Lnet/minecraft/core/entity/Mob;causeFallDamage(F)V"), cancellable=true, require=1)
    private void lb$alchemyFall(float distance, CallbackInfo ci) {
        if (LegacyAlchemyArmorCompat.preventFall((Player)(Object)this, distance)) ci.cancel();
    }
}
