package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.block.ItemBlock;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;
import java.lang.reflect.*;
import java.util.*;
import static com.legacybridge.client.LegacyMachineRecipes.*;





final class LegacyFutureMachineRecipes {
    private static final String B181="db20d2e12f6bac3e323bffe3c9c345a75b79dd3e516fb9bf6dd21888a3e00349";
    private static final String R125="5346a2189af3c4c1c21fd1cb201db84e2a8661a7dd7c0c24a92a51d156a98f95";
    private LegacyFutureMachineRecipes(){}
    private record Authored(net.minecraft.src.ItemStack input,net.minecraft.src.ItemStack output){}
    static void append(List<Source> all,LegacyModContainer owner){
        if(!owner.active()||owner.future==null||!"ic2".equals(owner.id))return;
        String hash=owner.future.originalSha();


        if(!B181.equals(hash)&&!R125.equals(hash))return;
        BridgeRuntime.pushOwner(owner);
        try{
            List<ItemStack> catalogue=MenuInventoryCreative.creativeContents.stream().filter(LegacyFutureMachineRecipes::physical).toList();
            for(String machine:List.of("Macerator","Extractor","Compressor")){
                try{Source source=read(owner,machine,catalogue);if(source!=null)all.add(source);}
                catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[machine-recipes] future "+machine+" unavailable: "+failure);}
            }
        }finally{BridgeRuntime.popOwner();}
    }
    private static Source read(LegacyModContainer owner,String machine,List<ItemStack> catalogue)throws ReflectiveOperationException{
        Class<?> type=Class.forName("ic2.common.TileEntity"+machine,true,owner.classLoader);
        if(type.getClassLoader()!=owner.classLoader)return null;
        Object table=type.getField("recipes").get(null);List<Authored> authored=new ArrayList<>();
        boolean consumes;
        if(table instanceof List<?> list){
            consumes=true;
            for(Object entry:list)if(entry instanceof Map.Entry<?,?> e&&e.getKey() instanceof net.minecraft.src.ItemStack key&&e.getValue() instanceof net.minecraft.src.ItemStack result)authored.add(new Authored(key.copy(),result.copy()));
        }else if(table instanceof Map<?,?> map){
            consumes=false;
            Class<?> keyType=Class.forName("ic2.common.RecipeInput",false,owner.classLoader);
            Field id=keyType.getDeclaredField("itemId"),damage=keyType.getDeclaredField("itemDamage");id.setAccessible(true);damage.setAccessible(true);
            for(var e:map.entrySet())if(e.getKey()!=null&&e.getKey().getClass()==keyType&&e.getValue() instanceof net.minecraft.src.ItemStack result){
                int raw=id.getInt(e.getKey()),meta=damage.getInt(e.getKey());if(raw>=0&&meta>=0)authored.add(new Authored(new net.minecraft.src.ItemStack(raw,1,meta),result.copy()));
            }
            authored.sort(Comparator.comparingInt((Authored a)->a.input.itemID).thenComparingInt(a->a.input.getItemDamage()));
        }else return null;
        if(authored.isEmpty()||authored.size()>32768)return null;
        ItemStack station=station(owner,machine);
        if(!physical(station)||!owner.id.equals(station.getItem().namespaceID.namespace()))return null;
        var ctor=type.getDeclaredConstructor();ctor.setAccessible(true);Object sample=ctor.newInstance();
        Method result=consumes?type.getMethod("getResultFor",net.minecraft.src.ItemStack.class,boolean.class):type.getMethod("getResultFor",net.minecraft.src.ItemStack.class);
        int ticks=type.getField("operationLength").getInt(sample);
        if(ticks<=0)return null;
        List<Recipe> rows=new ArrayList<>();Set<String> keys=new HashSet<>();
        for(Authored a:authored){
            int count=a.input.stackSize;
            ItemStack base=a.input.toCore(),expected=a.output.toCore();
            if(!physical(base)||!physical(expected)||count<=0||count>base.getMaxStackSize())continue;
            List<ItemStack> choices=new ArrayList<>();
            add(choices,base,count);
            int ore=ore(base),family=LegacyVanillaVariants.itemFamily(base.getItem());
            for(ItemStack item:catalogue){



                if(item.getItem()!=base.getItem()&&(ore<0||ore(item)!=ore)&&(family<0||LegacyVanillaVariants.itemFamily(item.getItem())!=family))continue;
                add(choices,item,count);
            }
            List<ItemStack> accepted=new ArrayList<>();
            for(ItemStack candidate:choices){
                var source=net.minecraft.src.ItemStack.of(candidate.copy());
                if(source==null||source.toCore()==null||!same(candidate,source.toCore()))continue;
                try{
                    Object queried=consumes?result.invoke(sample,source,false):result.invoke(sample,source);
                    if(!(queried instanceof net.minecraft.src.ItemStack output)||!same(expected,output.toCore()))continue;
                    if(source.stackSize!=count)continue;
                    if(consumes){
                        Object applied=result.invoke(sample,source,true);
                        if(!(applied instanceof net.minecraft.src.ItemStack physical)||!same(expected,physical.toCore())||source.stackSize!=0)continue;
                    }
                    accepted.add(candidate);
                }catch(ReflectiveOperationException|RuntimeException|LinkageError rejected){ }
            }
            if(accepted.isEmpty())continue;
            var row=new Recipe(List.copyOf(accepted),expected.copy(),List.of());
            if(keys.add(row.key()))rows.add(row);
        }
        if(rows.isEmpty())return null;
        return new Source(owner.id,machine.toLowerCase(Locale.ROOT),machine,station,ticks,List.copyOf(rows));
    }
    private static ItemStack station(LegacyModContainer owner,String machine)throws ReflectiveOperationException{
        if(owner.future.generation()==com.legacybridge.experimental.FutureLegacyNormalization.Generation.R125){
            var items=Class.forName("ic2.common.Ic2Items",true,owner.classLoader);
            Object p=items.getField(machine.toLowerCase(Locale.ROOT)).get(null);
            return p instanceof net.minecraft.src.ItemStack s?s.copy().toCore():null;
        }
        var mod=Class.forName("mod_IC2",true,owner.classLoader);
        Object p=mod.getField("blockMachine").get(null);
        int meta=switch(machine){case "Macerator"->3;case "Extractor"->4;case "Compressor"->5;default->-1;};
        return p instanceof net.minecraft.src.Block b&&meta>=0?new net.minecraft.src.ItemStack(b,1,meta).toCore():null;
    }
    private static int ore(ItemStack s){
        int raw=LegacyRecipeInputs.stockRawOreId(s.getItem());if(raw>0)return raw;
        if(s.getItem() instanceof ItemBlock<?> b)return VanillaBlocks.stockOreId(b.getBlock());
        return -1;
    }
    private static void add(List<ItemStack> rows,ItemStack from,int count){
        if(!physical(from)||count>from.getMaxStackSize())return;
        var stack=from.copy();stack.stackSize=count;
        if(rows.stream().noneMatch(r->same(r,stack)))rows.add(stack);
    }
    private static boolean physical(ItemStack s){return s!=null&&s.getItem()!=null&&s.stackSize>0&&s.getMetadata()>=0&&Item.getItem(s.getItem().id)==s.getItem()&&!LegacyCreativeVisibility.hidden(s.getItem());}
    private static boolean same(ItemStack a,ItemStack b){return physical(a)&&physical(b)&&a.stackSize==b.stackSize&&LegacyMachineRecipes.matches(a,b);}
}
