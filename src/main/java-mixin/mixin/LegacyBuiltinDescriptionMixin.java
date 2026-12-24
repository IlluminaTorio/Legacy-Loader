package com.legacybridge.mixin;
import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
                                                                             
@Mixin(Item.class)
public abstract class LegacyBuiltinDescriptionMixin {
    @Inject(method="getTranslatedDescription",at=@At("HEAD"),cancellable=true,require=1)
    private void legacybridge$builtInDescription(ItemStack stack, CallbackInfoReturnable<String> ci){
        String description=LegacyContentRegistry.nativeDescription((Item)(Object)this,stack);
        if(description!=null&&!description.isBlank())ci.setReturnValue(description);
    }
}
