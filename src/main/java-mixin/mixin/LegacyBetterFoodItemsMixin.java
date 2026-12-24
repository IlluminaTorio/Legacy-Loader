package com.legacybridge.mixin;
import net.minecraft.core.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Items.class)
public abstract class LegacyBetterFoodItemsMixin{
 @Inject(method="init()V",at=@At("RETURN"),require=1)
 private static void ll$applyBetterFood(CallbackInfo ci){com.legacybridge.LegacyBetterFoodCompat.applyIfReady();}
}
