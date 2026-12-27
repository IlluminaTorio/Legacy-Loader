package com.legacybridge.mixin;
import com.legacybridge.LegacyMoreHealthCompat;
import net.minecraft.core.world.generate.feature.WorldFeatureDungeon;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.item.ItemStack;
import java.util.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import net.minecraft.core.world.World;
@Mixin(value=WorldFeatureDungeon.class,remap=false)
public abstract class LegacyMoreHealthDungeonMixin {
 @Inject(method="pickCheckLootItem",at=@At("RETURN"),cancellable=true,require=1)
 private void legacy$moreHealthRoll(Random random,CallbackInfoReturnable<ItemStack> ci){ci.setReturnValue(LegacyMoreHealthCompat.dungeonRoll(random,ci.getReturnValue()));}

 @Inject(method="place(Lnet/minecraft/core/world/World;Ljava/util/Random;III)Z",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/entity/TileEntityChest;setItem(ILnet/minecraft/core/item/ItemStack;)V",shift=At.Shift.AFTER),locals=LocalCapture.CAPTURE_FAILHARD,require=1)
 private void legacy$moreHealthChest(World world,Random random,int x,int y,int z,CallbackInfoReturnable<Boolean> ci,
      byte height,int width,int length,int openings,int chestAttempt,int placeAttempt,int chestX,int chestY,int chestZ,int neighbors,TileEntityChest chest){LegacyMoreHealthCompat.ensurePiece(chest);}
}
