package com.legacybridge;

import java.util.*;
import net.minecraft.core.data.registry.recipe.RecipeRegistry;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerCrafting;



public final class LegacyCraftingChoices {
    private LegacyCraftingChoices(){}
    private static final List<RecipeEntryCrafting<?,?>> LEGACY=new ArrayList<>();
    private static final Map<ContainerCrafting,RecipeEntryCrafting<?,?>> CHOSEN=new WeakHashMap<>();
    private record Cached(long generation,long gridKey,List<RecipeEntryCrafting<?,?>> choices){}
    private static final Map<ContainerCrafting,Cached> CACHE=new WeakHashMap<>();
    private static long generation;
    private static long fingerprint(ContainerCrafting grid){
        long hash=1469598103934665603L;
        for(int i=0;i<grid.getContainerSize();i++){
            var stack=grid.getItem(i);
            hash=(hash^i)*1099511628211L;
            if(stack!=null){
                hash=(hash^stack.getItem().id)*1099511628211L;
                hash=(hash^stack.getMetadata())*1099511628211L;
                hash=(hash^stack.stackSize)*1099511628211L;
                hash=(hash^Objects.hashCode(stack.getData()))*1099511628211L;
            }
        }
        return hash;
    }
    public static synchronized void invalidateIngredientCache(){generation++;CACHE.clear();CHOSEN.clear();}
    public static synchronized void register(RecipeEntryCrafting<?,?> e){
        if(!LEGACY.contains(e)){LEGACY.add(e);generation++;CACHE.clear();}
    }
    public static synchronized void unregister(RecipeEntryCrafting<?,?> entry){
        if(entry==null)return;
        if(LEGACY.removeIf(actual->actual==entry))invalidateIngredientCache();
    }
    public static synchronized boolean isLegacy(Object entry){for(var e:LEGACY)if(e==entry)return true;return false;}
    private static boolean matches(RecipeEntryCrafting<?,?> e,ContainerCrafting g){
        try{return e.matches(g);}catch(RuntimeException|LinkageError ex){return false;}
    }
    private static boolean same(ItemStack a,ItemStack b){
        return a==b||a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()&&a.stackSize==b.stackSize&&Objects.equals(a.getData(),b.getData());
    }
    private static void add(List<RecipeEntryCrafting<?,?>> out,RecipeEntryCrafting<?,?> e,ContainerCrafting g){
        try{
            ItemStack result=e.getCraftingResult(g);if(result==null)return;
            for(var existing:out)if(same(existing.getCraftingResult(g),result))return;
            out.add(e);
        }catch(RuntimeException|LinkageError ignored){}
    }
    public static synchronized List<RecipeEntryCrafting<?,?>> choices(RecipeRegistry registry,ContainerCrafting grid){
        if(LEGACY.isEmpty())return List.of();
        long key=fingerprint(grid);
        var cached=CACHE.get(grid);
        if(cached!=null&&cached.generation()==generation&&cached.gridKey()==key)return cached.choices();
        List<RecipeEntryCrafting<?,?>> out=new ArrayList<>();
        if(LegacyLazyMinerCompat.active()){
            for(var e:LEGACY)if(LegacyLazyMinerCompat.originalRecipe(e)&&matches(e,grid))add(out,e,grid);
            for(var e:LEGACY)if(!LegacyLazyMinerCompat.originalRecipe(e)&&matches(e,grid))add(out,e,grid);
        }else for(var e:LEGACY)if(matches(e,grid))add(out,e,grid);
        if(out.isEmpty()){CACHE.put(grid,new Cached(generation,key,List.of()));return List.of();}

        for(var e:registry.getAllCraftingRecipes())if(matches(e,grid))add(out,e,grid);
        List<RecipeEntryCrafting<?,?>> result=out.size()>1?List.copyOf(out):List.of();
        CACHE.put(grid,new Cached(generation,key,result));return result;
    }
    public static synchronized RecipeEntryCrafting<?,?> select(RecipeRegistry registry,ContainerCrafting grid,RecipeEntryCrafting<?,?> nativeFirst){
        var choices=choices(registry,grid);
        if(choices.isEmpty()){CHOSEN.remove(grid);return nativeFirst;}
        var current=CHOSEN.get(grid);
        if(current==null||!choices.contains(current)){current=choices.get(0);CHOSEN.put(grid,current);}
        return current;
    }
    public static synchronized int selectedIndex(ContainerCrafting grid,List<RecipeEntryCrafting<?,?>> choices){
        var current=CHOSEN.get(grid);int i=current==null?-1:choices.indexOf(current);return i<0?0:i;
    }
    public static synchronized boolean cycle(RecipeRegistry registry,ContainerCrafting grid){
        var choices=choices(registry,grid);if(choices.size()<2)return false;
        int idx=(selectedIndex(grid,choices)+1)%choices.size();
        CHOSEN.put(grid,choices.get(idx));return true;
    }
}
