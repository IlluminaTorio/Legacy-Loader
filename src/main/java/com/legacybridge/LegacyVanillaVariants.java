package com.legacybridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.BlockLogicSlab;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;








public final class LegacyVanillaVariants {
    private LegacyVanillaVariants() {}
    public static int family(Block<?> b) {
        if (b == null) return -1;
        if (slabMaterial(b) >= 0) return 44;
        if (b == Blocks.LOG_OAK || b == Blocks.LOG_PINE || b == Blocks.LOG_BIRCH) return 17;
        if (b == Blocks.LEAVES_OAK || b == Blocks.LEAVES_PINE || b == Blocks.LEAVES_BIRCH) return 18;
        if (b == Blocks.SAPLING_OAK || b == Blocks.SAPLING_PINE || b == Blocks.SAPLING_BIRCH) return 6;
        return -1;
    }
    private static int slabMaterial(Block<?> b) {
        if(b==null)return -1;
        if(b==Blocks.SLAB_STONE_POLISHED)return 0;
        if(b==Blocks.SLAB_SANDSTONE)return 1;
        if(b==Blocks.SLAB_PLANKS_OAK)return 2;
        if(b==Blocks.SLAB_COBBLE_STONE)return 3;
        return -1;
    }
    private static Block<?> slab(int material) {
        return switch(material) {
            case 0 -> Blocks.SLAB_STONE_POLISHED;
            case 1 -> Blocks.SLAB_SANDSTONE;
            case 2 -> Blocks.SLAB_PLANKS_OAK;
            case 3 -> Blocks.SLAB_COBBLE_STONE;
            default -> null;
        };
    }


    public static int worldFamily(WorldSource source,TilePos p,Block<?> b) {
        int f=family(b);
        return f==44&&(source.getBlockData(p)&BlockLogicSlab.MASK_STATE)==BlockLogicSlab.STATE_DOUBLE?43:f;
    }
    private static int species(Block<?> b) {
        if (b == Blocks.LOG_PINE || b == Blocks.LEAVES_PINE || b == Blocks.SAPLING_PINE) return 1;
        if (b == Blocks.LOG_BIRCH || b == Blocks.LEAVES_BIRCH || b == Blocks.SAPLING_BIRCH) return 2;
        return 0;
    }


    private static int doorFamily(Block<?> b) {
        if(b==Blocks.DOOR_PLANKS_OAK_BOTTOM||b==Blocks.DOOR_PLANKS_OAK_TOP)return 64;
        if(b==Blocks.DOOR_IRON_BOTTOM||b==Blocks.DOOR_IRON_TOP)return 71;
        return -1;
    }
    private static boolean doorTop(Block<?> b){return b==Blocks.DOOR_PLANKS_OAK_TOP||b==Blocks.DOOR_IRON_TOP;}
    private static boolean oldMalformedUpper(WorldSource source,TilePos p,Block<?> b,int data){
        if(doorFamily(b)<0||doorTop(b)||(data&8)==0||p.y<=0)return false;
        TilePos below=new TilePos(p.x,p.y-1,p.z);
        return source.getBlockType(below)==b&&(source.getBlockData(below)&3)==(data&3);
    }
    public static int itemFamily(net.minecraft.core.item.Item item) {
        return item instanceof net.minecraft.core.item.block.ItemBlock<?> block ? family(block.getBlock()) : -1;
    }
    public static int itemMetadata(net.minecraft.core.item.Item item, int data) {
        if(!(item instanceof net.minecraft.core.item.block.ItemBlock<?> block))return data;
        Block<?> b=block.getBlock();
        int slab=slabMaterial(b);
        if(slab>=0)return slab;
        return family(b)>0?species(b):data;
    }
    public static Block<?> itemTarget(int id,int meta) {
        if(id==44)return slab(meta);
        return (id==6||id==17||id==18)&&meta>=0&&meta<=2?target(id,meta):null;
    }
    public static int worldMetadata(WorldSource source,TilePos p){
        return worldMetadata(source,p,false);
    }
    public static int worldMetadata(WorldSource source,TilePos p,boolean later){
        Block<?> b=source.getBlockType(p);int data=source.getBlockData(p);
        if(later && b==Blocks.BRICK_STONE_POLISHED_MOSSY)return 1;
        if(later && b==Blocks.BRICK_STONE_POLISHED)return 0;
        Integer removed=LegacyRemovalMetadata.read(source,p,b,data);if(removed!=null)return removed;
        if(oldMalformedUpper(source,p,b,data))return (data&7)|8;
        return worldMetadata(b,data);
    }
    public static int worldMetadata(Block<?> b, int data) {
        data=com.legacybridge.bridge.LegacyStationState.legacyData(b,data);
        if(doorFamily(b)>0)return (data&7)|(doorTop(b)?8:0);
        int slab=slabMaterial(b);
        if(slab>=0)return slab;
        return switch (family(b)) {
            case 17 -> species(b);
            case 18 -> species(b) | ((data & 1) << 2) | (data & 8);
            case 6 -> species(b) | (data & 8);
            default -> LegacyOreHostCompat.legacyData(b,data);
        };
    }

    public static Block<?> target(int id, int meta) {
        if(id==43||id==44)return slab(meta);
        if(meta>=0&&meta<=15){
            if(id==64)return (meta&8)!=0?Blocks.DOOR_PLANKS_OAK_TOP:Blocks.DOOR_PLANKS_OAK_BOTTOM;
            if(id==71)return (meta&8)!=0?Blocks.DOOR_IRON_TOP:Blocks.DOOR_IRON_BOTTOM;
        }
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
            case 43 -> BlockLogicSlab.STATE_DOUBLE;
            case 44 -> BlockLogicSlab.STATE_LOWER;
            case 64,71 -> (betaData&7)|(previous&8);
            case 17 -> previous;
            case 18 -> (previous & ~9) | ((betaData & 4) >> 2) | (betaData & 8);
            case 6 -> (previous & ~8) | (betaData & 8);
            default -> betaData;
        };
    }
    public static boolean setMetadata(World w, TilePos p, int beta, boolean notify) {
        return setMetadata(w,p,beta,notify,false);
    }
    public static boolean setMetadata(World w, TilePos p, int beta, boolean notify,boolean later) {
        Block<?> old = w.getBlockType(p);
        if(later && (old==Blocks.BRICK_STONE_POLISHED||old==Blocks.BRICK_STONE_POLISHED_MOSSY)){
            if(beta<0 || beta>1)return false;
            Block<?> variant=FutureContent.nativeBlock(98,beta);
            if(variant==old)return false;
            return notify?w.setBlockTypeDataNotify(p,variant,0):w.setBlockTypeData(p,variant,0);
        }
        int oldData=w.getBlockData(p);
        if(beta==0&&LegacyOreHostCompat.marked(old,oldData)){
            if(notify){w.setBlockDataNotify(p,oldData);return true;}
            return w.setBlockData(p,oldData);
        }



        if(doorFamily(old)>0){
            if(beta<0||beta>15)return false;
            int data=(beta&7)|(oldData&8);
            if(notify){w.setBlockDataNotify(p,data);return true;}
            return w.setBlockData(p,data);
        }
        if(slabMaterial(old)>=0){
            Block<?> replacement=slab(beta);
            if(replacement==null)return false;
            if(old==replacement){
                if(notify){w.setBlockDataNotify(p,oldData);return true;}
                return w.setBlockData(p,oldData);
            }
            return notify?w.setBlockTypeDataNotify(p,replacement,oldData):w.setBlockTypeData(p,replacement,oldData);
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
