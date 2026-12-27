package com.legacybridge.mixin;
import com.legacybridge.LegacySandstonePlusCompat;
import net.minecraft.core.block.entity.TileEntityFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=TileEntityFurnace.class,remap=false)
public abstract class LegacySandstonePlusFurnaceMixin {
 @Inject(method="canSmelt",at=@At("RETURN"),cancellable=true,require=1)
 private void lb$wholeBatch(CallbackInfoReturnable<Boolean> ci){if(ci.getReturnValueZ()&&!LegacySandstonePlusCompat.validOutput((TileEntityFurnace)(Object)this))ci.setReturnValue(false);}
}
