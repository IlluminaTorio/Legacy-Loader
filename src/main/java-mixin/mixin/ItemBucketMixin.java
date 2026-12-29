package com.legacybridge.mixin;

import forge.IBucketHandler;
import forge.MinecraftForge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.collection.NamespaceID;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemBucket.class, remap = false)
public abstract class ItemBucketMixin {
    @Shadow
    private NamespaceID getFluidStateAt(World world, TilePosc pos) {
        throw new AssertionError();
    }

    @Inject(method = "onUse", at = @At("HEAD"), cancellable = true, require = 1)
    private void legacybridge$customBucket(ItemStack empty, World world, Player player,
                                           CallbackInfoReturnable<ItemStack> cir) {
        ItemStack nya=com.legacybridge.bridge.LegacyNyaFluidBuckets.pickup(empty,world,player);
        if(nya!=null){cir.setReturnValue(nya);return;}
        if (world.isClientSide || empty.stackSize <= 0 ||
                !ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(empty)) ||
                (MinecraftForge.getCustomBucketHandlers().isEmpty()&&!com.legacybridge.LegacyLiquidTankCompat.active())) return;

        HitResult hit = player.rayCast(player.getGamemode().getBlockReachDistance(), 1F, true, false, false);
        if (!(hit instanceof HitResult.Tile)) return;
        TilePosc pos = ((HitResult.Tile) hit).tilePos;
        if(!world.canMineBlock(player,pos))return;
        NamespaceID tankState=com.legacybridge.LegacyLiquidTankCompat.stateFor(world.getBlockType(pos));
        if(tankState!=null){
            ItemStack filled=ItemBucket.createItemStack((ItemBucket)(Object)this,tankState,1);
            player.swingItem();
            if(empty.stackSize==1)cir.setReturnValue(filled);
            else{empty.stackSize--;player.inventory.insertItem(filled,true);if(filled.stackSize>0)player.dropPlayerItem(filled);cir.setReturnValue(empty);}return;
        }
        if (world.getBlockData(pos) != 0 || getFluidStateAt(world, pos) != null) return;

        for (IBucketHandler handler : MinecraftForge.getCustomBucketHandlers().toArray(new IBucketHandler[0])) {
            net.minecraft.src.ItemStack legacy = handler.fillCustomBucket(world, pos.x(), pos.y(), pos.z());
            if (legacy == null) continue;
            ItemStack filled = legacy.toCore();
            if (filled == null || filled.stackSize < 1) return;
            player.swingItem();
            if (empty.stackSize == 1) {
                cir.setReturnValue(filled);
            } else {
                empty.stackSize--;
                player.inventory.insertItem(filled, true);
                if (filled.stackSize > 0) player.dropPlayerItem(filled);
                cir.setReturnValue(empty);
            }
            return;
        }
    }
}
