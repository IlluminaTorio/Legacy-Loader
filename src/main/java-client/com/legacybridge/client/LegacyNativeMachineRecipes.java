package com.legacybridge.client;

import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyBTA73Bridge;
import com.legacybridge.bridge.Legacy73FuelStack;
import com.legacybridge.client.LegacyMachineRecipes.*;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeEntryBase;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.item.*;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;

import java.lang.reflect.Method;
import java.util.*;

final class LegacyNativeMachineRecipes {
    private static final String DEEP_1601="f60b9ce3358b116a60f1befcdce3c5f2605daeb5e849b8770d17dc77cc8268bb";
    private static final String DEEP_151="8d4f6773daef3632ed75ef198619a8545c56bc717065358f1e82f6761126ee7b";
    private LegacyNativeMachineRecipes(){}

    static void append(List<Source> all) {
        LegacyIndustryMachineRecipes.append(all);
        if(!LegacyBTA73Bridge.sourceArchiveMatches("deep",DEEP_151)&&!LegacyBTA73Bridge.sourceArchiveMatches("deep",DEEP_1601))return;
        appendGroup(all,"deep","freezer","DEEP Freezer","silveon22.deep.recipe.RecipeEntryFreezer",
                "silveon22.deep.mob.TileEntityFreezer",true);
        appendGroup(all,"deep","brick_oven","Brick Oven","silveon22.deep.recipe.RecipeEntryBrickOven",
                "silveon22.deep.mob.TileEntityBrickOven",false);
    }

    private static void appendGroup(List<Source> all,String owner,String id,String title,String entryName,
                                    String tileName,boolean cooling) {
        try {
            ClassLoader loader=LegacyNativeMachineRecipes.class.getClassLoader();
            Class<?> type=Class.forName(entryName,false,loader);
            Class<?> tileType=Class.forName(tileName,false,loader);
            var group=Registries.RECIPES.getGroupFromKey(owner+":"+id);
            if(group==null||group.getMachine()==null)return;
            var stations=group.getMachine().resolve();
            if(stations==null||stations.size()!=1||!registered(stations.get(0)))return;
            ItemStack station=stations.get(0).copy();
            if(!owner.equals(station.getItem().namespaceID.namespace()))return;
            var ctor=tileType.getDeclaredConstructor();
            Object raw=ctor.newInstance();
            if(!(raw instanceof Container sample)||sample.getContainerSize()!=3)return;
            int ticks=tileType.getField("maxCookTime").getInt(raw);
            if(ticks<=0)return;
            Method fuel=tileType.getDeclaredMethod("getBurnTimeFromItem",ItemStack.class);
            Method can=tileType.getDeclaredMethod("canSmelt");
            Method operate=tileType.getMethod("smeltItem");
            fuel.setAccessible(true);can.setAccessible(true);
            List<Fuel> fuels=sourceFuels(raw,fuel,cooling);
            if(fuels.isEmpty())return;
            List<Recipe> rows=new ArrayList<>();
            Set<String> keys=new HashSet<>();
            for(Object entry:group.getAllRecipes()) {
                if(!type.isInstance(entry)||!(entry instanceof RecipeEntryBase<?,?,?> recipe)
                        ||!(recipe.getInput() instanceof RecipeSymbol symbol)
                        ||!(recipe.getOutput() instanceof ItemStack expected)||!registered(expected))continue;
                List<ItemStack> accepted=new ArrayList<>();
                for(ItemStack input:physicalAlternatives(symbol)) {


                    Container tile=(Container)ctor.newInstance();
                    tile.setItem(0,input.copy());
                    if(!Boolean.TRUE.equals(can.invoke(tile)))continue;
                    operate.invoke(tile);
                    if(tile.getItem(0)!=null||!same(tile.getItem(2),expected))continue;
                    if(accepted.stream().noneMatch(s->same(s,input)))accepted.add(input);
                }
                if(accepted.isEmpty())continue;
                String note="One input per batch. Fuel duration is per displayed fuel item or lava charge; short fuels may need multiple items.";
                Recipe row=new Recipe(List.copyOf(accepted),expected.copy(),fuels,List.of(),note,ticks,null,false);
                if(keys.add(row.key()))rows.add(row);
            }
            if(!rows.isEmpty())all.add(new Source(owner,id,title,station,ticks,List.copyOf(rows)));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.warn("[machine-recipes] native "+owner+"/"+id+" unavailable: "+failure);
        }
    }

