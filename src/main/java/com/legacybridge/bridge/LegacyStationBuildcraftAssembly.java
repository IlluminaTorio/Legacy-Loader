package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.Logger;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.src.Block;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.TreeMap;




public final class LegacyStationBuildcraftAssembly {
    private static final String ROOT="net.danygames2014.buildcraft.";
    private static final String MACHINE=ROOT+"recipe.machine.";
    private static final String ASSEMBLY=MACHINE+"AssemblyTableRecipe";
    private static final String REGISTRY=MACHINE+"AssemblyTableRecipeRegistry";
    private static final String INPUT=MACHINE+"input.RecipeInput";
    private static final String ITEM_INPUT=MACHINE+"input.ItemRecipeInput";
    private static final String TAG_INPUT=MACHINE+"input.TagRecipeInput";
    private static final String OUTPUT=MACHINE+"output.RecipeOutput";
    private static final String OUTPUT_TYPE=MACHINE+"output.RecipeOutputType";
    private static final String IDENTIFIER="net.modificationstation.stationapi.api.util.Identifier";
    private static final String SOURCE_ID="buildcraft:";
    private static final String SOURCE_HASH="cff031cf003e107a16b1f0ed77a6a2fbc9e8cb52cb80806f3c4bc7f122d3901e";
    private static final long SOURCE_BYTES=1250370;
    private static final int MAX_ROWS=4096,MAX_GROUPS=12,MAX_CATALOGUE=65536,MAX_ALTERNATIVES=4096,MAX_COMBINATIONS=8192;

    private LegacyStationBuildcraftAssembly(){}

    public record Row(String sourceId,int laserEnergy,List<List<ItemStack>> inputs,ItemStack output) {
        public String path(){return sourceId.substring(SOURCE_ID.length());}
    }
    public record Snapshot(ItemStack workstation,ItemStack laser,List<Row> rows,int sourceRows,List<String> rejected){}

    private record Access(Class<?> recipe,Class<?> sourceInput,Class<?> itemInput,Class<?> tagInput,
                          Class<?> sourceOutput,Object primary,Method representing,Method amount,
                          Method accepts,Method matches,Method consume,Method outputs,Method maxOutput){}



    public static Snapshot snapshot(List<ItemStack> catalogue){
        LegacyModContainer owner=BridgeRuntime.ownerOfClass(REGISTRY);
        if(owner==null||!owner.active()||!"babric".equals(owner.kind)||!"buildcraft".equals(owner.id)
                ||!(owner.classLoader instanceof LegacyClassLoader)||!verified(owner)
                ||!LegacyStationToolTransform.verifiedDistributionPresent())return null;
        if(catalogue==null||catalogue.size()>MAX_CATALOGUE)throw new IllegalArgumentException("Invalid Assembly Table item catalogue");
        ClassLoader loader=owner.classLoader;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(loader);
        BridgeRuntime.pushOwner(owner);
        try{
            Class<?> source=type(loader,ROOT+"Buildcraft",owner);
            ItemStack station=station(source,"assemblyTable","assembly_table");
            ItemStack laser=station(source,"laser","laser");
            if(station==null||laser==null)throw new IllegalStateException("Original physical Assembly Table/laser unavailable");
            Class<?> reg=type(loader,REGISTRY,owner),machine=type(loader,MACHINE+"MachineRecipe",owner);
            Class<?> recipe=type(loader,ASSEMBLY,owner),input=type(loader,INPUT,owner);
            Class<?> itemInput=type(loader,ITEM_INPUT,owner),tagInput=type(loader,TAG_INPUT,owner);
            Class<?> output=type(loader,OUTPUT,owner),outputType=type(loader,OUTPUT_TYPE,owner);
            Class<?> idType=Class.forName(IDENTIFIER,false,loader);
            if(idType.getClassLoader()!=loader)throw new IllegalStateException("Foreign StationAPI identifier");
            Access a=new Access(recipe,input,itemInput,tagInput,output,outputType.getField("PRIMARY").get(null),
                    input.getMethod("getRepresentingStacks"),input.getMethod("getRequiredAmount"),
                    input.getMethod("matches",net.minecraft.src.ItemStack.class),
                    machine.getMethod("matches",net.minecraft.src.ItemStack[].class),
                    machine.getMethod("consume",net.minecraft.src.ItemStack[].class),
                    machine.getMethod("getOutputs",Random.class),output.getMethod("getMaxOutput"));
            Object raw=reg.getMethod("getRegistry").invoke(null);
            if(!(raw instanceof Map<?,?> live)||live.size()>MAX_ROWS)throw new IllegalStateException("Invalid source Assembly Table registry");
            TreeMap<String,Object> entries=new TreeMap<>();
            for(var entry:live.entrySet()){
                if(!idType.isInstance(entry.getKey())||entry.getValue()==null)continue;
                String id=entry.getKey().toString();
                if(!id.startsWith(SOURCE_ID))continue;
                if(id.length()>192||!id.substring(SOURCE_ID.length()).matches("[a-z0-9_./-]+")
                    ||Arrays.stream(id.substring(SOURCE_ID.length()).split("/",-1)).anyMatch(p->p.isEmpty()||p.equals(".")||p.equals("..")))
                    throw new IllegalStateException("Invalid original Assembly Table recipe ID "+id);
                if(entries.put(id,entry.getValue())!=null)throw new IllegalStateException("Duplicate original Assembly Table ID "+id);
            }
            List<Row> rows=new ArrayList<>();List<String> rejected=new ArrayList<>();
            for(var entry:entries.entrySet())try{
                rows.add(row(a,entry.getKey(),entry.getValue(),catalogue));
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                rejected.add(entry.getKey()+": "+failure);
            }
            return new Snapshot(station,laser,List.copyOf(rows),entries.size(),List.copyOf(rejected));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.warn("[machine-recipes] Station BuildCraft Assembly Table unavailable: "+failure);
            return null;
        }finally{BridgeRuntime.popOwner();Thread.currentThread().setContextClassLoader(previous);}
    }

