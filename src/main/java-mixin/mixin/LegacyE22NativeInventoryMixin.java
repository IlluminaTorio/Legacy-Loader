package com.legacybridge.mixin;
import com.legacybridge.LegacyE22Compat;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerInventory;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

                                                                          
                                                                                
@Mixin(value=ContainerInventory.class,remap=false)
public abstract class LegacyE22NativeInventoryMixin {
    @Shadow @Final public Player player;
    @Inject(method="insertItem",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$e22InitializeOnInsertion(ItemStack incoming,boolean offset,CallbackInfo ci){int prior=incoming.stackSize;LegacyE22Compat.onPickup(player,incoming);if(prior>0&&incoming.stackSize<=0)ci.cancel();}
    @Inject(method="locked",at=@At("RETURN"),cancellable=true,require=1)
    private void lb$e22ClosedSlot(int slot,CallbackInfoReturnable<Boolean> ci){if(slot>=LegacyE22Compat.enabledSlots(player)&&slot<36)ci.setReturnValue(true);}
    @Inject(method="setHotbarOffset",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$e22Hotbar(int offset,boolean override,CallbackInfo ci){int limit=LegacyE22Compat.enabledSlots(player);if(limit<36&&(offset<0||offset+9>limit))ci.cancel();}
}
