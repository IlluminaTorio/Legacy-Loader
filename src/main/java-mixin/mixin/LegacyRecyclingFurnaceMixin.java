package com.legacybridge.mixin;
import com.legacybridge.LegacyRecyclingCompat;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryFurnace;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=RecipeEntryFurnace.class,remap=false)
public abstract class LegacyRecyclingFurnaceMixin {
    @Inject(method="matches(Lnet/minecraft/core/item/ItemStack;)Z",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$emptyBucketOnly(ItemStack stack,CallbackInfoReturnable<Boolean> ci) {
        if(LegacyRecyclingCompat.rejects((RecipeEntryFurnace)(Object)this,stack))ci.setReturnValue(false);
    }
}