    private static Row row(Access a,String id,Object value,List<ItemStack> catalogue)throws ReflectiveOperationException{
        if(value.getClass()!=a.recipe())throw new IllegalStateException("Unreviewed source recipe subclass");
        int energy=a.recipe().getField("recipeTime").getInt(value);
        if(energy<=0)throw new IllegalStateException("Invalid source laser energy");
        if(!(a.recipe().getField("inputs").get(value) instanceof List<?> sourceInputs)||sourceInputs.isEmpty()
                ||sourceInputs.size()>MAX_GROUPS)throw new IllegalStateException("Unrepresentable source inputs");
        if(!(a.recipe().getField("outputs").get(value) instanceof List<?> sourceOutputs)||sourceOutputs.size()!=1)
            throw new IllegalStateException("Unrepresentable source output count");
        Object output=sourceOutputs.get(0);
        if(output.getClass()!=a.sourceOutput()||a.sourceOutput().getField("type").get(output)!=a.primary())
            throw new IllegalStateException("Unreviewed stochastic/non-primary source output");
        ItemStack expected=physical(a.maxOutput().invoke(output));
        if(expected==null)throw new IllegalStateException("Missing physical source output");



        for(long seed:new long[]{0L,0x6C6567616379L}){
            Object result=a.outputs().invoke(value,new Random(seed));
            if(!(result instanceof Map<?,?> map)||map.size()!=1||!(map.get(a.primary()) instanceof List<?> list)
                    ||list.size()!=1||!same(expected,physical(list.get(0))))
                throw new IllegalStateException("Actual source output evaluator differs");
        }
        List<List<ItemStack>> groups=new ArrayList<>();
        long combinations=1;
        for(Object sourceInput:sourceInputs){
            List<ItemStack> group=alternatives(a,sourceInput,catalogue);
            combinations*=group.size();
            if(combinations>MAX_COMBINATIONS)throw new IllegalStateException("Unbounded source alternative product");
            groups.add(group);
        }




        verifyCombinations(a,value,groups,new net.minecraft.src.ItemStack[groups.size()],0);
        return new Row(id,energy,List.copyOf(groups),expected.copy());
    }

    private static List<ItemStack> alternatives(Access a,Object input,List<ItemStack> catalogue)throws ReflectiveOperationException{
        if(input==null||(input.getClass()!=a.itemInput()&&input.getClass()!=a.tagInput()))
            throw new IllegalStateException("Unreviewed source input class");
        int count=((Number)a.amount().invoke(input)).intValue();
        if(count<=0||count>32767)throw new IllegalStateException("Invalid source input amount");
        Object shown=a.representing().invoke(input);
        if(!(shown instanceof List<?> representatives)||representatives.size()>MAX_ALTERNATIVES)
            throw new IllegalStateException("Invalid source representatives");
        List<ItemStack> out=new ArrayList<>();
        boolean wildcard=input.getClass()==a.tagInput()||a.itemInput().getField("meta").getInt(input)==-1;
        for(Object r:representatives){
            if(!(r instanceof net.minecraft.src.ItemStack source))throw new IllegalStateException("Foreign source stack");
            var copy=source.copy();
            if(copy==null||copy.stackSize!=count)throw new IllegalStateException("Original source representative count mismatch");
            if(copy.getItemDamage()<0){
                if(!wildcard||copy.getItemDamage()!=-1)throw new IllegalStateException("Invalid source metadata");
                copy.setItemDamage(0);
            }
            ItemStack physical=physical(copy);
            if(physical==null)throw new IllegalStateException("Source representative has no native item");
            if(!add(a,input,out,physical,count))throw new IllegalStateException("Source representative rejected by its actual evaluator");
        }



        if(wildcard)for(ItemStack candidate:catalogue){
            if(!registered(candidate)||candidate.getMetadata()<0)continue;
            ItemStack physical=candidate.copy();physical.stackSize=count;
            add(a,input,out,physical,count);
        }
        if(out.isEmpty()||out.size()>MAX_ALTERNATIVES)throw new IllegalStateException("No evaluated physical source alternatives");
        out.sort(Comparator.comparing((ItemStack s)->s.getItem().namespaceID.toString())
                .thenComparingInt(ItemStack::getMetadata).thenComparing(s->s.getData().toString()));
        return List.copyOf(out);
    }

