package com.legacybridge.mixin;
import com.legacybridge.LegacyClimbVinesCompat;
import com.legacybridge.LegacyNetherCraftClimbCompat;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=BlockLogic.class,remap=false)
public abstract class LegacyClimbVinesMixin {
 @Inject(method="isClimbable(Lnet/minecraft/core/world/World;Lnet/minecraft/core/world/pos/TilePosc;)Z",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$vineClimb(World world,TilePosc pos,CallbackInfoReturnable<Boolean> ci){
  if(!ci.getReturnValue()&&(LegacyClimbVinesCompat.canClimb((BlockLogic)(Object)this,world,pos)||LegacyNetherCraftClimbCompat.canClimb((BlockLogic)(Object)this,world,pos)))ci.setReturnValue(true);
 }
}
