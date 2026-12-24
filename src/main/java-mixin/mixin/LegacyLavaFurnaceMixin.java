package com.legacybridge.mixin;
import com.legacybridge.LegacyLavaFurnaceCompat;
import net.minecraft.core.block.entity.TileEntityFurnace;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=TileEntityFurnace.class,remap=false)
public abstract class LegacyLavaFurnaceMixin {
 @Shadow private boolean canSmelt(){throw new AssertionError();}
 @Inject(method="tick()V",at=@At(value="INVOKE",target="Lnet/minecraft/core/block/entity/TileEntityFurnace;isBurning()Z",ordinal=0),require=1)
 private void lb$sourceLava(CallbackInfo ci){var f=(TileEntityFurnace)(Object)this;if(LegacyLavaFurnaceCompat.active()&&f.currentBurnTime==0)LegacyLavaFurnaceCompat.fallbackHeat(f,canSmelt());}
}
