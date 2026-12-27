package com.legacybridge.mixin;
import com.legacybridge.LegacyScotToolsCompat;
import net.minecraft.core.block.Block;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.tool.ItemToolPickaxe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ItemToolPickaxe.class,remap=false)
public abstract class LegacyScotToolsPickaxeMixin {
 @Inject(method="canHarvestBlock",at=@At("HEAD"),cancellable=true,require=1) private void legacybridge$scotDeclared(ItemStack stack,Mob mob,Block<?> block,CallbackInfoReturnable<Boolean> ci){Boolean result=com.legacybridge.LegacyToolTags.harvestDeclared((ItemToolPickaxe)(Object)this,block);if(result==null)result=com.legacybridge.LegacyOilCompat.harvestDeclared((ItemToolPickaxe)(Object)this,block);if(result==null)result=LegacyScotToolsCompat.harvestDeclared((ItemToolPickaxe)(Object)this,block);if(result!=null)ci.setReturnValue(result);}
}
