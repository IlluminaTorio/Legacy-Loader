package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyStationAnnotatedBlockItems;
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
public abstract class LegacyStationAnnotatedTooltipMixin {
 @Inject(method="getTooltipText(Lnet/minecraft/core/item/ItemStack;ZLnet/minecraft/core/player/inventory/slot/Slot;)Ljava/lang/String;",at=@At("RETURN"),cancellable=true,require=1)
 private void legacybridge$sourceTooltip(ItemStack stack,boolean show,Slot slot,CallbackInfoReturnable<String> ci){
  String text=ci.getReturnValue();if(text==null||text.isEmpty())return;
  if(slot!=null){var m=Minecraft.getMinecraft();if(m==null||m.thePlayer==null||!slot.getIsDiscovered(m.thePlayer))return;}
  int newline=text.indexOf('\n');String first=newline<0?text:text.substring(0,newline);String plain=TextFormatting.removeAllFormatting(first);
  if(stack==null||!plain.equals(TextFormatting.removeAllFormatting(stack.getDisplayName())))return;
  var lines=LegacyStationAnnotatedBlockItems.tooltip(stack,plain);
  if(lines.isEmpty())lines=com.legacybridge.bridge.LegacyScopedPresentationText.ordinaryTooltip(stack,plain);
  if(lines.isEmpty())return;
  String header=first;int start=0;
  if(plain.equals(TextFormatting.removeAllFormatting(lines.get(0)))){
   if(!stack.hasCustomName()&&!lines.get(0).equals(plain))header=lines.get(0)+TextFormatting.RESET;
   start=1;
  }
  var out=new StringBuilder(header);if(newline>=0)out.append(text.substring(newline));
  for(int i=start;i<lines.size();i++)out.append('\n').append(TextFormatting.RESET).append(lines.get(i));
  ci.setReturnValue(out.toString());
 }
}
