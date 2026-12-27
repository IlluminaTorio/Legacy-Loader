package com.legacybridge.mixin;
import com.legacybridge.LegacyDetachedFurnace;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.slot.Slot;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Slot.class)
public abstract class LegacyPortableFurnaceSlotMixin {
    @Shadow @Final protected Container container;
    @Inject(method="mayPlace",at=@At("HEAD"),cancellable=true)
    private void legacybridge$avoidNesting(ItemStack stack,CallbackInfoReturnable<Boolean> cir){
        if(container instanceof LegacyDetachedFurnace.Detached&&LegacyDetachedFurnace.isPortable(stack))cir.setReturnValue(false);
    }
}
