package com.legacybridge.mixin;

import com.legacybridge.client.Enchanting73Client;
import com.legacybridge.bridge.LegacyBTA73Bridge;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.data.registry.recipe.RecipeNamespace;
import net.minecraft.core.data.registry.recipe.RecipeGroup;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.Minecraft;
import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.core.net.packet.PacketCustomPayload;
import net.minecraft.core.net.packet.PacketLogin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PacketHandlerClient.class)
public abstract class Enchanting73ClientHandlerMixin {
    @Shadow @Final private Minecraft mc;
    @Unique private RecipeRegistry legacybridge$previousRecipes;

    @Inject(method = "handleLogin", at = @At("HEAD"))
    private void legacybridge$prepareRecipeGroups(PacketLogin packet, CallbackInfo ci) {
        if (Registries.RECIPES != null) {
            LegacyBTA73Bridge.runDeferredRecipes();
            legacybridge$previousRecipes = Registries.RECIPES;
        }
    }

    @Inject(method = "handleLogin", at = @At("RETURN"))
    private void legacybridge$hello(PacketLogin packet, CallbackInfo ci) {
        if (legacybridge$previousRecipes != null) {
            for (String id : legacybridge$previousRecipes.keySet()) {
                RecipeNamespace from = legacybridge$previousRecipes.getItem(id);
                RecipeNamespace to = Registries.RECIPES.getItem(id);
                if (to == null) {
                    to = new RecipeNamespace();
                    Registries.RECIPES.register(id, to);
                }
                for (String group : from.keySet()) {
                    if (to.getItem(group) == null) to.register(group, new RecipeGroup<>(from.getItem(group).getMachine()));
                }
            }
            legacybridge$previousRecipes = null;
        }
        Enchanting73Client.login((PacketHandlerClient) (Object) this);
    }

    @Inject(method = "handleCustomPayload", at = @At("HEAD"), cancellable = true)
    private void legacybridge$enchanting(PacketCustomPayload payload, CallbackInfo ci) {
        if (com.legacybridge.client.TrainControlClient.receive((PacketHandlerClient) (Object) this, payload) || Enchanting73Client.receive((PacketHandlerClient) (Object) this, mc, payload)) ci.cancel();
    }
}
