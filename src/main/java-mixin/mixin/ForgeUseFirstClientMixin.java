package com.legacybridge.mixin;

import forge.ForgeHooks;
import net.minecraft.client.player.controller.PlayerController;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerController.class, remap = false)
public abstract class ForgeUseFirstClientMixin {
    @Inject(method = "useOrPlaceItemStackOnTile", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/world/World;getBlockType(Lnet/minecraft/core/world/pos/TilePosc;)Lnet/minecraft/core/block/Block;"),
            cancellable = true, require = 1)
    private void legacybridge$beforeBlock(Player player, World world, ItemStack stack, TilePosc pos,
                                           Side side, double hx, double hy, CallbackInfoReturnable<Boolean> ci) {
        if (ForgeHooks.onUseNativeItemFirst(player, world, stack, pos.x(), pos.y(), pos.z(), side)) ci.setReturnValue(true);
    }
    @Inject(method="useOrPlaceItemStackOnTile",at=@At(value="INVOKE",target="Lnet/minecraft/core/entity/player/Player;isSneaking()Z",ordinal=1),cancellable=true,require=1)
    private void legacybridge$futureSneakHeld(Player player,World world,ItemStack stack,TilePosc pos,Side side,double hx,double hy,CallbackInfoReturnable<Boolean> ci){


        if(com.legacybridge.experimental.FutureLegacyInteraction.allowSneakHeld(player,world,stack,pos)&&world.getBlockType(pos).onInteracted(world,pos,player,side,hx,hy))ci.setReturnValue(true);
    }
}
