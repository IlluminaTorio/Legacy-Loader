package com.legacybridge.mixin;
import com.legacybridge.LegacyIC2BlastAlloyCompat;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryBlastFurnace;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=RecipeEntryBlastFurnace.class,remap=false)
public abstract class LegacyIC2BlastRecipeMixin {
    @Inject(method="matches",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$quantity(ItemStack a,ItemStack b,CallbackInfoReturnable<Boolean> ci){
        Boolean match=LegacyIC2BlastAlloyCompat.matches((RecipeEntryBlastFurnace)(Object)this,a,b);
        if(match!=null)ci.setReturnValue(match);
    }
}
