package com.legacybridge.mixin;
import com.legacybridge.client.LegacyBackpackLocalCompat;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ContainerInventory.class,remap=false) public class LegacyBackpackLocalPickupMixin {
 @Unique private int lb$beforePack;
 @Inject(method="insertItem",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$quiverFirst(ItemStack s,boolean offset,CallbackInfo ci){
  var inv=(ContainerInventory)(Object)this;lb$beforePack=s.stackSize;
  if(inv.player.getGamemode().canInteract()&&LegacyBackpackLocalCompat.quiverFirst(inv.player,s))ci.cancel();
 }
 @Inject(method="insertItem",at=@At("RETURN"),require=1)
 private void lb$backpackLast(ItemStack s,boolean offset,CallbackInfo ci){
  var inv=(ContainerInventory)(Object)this;
  if(inv.player.getGamemode().canInteract()&&s.stackSize>0&&s.stackSize==lb$beforePack)LegacyBackpackLocalCompat.backpackLast(inv.player,s);
 }
}
