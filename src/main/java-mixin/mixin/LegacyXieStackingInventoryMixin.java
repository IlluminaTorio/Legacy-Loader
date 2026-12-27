package com.legacybridge.mixin;
import com.legacybridge.LegacyXieStackingHotbarCompat;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=ContainerInventory.class,remap=false)
public abstract class LegacyXieStackingInventoryMixin {
 @Inject(method="insertItem",at=@At("HEAD"),cancellable=true,require=1)
 private void lb$xieSourcePickup(ItemStack stack,boolean hotbarFirst,CallbackInfo ci){if(LegacyXieStackingHotbarCompat.insert((ContainerInventory)(Object)this,stack,hotbarFirst))ci.cancel();}
}