    private static boolean add(Access a,Object input,List<ItemStack> out,ItemStack stack,int count)throws ReflectiveOperationException{
        if(!registered(stack)||stack.getMetadata()<0||stack.stackSize!=count)return false;
        net.minecraft.src.ItemStack probe=net.minecraft.src.ItemStack.of(stack.copy());
        if(probe==null||probe.stackSize!=count||!Boolean.TRUE.equals(a.accepts().invoke(input,probe)))return false;
        if(!same(stack,physical(probe)))return false;
        if(out.stream().noneMatch(prior->same(prior,stack))){
            if(out.size()>=MAX_ALTERNATIVES)throw new IllegalStateException("Too many evaluated source alternatives");
            out.add(stack.copy());
        }
        return true;
    }

    private static void verifyCombinations(Access a,Object value,List<List<ItemStack>> groups,
                                           net.minecraft.src.ItemStack[] chosen,int index)throws ReflectiveOperationException{
        if(index<groups.size()){
            for(ItemStack option:groups.get(index)){
                chosen[index]=net.minecraft.src.ItemStack.of(option.copy());
                verifyCombinations(a,value,groups,chosen,index+1);
            }
            return;
        }
        var copy=Arrays.stream(chosen).map(net.minecraft.src.ItemStack::copy).toArray(net.minecraft.src.ItemStack[]::new);
        if(!Boolean.TRUE.equals(a.matches().invoke(value,(Object)copy))
                ||!Boolean.TRUE.equals(a.consume().invoke(value,(Object)copy)))
            throw new IllegalStateException("Actual source full-recipe matcher/consume rejected displayed combination");
        for(var remaining:copy)if(remaining!=null&&remaining.stackSize!=0)
            throw new IllegalStateException("Actual source consume differs from displayed amounts");
    }

    private static ItemStack station(Class<?> source,String field,String path)throws ReflectiveOperationException{
        Object value=source.getField(field).get(null);
        if(!(value instanceof Block block)||!Objects.equals(LegacyStationContent.namedIdentifier(block),SOURCE_ID+path))return null;
        ItemStack projected=physical(new net.minecraft.src.ItemStack(block,1,0));
        return projected!=null&&"buildcraft".equals(LegacyContentRegistry.ownerOfItem(projected.getItem()))?projected:null;
    }

    private static Class<?> type(ClassLoader loader,String name,LegacyModContainer owner)throws ClassNotFoundException{
        Class<?> type=Class.forName(name,false,loader);
        if(type.getClassLoader()!=loader||BridgeRuntime.ownerOfClass(name)!=owner)
            throw new IllegalStateException("Foreign source Assembly Table class "+name);
        return type;
    }

    private static ItemStack physical(Object source){
        if(!(source instanceof net.minecraft.src.ItemStack stack)||stack.stackSize<=0)return null;
        ItemStack converted=stack.copy().toCore();
        if(!registered(converted)||converted.getMetadata()<0||converted.stackSize!=stack.stackSize)return null;
        return converted.copy();
    }

    private static boolean registered(ItemStack s){
        return s!=null&&s.getItem()!=null&&s.getItem().namespaceID!=null&&s.stackSize>0
                &&Item.getItem(s.getItem().id)==s.getItem();
    }
    private static boolean same(ItemStack a,ItemStack b){
        return a!=null&&b!=null&&a.getItem()==b.getItem()&&a.getMetadata()==b.getMetadata()
                &&a.stackSize==b.stackSize&&Objects.equals(a.getData(),b.getData());
    }
    private static boolean verified(LegacyModContainer owner){
        if(owner.jar==null||owner.jar.length()!=SOURCE_BYTES)return false;
        try(var in=Files.newInputStream(owner.jar.toPath())){
            var digest=MessageDigest.getInstance("SHA-256");byte[] buffer=new byte[32768];long count=0;
            for(int n;(n=in.read(buffer))!=-1;){count+=n;if(count>SOURCE_BYTES)return false;digest.update(buffer,0,n);}
            return count==SOURCE_BYTES&&SOURCE_HASH.equals(HexFormat.of().formatHex(digest.digest()));
        }catch(java.io.IOException e){return false;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
}
