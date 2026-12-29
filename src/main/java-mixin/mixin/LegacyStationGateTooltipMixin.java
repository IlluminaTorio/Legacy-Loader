package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyStationBuildcraftGateArt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.net.command.TextFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TooltipElement.class)
public abstract class LegacyStationGateTooltipMixin {
    @Inject(method="getTooltipText(Lnet/minecraft/core/item/ItemStack;ZLnet/minecraft/core/player/inventory/slot/Slot;)Ljava/lang/String;",at=@At("RETURN"),cancellable=true,require=1)
    private void legacybridge$gateTooltip(ItemStack stack,boolean show,Slot slot,CallbackInfoReturnable<String> ci){
        var extra=LegacyStationBuildcraftGateArt.tooltip(stack);
        if(extra.isEmpty())return;
        if(slot!=null){
            var m=Minecraft.getMinecraft();
            if(m==null||m.thePlayer==null||!slot.getIsDiscovered(m.thePlayer))return;
        }
        String text=ci.getReturnValue();if(text==null)return;
        var out=new StringBuilder(text);
        for(String line:extra)out.append('\n').append(TextFormatting.RESET).append(line);
        ci.setReturnValue(out.toString());
    }
}
