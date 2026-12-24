package com.legacybridge.mixin;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import com.legacybridge.LegacySandCastlesCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockLogic.class)
public abstract class LegacySandCastlesLogicMixin {
 @Inject(method="getPlacedData",at=@At("HEAD"),cancellable=true,require=1)
 private void legacy$wetData(Player pl,ItemStack st,World w,TilePosc pos,Side side,double x,double y,CallbackInfoReturnable<Integer> ci){
  if(LegacySandCastlesCompat.sandLogic(this))ci.setReturnValue(LegacySandCastlesCompat.itemMeta(st.getMetadata()));
 }
 @Inject(method="getBreakResult(Lnet/minecraft/core/world/World;Lnet/minecraft/core/enums/EnumDropCause;ILnet/minecraft/core/block/entity/TileEntity;)[Lnet/minecraft/core/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1)
 private void legacy$wetDrop(World w,EnumDropCause cause,int meta,TileEntity te,CallbackInfoReturnable<ItemStack[]> ci){
  var drops=LegacySandCastlesCompat.drops(this,cause,meta);if(drops!=null)ci.setReturnValue(drops);
 }
}
