package com.legacybridge.mixin;
import com.legacybridge.LegacyXieCompat;
import net.minecraft.core.item.ItemSeeds;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(ItemSeeds.class)
public abstract class LegacyXieSeedsMixin{
 @ModifyArg(method="onUseOnBlock",at=@At(value="INVOKE",target="Lnet/minecraft/core/world/World;setBlockTypeNotify(Lnet/minecraft/core/world/pos/TilePosc;Lnet/minecraft/core/block/Block;)Z"),index=1,require=1)
 private Block<?> lb$xieWheat(Block<?> block){return block==Blocks.CROPS_WHEAT?LegacyXieCompat.wheatBlock(block):block;}
}
