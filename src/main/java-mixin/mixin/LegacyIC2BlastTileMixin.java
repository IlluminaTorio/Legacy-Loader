package com.legacybridge.mixin;
import com.legacybridge.LegacyIC2BlastAlloyCompat;
import net.minecraft.core.block.entity.TileEntityFurnaceBlast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=TileEntityFurnaceBlast.class,remap=false)
public abstract class LegacyIC2BlastTileMixin {
    @Inject(method="canSmelt",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$capacity(CallbackInfoReturnable<Boolean> ci){
        Boolean allowed=LegacyIC2BlastAlloyCompat.canSmelt((TileEntityFurnaceBlast)(Object)this);
        if(allowed!=null)ci.setReturnValue(allowed);
    }
    @Inject(method="smeltItem",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$consume(CallbackInfo ci){
        if(LegacyIC2BlastAlloyCompat.smelt((TileEntityFurnaceBlast)(Object)this))ci.cancel();
    }
}
