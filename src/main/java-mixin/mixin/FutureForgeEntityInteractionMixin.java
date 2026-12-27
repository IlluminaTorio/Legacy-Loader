package com.legacybridge.mixin;
import com.legacybridge.FutureForgeInteractions;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Player.class)
public abstract class FutureForgeEntityInteractionMixin {
    @Inject(method="attackTargetEntityWithCurrentItem(Lnet/minecraft/core/entity/Entity;)V",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$forgeAttack(Entity target,CallbackInfo ci){
        if(!FutureForgeInteractions.allow((Player)(Object)this,target,true))ci.cancel();
    }
    @Inject(method="useCurrentItemOnEntity(Lnet/minecraft/core/entity/Entity;)Z",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$forgeUse(Entity target,CallbackInfoReturnable<Boolean> ci){


        if(!FutureForgeInteractions.allow((Player)(Object)this,target,false))ci.setReturnValue(true);
    }
}
