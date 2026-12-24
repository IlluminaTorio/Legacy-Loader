package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreHealthCompat;
import net.minecraft.core.world.generate.feature.WorldFeatureDungeon;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.item.ItemStack;
import java.util.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=WorldFeatureDungeon.class,remap=false)
public abstract class LegacyMoreHealthDungeonMixin {
 @Inject(method="pickCheckLootItem",at=@At("RETURN"),cancellable=true,require=1)
 private void legacy$moreHealthRoll(Random random,CallbackInfoReturnable<ItemStack> ci){ci.setReturnValue(LegacyMoreHealthCompat.dungeonRoll(random,ci.getReturnValue()));}
 @Redirect(method="place",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/entity/TileEntityChest;setItem(ILnet/minecraft/core/item/ItemStack;)V"),require=1)
 private void legacy$moreHealthChest(TileEntityChest chest,int slot,ItemStack item){chest.setItem(slot,item);LegacyMoreHealthCompat.ensurePiece(chest);}
}
