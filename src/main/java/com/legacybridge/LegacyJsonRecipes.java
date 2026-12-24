package com.legacybridge;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.legacybridge.bridge.LegacyBTA73Bridge;
import java.util.Set;
import net.minecraft.core.item.Item;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.util.collection.NamespaceID;

                                                                                            
public final class LegacyJsonRecipes {
    private static final ThreadLocal<Scope> CURRENT = new ThreadLocal<Scope>();
    private static final ThreadLocal<String> SKIPPED = new ThreadLocal<String>();

    private static final class Scope {
        final String recipe;
        final String owner;
        String invalidStack;
        Scope(String recipe, String owner) { this.recipe = recipe; this.owner = owner; }
    }

    private LegacyJsonRecipes() {}

    public static <T> T deserialize(Gson gson, JsonElement recipe, Class<T> target) {
        return deserialize(gson, recipe, target, LegacyBTA73Bridge.active73Namespaces());
    }

    static <T> T deserialize(Gson gson, JsonElement recipe, Class<T> target, Set<String> legacyOwners) {
        Scope previous = CURRENT.get();
        Scope scope = scopeFor(recipe, legacyOwners);
        if (scope == null) CURRENT.remove(); else CURRENT.set(scope);
        boolean skip = false;
        try {
            T decoded = gson.fromJson(recipe, target);
            if (scope == null || scope.invalidStack == null) return decoded;
                                                                                                        
            skip = true;
            return null;
        } catch (RuntimeException e) {
            if (scope == null || scope.invalidStack == null) throw e;
            skip = true;
            return null;
        } finally {
            if (previous == null) CURRENT.remove(); else CURRENT.set(previous);
            if (skip) {
                SKIPPED.set(scope.recipe);
                Logger.warn("[bta73] skipped recipe " + scope.recipe + ": unresolved stack " + scope.invalidStack);
            } else SKIPPED.remove();
        }
    }

    public static boolean consumeSkipped(String recipeKey) {
        String skipped = SKIPPED.get();
        SKIPPED.remove();
        return skipped != null && skipped.equals(recipeKey);
    }

    public static void register(RecipeRegistry registry, String key, RecipeEntryBase<?, ?, ?> recipe) {
        boolean skipped = consumeSkipped(key);
        if (!skipped || recipe != null) registry.addCustomRecipe(key, recipe);
    }

                                                                                                   
    public static JsonObject healStack(JsonElement source) {
        Scope scope = CURRENT.get();
        if (scope == null || source == null || !source.isJsonObject()) return null;
        JsonObject stack = source.getAsJsonObject();
        if (stack.has("key")) return null;                                                 
        JsonElement idValue = stack.get("id");
        if (idValue == null || !idValue.isJsonPrimitive() || !idValue.getAsJsonPrimitive().isString()) return null;
        String id = idValue.getAsString();
        if (!id.startsWith("minecraft:") || resolves(id)) return null;
        String path = id.substring("minecraft:".length());
        String exactOwnerId = scope.owner + ":" + path;
        if (!resolves(exactOwnerId)) {
            scope.invalidStack = id;
            throw new JsonParseException("Missing legacy recipe stack " + id + " in " + scope.recipe);
        }
        JsonObject copy = stack.deepCopy();
        copy.addProperty("id", exactOwnerId);
        Logger.info("[bta73] healed recipe " + scope.recipe + ": " + id + " -> " + exactOwnerId);
        return copy;
    }

    private static Scope scopeFor(JsonElement recipe, Set<String> legacyOwners) {
        if (legacyOwners == null || legacyOwners.isEmpty() || recipe == null || !recipe.isJsonObject()) return null;
        JsonElement n = recipe.getAsJsonObject().get("name");
        if (n == null || !n.isJsonPrimitive() || !n.getAsJsonPrimitive().isString()) return null;
        String name = n.getAsString();
        int separator = name.indexOf(':');
        if (separator <= 0 || separator == name.length() - 1) return null;
        String owner = name.substring(0, separator);
        return legacyOwners.contains(owner) ? new Scope(name, owner) : null;
    }

    private static boolean resolves(String id) {
        try {
            NamespaceID parsed = NamespaceID.fromPool(id);
            return parsed != null && Item.itemsMap.containsKey(parsed);
        } catch (net.minecraft.core.util.HardIllegalArgumentException | IllegalArgumentException ignored) {
            return false;
        }
    }
}
