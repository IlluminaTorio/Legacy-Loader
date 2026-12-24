package com.legacybridge.mixin;

import com.legacybridge.LegacyInstaFurnaceCompat;
import net.minecraft.core.block.entity.TileEntityFurnace;
import com.mojang.nbt.tags.CompoundTag;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=TileEntityFurnace.class,remap=false)
public abstract class LegacyInstaFurnaceMixin {
    @Inject(method="<init>()V",at=@At("RETURN"),require=1)
    private void lb$sourceInstaInit(CallbackInfo ci) {
        LegacyInstaFurnaceCompat.normalize((TileEntityFurnace)(Object)this);
    }
    @Inject(method="tick()V",at=@At("HEAD"),require=1)
    private void lb$sourceInstaTick(CallbackInfo ci) {
        LegacyInstaFurnaceCompat.normalize((TileEntityFurnace)(Object)this);
    }
    @Inject(method="readAdditionalData",at=@At("RETURN"),require=1)
    private void lb$sourceInstaRead(CompoundTag tag, CallbackInfo ci) {
        LegacyInstaFurnaceCompat.normalize((TileEntityFurnace)(Object)this);
    }
    @Inject(method="getCookProgressScaled",at=@At("HEAD"),require=1)
    private void lb$sourceInstaProgress(int scale, CallbackInfoReturnable<Integer> cir) {
        LegacyInstaFurnaceCompat.normalize((TileEntityFurnace)(Object)this);
    }
    @Inject(method="getBurnTimeRemainingScaled",at=@At("HEAD"),require=1)
    private void lb$sourceInstaBurnScale(int scale, CallbackInfoReturnable<Integer> cir) {
        var f=(TileEntityFurnace)(Object)this;
        if (LegacyInstaFurnaceCompat.applies(f) && f.maxBurnTime==0) f.maxBurnTime=2;
    }
}
