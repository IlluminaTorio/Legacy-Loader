package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyNfcStorageProgression;
import net.minecraft.core.data.DataLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=DataLoader.class,remap=false)
public abstract class LegacyNfcStockRecipeCaptureMixin {
    @Inject(method="loadRecipesFromFile(Ljava/lang/String;)V",at=@At("TAIL"),require=1)
    private static void lb$nfcRecordAuthenticStockRecipes(String resource,CallbackInfo ci){LegacyNfcStorageProgression.captureStock(resource);com.legacybridge.bridge.LegacyNfcRecipeProgression.captureStock(resource);com.legacybridge.bridge.LegacyNfcMapWoodProgression.captureStock(resource);com.legacybridge.bridge.LegacyNfcIronSmelting.captureStock(resource);com.legacybridge.bridge.LegacyNfcFoodProgression.captureStock(resource);}
}
