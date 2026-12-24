package com.legacybridge.mixin;
import com.legacybridge.LegacyShardsCompat;
import net.minecraft.core.block.BlockLogicGlass;
import net.minecraft.core.block.BlockLogicIce;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin({BlockLogicGlass.class,BlockLogicIce.class})
public abstract class LegacyShardsDropMixin {
 @Inject(method="getBreakResult(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;ILnet/minecraft/core/block/entity/TileEntity;)[Lnet/minecraft/core/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1)
 private void legacyShardDrops(World w,EnumDropCause cause,int data,TileEntity te,CallbackInfoReturnable<ItemStack[]> ci){var drops=LegacyShardsCompat.drops(this,w,cause);if(drops!=null)ci.setReturnValue(drops);}
}
