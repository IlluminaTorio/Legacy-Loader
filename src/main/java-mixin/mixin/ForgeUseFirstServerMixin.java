package com.legacybridge.mixin;

import forge.ForgeHooks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.server.world.ServerPlayerController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ServerPlayerController.class, remap = false)
public abstract class ForgeUseFirstServerMixin {
    @Inject(method = "useOrPlaceItemStackOnTile", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/world/World;getBlockType(Lnet/minecraft/core/world/pos/TilePosc;)Lnet/minecraft/core/block/Block;"),
            cancellable = true, require = 1)
    private void legacybridge$beforeBlock(Player player, World world, ItemStack stack, int x, int y, int z,
                                           Side side, double hx, double hy, CallbackInfoReturnable<Boolean> ci) {
        if (ForgeHooks.onUseNativeItemFirst(player, world, stack, x, y, z, side)) ci.setReturnValue(true);
    }
}
