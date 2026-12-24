package com.legacybridge.mixin;
import com.legacybridge.LegacyE22Compat;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ItemStack.class,remap=false)
public abstract class LegacyE22StockItemMixin {
 @Inject(method="useItem(Lnet/minecraft/core/world/World;Lnet/minecraft/core/entity/player/Player;)Lnet/minecraft/core/item/ItemStack;",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$sourceStock(World world,Player player,CallbackInfoReturnable<ItemStack> cir){
  if(!LegacyE22Compat.active())return;ItemStack stack=(ItemStack)(Object)this;
  var original=LegacyE22Compat.stockCallback(stack.getItem());if(original==null)return;
  if(original.getClass().getName().equals("E22_ItemArmorHS")){
   int armor=(original.legacyId-298)%4;
   if(player.inventory.getCurrentItem()!=stack)return;
   ItemStack previous=player.inventory.armorInventory[armor];
   player.inventory.armorInventory[armor]=stack;
   player.inventory.setItem(player.inventory.getCurrentSlot(),previous);
   cir.setReturnValue(previous);
  }else if(!world.isClientSide)cir.setReturnValue(original.onUse(stack,world,player));
 }
}
