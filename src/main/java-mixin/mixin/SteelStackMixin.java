package com.legacybridge.mixin;

import com.legacybridge.SteelUnifier;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class SteelStackMixin {
    @Inject(method="<init>*",at=@At("RETURN"),require=0)
    private void legacybridge$steelCreated(CallbackInfo ci){com.legacybridge.LegacyBlockStackIdentity.normalize((ItemStack)(Object)this);SteelUnifier.normalize((ItemStack)(Object)this);}
    @Inject(method="readFromNBT",at=@At("RETURN"),require=1)
    private void legacybridge$steelRead(CallbackInfo ci){com.legacybridge.LegacyBlockStackIdentity.normalize((ItemStack)(Object)this);SteelUnifier.normalize((ItemStack)(Object)this);}
    @Inject(method="writeToNBT",at=@At("HEAD"),require=1)
    private void legacybridge$steelSave(CallbackInfoReturnable<com.mojang.nbt.tags.CompoundTag> cir){com.legacybridge.LegacyBlockStackIdentity.normalize((ItemStack)(Object)this);SteelUnifier.normalize((ItemStack)(Object)this);}
    @Inject(method="getItem",at=@At("HEAD"),require=1)
    private void legacybridge$steelAccess(CallbackInfoReturnable<Item> cir){com.legacybridge.LegacyBlockStackIdentity.normalize((ItemStack)(Object)this);SteelUnifier.normalize((ItemStack)(Object)this);}
}
