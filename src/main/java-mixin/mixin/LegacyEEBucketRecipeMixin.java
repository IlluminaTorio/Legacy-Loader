package com.legacybridge.mixin;

import com.legacybridge.LegacyCraftingChoices;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

                                                                          
                                                                             
                                                                                                                   
@Mixin(RecipeEntryCrafting.class)
public abstract class LegacyEEBucketRecipeMixin {
    @Redirect(method="onCraftResult",at=@At(value="INVOKE",target="Lnet/minecraft/core/item/IItemContainer;hasContainerItem(Lnet/minecraft/core/item/ItemStack;)Z"),require=1)
    private boolean legacybridge$consumeEmptyBucket(IItemContainer item,ItemStack stack){
        if(stack.getItem()==Items.BUCKET_IRON&&ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(stack))
                &&LegacyCraftingChoices.isLegacy(this))return false;
        return item.hasContainerItem(stack);
    }
}
