package com.legacybridge.mixin;
import com.legacybridge.LegacyPlayerBases;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=Mob.class,remap=false)
public abstract class LegacyPlayerAPIHealthMixin {
    @Inject(method="heal",at=@At("HEAD"),cancellable=true)
    private void legacy$heal(int amount,CallbackInfo ci){
        if((Object)this instanceof Player p&&LegacyPlayerBases.heal(p,amount))ci.cancel();
    }
}
