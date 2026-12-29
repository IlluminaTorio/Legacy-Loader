package com.legacybridge.mixin;

import com.legacybridge.bridge.LegacyStationItemNbt;
import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=ItemStack.class,remap=false)
public abstract class LegacyStationItemNbtMixin implements LegacyStationItemNbt.Access {
    @Shadow private CompoundTag tag;
    @Unique private LegacyStationItemNbt.State legacybridge$stationState;

    @Override public CompoundTag legacybridge$getStationNbt(Runnable changed){
        if(legacybridge$stationState==null)legacybridge$stationState=new LegacyStationItemNbt.State();
        return legacybridge$stationState.get(tag,changed);
    }
    @Override public void legacybridge$setStationNbt(CompoundTag payload,Runnable changed){
        if(legacybridge$stationState==null)legacybridge$stationState=new LegacyStationItemNbt.State();
        tag=legacybridge$stationState.set(tag,payload,changed);
    }
    @Override public void legacybridge$flushStationNbt(){
        if(legacybridge$stationState!=null)tag=legacybridge$stationState.flush(tag);
    }

    @Inject(method={"getData()Lcom/mojang/nbt/tags/CompoundTag;",
            "copy()Lnet/minecraft/core/item/ItemStack;",
            "splitStack(I)Lnet/minecraft/core/item/ItemStack;",
            "writeToNBT(Lcom/mojang/nbt/tags/CompoundTag;)Lcom/mojang/nbt/tags/CompoundTag;"},
            at=@At("HEAD"),require=4)
    private void legacybridge$flushSourceData(CallbackInfoReturnable<?> ci){legacybridge$flushStationNbt();}

    @Inject(method="<init>(Lnet/minecraft/core/item/ItemStack;)V",at=@At("RETURN"),require=1)
    private void legacybridge$stationCopyConstructor(ItemStack original,CallbackInfo ci){
        LegacyStationItemNbt.copyNative(tag,original.getData());
    }

    @Inject(method="readFromNBT(Lcom/mojang/nbt/tags/CompoundTag;)V",at=@At("RETURN"),require=1)
    private void legacybridge$stationImport(CompoundTag serialized,CallbackInfo ci){
        legacybridge$stationState=null;tag=LegacyStationItemNbt.readSource(serialized,tag);
    }

    @Inject(method="setData(Lcom/mojang/nbt/tags/CompoundTag;)V",at=@At("RETURN"),require=1)
    private void legacybridge$stationReset(CompoundTag data,CallbackInfo ci){legacybridge$stationState=null;}

    @Inject(method="canStackWith(Lnet/minecraft/core/item/ItemStack;)Z",at=@At("HEAD"),require=1)
    private void legacybridge$stationStacking(ItemStack other,CallbackInfoReturnable<Boolean> ci){
        legacybridge$flushStationNbt();LegacyStationItemNbt.flush(other);
    }
    @Inject(method={"isItemEqual(Lnet/minecraft/core/item/ItemStack;)Z",
            "isItemStackEqual(Lnet/minecraft/core/item/ItemStack;)Z",
            "isStackEqual(Lnet/minecraft/core/item/ItemStack;)Z"},
            at=@At("RETURN"),cancellable=true,require=3)
    private void legacybridge$stationItemEquality(ItemStack other,CallbackInfoReturnable<Boolean> ci){
        if(ci.getReturnValueZ()&&!LegacyStationItemNbt.nativeEqual((ItemStack)(Object)this,other))ci.setReturnValue(false);
    }
    @Inject(method={"areItemStacksEqual(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/item/ItemStack;)Z",
            "areItemsEqual(Lnet/minecraft/core/item/ItemStack;Lnet/minecraft/core/item/ItemStack;)Z"},
            at=@At("RETURN"),cancellable=true,require=2)
    private static void legacybridge$stationStaticEquality(ItemStack first,ItemStack second,CallbackInfoReturnable<Boolean> ci){
        if(ci.getReturnValueZ()&&!LegacyStationItemNbt.nativeEqual(first,second))ci.setReturnValue(false);
    }
}