    private static List<ItemStack> physicalAlternatives(RecipeSymbol symbol) {
        List<ItemStack> accepted=new ArrayList<>();
        var resolved=symbol.resolve();if(resolved==null)return List.of();
        for(ItemStack value:resolved){
            if(!registered(value))continue;
            if(value.getMetadata()>=0)addInput(accepted,symbol,value);
            else {
                var base=value.copy();base.setMetadata(0);addInput(accepted,symbol,base);
                if(value.getItem().getHasSubtypes())for(var variant:MenuInventoryCreative.creativeContents)
                    if(variant!=null&&variant.getItem()==value.getItem())addInput(accepted,symbol,variant);
            }
        }
        accepted.sort(Comparator.comparing((ItemStack s)->s.getItem().namespaceID.toString())
                .thenComparingInt(ItemStack::getMetadata).thenComparing(s->s.getData().toString()));
        return accepted;
    }
    private static void addInput(List<ItemStack> out,RecipeSymbol symbol,ItemStack value){
        if(!registered(value)||value.getMetadata()<0)return;
        ItemStack input=value.copy();input.stackSize=1;
        if(symbol.matches(input)&&out.stream().noneMatch(s->same(s,input)))out.add(input);
    }

    private static List<Fuel> sourceFuels(Object tile,Method evaluator,boolean cooling)throws ReflectiveOperationException {
        List<ItemStack> candidates=new ArrayList<>();
        if(cooling) {
            Class<?> type=Class.forName("silveon22.deep.block.LookupFuelFreezer",false,tile.getClass().getClassLoader());
            Object lookup=type.getField("instance").get(null);
            Object source=type.getMethod("getFuelList").invoke(lookup);
            if(!(source instanceof Map<?,?> entries))return List.of();
            for(Object key:entries.keySet())if(key instanceof Integer id){
                Item item=Item.getItem(id);if(item!=null)candidates.add(new ItemStack(item,1,0));
            }
        } else {
            for(ItemStack item:MenuInventoryCreative.creativeContents)if(registered(item)){
                if(item.getItem() instanceof ItemBucket)continue;
                var copy=item.copy();copy.stackSize=1;candidates.add(copy);
            }
            for(Item bucket:List.of(Items.BUCKET_IRON,Items.BUCKET_STEEL))
                candidates.add(ItemBucket.createItemStack(bucket,ItemBucket.STATE_LAVA,1));
        }
        List<Fuel> fuels=new ArrayList<>();
        for(ItemStack stack:candidates){
            if(!registered(stack)||stack.getMetadata()<0||fuels.stream().anyMatch(x->same(x.stack(),stack)))continue;
            int burn=((Number)evaluator.invoke(tile,stack.copy())).intValue();
            if(burn<=0)continue;
            ItemStack remainder=null;
            if(stack.getItem() instanceof ItemBucket){
                if(!Legacy73FuelStack.isLava(stack))continue;
                remainder=Legacy73FuelStack.consumeLava(stack);
                if(remainder==null||remainder.getItem()!=stack.getItem()||!ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(remainder)))continue;
            }
            fuels.add(new Fuel(stack.copy(),burn,remainder));
        }
        fuels.sort(Comparator.comparing((Fuel f)->f.stack().getItem().namespaceID.toString())
                .thenComparingInt(f->f.stack().getMetadata()).thenComparing(f->f.stack().getData().toString()));
        return List.copyOf(fuels);
    }
    private static boolean registered(ItemStack s){
        return s!=null&&s.getItem()!=null&&s.stackSize>0&&Item.getItem(s.getItem().id)==s.getItem();
    }
    private static boolean same(ItemStack a,ItemStack b){return LegacyMachineRecipes.matches(a,b)&&a.stackSize==b.stackSize;}
}
