package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.item.tool.ItemToolPickaxe;
import net.minecraft.src.Material;

                                                                              
                                                                                
                                                                                    
public final class LegacyToolTags {
    private LegacyToolTags(){}
    public static void apply(Object shim,Block<?> handle){
        if(!(shim instanceof net.minecraft.src.Block b)||b.vanillaStatic||handle==null)return;
        var m=b.blockMaterial;
        if(m==Material.rock||m==Material.iron)handle.withTags(BlockTags.MINEABLE_BY_PICKAXE);
        else if(m==Material.wood)handle.withTags(BlockTags.MINEABLE_BY_AXE);
        else if(m==Material.grass||m==Material.ground||m==Material.sand||m==Material.snowLayer||m==Material.builtSnow||m==Material.clay)
            handle.withTags(BlockTags.MINEABLE_BY_SHOVEL);
    }
    public static void forgeHarvestLevel(net.minecraft.src.Block b,String tool,int level){
        if(b==null||b.vanillaStatic||tool==null||level<0)return;
        var h=b.handle();if(h==null)return;
        switch(tool){
            case "pickaxe" -> {h.withTags(BlockTags.MINEABLE_BY_PICKAXE);ItemToolPickaxe.miningLevels.put(h,level);}
            case "axe" -> h.withTags(BlockTags.MINEABLE_BY_AXE);
            case "shovel" -> h.withTags(BlockTags.MINEABLE_BY_SHOVEL);
        }
    }
}
