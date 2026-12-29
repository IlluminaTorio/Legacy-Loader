package com.legacybridge;

import net.minecraft.core.data.registry.recipe.SearchQuery;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingDynamic;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.ContainerCrafting;
import net.minecraft.src.IRecipe;
import net.minecraft.src.InventoryCrafting;
import java.util.function.Supplier;



public final class FutureCustomRecipe extends RecipeEntryCraftingDynamic {
    public interface GridSize { int legacybridge$gridWidth(); }
    private final LegacyModContainer owner;
    private final IRecipe source;
    private final ThreadLocal<Boolean> inside = new ThreadLocal<>();
    private volatile boolean disabled;
    private boolean reportedOutput;
    private final int size;

    FutureCustomRecipe(LegacyModContainer owner,IRecipe source) {
        this.owner=owner;
        this.source=source;
        size=invoke("size",source::getRecipeSize,0);
    }
    IRecipe original(){return source;}
    boolean enabled(){return !disabled && owner.active();}



    private <T> T invoke(String stage,Supplier<T> action,T fallback) {
        if(!enabled() || inside.get()!=null)return fallback;
        Thread thread=Thread.currentThread();
        var previous=thread.getContextClassLoader();
        inside.set(true);
        BridgeRuntime.pushOwner(owner);
        try {
            thread.setContextClassLoader(owner.classLoader);
            return action.get();
        } catch(RuntimeException|LinkageError|AssertionError failure){
            disabled=true;
            String name=source.getClass().getName()+"."+stage;
            owner.status="partial";
            owner.failures.put("IRecipe "+name,failure.toString());
            Logger.error("[future] disabled recipe "+owner.id+" "+name,failure);
            return fallback;
        } finally {
            BridgeRuntime.popOwner();
            inside.remove();
            thread.setContextClassLoader(previous);
        }
    }

    private static InventoryCrafting copyGrid(ContainerCrafting grid) {
        int width=((GridSize)(Object)grid).legacybridge$gridWidth();
        int cells=grid.getContainerSize();
        if(width<1 || width>3 || cells%width!=0 || cells<width || cells/width>3)return null;
        InventoryCrafting view=new InventoryCrafting(null,width,cells/width);
        for(int i=0;i<cells;i++){
            ItemStack stack=grid.getItem(i);
            if(stack!=null)view.setInventorySlotContents(i,net.minecraft.src.ItemStack.of(stack.copy()));
        }
        return view;
    }

    @Override public boolean matches(ContainerCrafting grid) {
        return invoke("matches",()->{
            var input=copyGrid(grid);
            return input!=null && source.matches(input);
        },false);
    }
    @Override public ItemStack getCraftingResult(ContainerCrafting grid) {
        return invoke("getCraftingResult",()->{
            var input=copyGrid(grid);
            if(input==null)return null;
            var result=source.getCraftingResult(input);
            if(result==null)return null;
            try {
                return LegacyRecipeBridge.futureResult(owner,result);
            } catch(IllegalArgumentException unresolved) {
                if(!reportedOutput){
                    reportedOutput=true;
                    LegacyRecipeBridge.omitFutureRecipe(owner,"dynamic output",source.getClass().getName()+" "+unresolved.getMessage());
                }
                return null;
            }
        },null);
    }
    @Override public int getRecipeSize(){return size;}
    @Override public boolean matchesQuery(SearchQuery query){return false;}
}
