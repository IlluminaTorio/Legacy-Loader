package com.legacybridge.mixin;
import net.minecraft.core.entity.animal.MobSheep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=MobSheep.class,remap=false)
public abstract class LegacyFoodiesSheepMixin {
 @Inject(method="dropDeathItems()V",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$exactFoodiesSheep(CallbackInfo ci){if(com.legacybridge.LegacyFoodiesLoot.drop((MobSheep)(Object)this))ci.cancel();}
}
