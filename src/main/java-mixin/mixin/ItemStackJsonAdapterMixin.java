package com.legacybridge.mixin;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.legacybridge.LegacyJsonRecipes;
import java.lang.reflect.Type;
import net.minecraft.core.data.registry.recipe.adapter.ItemStackJsonAdapter;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStackJsonAdapter.class)
public class ItemStackJsonAdapterMixin {
    @Inject(method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/core/item/ItemStack;",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void legacybridge$healLegacyRecipeStack(JsonElement json, Type type, JsonDeserializationContext context,
                                                    CallbackInfoReturnable<ItemStack> cir) {
        JsonObject healed = LegacyJsonRecipes.healStack(json);
        if (healed != null)
            cir.setReturnValue(((ItemStackJsonAdapter)(Object)this).deserialize(healed, type, context));
    }
}
