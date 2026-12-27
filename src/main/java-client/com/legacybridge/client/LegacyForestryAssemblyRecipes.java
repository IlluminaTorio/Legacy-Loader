package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.*;
import java.util.*;



final class LegacyForestryAssemblyRecipes {
    record Row(String id,List<List<ItemStack>> grid,ItemStack carton,ItemStack kit,ItemStack tool,int work){}
    record Prerequisite(String id,List<List<ItemStack>> grid,ItemStack output,int work,int water){}
    record Data(ItemStack station,List<Row> rows,List<Prerequisite> prerequisites){}
    private static Object field(Object o,String n)throws ReflectiveOperationException {
        Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);
    }
    private static ItemStack resolve(Object raw){
        if(!(raw instanceof net.minecraft.src.ItemStack st)||st.stackSize<=0)return null;
        ItemStack actual=st.toCore();return actual==null||actual.getItem()==null?null:actual.copy();
    }
    static Data data(){
        var owner=BridgeRuntime.ownerOfClass("forestry.mod_Forestry");
        if(owner==null||!owner.active()||!"forestry".equals(owner.id)||owner.future==null||!"1.2.5".equals(owner.future.generation().sourceVersion)||!"4a99553fcf676c20a69be16f94e8f56ac4067ac1ba2de42d97c3e6e93d9e7585".equals(owner.future.originalSha()))return null;
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> core=Class.forName("forestry.core.config.ForestryItem",true,owner.classLoader),manager=Class.forName("forestry.factory.MachineCarpenter$RecipeManager",true,owner.classLoader);
            Field source=manager.getDeclaredField("recipes");source.setAccessible(true);
            if(!(source.get(null) instanceof List<?> recipes))return null;
            ItemStack station=null;
            for(var block:LegacyContentRegistry.blocks())if(owner.id.equals(block.modId)&&block.legacyId==205&&block.btaBlock instanceof net.minecraft.core.block.Block<?> actual){station=new ItemStack(actual,1,5);break;}
            if(station==null||station.getItem()==null)return null;
            List<Row> rows=new ArrayList<>();
            for(String name:List.of("kitPickaxe","kitShovel")){
                Object rawKit=core.getField(name).get(null);if(!(rawKit instanceof net.minecraft.src.Item authoredKit))return null;
                ItemStack kit=resolve(new net.minecraft.src.ItemStack(authoredKit)),tool=resolve(field(rawKit,"assembled"));
                if(kit==null||tool==null)return null;
                for(var recipe:recipes){
                    var out=resolve(recipe.getClass().getMethod("getCraftingResult").invoke(recipe));
                    if(out==null||!LegacyMachineRecipes.matches(kit,out)||out.stackSize!=1)continue;
                    int ticks=((Number)field(recipe,"packagingTime")).intValue();Object liquid=field(recipe,"liquid");

                    if(ticks!=20||((Number)liquid.getClass().getField("liquidAmount").get(liquid)).intValue()!=0)return null;
                    ItemStack carton=resolve(field(recipe,"box"));if(carton==null||carton.stackSize!=1)return null;
                    Object internal=field(recipe,"internal");Object[] ingredients=(Object[])internal.getClass().getMethod("getIngredients").invoke(internal);
                    if(ingredients.length!=9)return null;
                    List<List<ItemStack>> grid=new ArrayList<>();
                    for(Object ingredient:ingredients){
                        if(ingredient==null){grid.add(List.of());continue;}
                        List<ItemStack> alternatives=new ArrayList<>();
                        if(ingredient instanceof List<?> rawList){for(Object option:rawList){ItemStack st=resolve(option);if(st!=null&&alternatives.stream().noneMatch(prev->LegacyMachineRecipes.matches(prev,st)))alternatives.add(st);}}
                        else {ItemStack st=resolve(ingredient);if(st!=null)alternatives.add(st);}
                        if(alternatives.isEmpty())return null;
                        grid.add(List.copyOf(alternatives));
                    }
                    rows.add(new Row(name.equals("kitPickaxe")?"bronze_pickaxe":"bronze_shovel",List.copyOf(grid),carton,out,tool,ticks));
                }
            }
            List<Prerequisite> prerequisites=new ArrayList<>();
            String[] names={"oakStick","woodPulp","carton"};String[] ids={"oak_stick","wood_pulp","carton"};int[] expectedCounts={2,4,2},expectedWater={250,250,1000},expectedWork={10,5,5};
            for(int index=0;index<names.length;index++){
                ItemStack expected=resolve(new net.minecraft.src.ItemStack((net.minecraft.src.Item)core.getField(names[index]).get(null)));
                for(var recipe:recipes){
                    ItemStack out=resolve(recipe.getClass().getMethod("getCraftingResult").invoke(recipe));
                    if(out==null||!LegacyMachineRecipes.matches(expected,out)||out.stackSize!=expectedCounts[index])continue;
                    if(field(recipe,"box")!=null)continue;Object liquid=field(recipe,"liquid");
                    if(liquid==null||((Number)liquid.getClass().getField("itemID").get(liquid)).intValue()!=net.minecraft.src.Block.waterStill.blockID||((Number)liquid.getClass().getField("liquidAmount").get(liquid)).intValue()!=expectedWater[index]||((Number)field(recipe,"packagingTime")).intValue()!=expectedWork[index])continue;
                    Object internal=field(recipe,"internal"); Object[] ingredients=(Object[])internal.getClass().getMethod("getIngredients").invoke(internal);int width=((Number)field(internal,"width")).intValue(),height=((Number)field(internal,"height")).intValue();
                    if(width>3||height>3||width*height!=ingredients.length)return null;
                    List<List<ItemStack>> grid=new ArrayList<>();
                    for(int i=0;i<9;i++){
                        if(i%3>=width||i/3>=height){grid.add(List.of());continue;}
                        Object ingredient=ingredients[i%3+(i/3)*width];
                        if(ingredient==null){grid.add(List.of());continue;}


                        if(ingredient instanceof net.minecraft.src.ItemStack raw&&raw.getItemDamage()==-1){
                            List<ItemStack> alternatives=new ArrayList<>();for(int meta=0;meta<4;meta++){
                                var target=LegacyVanillaVariants.itemTarget(raw.itemID,meta);if(target==null)continue;ItemStack st=new ItemStack(target,raw.stackSize,0);
                                if(st!=null&&alternatives.stream().noneMatch(prev->LegacyMachineRecipes.matches(prev,st)))alternatives.add(st);
                            }
                            if(alternatives.isEmpty())return null;grid.add(List.copyOf(alternatives));
                        }else {ItemStack st=resolve(ingredient);if(st==null)return null;grid.add(List.of(st));}
                    }
                    prerequisites.add(new Prerequisite(ids[index],List.copyOf(grid),out,expectedWork[index],expectedWater[index]));
                }
            }
            return rows.size()==2&&prerequisites.size()==3?new Data(station,List.copyOf(rows),List.copyOf(prerequisites)):null;
        }catch(Exception|LinkageError failure){Logger.warn("[machine-recipes] Forestry assembly source unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();}
    }
}
