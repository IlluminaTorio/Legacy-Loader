package com.legacybridge.mixin;
import com.legacybridge.LegacyScotToolsCompat;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.tool.ItemTool;
import net.minecraft.core.item.tool.ItemToolPickaxe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ItemTool.class,remap=false)
public abstract class LegacyScotToolsSpeedMixin {
 @Inject(method="getStrVsBlock",at=@At("HEAD"),cancellable=true,require=1) private void legacybridge$scotDeclaredSpeed(ItemStack stack,Block<?> block,CallbackInfoReturnable<Float> ci){if((Object)this instanceof ItemToolPickaxe pick){Float speed=LegacyScotToolsCompat.speedDeclared(pick,block);if(speed!=null)ci.setReturnValue(speed);}}
}
