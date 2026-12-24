package com.legacybridge.mixin;
import com.legacybridge.LegacyDragonFruitCompat;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=BlockLogic.class,remap=false)
public abstract class LegacyDragonFruitDropMixin {
 @Inject(method="getBreakResult(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;ILnet/minecraft/core/block/entity/TileEntity;)[Lnet/minecraft/core/item/ItemStack;",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$dragonFruitDrop(World world,EnumDropCause cause,int meta,TileEntity te,CallbackInfoReturnable<ItemStack[]> ci){
  var drops=LegacyDragonFruitCompat.drops((BlockLogic)(Object)this,world,cause,ci.getReturnValue());if(drops!=null)ci.setReturnValue(drops);
 }
}
