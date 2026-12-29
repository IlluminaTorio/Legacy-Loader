package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyNyaManagedInventory;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=TileEntity.class,remap=false)
public abstract class LegacyNyaManagedInventoryMixin implements LegacyNyaManagedInventory.Access {
    @Unique private Object lb$nyaManagedInventory;
    @Override public Object lb$nyaManagedInventory(){return lb$nyaManagedInventory;}
    @Override public void lb$nyaManagedInventory(Object value){lb$nyaManagedInventory=value;}
    @Inject(method="writeToNBT(Lcom/mojang/nbt/tags/CompoundTag;)V",at=@At("TAIL"),require=1)
    private void lb$nyaWriteManagedInventory(CompoundTag tag,CallbackInfo ci){LegacyNyaManagedInventory.write((TileEntity)(Object)this,tag);}
    @Inject(method="readFromNBT(Lcom/mojang/nbt/tags/CompoundTag;)V",at=@At("TAIL"),require=1)
    private void lb$nyaReadManagedInventory(CompoundTag tag,CallbackInfo ci){LegacyNyaManagedInventory.read((TileEntity)(Object)this,tag);}
}
