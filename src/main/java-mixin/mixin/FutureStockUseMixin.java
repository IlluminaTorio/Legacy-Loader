package com.legacybridge.mixin;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemStack.class)
public abstract class FutureStockUseMixin {
    @Redirect(method="useItemOnBlock(Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;DD)Z",
        at=@At(value="INVOKE",target="Lnet/minecraft/core/item/Item;onUseOnBlock(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/util/helper/Side;DD)Z"),require=1)
    private boolean ll$sourceStockUse(Item receiver,ItemStack stack,World world,Player player,TilePosc pos,Side side,double x,double y){
        return com.legacybridge.FutureStockUse.onUseOnBlock(receiver,stack,world,player,pos,side,x,y);
    }
}
