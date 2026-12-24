package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

   
                                                                               
                                                                           
                                                                            
   
public final class LegacyVanillaVariants {
    private LegacyVanillaVariants() {}
    public static int family(Block<?> b) {
        if (b == null) return -1;
        if (b == Blocks.LOG_OAK || b == Blocks.LOG_PINE || b == Blocks.LOG_BIRCH) return 17;
        if (b == Blocks.LEAVES_OAK || b == Blocks.LEAVES_PINE || b == Blocks.LEAVES_BIRCH) return 18;
        if (b == Blocks.SAPLING_OAK || b == Blocks.SAPLING_PINE || b == Blocks.SAPLING_BIRCH) return 6;
        return -1;
    }
    private static int species(Block<?> b) {
        if (b == Blocks.LOG_PINE || b == Blocks.LEAVES_PINE || b == Blocks.SAPLING_PINE) return 1;
        if (b == Blocks.LOG_BIRCH || b == Blocks.LEAVES_BIRCH || b == Blocks.SAPLING_BIRCH) return 2;
        return 0;
    }
    public static int itemFamily(net.minecraft.core.item.Item item) {
        return item instanceof net.minecraft.core.item.block.ItemBlock<?> block ? family(block.getBlock()) : -1;
    }
    public static int itemMetadata(net.minecraft.core.item.Item item, int data) {
        return item instanceof net.minecraft.core.item.block.ItemBlock<?> block && family(block.getBlock()) > 0
                ? species(block.getBlock()) : data;
    }
    public static Block<?> itemTarget(int id,int meta) {
        return meta >= 0 && meta <= 2 ? target(id, meta) : null;
    }
    public static int worldMetadata(Block<?> b, int data) {
        return switch (family(b)) {
            case 17 -> species(b);
            case 18 -> species(b) | ((data & 1) << 2) | (data & 8);
            case 6 -> species(b) | (data & 8);
            default -> LegacyOreHostCompat.legacyData(b,data);
        };
    }
                                                                              
    public static Block<?> target(int id, int meta) {
        int kind = meta & 3;
        if (kind == 3 || meta < 0 || meta > 15) return null;
        return switch (id) {
            case 17 -> meta > 2 ? null : kind == 1 ? Blocks.LOG_PINE : kind == 2 ? Blocks.LOG_BIRCH : Blocks.LOG_OAK;
            case 18 -> kind == 1 ? Blocks.LEAVES_PINE : kind == 2 ? Blocks.LEAVES_BIRCH : Blocks.LEAVES_OAK;
            case 6 -> (meta & 4) != 0 ? null : kind == 1 ? Blocks.SAPLING_PINE : kind == 2 ? Blocks.SAPLING_BIRCH : Blocks.SAPLING_OAK;
            default -> null;
        };
    }
    public static int nativeData(int family, int betaData, int previous) {
        return switch(family) {
            case 17 -> previous;
            case 18 -> (previous & ~9) | ((betaData & 4) >> 2) | (betaData & 8);
            case 6 -> (previous & ~8) | (betaData & 8);
            default -> betaData;
        };
    }
    public static boolean setMetadata(World w, TilePos p, int beta, boolean notify) {
        Block<?> old = w.getBlockType(p);
        int oldData=w.getBlockData(p);
        if(beta==0&&LegacyOreHostCompat.marked(old,oldData)){
            if(notify){w.setBlockDataNotify(p,oldData);return true;}
            return w.setBlockData(p,oldData);
        }
        int family = family(old);
        Block<?> replacement = target(family, beta);
        if (replacement != null) {
            int data = nativeData(family, beta, w.getBlockData(p));
            if (replacement != old) {
                return notify ? w.setBlockTypeDataNotify(p, replacement, data) : w.setBlockTypeData(p, replacement, data);
            }
            if (notify) { w.setBlockDataNotify(p, data); return true; }
            return w.setBlockData(p, data);
        }
                                                                          
                                                                   
        if (family > 0) return false;
        if (notify) { w.setBlockDataNotify(p, beta); return true; }
        return w.setBlockData(p, beta);
    }
}
