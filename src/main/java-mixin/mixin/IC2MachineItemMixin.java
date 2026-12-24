package com.legacybridge.mixin;

import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

                                                                           
                                                                       
                                                                        
@Mixin(ItemBlock.class)
public abstract class IC2MachineItemMixin {
    @Inject(method="onUseOnBlock",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$placeOriginalIC2Machine(ItemStack stack,World world,Player player,
                                                    TilePosc pos,Side side,double hx,double hy,
                                                    CallbackInfoReturnable<Boolean> result) {
        if (stack == null || stack.getMetadata() < 0) return;
        Block<?> placed = ((ItemBlock<?>)(Object)this).getBlock();
        net.minecraft.src.ItemBlock item = LegacyContentRegistry.originalBlockItem(placed);
        if (item == null || LegacyContentRegistry.nativeBlockForOriginalItem(item) != placed) return;
        result.setReturnValue(item.onUseOnBlock(stack,world,player,pos,side,hx,hy));
    }
}
