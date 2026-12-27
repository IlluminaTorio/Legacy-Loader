package com.legacybridge.mixin;

import com.legacybridge.LegacyFailedContent;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ItemStack.class, remap=false)
public abstract class LegacyFailedContentMixin {
    @Inject(method="useItem(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/core/item/ItemStack;", at=@At("HEAD"), cancellable=true, require=1)
    private void lb$guardFailedRightClick(World world, Player player, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack stack = (ItemStack)(Object)this;
        if (LegacyFailedContent.itemFailed(stack.getItem())) cir.setReturnValue(stack);
    }
    @Inject(method="useItemOnBlock(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;DD)Z", at=@At("HEAD"), cancellable=true, require=1)
    private void lb$guardFailedPlacement(Player player, World world, TilePosc pos, Side side,
                                        double hx, double hy, CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = (ItemStack)(Object)this;
        if (LegacyFailedContent.itemFailed(stack.getItem())) cir.setReturnValue(false);
    }
    @Inject(method="updateAnimation", at=@At(value="INVOKE",
            target="Lnet/minecraft/core/item/Item;inventoryTick(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/Entity;IZ)V"),
            cancellable=true, require=1)
    private void lb$guardFailedTick(World world, net.minecraft.core.entity.Entity entity,
                                    int slot, boolean held, CallbackInfo ci) {
        ItemStack stack = (ItemStack)(Object)this;
        if (LegacyFailedContent.itemFailed(stack.getItem())) ci.cancel();
    }
}
