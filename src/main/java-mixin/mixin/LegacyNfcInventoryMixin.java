package com.legacybridge.mixin;
import com.legacybridge.bridge.LegacyNfcCraving;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ContainerInventory.class,remap=false)
public abstract class LegacyNfcInventoryMixin {
    @Inject(method="insertItem",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$nfcPickup(ItemStack stack,boolean hotbar,CallbackInfo ci){var inv=(ContainerInventory)(Object)this;if(!LegacyNfcCraving.inspect(inv.player,stack))ci.cancel();}
    @Inject(method="setItem",at=@At("HEAD"),cancellable=true,require=1)
    private void ll$nfcSet(int slot,ItemStack stack,CallbackInfo ci){var inv=(ContainerInventory)(Object)this;if(!LegacyNfcCraving.inspect(inv.player,stack))ci.cancel();}
}
