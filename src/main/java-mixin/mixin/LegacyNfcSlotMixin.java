package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyNfcCraving;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.player.inventory.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=Slot.class,remap=false)
public abstract class LegacyNfcSlotMixin {
    @Inject(method="mayPlace",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$nfcGate(ItemStack stack,CallbackInfoReturnable<Boolean> ci){if(((Slot)(Object)this).getContainer() instanceof ContainerInventory inv&&!LegacyNfcCraving.mayPlace(inv.player,stack))ci.setReturnValue(false);}
}
