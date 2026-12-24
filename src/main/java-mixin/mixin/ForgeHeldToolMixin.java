package com.legacybridge.mixin;

import forge.ForgeHooks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = Player.class, remap = false)
public abstract class ForgeHeldToolMixin {
    @Redirect(method = "destroyCurrentEquippedItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/player/inventory/container/ContainerInventory;setItem(ILnet/minecraft/core/item/ItemStack;)V"), require = 1)
    private void legacybridge$dispatchToolDestroyed(ContainerInventory inventory, int slot, ItemStack replacement) {
        ItemStack previous = inventory.getItem(slot);
        inventory.setItem(slot, replacement);
        ForgeHooks.onBreakNativeHeld((Player)(Object)this, previous);
    }
}
