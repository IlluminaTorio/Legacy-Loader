package com.legacybridge;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.legacybridge.bridge.LegacyBTA73Bridge;
import java.util.Set;
import net.minecraft.core.item.Item;
import net.minecraft.core.data.DataLoader;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.util.collection.NamespaceID;


public final class LegacyJsonRecipes {
    private static final ThreadLocal<Scope> CURRENT = new ThreadLocal<Scope>();
    private static final ThreadLocal<String> SKIPPED = new ThreadLocal<String>();
    private static final ThreadLocal<String> FILE_OWNER = new ThreadLocal<String>();

    private static final class Scope {
        final String recipe;
        final String owner;
        String invalidStack;
        Scope(String recipe, String owner) { this.recipe = recipe; this.owner = owner; }
    }

    private LegacyJsonRecipes() {}





    public static void loadLegacyRecipeFile(String path, String owner) {
        String previous = FILE_OWNER.get();
        FILE_OWNER.set(owner);
        try {
            String json = LegacyBTA73Bridge.readLegacyRecipeResource(owner, path);
            DataLoader.loadRecipesFromString(json);
        } finally {
            if (previous == null) FILE_OWNER.remove(); else FILE_OWNER.set(previous);
        }
    }

    public static <T> T deserialize(Gson gson, JsonElement recipe, Class<T> target) {
        return deserialize(gson, recipe, target, LegacyBTA73Bridge.active73Namespaces());
    }

    static <T> T deserialize(Gson gson, JsonElement recipe, Class<T> target, Set<String> legacyOwners) {
        Scope previous = CURRENT.get();
        Scope scope = scopeFor(recipe, legacyOwners);
        if (scope == null) CURRENT.remove(); else CURRENT.set(scope);
        boolean skip = false;
        try {




            T decoded = gson.fromJson(migrateLegacyRecipeShape(recipe), target);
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

    private static JsonElement migrateLegacyRecipeShape(JsonElement source){
        if(FILE_OWNER.get()==null||source==null||!source.isJsonObject())return source;
        JsonObject obj=source.getAsJsonObject();
        if(!obj.has("type")||!"minecraft:smelting/blast".equals(obj.get("type").getAsString())
                ||!obj.has("input")||obj.has("a")||obj.has("b"))return source;
        JsonObject copy=obj.deepCopy();
        copy.add("a",copy.remove("input"));
        return copy;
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
        if (stack.has("key")) return healKey(scope, stack);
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

    private static JsonObject healKey(Scope scope, JsonObject stack) {
        JsonElement value=stack.get("key");
        if(value==null||!value.isJsonPrimitive()||!value.getAsJsonPrimitive().isString())return null;
        String key=value.getAsString();
        boolean tile=key.startsWith("tile."),item=key.startsWith("item.");
        if(!tile&&!item)return null;
        Item exact=keyItem(key,tile);
        if(exact!=null)return null;


        if(FILE_OWNER.get()!=null&&"item.sulphur".equals(key)){
            Item sulfur=keyItem("item.sulfur",false);
            if(sulfur!=null&&sulfur.namespaceID!=null&&"minecraft:item/sulfur".equals(sulfur.namespaceID.toString())){
                JsonObject copy=stack.deepCopy();copy.addProperty("key","item.sulfur");return copy;
            }
        }
        String prefix=(tile?"tile.":"item.")+scope.owner+".";
        if(!key.startsWith(prefix)){
            if(FILE_OWNER.get()==null)return null;
            scope.invalidStack=key;
            throw new JsonParseException("Missing legacy recipe stack "+key+" in "+scope.recipe);
        }
        String oldPath=key.substring(prefix.length());
        String migrated=prefix+oldPath.replace('_','.');
        Item physical=oldPath.matches("[a-z0-9_.-]+")&&!migrated.equals(key)?keyItem(migrated,tile):null;
        if(physical==null||physical.namespaceID==null||!scope.owner.equals(physical.namespaceID.namespace())
                ||!exactSourcePath(physical,scope.owner,oldPath,tile)){
            scope.invalidStack=key;
            throw new JsonParseException("Missing legacy recipe stack "+key+" in "+scope.recipe);
        }
        JsonObject copy=stack.deepCopy();copy.addProperty("key",migrated);
        Logger.info("[bta73] healed recipe "+scope.recipe+": "+key+" -> "+migrated);
        return copy;
    }

    private static boolean exactSourcePath(Item physical,String owner,String oldPath,boolean tile){
        String id=physical.namespaceID.toString();
        return id.equals(owner+":"+(tile?"block/":"item/")+oldPath)||id.equals(owner+":"+oldPath);
    }

    private static Item keyItem(String key,boolean tile){
        if(tile){
            if(!net.minecraft.core.block.Blocks.keyToIdMap.containsKey(key))return null;
            int id=net.minecraft.core.block.Blocks.keyToIdMap.getInt(key);
            var block=net.minecraft.core.block.Blocks.getBlock(id);
            if(block==null)return null;
            Item physical=block.asItem();
            return physical!=null&&physical.id==id&&Item.getItem(id)==physical?physical:null;
        }
        if(!Item.nameToIdMap.containsKey(key))return null;
        int id=Item.nameToIdMap.getInt(key);
        return id>=0&&id<Item.itemsList.length?Item.itemsList[id]:null;
    }

    private static Scope scopeFor(JsonElement recipe, Set<String> legacyOwners) {
        if (legacyOwners == null || legacyOwners.isEmpty() || recipe == null || !recipe.isJsonObject()) return null;
        JsonElement n = recipe.getAsJsonObject().get("name");
        if (n == null || !n.isJsonPrimitive() || !n.getAsJsonPrimitive().isString()) return null;
        String name = n.getAsString();
        int separator = name.indexOf(':');
        if (separator <= 0 || separator == name.length() - 1) return null;
        String owner = name.substring(0, separator);
        String fileOwner=FILE_OWNER.get();
        if(fileOwner!=null&&legacyOwners.contains(fileOwner)&&
                (owner.equals(fileOwner)||owner.equals("minecraft")))return new Scope(name,fileOwner);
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
