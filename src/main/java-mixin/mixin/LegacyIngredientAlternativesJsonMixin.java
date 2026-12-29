package com.legacybridge.mixin;

import com.google.gson.*;
import com.legacybridge.LegacyIngredientAlternatives;
import com.legacybridge.Logger;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.adapter.RecipeSymbolJsonAdapter;
import net.minecraft.core.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.lang.reflect.Type;
import java.util.ArrayList;




@Mixin(value=RecipeSymbolJsonAdapter.class,remap=false)
public abstract class LegacyIngredientAlternativesJsonMixin {
    @Unique private static boolean legacybridge$warnedBadAlternatives;

    @Inject(method="serialize(Lnet/minecraft/core/data/registry/recipe/RecipeSymbol;Ljava/lang/reflect/Type;Lcom/google/gson/JsonSerializationContext;)Lcom/google/gson/JsonElement;",at=@At("RETURN"),require=1)
    private void legacybridge$writeAlternatives(RecipeSymbol symbol, Type type, JsonSerializationContext context,
                                               CallbackInfoReturnable<JsonElement> cir) {
        var choices=LegacyIngredientAlternatives.rawChoices(symbol);
        if(choices==null || choices.size()<2)return;
        JsonArray array=new JsonArray();
        for(ItemStack stack:choices)array.add(context.serialize(stack,ItemStack.class));
        cir.getReturnValue().getAsJsonObject().add(LegacyIngredientAlternatives.WIRE_FIELD,array);
    }
    @Inject(method="deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/core/data/registry/recipe/RecipeSymbol;",at=@At("RETURN"),cancellable=true,require=1)
    private void legacybridge$readAlternatives(JsonElement json, Type type, JsonDeserializationContext context,
                                              CallbackInfoReturnable<RecipeSymbol> cir) {
        JsonElement finite=json.getAsJsonObject().get(LegacyIngredientAlternatives.WIRE_FIELD);
        if(finite==null)return;
        RecipeSymbol ordinary=cir.getReturnValue();
        try {
            if(ordinary==null || ordinary.getStack()==null || ordinary.getItemGroup()!=null || !finite.isJsonArray())
                throw new JsonParseException("Expected explicit finite recipe ingredient");
            JsonArray array=finite.getAsJsonArray();
            if(array.size()<2 || array.size()>LegacyIngredientAlternatives.MAX_CHOICES)
                throw new JsonParseException("Finite ingredient list outside bounds");
            var choices=new ArrayList<ItemStack>(array.size());
            for(JsonElement choice:array){
                if(!choice.isJsonObject())throw new JsonParseException("Invalid ingredient choice");
                ItemStack stack=context.deserialize(choice,ItemStack.class);
                if(!LegacyIngredientAlternatives.validChoice(stack,ordinary.getAmount()))throw new JsonParseException("Unregistered ingredient choice");
                choices.add(stack);
            }

            if(!LegacyIngredientAlternatives.same(ordinary.getStack(),choices.get(0)))
                throw new JsonParseException("Finite ingredient first choice mismatch");
            cir.setReturnValue(LegacyIngredientAlternatives.create(ordinary.getSymbol(),choices,ordinary.getAmount()));
        } catch(RuntimeException|LinkageError bad) {
            if(!legacybridge$warnedBadAlternatives){legacybridge$warnedBadAlternatives=true;
                Logger.warn("[recipe-alternatives] malformed extension ignored; stock literal kept: "+bad.getMessage());}
        }
    }
}
