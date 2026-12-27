package com.legacybridge;

import java.util.*;
import net.minecraft.core.block.entity.TileEntityFurnaceBlast;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryBlastFurnace;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;





public final class LegacyIC2BlastAlloyCompat {
    private static final String ARCHIVE="c6653359f6e6dbbb3d5a49945f25d27abed30c08a58b03b1fae5dca6198e682d";
    private static final Map<RecipeEntryBlastFurnace,Pair> OWN=Collections.synchronizedMap(new IdentityHashMap<>());
    private static boolean installed;
    private static final Set<LegacyModContainer> REJECTED=Collections.newSetFromMap(new IdentityHashMap<>());
    private record Pair(Item copper,Item tin){}
    private LegacyIC2BlastAlloyCompat(){}
    public static synchronized void flush(){
        if(installed||Registries.RECIPES==null||!VanillaItems.ready())return;
        for(var c:LegacyModManager.loaded())if(c.active()&&c.entryClasses.contains("mod_IC2")&&!REJECTED.contains(c))try{
            if(!ARCHIVE.equals(LegacyArchiveCache.fingerprint(c.jar.toPath()))){REJECTED.add(c);continue;}
            var mod=Class.forName("mod_IC2",false,c.classLoader);
            Item copper=(Item)mod.getField("itemIngotCopper").get(null);
            Item tin=(Item)mod.getField("itemIngotTin").get(null);
            Item dc=(Item)mod.getField("itemDustCopper").get(null);
            Item dt=(Item)mod.getField("itemDustTin").get(null);
            Item bronze=(Item)mod.getField("itemIngotBronze").get(null);
            if(copper==null||tin==null||dc==null||dt==null||bronze==null)return;
            if(Set.of(copper,tin,dc,dt,bronze).size()!=5)return;
            LegacyContentRegistry.registerNamespace(c.id);
            var variants=List.of(new Pair(copper,tin),new Pair(copper,dt),new Pair(dc,tin),new Pair(dc,dt));
            String[] keys={"ingot_ingot","ingot_dust","dust_ingot","dust_dust"};
            for(int i=0;i<variants.size();i++){
                Pair p=variants.get(i);
                var recipe=new RecipeEntryBlastFurnace(new RecipeSymbol[]{
                    new RecipeSymbol('A',new ItemStack(p.copper,3,0)),
                    new RecipeSymbol('B',new ItemStack(p.tin,1,0))},new ItemStack(bronze,2,0));
                OWN.put(recipe,p);
                Registries.RECIPES.BLAST_FURNACE.register(c.id+":blast_furnace/bronze_"+keys[i],recipe);
            }
            Registries.RECIPES.invalidateCaches();
            installed=true;Logger.info("[IC2] four native bronze blast furnace recipes: copper 3 + tin 1 -> bronze 2");
            return;
        }catch(Exception|LinkageError failure){Logger.warn("[IC2] Native bronze alloy registration: "+failure);}
    }
    public static int registeredCount(){return OWN.size();}
    public static boolean owns(RecipeEntryBlastFurnace recipe){return OWN.containsKey(recipe);}
    private static boolean plain(ItemStack s){return s!=null&&s.getMetadata()==0&&(s.getData()==null||s.getData().getValues().isEmpty());}
    private static boolean matches(ItemStack s,Item item,int count){return plain(s)&&s.getItem()==item&&s.stackSize>=count;}

    public static Boolean matches(RecipeEntryBlastFurnace r,ItemStack a,ItemStack b){
        Pair p=OWN.get(r);
        if(p==null)return null;
        return matches(a,p.copper,3)&&matches(b,p.tin,1)||matches(b,p.copper,3)&&matches(a,p.tin,1);
    }


    private static RecipeEntryBlastFurnace selected(ItemStack a,ItemStack b){
        if(OWN.isEmpty()||a==null||b==null)return null;
        boolean any=false;
        synchronized(OWN){for(var r:OWN.keySet())if(Boolean.TRUE.equals(matches(r,a,b))){any=true;break;}}
        if(!any)return null;
        RecipeEntryBlastFurnace selected=null;
        for(var recipe:Registries.RECIPES.getAllBlastFurnaceRecipes())if(recipe!=null&&recipe.matches(a,b))selected=recipe;
        return OWN.containsKey(selected)?selected:null;
    }
    private static boolean room(TileEntityFurnaceBlast tile,ItemStack result){
        var old=tile.getItem(3);
        int limit=Math.min(tile.getMaxStackSize(),result.getMaxStackSize());
        return old==null?result.stackSize<=limit:plain(old)&&old.getItem()==result.getItem()
             &&old.stackSize>=0&&old.stackSize<=limit-result.stackSize;
    }
    public static Boolean canSmelt(TileEntityFurnaceBlast tile){
        var r=selected(tile.getItem(0),tile.getItem(1));
        return r==null?null:room(tile,r.getOutput());
    }


    public static boolean smelt(TileEntityFurnaceBlast tile){
        var a=tile.getItem(0);var b=tile.getItem(1);var r=selected(a,b);
        if(r==null)return false;
        var result=r.getOutput().copy();
        if(!room(tile,result))return true;
        Pair p=OWN.get(r);int left=a.getItem()==p.copper?3:1;
        a.stackSize-=left;b.stackSize-=4-left;
        if(a.stackSize==0)tile.setItem(0,null);
        if(b.stackSize==0)tile.setItem(1,null);
        var old=tile.getItem(3);
        if(old==null)tile.setItem(3,result);else old.stackSize+=result.stackSize;
        tile.setChanged();
        return true;
    }
}
