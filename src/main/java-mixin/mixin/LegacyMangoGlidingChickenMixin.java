package com.legacybridge.mixin;
import com.legacybridge.LegacyMangoAnimalCompat;
import net.minecraft.core.entity.animal.MobChicken;
import net.minecraft.core.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=MobChicken.class,remap=false)public abstract class LegacyMangoGlidingChickenMixin {
 @Inject(method="interact(Lnet/minecraft/core/entity/player/Player;)Z",at=@At("RETURN"),cancellable=true,require=1)
 private void ll$mangoGlider(Player p,CallbackInfoReturnable<Boolean> ci){

  if(!ci.getReturnValue()&&LegacyMangoAnimalCompat.interacts((MobChicken)(Object)this,p))ci.setReturnValue(true);
 }
}
