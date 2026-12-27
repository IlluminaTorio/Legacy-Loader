package com.legacybridge.mixin;
import com.legacybridge.LegacyInfiniteLavaCompat;
import java.util.Random;
import net.minecraft.core.block.BlockLogicFluid;
import net.minecraft.core.block.FluidLava;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=FluidLava.class,remap=false)
public abstract class LegacyInfiniteLavaMixin {
 @Inject(method="canBecomeSource",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$sourceLava(BlockLogicFluid logic,World w,TilePosc pos,Random random,CallbackInfoReturnable<Boolean> ci){if(!ci.getReturnValueZ()&&LegacyInfiniteLavaCompat.mayForm(w,pos))ci.setReturnValue(true);}
}
