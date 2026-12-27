package com.legacybridge.mixin;

import com.mojang.nbt.tags.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;



@Mixin(targets="net.minecraft.core.item.ItemStack",remap=false)
public abstract class LegacyBetaImportItemStackMixin {
    @ModifyVariable(method="readFromNBT(Lcom/mojang/nbt/tags/CompoundTag;)V",at=@At("HEAD"),argsOnly=true,ordinal=0,require=1)
    private CompoundTag lb$importBetaStack(CompoundTag tag){
        return com.legacybridge.LegacyBetaWorldImport.nativeStackTag(tag);
    }
}
