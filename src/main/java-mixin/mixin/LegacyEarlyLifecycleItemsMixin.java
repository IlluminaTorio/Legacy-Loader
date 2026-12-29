package com.legacybridge.mixin;
import net.minecraft.core.item.Items;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.*;import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Items.class) public abstract class LegacyEarlyLifecycleItemsMixin {
    @Inject(method="init()V",at=@At("TAIL"),require=1)private static void ll$oldSourceContentReady(CallbackInfo ci){com.legacybridge.bridge.LegacyEarlyItemConstruction.flushLate();com.legacybridge.bridge.LegacyEarlyAchievementApi.flushPages();}
}
