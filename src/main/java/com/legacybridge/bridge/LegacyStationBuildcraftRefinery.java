package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import net.minecraft.core.block.Block;
import net.minecraft.core.item.ItemStack;
import java.util.*;
import static com.legacybridge.bridge.LegacyStationBuildcraftRecipeAccess.*;



public final class LegacyStationBuildcraftRefinery {
    private static final String REG=ROOT+"recipe.refinery.RefineryRecipeRegistry",RECIPE=ROOT+"recipe.refinery.RefineryRecipe";
    private static final String FLUID="net.danygames2014.nyalib.fluid.Fluid",FR="net.danygames2014.nyalib.fluid.FluidRegistry";
    private LegacyStationBuildcraftRefinery(){}
    public record Fluid(String sourceId,Block<?> still,Block<?> flowing,int milliBuckets){}
    public record Row(String sourceId,List<Fluid> inputs,Fluid output,int energyPerCycle,long cadenceTicks){public String path(){return LegacyStationBuildcraftRecipeAccess.path(sourceId);}}
    public record Snapshot(ItemStack workstation,List<Row> rows,int sourceRows,List<String> rejected){}
    public static Snapshot snapshot(){
        LegacyModContainer owner=owner(REG);if(owner==null||!LegacyNyaFluidLifecycle.verified(owner.classLoader))return null;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(owner.classLoader);BridgeRuntime.pushOwner(owner);
        try{
            var ids=idType(owner);var reg=type(owner,REG);var type=type(owner,RECIPE);
            Class<?> fluidType=Class.forName(FLUID,false,owner.classLoader),fluidRegistry=Class.forName(FR,false,owner.classLoader);
            if(fluidType.getClassLoader()!=owner.classLoader||fluidRegistry.getClassLoader()!=owner.classLoader)throw new IllegalStateException("Foreign source fluid registry");
            Object raw=fluidRegistry.getMethod("getRegistry").invoke(null);if(!(raw instanceof Map<?,?> fluids)||fluids.size()>128)throw new IllegalStateException("Invalid actual NyaLib fluid registry");
            var recipes=entries(ids,reg.getMethod("getRegistry").invoke(null),64);List<Row> rows=new ArrayList<>();List<String> rejected=new ArrayList<>();
            for(var entry:recipes.entrySet())try{
                Object original=entry.getValue();if(original.getClass()!=type)throw new IllegalStateException("Unreviewed source Refinery recipe type");
                Object[] sourceInputs=(Object[])type.getField("inputFluids").get(original);int[] amounts=(int[])type.getField("inputAmounts").get(original);
                if(sourceInputs.length!=2||amounts.length!=2)throw new IllegalStateException("Original Refinery consumes two indexed fluid slots");
                List<Fluid> inputs=new ArrayList<>();for(int i=0;i<2;i++){
                    if(sourceInputs[i]==null){if(amounts[i]!=0)throw new IllegalStateException("Nonzero null source fluid slot");continue;}
                    inputs.add(fluid(owner,ids,fluidType,fluids,sourceInputs[i],amounts[i]));
                }
                if(inputs.isEmpty())throw new IllegalStateException("No original input fluid");
                var output=fluid(owner,ids,fluidType,fluids,type.getField("outputFluid").get(original),type.getField("outputAmount").getInt(original));
                int energy=type.getField("energyCost").getInt(original);long delay=type.getField("craftingTime").getLong(original);
                if(energy<=0||delay<=0)throw new IllegalStateException("Invalid actual source Refinery energy/cadence");
                rows.add(new Row(entry.getKey(),List.copyOf(inputs),output,energy,delay));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError err){rejected.add(entry.getKey()+": "+err);}
            return new Snapshot(station(owner,"refinery","refinery"),List.copyOf(rows),recipes.size(),List.copyOf(rejected));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError err){Logger.warn("[machine-recipes] Station BuildCraft Refinery unavailable: "+err);return null;}
        finally{BridgeRuntime.popOwner();Thread.currentThread().setContextClassLoader(previous);}
    }
    private static Fluid fluid(LegacyModContainer owner,Class<?> idType,Class<?> fluidType,Map<?,?> registry,Object fluid,int amount)throws ReflectiveOperationException{
        if(amount<=0||!fluidType.isInstance(fluid)||fluid.getClass().getClassLoader()!=owner.classLoader)throw new IllegalStateException("Invalid original source fluid amount/owner");
        Object raw=fluidType.getMethod("getIdentifier").invoke(fluid);String id=id(idType,raw);
        if(registry.get(raw)!=fluid)throw new IllegalStateException("Original source fluid not registered");
        Object s=fluidType.getMethod("getStillBlock").invoke(fluid),f=fluidType.getMethod("getFlowingBlock").invoke(fluid);
        if(!(s instanceof net.minecraft.src.Block still)||!(f instanceof net.minecraft.src.Block flowing)||still.handle()==null||flowing.handle()==null)throw new IllegalStateException("Source fluid has no physical native pair");
        var pair=LegacyNyaFluidPairs.at(still.handle());
        if(pair==null||!pair.ready()||pair.source!=fluid||pair.stillShim!=still||pair.flowShim!=flowing||pair.still!=still.handle()||pair.flowing!=flowing.handle()||!pair.id.equals(id)||LegacyNyaFluidPairs.at(flowing.handle())!=pair)throw new IllegalStateException("Source fluid native pair is not genuine/ready");
        if(pair.still.asItem()==null)throw new IllegalStateException("Actual bEMI BTA native fluid icon cannot render this block");
        return new Fluid(id,pair.still,pair.flowing,amount);
    }
}
