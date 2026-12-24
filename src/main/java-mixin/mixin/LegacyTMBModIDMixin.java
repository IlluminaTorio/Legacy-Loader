package com.legacybridge.mixin;

import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

                                                                            
                                                                           
                                                                             
                                                                              
@Pseudo
@Mixin(targets = "turing.tmb.util.ModIDHelper", remap = false)
public abstract class LegacyTMBModIDMixin {
    @Inject(method = "getModIDForItem(Lnet/minecraft/core/item/ItemStack;)Ljava/lang/String;",
            at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void lb$legacyOwner(ItemStack stack, CallbackInfoReturnable<String> cir) {
        if (stack == null) return;
        String owner = LegacyContentRegistry.ownerOfItem(stack.getItem());
        if (owner != null) cir.setReturnValue(owner);
    }
}
