package com.legacybridge.mixin;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.BlockLogicDeadBush;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=BlockLogicDeadBush.class,remap=false)
public abstract class LegacyFoodiesDeadBushMixin{
 @Inject(method="getBreakResult(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;ILnet/minecraft/core/block/entity/TileEntity;)[Lnet/minecraft/core/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1)
 private void ll$sourceDeadBush(World w,EnumDropCause cause,int meta,TileEntity te,CallbackInfoReturnable<ItemStack[]> ci){
  var drops=com.legacybridge.LegacyFoodiesLoot.deadBush((BlockLogic)(Object)this,w,cause,meta);if(drops!=null)ci.setReturnValue(drops);
 }
}
