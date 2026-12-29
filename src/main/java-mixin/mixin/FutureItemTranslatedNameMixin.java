package com.legacybridge.mixin;
import com.legacybridge.FutureItemPresentation;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(Item.class)
public abstract class FutureItemTranslatedNameMixin {
    @Inject(method="getTranslatedName(Lnet/minecraft/core/item/ItemStack;)Ljava/lang/String;",at=@At("HEAD"),cancellable=true,require=1)
    private void lb$futureName(ItemStack stack,CallbackInfoReturnable<String> ci){
        String name=FutureItemPresentation.displayName(stack);
        if(name==null)name=com.legacybridge.bridge.LegacyClassicBuildCraftText.templateName(stack);
        if(name!=null)ci.setReturnValue(name);
    }
}
