package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.LegacyRecipeBridge;
import com.legacybridge.Logger;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.FurnaceRecipes;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public final class LegacyStationRecipes {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final Set<ClassLoader> ATTEMPTED=Collections.newSetFromMap(new WeakHashMap<>());
    private LegacyStationRecipes() {}

    private static LegacyModContainer owner() {
        var owner=BridgeRuntime.owner(null);
        if(owner==null||!"babric".equals(owner.kind))throw new IllegalStateException("No original Babric recipe owner");
        return owner;
    }

    static void rejected(LegacyModContainer owner,String phase,IllegalArgumentException ex) {
        String reason=String.valueOf(ex.getMessage()).replace('\r',' ').replace('\n',' ');
        if(reason.length()>256)reason=reason.substring(0,256);
        String prefix="station-recipe:"+phase+":";
        int count=0;boolean present=false;
        for(var e:owner.skipped.entrySet())if(e.getKey().startsWith(prefix)){count++;if(e.getValue().equals(reason))present=true;}
        if(!present&&count<16)owner.skipped.put(prefix+count,reason);
        if("loaded".equals(owner.status))owner.status="partial";
        Logger.warn("[stationapi] "+owner.id+" rejected "+phase+" recipe: "+reason);
    }

    private static Object ingredient(Object value,boolean shaped) {
        if(LegacyStationRecipeTags.isTag(value))return LegacyStationRecipeTags.alternatives(value);
        if(value instanceof ItemStack stack)return stack.copy();
        if(value instanceof Item item)return new ItemStack(item);
        if(value instanceof Block block)return new ItemStack(block,1,shaped?-1:0);
        throw new IllegalArgumentException("Unsupported StationAPI ingredient "+(value==null?"null":value.getClass().getName()));
    }

    public static void addShapedRecipe(ItemStack output,Object[] recipe) {addShapedRecipeFor(owner(),output,recipe);}
    static void addShapedRecipeFor(LegacyModContainer owner,ItemStack output,Object[] recipe) {
        try {
            if(output==null||recipe==null||recipe.length==0||recipe.length>32)throw new IllegalArgumentException("Invalid Station shaped recipe");
            List<Object> parts=new ArrayList<>();int i=0;
            if(recipe[0] instanceof String[] shape){Collections.addAll(parts,shape);i++;}
            else while(i<recipe.length&&recipe[i] instanceof String)parts.add(recipe[i++]);
            if(parts.isEmpty()||parts.size()>3)throw new IllegalArgumentException("Invalid Station shaped dimensions");
            if((recipe.length-i)%2!=0)throw new IllegalArgumentException("Invalid Station shaped symbols");
            for(;i<recipe.length;i+=2){if(!(recipe[i] instanceof Character))throw new IllegalArgumentException("Invalid Station shaped symbol");parts.add(recipe[i]);parts.add(ingredient(recipe[i+1],true));}
            BridgeRuntime.registry().addRecipe(owner,output.copy(),parts.toArray());
        }catch(IllegalArgumentException ex){rejected(owner,"shaped",ex);}
    }

    public static void addShapelessRecipe(ItemStack output,Object[] recipe) {addShapelessRecipeFor(owner(),output,recipe);}
    static void addShapelessRecipeFor(LegacyModContainer owner,ItemStack output,Object[] recipe) {
        try {
            if(output==null||recipe==null||recipe.length<1||recipe.length>9)throw new IllegalArgumentException("Invalid Station shapeless recipe");
            Object[] ingredients=new Object[recipe.length];
            for(int i=0;i<recipe.length;i++)ingredients[i]=ingredient(recipe[i],false);
            BridgeRuntime.registry().addShapelessRecipe(owner,output.copy(),ingredients);
        }catch(IllegalArgumentException ex){rejected(owner,"shapeless",ex);}
    }

    public static void addSmeltingRecipe(int input,ItemStack output) {
        var owner=owner();if(output!=null)BridgeRuntime.registry().addSmelting(owner,input,output.copy());
    }

    public static void addSmeltingRecipe(ItemStack input,ItemStack output) {addSmeltingRecipeFor(owner(),input,output);}
    public static void addSmeltingRecipe(Object tag,ItemStack output) {addSmeltingRecipeFor(owner(),tag,output);}
    static void addSmeltingRecipeFor(LegacyModContainer owner,Object input,ItemStack output) {
        try {
            if(input instanceof ItemStack stack){if(output==null)throw new IllegalArgumentException("Missing original smelting output");LegacyRecipeBridge.addPhysicalSmelting(owner.id,stack.copy(),output.copy());return;}
            Object tag=input;
            if(output==null)throw new IllegalArgumentException("Missing original tag smelting output");
            var alternatives=LegacyStationRecipeTags.alternatives(tag);
            LegacyRecipeBridge.addPhysicalSmeltingAlternatives(owner.id,alternatives,output.copy());
        }catch(IllegalArgumentException ex){rejected(owner,"tag-smelting",ex);}
    }

    public static ItemStack getResultFor(ItemStack input) {return FurnaceRecipes.smelting().getSmeltingResult(input);}

    public static synchronized void dispatch() {
        LegacyStationAfterContent.dispatch();
        LegacyStationPacketRegistry.dispatch();
        var shared=LegacyClassLoader.sharedOrNull();
        if(shared==null||FabricLoader.getInstance().getModContainer("station-recipes-v0").isEmpty()||!ATTEMPTED.add(shared))return;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(shared);
        LegacyStationBlockItems.complete();
        LegacyStationRecipeTags.begin();
        try {
            Class<?> station=Class.forName(API+"StationAPI",true,shared);
            Class<?> event=Class.forName(API+"event.recipe.RecipeRegisterEvent",true,shared);
            Class<?> types=Class.forName(API+"event.recipe.RecipeRegisterEvent$Vanilla",true,shared);
            Class<?> id=Class.forName(API+"util.Identifier",true,shared);
            Class<?> eventBase=Class.forName("net.mine_diver.unsafeevents.Event",true,shared);
            Class<?> busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,shared);
            if(station.getClassLoader()!=shared||event.getClassLoader()!=shared)throw new IllegalStateException("Station recipe API ownership mismatch");
            Object bus=station.getField("EVENT_BUS").get(null);
            var builderFactory=event.getMethod("builder");var builderType=builderFactory.getReturnType();
            var choice=builderType.getMethod("recipeId",id);var build=builderType.getMethod("build");
            var post=busType.getMethod("post",eventBase);
            var data=LegacyStationJsonRecipes.discover(shared);
            for(String phase:List.of("CRAFTING_SHAPED","CRAFTING_SHAPELESS","SMELTING")) {
                try {
                    Object type=types.getField(phase).get(null);Object key=types.getMethod("type").invoke(type);
                    Object builder=builderFactory.invoke(null);choice.invoke(builder,key);Object e=build.invoke(builder);
                    if(post.invoke(bus,e)!=e)throw new IllegalStateException("Unexpected StationAPI recipe dispatch result");
                    Logger.info("[stationapi] Original recipe event dispatched: "+phase);
                }catch(Throwable failure){Logger.error("[stationapi] Recipe phase "+phase+" failed",cause(failure));}
                data.register(phase);
            }
            LegacyRecipeBridge.flush();
            LegacyNfcStorageProgression.commit();
            LegacyNfcRecipeProgression.commit();
            LegacyNfcMapWoodProgression.commit();
            LegacyNfcIronSmelting.commit();
            LegacyNfcFoodProgression.commit();
            LegacyNfcOreProgression.commit();
        } catch(Throwable failure){Logger.error("[stationapi] Recipe lifecycle unavailable",cause(failure));}
        finally { LegacyStationRecipeTags.end();Thread.currentThread().setContextClassLoader(previous);com.legacybridge.LegacyModManager.refreshRuntimeReport(); }
    }

    private static Throwable cause(Throwable t){Throwable c=t instanceof InvocationTargetException&&t.getCause()!=null?t.getCause():t;if(c instanceof VirtualMachineError v)throw v;if(c instanceof ThreadDeath d)throw d;return c;}
}
