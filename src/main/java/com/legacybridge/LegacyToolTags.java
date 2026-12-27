package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.item.tool.ItemToolPickaxe;
import net.minecraft.src.Material;




public final class LegacyToolTags {
    private LegacyToolTags(){}
    private static final java.util.Map<Block<?>,java.util.Map<Integer,Integer>> META_PICKAXE=new java.util.IdentityHashMap<>();
    public record HarvestContext(Block<?> block,int data){}
    private static final ThreadLocal<HarvestContext> HARVEST=new ThreadLocal<>();
    public static HarvestContext beginHarvest(Block<?> block,int data){var old=HARVEST.get();HARVEST.set(new HarvestContext(block,data));return old;}
    public static void endHarvest(HarvestContext old){if(old==null)HARVEST.remove();else HARVEST.set(old);}
    public static synchronized void forgeHarvestLevel(net.minecraft.src.Block b,int meta,String tool,int level){
        if(b==null||b.vanillaStatic||meta<0||meta>15||level<0||tool==null)return;
        var h=b.handle();if(h==null)return;
        if(!tool.equals("pickaxe")){forgeHarvestLevel(b,tool,level);return;}
        h.withTags(BlockTags.MINEABLE_BY_PICKAXE);
        var levels=META_PICKAXE.computeIfAbsent(h,k->new java.util.HashMap<>());levels.put(meta,level);


        ItemToolPickaxe.miningLevels.put(h,java.util.Collections.min(levels.values()));
    }
    public static synchronized Integer metadataLevel(Block<?> block,int data){var m=META_PICKAXE.get(block);return m==null?null:m.get(data&15);}
    public static Boolean harvestDeclared(ItemToolPickaxe tool,Block<?> b){
        var c=HARVEST.get();if(c==null||c.block()!=b)return null;
        Integer required=metadataLevel(b,c.data());
        return required==null?null:tool.getMaterial().getMiningLevel()>=required;
    }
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
