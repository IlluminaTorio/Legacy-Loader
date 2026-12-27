package com.legacybridge.client;

import com.legacybridge.*;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.menu.MenuInventoryCreative;
import java.util.*;
import static com.legacybridge.client.LegacyMachineRecipes.*;




final class LegacyMangoAdvancedRecipes {
    private LegacyMangoAdvancedRecipes() {}
    static List<AdvancedMachine> read() {
        var base=BridgeRuntime.ownerOfClass("mod_IC2");
        var addon=BridgeRuntime.ownerOfClass("mod_AdvancedMachines");
        if(base==null||addon==null||!base.active()||!addon.active()||!"ic2".equals(base.id)||!"advancedmachines".equals(addon.id))return List.of();
        BridgeRuntime.pushOwner(base);
        try{
            if(!LegacyMangoAdvancedCompat.exactArchives(base.jar,addon.jar))return List.of();
            var mod=Class.forName("mod_AdvancedMachines",false,addon.classLoader);
            var block=(net.minecraft.src.Block)mod.getField("blockAdvMachine").get(null);
            List<AdvancedMachine> all=new ArrayList<>();
            for(int i=0;i<3;i++){
                boolean rotary=i==0;
                String source=new String[]{"Macerator","Compressor","Extractor"}[i];
                String category=new String[]{"rotary_macerator","singularity_compressor","centrifuge_extractor"}[i];
                var type=Class.forName("ic2.TileEntity"+source,false,base.classLoader);
                if(!(type.getField("recipes").get(null) instanceof Map<?,?> map))continue;
                ItemStack station=new net.minecraft.src.ItemStack(block,1,i).toCore();
                if(station==null||station.getMetadata()!=i||!addon.id.equals(LegacyContentRegistry.ownerOfItem(station.getItem())))continue;



                List<Recipe> rows=new ArrayList<>();
                for(var entry:map.keySet().stream().filter(Integer.class::isInstance).map(Integer.class::cast).sorted().toList()){
                    if(!(map.get(entry) instanceof net.minecraft.src.ItemStack output))continue;
                    ItemStack in=rotary?LegacyRecipeInputs.maceratorOreInput(entry):i==2?LegacyMangoAdvancedCompat.extractorInput(entry):null;
                    if(in==null)in=new net.minecraft.src.ItemStack(entry,1,0).toCore();
                    ItemStack out=output.toCore();
                    if(in==null||out==null||out.stackSize<1)continue;
                    var primary=net.minecraft.src.ItemStack.of(in.copy());
                    if(!accepted(primary,entry,rotary,i==2)||LegacyRecipeInputs.hasContainerItem(primary))continue;
                    List<ItemStack> alternatives=new ArrayList<>();alternatives.add(in.copy());
                    for(ItemStack candidate:MenuInventoryCreative.creativeContents){
                        if(candidate==null||candidate.getItem()==null||candidate.stackSize<1)continue;



                        int family=LegacyVanillaVariants.itemFamily(in.getItem());
                        if(candidate.getItem()!=in.getItem()&&stockOre(candidate)!=entry&&LegacyRecipeInputs.stockRawOreId(candidate.getItem())!=entry
                            &&(family<0||LegacyVanillaVariants.itemFamily(candidate.getItem())!=family))continue;
                        ItemStack copy=candidate.copy();copy.stackSize=1;
                        if(alternatives.stream().anyMatch(a->matches(a,copy)))continue;
                        var shim=net.minecraft.src.ItemStack.of(copy);
                        if(shim==null||!matches(copy,shim.toCore())||!accepted(shim,entry,rotary,i==2)||LegacyRecipeInputs.hasContainerItem(shim))continue;
                        alternatives.add(copy);
                    }
                    rows.add(new Recipe(List.copyOf(alternatives),out.copy(),List.of()));
                }
                if(!rows.isEmpty())all.add(new AdvancedMachine(category,station, i==1?"pressure":"speed",i==1?20:13,List.copyOf(rows)));
                Logger.info("[machine-recipes] Mango Advanced "+category+" source rows "+rows.size()+"/"+map.size());
            }
            return List.copyOf(all);
        }catch(Exception|LinkageError bad){Logger.warn("[machine-recipes] Mango Advanced Machines unavailable: "+bad);return List.of();}
        finally{BridgeRuntime.popOwner();}
    }
    private static boolean accepted(net.minecraft.src.ItemStack stack,int raw,boolean rotary,boolean extractor){
        return stack!=null&&(rotary?LegacyRecipeInputs.lookupMaceratorId(stack):extractor?LegacyMangoAdvancedCompat.lookupExtractorId(stack):LegacyRecipeInputs.lookupId(stack))==raw;
    }
    private static int stockOre(ItemStack stack){
        return stack.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> block ? VanillaBlocks.stockOreId(block.getBlock()) : -1;
    }
}
