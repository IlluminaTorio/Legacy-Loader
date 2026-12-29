package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyNyaManagedTank;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=TileEntity.class,remap=false)
public abstract class LegacyNyaManagedTankMixin implements LegacyNyaManagedTank.Access {
    @Unique private Object lb$nyaManagedTank;
    @Override public Object lb$nyaManagedTank(){return lb$nyaManagedTank;}
    @Override public void lb$nyaManagedTank(Object tank){lb$nyaManagedTank=tank;}
    @Inject(method="writeToNBT(Lcom/mojang/nbt/tags/CompoundTag;)V",at=@At("TAIL"),require=1)
    private void lb$nyaWriteManagedTank(CompoundTag tag,CallbackInfo ci){LegacyNyaManagedTank.write((TileEntity)(Object)this,tag);}
    @Inject(method="readFromNBT(Lcom/mojang/nbt/tags/CompoundTag;)V",at=@At("TAIL"),require=1)
    private void lb$nyaReadManagedTank(CompoundTag tag,CallbackInfo ci){LegacyNyaManagedTank.read((TileEntity)(Object)this,tag);}
}
