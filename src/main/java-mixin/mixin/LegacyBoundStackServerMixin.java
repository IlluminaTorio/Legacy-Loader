package com.legacybridge.mixin;

import com.legacybridge.LegacyDetachedFurnace;
import net.minecraft.core.item.ItemStack;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.server.net.handler.PacketHandlerServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PacketHandlerServer.class)
public abstract class LegacyBoundStackServerMixin {
    @Shadow private PlayerServer playerEntity;
    @Redirect(method="handleUseOrPlaceItem",at=@At(value="INVOKE",target="Lnet/minecraft/core/item/ItemStack;copyItemStack(Lnet/minecraft/core/item/ItemStack;)Lnet/minecraft/core/item/ItemStack;"),require=1)
    private ItemStack legacybridge$transferBoundHeldStack(ItemStack stack){
        return LegacyDetachedFurnace.copyServerHeldStack(playerEntity,stack);
    }
}
