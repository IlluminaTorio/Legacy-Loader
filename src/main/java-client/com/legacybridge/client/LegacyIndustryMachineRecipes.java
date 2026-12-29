package com.legacybridge.client;

import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyBTA73Bridge;
import com.legacybridge.bridge.LegacyEarlyBlastRecipeCompat;
import com.legacybridge.bridge.LegacyIndustryMaceratorBridge;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import com.legacybridge.client.LegacyMachineRecipes.*;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.*;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;
import java.util.*;

final class LegacyIndustryMachineRecipes {
    private static final String SHA="a8a665db681ae591faa8dd309a84d73d93420e07c7c93c8982694a597ef79f85";
    private static final String ROOT="baboon.industry.";
    private record Layout(String kind,String basic,String advanced){}
    private static final List<Layout> TABLES=List.of(new Layout("Macerator","machineMacerator","advancedMachineMacerator"),new Layout("Compressor","machineCompressor","advancedMachineCompressor"),new Layout("Extractor","machineExtractor","advancedMachineExtractor"),new Layout("Wiremill","machineWiremill","advancedMachineWiremill"),new Layout("Cannery","machineCannery",null));
    private LegacyIndustryMachineRecipes(){}
    static boolean active(){return LegacyBTA73Bridge.sourceArchiveMatches("industry",SHA);}
    static void append(List<Source> all){
        if(!active())return;
        try{
            ClassLoader l=LegacyIndustryMachineRecipes.class.getClassLoader();Class<?> blocks=Class.forName(ROOT+"block.IndustryBlocks",false,l),items=Class.forName(ROOT+"item.IndustryItems",false,l);
            var authority=LegacyMachineBridgeClient.viewerKeys();
            for(Layout layout:TABLES)try{
                boolean can=layout.kind.equals("Cannery");Class<?> table=Class.forName(ROOT+"recipe.Recipes"+layout.kind,false,l);
                var declarations=LegacyDeclarativeMachineTable.read(table,blocks,items,can?"canFood":null);
                var rows=new ArrayList<Recipe>();

                Map<Integer,ItemStack> verified=Map.of();
                if(layout.kind.equals("Macerator")&&!authority.isEmpty()){
                    var projected=new HashMap<Integer,ItemStack>();
                    for(var row:declarations)projected.put(row.input().id,row.output().copy());
                    var field=table.getDeclaredField("recipeList");field.setAccessible(true);
                    if(field.get(null) instanceof Map<?,?> live&&(!live.isEmpty()||LegacyIndustryMaceratorBridge.tableReady())){
                        projected.clear();for(var row:live.entrySet())if(row.getKey() instanceof Integer key){if(row.getValue()==null)projected.put(key,null);else if(row.getValue() instanceof ItemStack value)projected.put(key,value);}
                    }
                    verified=projected;
                }
                for(var entry:declarations){
                    var variants=new ArrayList<>(variants(entry.input()));if(variants.isEmpty())continue;
                    if(layout.kind.equals("Macerator"))for(var candidate:LegacyIndustryMaceratorBridge.alternativesFor(verified,entry.input(),authority))
                        if(variants.stream().noneMatch(s->LegacyMachineRecipes.matches(s,candidate)))variants.add(candidate);

                    var extra=new ArrayList<List<ItemStack>>();
                    if(can){Item container=(Item)items.getField(entry.special()?"cellEmpty":"canEmpty").get(null);if(!LegacyDeclarativeMachineTable.registered(container))continue;extra.add(List.of(new ItemStack(container,entry.output().stackSize,0)));}
                    rows.add(new Recipe(List.copyOf(variants),entry.output().copy(),List.of(),List.copyOf(extra),"Requires electricity; 200 base active ticks per lane. Speed upgrades change duration."+(can?" One primary ingredient and the shown exact number of empty containers are consumed.":" One input consumed per lane."),200,null,false));
                }
                if(rows.isEmpty())continue;
                String leaf=layout.kind.toLowerCase(Locale.ROOT);ItemStack basic=station(blocks,layout.basic);
                if(basic!=null)all.add(new Source("industry",leaf,"Industry "+layout.kind,basic,200,List.copyOf(rows)));
                if(layout.advanced!=null){ItemStack advanced=station(blocks,layout.advanced);if(advanced!=null){var advancedRows=rows.stream().map(r->new Recipe(r.inputs(),r.result(),r.fuels(),r.additionalInputs(),"Requires electricity; 200 base active ticks. Two independent processing lanes; speed upgrades and redstone charge may change operation.",200,null,false)).toList();all.add(new Source("industry","advanced_"+leaf,"Industry Advanced "+layout.kind,advanced,200,advancedRows));}}
                Logger.info("[machine-recipes] Industry authored "+layout.kind+" source rows="+declarations.size()+", displayed="+rows.size());
            }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Industry "+layout.kind+" unavailable: "+failure);}
            appendFurnaces(all,blocks,items);
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Industry owner unavailable: "+failure);}
    }
    private record Smelting(RecipeSymbol input,ItemStack result){}
    private static void appendFurnaces(List<Source> all,Class<?> blocks,Class<?> items)throws Exception{
        ItemStack upgrade=new ItemStack((Item)items.getField("upgradeBlasting").get(null),1,0);
        var ordinary=new ArrayList<Smelting>();for(var entry:Registries.RECIPES.getAllFurnaceRecipes())if(entry.getInput()!=null&&entry.getInput().getAmount()==1&&entry.getOutput()!=null)ordinary.add(new Smelting(entry.getInput(),entry.getOutput()));
        var blasting=new ArrayList<Smelting>();for(var entry:Registries.RECIPES.getAllBlastFurnaceRecipes()){var input=LegacyEarlyBlastRecipeCompat.singleInput(entry);if(input!=null&&entry.getOutput()!=null)blasting.add(new Smelting(input,entry.getOutput()));}
        for(boolean blast:new boolean[]{false,true}){
            var entries=blast?blasting:ordinary;var rows=new ArrayList<Recipe>();
            for(var entry:entries){if(entry.result.getItem()==null||!LegacyDeclarativeMachineTable.registered(entry.result.getItem()))continue;var inputs=new ArrayList<ItemStack>();for(var candidate:entry.input.resolve()){
                if(candidate==null||!LegacyDeclarativeMachineTable.registered(candidate.getItem()))continue;
                var physical=candidate.copy();physical.stackSize=1;
                if(!entry.input.matches(physical)||entries.stream().filter(e->e.input.matches(physical)).findFirst().orElse(null)!=entry)continue;
                if(inputs.stream().noneMatch(s->LegacyMachineRecipes.matches(s,physical)))inputs.add(physical);
            }if(!inputs.isEmpty())rows.add(new Recipe(List.copyOf(inputs),entry.result.copy(),List.of(),List.of(),"Requires electricity; 200 base active ticks per lane. Speed upgrades change duration."+(blast?" Blasting Upgrade required (not consumed). Only one-input blasting recipes are supported.":" Normal smelting mode; no Blasting Upgrade."),200,null,false,blast?upgrade:null));}
            if(rows.isEmpty())continue;String leaf=blast?"blasting":"furnace", name=blast?"Furnace (Blasting)":"Furnace";var basic=station(blocks,"machineFurnace");var adv=station(blocks,"advancedMachineFurnace");
            if(basic!=null)all.add(new Source("industry",leaf,"Industry "+name,basic,200,List.copyOf(rows)));
            if(adv!=null)all.add(new Source("industry","advanced_"+leaf,"Industry Advanced "+name,adv,200,List.copyOf(rows)));
            Logger.info("[machine-recipes] Industry "+leaf+" native single-input rows="+rows.size());
        }
    }
    private static ItemStack station(Class<?> blocks,String field)throws Exception{Object value=blocks.getField(field).get(null);if(!(value instanceof Block<?> block)||!LegacyDeclarativeMachineTable.registered(block.asItem())||!"industry".equals(block.namespaceId().namespace()))return null;return new ItemStack(block,1,0);}
    private static List<ItemStack> variants(Item item){
        var list=new ArrayList<ItemStack>();if(!LegacyDeclarativeMachineTable.registered(item))return List.of();list.add(new ItemStack(item,1,0));
        if(item.getHasSubtypes())for(var creative:MenuInventoryCreative.creativeContents)if(creative!=null&&creative.getItem()==item&&creative.getMetadata()>=0&&list.stream().noneMatch(s->LegacyMachineRecipes.matches(s,creative))){var copy=creative.copy();copy.stackSize=1;list.add(copy);}
        return List.copyOf(list);
    }
}
