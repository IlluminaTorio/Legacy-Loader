package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import net.minecraft.core.item.ItemStack;
import java.lang.reflect.Method;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandle;
import java.util.*;
import static com.legacybridge.bridge.LegacyStationBuildcraftRecipeAccess.*;



public final class LegacyStationBuildcraftIntegration {
    private static final String REG=ROOT+"recipe.integration.IntegrationTableRecipeRegistry",RECIPE=ROOT+"recipe.integration.IntegrationTableRecipe";
    private static final String GATE=ROOT+"item.GateItem",EX=ROOT+"api.transport.gate.GateExpansion",EXREG=ROOT+"api.transport.gate.GateExpansions";
    private static final String INPUT=ROOT+"recipe.machine.input.ItemRecipeInput";
    private LegacyStationBuildcraftIntegration(){}
    public record Row(String sourceId,String gateId,String priorExpansion,String expansion, int laserEnergy,ItemStack gate,List<ItemStack> chips,ItemStack output){
        public String path(){return LegacyStationBuildcraftRecipeAccess.path(sourceId)+"/"+LegacyStationBuildcraftRecipeAccess.path(gateId)+"/"+(priorExpansion==null?"blank":"before_"+LegacyStationBuildcraftRecipeAccess.path(priorExpansion));}
    }
    public record Snapshot(ItemStack workstation,ItemStack laser,List<Row> rows,int sourceRows,int gateVariants,List<String> rejected){}
    private record Recipe(String id,Object original,Object expansion,String expansionId,int energy,List<ItemStack> chips){}
    private record Access(Class<?> sourceRecipe,Class<?> sourceGate,Class<?> expansion,Method has,Method installed,Method integrate){}
    public static Snapshot snapshot(List<ItemStack> catalogue){
        LegacyModContainer owner=owner(REG);if(owner==null)return null;
        if(catalogue==null||catalogue.size()>65536)throw new IllegalArgumentException("Invalid Integration Table catalogue");
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(owner.classLoader);BridgeRuntime.pushOwner(owner);
        try{
            var ids=idType(owner);var reg=type(owner,REG);var gate=type(owner,GATE);var expansion=type(owner,EX);var er=type(owner,EXREG);var rec=type(owner,RECIPE);var inputType=type(owner,INPUT);
            Access a=new Access(rec,gate,expansion,gate.getMethod("hasGateExpansion",net.minecraft.src.ItemStack.class,expansion),gate.getMethod("getInstalledExpansions",net.minecraft.src.ItemStack.class),rec.getMethod("integrateExpansion",net.minecraft.src.ItemStack.class));
            Map<String,Object> rawRecipes=entries(ids,reg.getMethod("getRegistry").invoke(null),64),gates=entries(ids,gate.getField("gateItems").get(null),64);
            var recipes=new ArrayList<Recipe>();var rejected=new ArrayList<String>();
            for(var e:rawRecipes.entrySet())try{
                Object value=e.getValue();if(value.getClass()!=rec)throw new IllegalStateException("Unreviewed source recipe subclass");
                Object ex=rec.getField("expansion").get(value);if(!expansion.isInstance(ex)||ex.getClass().getClassLoader()!=owner.classLoader)throw new IllegalStateException("Foreign expansion");
                Object originalId=originalExpansionId(expansion,ids,ex);String exId=id(ids,originalId);
                if(er.getMethod("getExpansion",ids).invoke(null,originalId)!=ex)throw new IllegalStateException("Expansion not actually registered");
                int energy=rec.getField("recipeTime").getInt(value);if(energy<1)throw new IllegalStateException("Invalid source laser energy");
                Object in=rec.getField("input").get(value);if(in==null||in.getClass()!=inputType||((Number)inputType.getMethod("getRequiredAmount").invoke(in)).intValue()!=1)throw new IllegalStateException("Unreviewed source chip amount/class");
                List<ItemStack> chips=chips(inputType,in,reg,value,catalogue);
                recipes.add(new Recipe(e.getKey(),value,ex,exId,energy,chips));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError err){rejected.add(e.getKey()+": "+err);}



            Set<String> expansionIds=new HashSet<>();List<Row> rows=new ArrayList<>();Set<String> unique=new HashSet<>();
            for(Recipe r:recipes)if(!expansionIds.add(r.expansionId))throw new IllegalStateException("Ambiguous source expansion recipes");
            for(var entry:gates.entrySet()){
                if(entry.getValue().getClass()!=gate||!(entry.getValue() instanceof net.minecraft.src.Item item))throw new IllegalStateException("Foreign source GateItem");
                ItemStack base=physical(new net.minecraft.src.ItemStack(item,1,0));
                if(!"buildcraft".equals(LegacyContentRegistry.ownerOfItem(base.getItem()))||base.getItem()!=item.toCore()||!base.getData().getValue().isEmpty())throw new IllegalStateException("Missing exact unexpanded native GateItem");
                for(Recipe target:recipes)try{
                    add(rows,unique,row(a,entry.getKey(),base,null,target));
                    for(Recipe prior:recipes)if(prior!=target)add(rows,unique,row(a,entry.getKey(),base,prior,target));
                }catch(ReflectiveOperationException|RuntimeException|LinkageError err){rejected.add(target.id+"/"+entry.getKey()+": "+err);}
            }
            return new Snapshot(station(owner,"integrationTable","integration_table"),station(owner,"laser","laser"),List.copyOf(rows),rawRecipes.size(),gates.size(),List.copyOf(rejected));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError err){Logger.warn("[machine-recipes] Station BuildCraft Integration Table unavailable: "+err);return null;}
        finally{BridgeRuntime.popOwner();Thread.currentThread().setContextClassLoader(previous);}
    }
    private static Object originalExpansionId(Class<?> expansion,Class<?> ids,Object value)throws ReflectiveOperationException {


        MethodHandle name=MethodHandles.publicLookup().findVirtual(expansion,"getIdentifier",MethodType.methodType(ids));
        try{return name.invoke(value);}catch(Throwable failure){if(failure instanceof Error err)throw err;if(failure instanceof RuntimeException err)throw err;throw new java.lang.reflect.InvocationTargetException(failure);}
    }
    private static void add(List<Row> rows,Set<String> unique,Row row){if(rows.size()>4096||!unique.add(row.path()))throw new IllegalStateException("Duplicate/oversized source Integration examples");rows.add(row);}
    private static List<ItemStack> chips(Class<?> type,Object in,Class<?> reg,Object actual,List<ItemStack> catalogue)throws ReflectiveOperationException{
        Object raw=type.getMethod("getRepresentingStacks").invoke(in);if(!(raw instanceof List<?> reps)||reps.isEmpty()||reps.size()>4096)throw new IllegalStateException("No original chip representatives");
        var matches=type.getMethod("matches",net.minecraft.src.ItemStack.class);var select=reg.getMethod("get",net.minecraft.src.ItemStack.class);boolean wildcard=type.getField("meta").getInt(in)==-1;
        List<ItemStack> out=new ArrayList<>();
        for(Object value:reps){if(!(value instanceof net.minecraft.src.ItemStack stack)||stack.stackSize!=1)throw new IllegalStateException("Invalid original chip");
            var detached=stack.copy();if(detached.getItemDamage()==-1&&wildcard)detached.setItemDamage(0);
            var p=physical(detached);if(!addChip(matches,select,in,actual,out,p))throw new IllegalStateException("Actual source chip representative rejected after native identity roundtrip: "+p.getItem().namespaceID+" raw="+matches.invoke(in,stack)+" detached="+matches.invoke(in,detached)+" backed="+matches.invoke(in,net.minecraft.src.ItemStack.of(p.copy())));}
        if(wildcard)for(ItemStack value:catalogue){if(!registered(value)||value.getMetadata()<0)continue;var p=value.copy();p.stackSize=1;addChip(matches,select,in,actual,out,p);}
        if(out.isEmpty()||out.size()>4096)throw new IllegalStateException("No actual accepted source chip");
        out.sort(Comparator.comparing((ItemStack s)->s.getItem().namespaceID.toString()).thenComparingInt(ItemStack::getMetadata).thenComparing(s->s.getData().toString()));return List.copyOf(out);
    }
    private static boolean addChip(Method matches,Method select,Object in,Object actual,List<ItemStack> out,ItemStack p)throws ReflectiveOperationException{
        var view=net.minecraft.src.ItemStack.of(p.copy());if(!Boolean.TRUE.equals(matches.invoke(in,view))||select.invoke(null,view)!=actual||!same(p,physical(view)))return false;
        if(out.stream().noneMatch(s->same(s,p))){if(out.size()>=4096)throw new IllegalStateException("Too many original chip alternatives");out.add(p.copy());}return true;
    }
    private static Row row(Access a,String gateId,ItemStack blank,Recipe prior,Recipe target)throws ReflectiveOperationException{
        ItemStack input=prior==null?blank.copy():apply(a,blank,prior,Set.of());
        Set<Object> before=prior==null?Set.of():Set.of(prior.expansion);ItemStack output=apply(a,input,target,before);
        return new Row(target.id,gateId,prior==null?null:prior.expansionId,target.expansionId,target.energy,input.copy(),target.chips,output);
    }
    private static ItemStack apply(Access a,ItemStack input,Recipe recipe,Set<Object> before)throws ReflectiveOperationException{
        var source=net.minecraft.src.ItemStack.of(input.copy());var copy=source.copy();
        if(source.getItem().getClass()!=a.sourceGate||!Objects.equals(a.installed.invoke(null,source),before)||Boolean.TRUE.equals(a.has.invoke(null,source,recipe.expansion)))throw new IllegalStateException("Invalid canonical source gate input");
        if(!Boolean.TRUE.equals(a.integrate.invoke(recipe.original,copy)))throw new IllegalStateException("Original source integration evaluator rejected gate");
        Set<Object> expected=new HashSet<>(before);expected.add(recipe.expansion);
        if(!Objects.equals(a.installed.invoke(null,copy),expected)||!Boolean.TRUE.equals(a.has.invoke(null,copy,recipe.expansion))||!Objects.equals(a.installed.invoke(null,source),before)||!same(input,physical(source)))throw new IllegalStateException("Original source integration mutation differs or touched input");
        ItemStack out=physical(copy);
        if(out.getItem()!=input.getItem()||out.stackSize!=1||out.getMetadata()!=input.getMetadata()||same(input,out))throw new IllegalStateException("Original gate result identity/NBT differs");return out;
    }
}
