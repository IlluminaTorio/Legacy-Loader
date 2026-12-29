package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import com.legacybridge.VanillaBlocks;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import java.util.*;
import static com.legacybridge.bridge.LegacyStationBuildcraftRecipeAccess.*;



public final class LegacyStationBuildcraftEngineFluids {
    private static final String FR=ROOT+"api.energy.EngineFuelRegistry",CR=ROOT+"api.energy.EngineCoolantRegistry";
    private static final String FT=ROOT+"api.energy.EngineFuel",CT=ROOT+"api.energy.EngineCoolant";
    private static final String FLUID="net.danygames2014.nyalib.fluid.Fluid",FLUIDS="net.danygames2014.nyalib.fluid.Fluids",REG="net.danygames2014.nyalib.fluid.FluidRegistry";
    private LegacyStationBuildcraftEngineFluids(){}
    public record Fluid(String sourceId,Block<?> still,Block<?> flowing){}
    public record Fuel(Fluid fluid,float powerPerCycle,int registeredBurnTime){public int ticksPerMb(){return registeredBurnTime/1000;}}
    public record Coolant(Fluid fluid,float degreesPerMbAtZeroHeat){}
    public record Snapshot(ItemStack workstation,List<Fuel> fuels,List<Coolant> coolants,int sourceFuelCount,int sourceCoolantCount,List<String> rejected){}
    public static Snapshot snapshot(){
        LegacyModContainer owner=owner(FR);if(owner==null||!LegacyNyaFluidLifecycle.verified(owner.classLoader))return null;
        ClassLoader prior=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(owner.classLoader);BridgeRuntime.pushOwner(owner);
        try{
            var ids=idType(owner);var fuelReg=type(owner,FR);var coolantReg=type(owner,CR);var fuelType=type(owner,FT);var coolantType=type(owner,CT);
            Class<?> fluidType=Class.forName(FLUID,false,owner.classLoader),fluidRegistry=Class.forName(REG,false,owner.classLoader),stockFluids=Class.forName(FLUIDS,false,owner.classLoader);
            if(fluidType.getClassLoader()!=owner.classLoader||fluidRegistry.getClassLoader()!=owner.classLoader||stockFluids.getClassLoader()!=owner.classLoader)throw new IllegalStateException("Foreign Nya source combustion fluid registry");
            Map<?,?> registered=map(fluidRegistry.getMethod("getRegistry").invoke(null),128),fuels=map(fuelReg.getMethod("getRegistry").invoke(null),64),coolants=map(coolantReg.getMethod("getRegistry").invoke(null),64);
            Object sourceWater=stockFluids.getField("WATER").get(null);
            List<Fuel> outputFuels=new ArrayList<>();List<Coolant> outputCoolants=new ArrayList<>();List<String> rejected=new ArrayList<>();Set<String> seenFuel=new HashSet<>(),seenCoolant=new HashSet<>();
            for(var e:fuels.entrySet())try{
                Object f=e.getKey(),value=e.getValue();
                if(value==null||value.getClass()!=fuelType||fuelType.getField("fluid").get(value)!=f||fuelReg.getMethod("get",fluidType).invoke(null,f)!=value)throw new IllegalStateException("Foreign or inconsistent source fuel");
                Fluid fluid=fluid(owner,ids,fluidType,registered,sourceWater,f);
                if(!Set.of("buildcraft:oil","buildcraft:fuel").contains(fluid.sourceId())||!seenFuel.add(fluid.sourceId()))throw new IllegalStateException("Unknown/duplicate source fuel "+fluid.sourceId());
                float power=fuelType.getField("powerPerCycle").getFloat(value);int burn=fuelType.getField("burnTime").getInt(value);
                if(!Float.isFinite(power)||power<0||burn<0)throw new IllegalStateException("Invalid actual source fuel data");
                outputFuels.add(new Fuel(fluid,power,burn));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){rejected.add("fuel: "+failure);}
            for(var e:coolants.entrySet())try{
                Object f=e.getKey(),value=e.getValue();
                if(value==null||value.getClass()!=coolantType||coolantType.getField("fluid").get(value)!=f||coolantReg.getMethod("get",fluidType).invoke(null,f)!=value)throw new IllegalStateException("Foreign/inconsistent source coolant");
                Fluid fluid=fluid(owner,ids,fluidType,registered,sourceWater,f);
                if(!"minecraft:water".equals(fluid.sourceId())||!seenCoolant.add(fluid.sourceId()))throw new IllegalStateException("Unknown/duplicate source coolant");


                float cooling=((Number)coolantType.getMethod("getDegreesCooledPerMb",float.class).invoke(value,0F)).floatValue();
                if(!Float.isFinite(cooling)||cooling<0)throw new IllegalStateException("Invalid actual source coolant");
                outputCoolants.add(new Coolant(fluid,cooling));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){rejected.add("coolant: "+failure);}
            outputFuels.sort(Comparator.comparing(x->x.fluid().sourceId()));
            outputCoolants.sort(Comparator.comparing(x->x.fluid().sourceId()));
            return new Snapshot(station(owner,"combustionEngine","combustion_engine"),List.copyOf(outputFuels),List.copyOf(outputCoolants),fuels.size(),coolants.size(),List.copyOf(rejected));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[machine-recipes] Station BuildCraft engine fluid information unavailable: "+failure);return null;}
        finally{BridgeRuntime.popOwner();Thread.currentThread().setContextClassLoader(prior);}
    }
    private static Map<?,?> map(Object value,int max){
        if(!(value instanceof Map<?,?> m)||m.size()>max)throw new IllegalStateException("Invalid original source registry");return m;
    }
    private static Fluid fluid(LegacyModContainer owner,Class<?> ids,Class<?> type,Map<?,?> registered,Object sourceWater,Object fluid)throws ReflectiveOperationException{
        if(!type.isInstance(fluid)||fluid.getClass().getClassLoader()!=owner.classLoader)throw new IllegalStateException("Foreign original fluid");
        Object key=type.getMethod("getIdentifier").invoke(fluid);if(!ids.isInstance(key)||registered.get(key)!=fluid)throw new IllegalStateException("Original source fluid not registered");
        String id=key.toString();
        Object s=type.getMethod("getStillBlock").invoke(fluid),f=type.getMethod("getFlowingBlock").invoke(fluid);
        if(!(s instanceof net.minecraft.src.Block still)||!(f instanceof net.minecraft.src.Block flowing))throw new IllegalStateException("Original source physical fluid missing");
        if("minecraft:water".equals(id)){
            if(fluid!=sourceWater||!still.vanillaStatic||!flowing.vanillaStatic||still.legacyId!=9||flowing.legacyId!=8||VanillaBlocks.byLegacyId(9)!=Blocks.FLUID_WATER_STILL||VanillaBlocks.byLegacyId(8)!=Blocks.FLUID_WATER_FLOWING)throw new IllegalStateException("Original source water has no exact stock BTA identity");
            return new Fluid(id,Blocks.FLUID_WATER_STILL,Blocks.FLUID_WATER_FLOWING);
        }
        id(ids,key);
        var pair=LegacyNyaFluidPairs.at(still.handle());
        if(pair==null||!pair.ready()||pair.source!=fluid||pair.stillShim!=still||pair.flowShim!=flowing||pair.still!=still.handle()||pair.flowing!=flowing.handle()||!pair.id.equals(id)||LegacyNyaFluidPairs.at(flowing.handle())!=pair||pair.still.asItem()==null)throw new IllegalStateException("Source custom native fluid pair not exact or renderable");
        return new Fluid(id,pair.still,pair.flowing);
    }
}
