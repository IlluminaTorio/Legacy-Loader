package com.legacybridge.mixin;
import com.legacybridge.LegacyDetachedFurnace;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
@Mixin(ItemStack.class)
public abstract class LegacyPortableFurnaceStackMixin implements LegacyDetachedFurnace.Access {
    @Unique private LegacyDetachedFurnace.Detached legacybridge$detachedFurnace;
    @Override public LegacyDetachedFurnace.Detached lb$detachedFurnace(){return legacybridge$detachedFurnace;}
    @Override public void lb$detachedFurnace(LegacyDetachedFurnace.Detached furnace){legacybridge$detachedFurnace=furnace;}
}
