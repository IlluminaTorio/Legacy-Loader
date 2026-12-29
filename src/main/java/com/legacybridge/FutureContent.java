package com.legacybridge;

import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Material;
import net.minecraft.core.block.Blocks;

import java.util.*;


public final class FutureContent {
    private FutureContent() {}




    private static boolean visible(Object mod,String version) {
        if(mod==null)return false;
        Class<?> type=mod.getClass();
        var owner=type.getClassLoader() instanceof LegacyClassLoader loader ?
            loader.ownerOf(type.getName()):BridgeRuntime.ownerOfClass(type.getName());
        return owner==null || owner.future==null || version.equals(owner.future.generation().sourceVersion);
    }
    public static boolean isModLoaded(String name,String version){
        for(Object m:BridgeRuntime.REGISTERED_MODS){
            if(m==null)continue;
            var type=m.getClass();
            if((type.getName().equals(name)||type.getSimpleName().equals(name)) && visible(m,version))return true;
        }
        return false;
    }
    public static List<Object> loadedMods(String version){
        List<Object> result=new ArrayList<>();
        for(Object m:BridgeRuntime.REGISTERED_MODS)if(visible(m,version))result.add(m);
        return result;
    }

    public static boolean accepts(LegacyModContainer owner,String sourceModId) {
        if (owner==null || owner.future==null || sourceModId==null) return false;
        if (owner.id.equals(sourceModId)) return true;


        for (var dependency:LegacyModManager.loaded()) {
            if (sourceModId.equals(dependency.id) && dependency.active() && dependency.future!=null
                && dependency.future.generation()==owner.future.generation()) return true;
        }
        return false;
    }

    private static final Map<Integer,Block> EXTRA_BLOCKS = new HashMap<>();
    private static final Map<Integer,Item> EXTRA_ITEMS = new HashMap<>();

    public static synchronized Block stockBlock(int id) {
        if (id<=96) return Block.ll$betaStock(id);
        return EXTRA_BLOCKS.computeIfAbsent(id,key->{
            if (key<97 || key>124) return null;
            Block block=new Block(key,key==107?Material.wood:Material.rock,true);
            block.blockName=switch(key){
                case 98 -> "stonebricksmooth";
                case 107 -> "fenceGate";
                case 108 -> "stairsBrick";
                case 109 -> "stairsStoneBrickSmooth";
                case 112 -> "netherBrick";
                case 114 -> "stairsNetherBrick";
                case 123,124 -> "redstoneLight";
                default -> "source.block."+key;
            };
            return block;
        });
    }

    public static net.minecraft.core.block.Block<?> nativeBlock(int id,int data) {
        return switch(id) {
            case 98 -> switch(data) {
                case 0,-1,32767 -> Blocks.BRICK_STONE_POLISHED;
                case 1 -> Blocks.BRICK_STONE_POLISHED_MOSSY;
                default -> null;
            };
            case 107 -> Blocks.FENCE_GATE_PLANKS_OAK;
            case 108 -> Blocks.STAIRS_BRICK_CLAY;
            case 109 -> Blocks.STAIRS_BRICK_STONE_POLISHED;
            case 112 -> Blocks.BRICK_NETHERRACK;
            case 114 -> Blocks.STAIRS_BRICK_NETHERRACK;
            case 123 -> Blocks.LAMP_IDLE;
            case 124 -> Blocks.LAMP_ACTIVE;
            default -> null;
        };
    }

    public static int additionalBlockId(net.minecraft.core.block.Block<?> b) {
        if(b==null)return -1;
        if(b==Blocks.BRICK_STONE_POLISHED || b==Blocks.BRICK_STONE_POLISHED_MOSSY)return 98;
        if(b==Blocks.FENCE_GATE_PLANKS_OAK)return 107;
        if(b==Blocks.STAIRS_BRICK_CLAY)return 108;
        if(b==Blocks.STAIRS_BRICK_STONE_POLISHED)return 109;
        if(b==Blocks.BRICK_NETHERRACK)return 112;
        if(b==Blocks.STAIRS_BRICK_NETHERRACK)return 114;
        if(b==Blocks.LAMP_IDLE)return 123;
        if(b==Blocks.LAMP_ACTIVE)return 124;
        return -1;
    }




    public static Block blockAt(Block[] table,int id,int lastStock) {
        Block old=table[id];
        if(table!=Block.blocksList || id<97 || id>lastStock || !hasNativeBlock(id))return old;
        if(old!=null && !old.vanillaStatic){
            var owner=BridgeRuntime.owner(null);
            if(owner!=null && LegacyIdMap.blockHandleById(owner.id,id)!=null)return old;
        }
        return stockBlock(id);
    }

    public static boolean hasNativeBlock(int id) {
        return switch(id) {
            case 98,107,108,109,112,114,123,124 -> true;
            default -> false;
        };
    }

    public static synchronized Item stockItem(int id) {
        if (id<360 || id>385) return Item.ll$betaStock(id);
        return EXTRA_ITEMS.computeIfAbsent(id,key->Item.ll$nativeStock(key,nativeItem(key)));
    }

    public static net.minecraft.core.item.Item nativeItem(int id) {
        return id==361?net.minecraft.core.item.Items.SEEDS_PUMPKIN:null;
    }

    public static boolean isAdditionalItem(Item token) {
        return token!=null&&token.vanillaStatic&&token.legacyId>=360&&token.legacyId<=385
            && stockItem(token.legacyId)==token;
    }




    public static boolean unavailableOriginalStock(ItemStack stack) {
        if(stack==null)return false;
        Block block=stack.originalNamedBlock();
        if(isAdditionalBlock(block))return nativeBlock(block.legacyId,stack.getItemDamage())==null;
        if(stack.originalRecipeItem() instanceof Item token && isAdditionalItem(token))
            return nativeItem(token.legacyId)==null;
        return false;
    }

    public static boolean isAdditionalBlock(Block token) {
        return token!=null && token.vanillaStatic && token.legacyId>96 && stockBlock(token.legacyId)==token;
    }

    public static ItemStack numeric(LegacyModContainer owner,int id,int count,int data) {
        if (owner==null || owner.future==null || id<=0 || id>=32768)
            throw new IllegalArgumentException("invalid source item/block ID "+id);
        var pb=LegacyContentRegistry.blockByLegacyId(owner.id,id);
        var pi=LegacyContentRegistry.itemByLegacyId(owner.id,id);
        Block block=pb!=null && owner.id.equals(pb.modId) && pb.shimBlock instanceof Block b?b:null;
        Item item=pi!=null && owner.id.equals(pi.modId) && pi.shimItem instanceof Item i?i:null;
        if (block!=null && item!=null && !(item instanceof net.minecraft.src.ItemBlock))
            throw new IllegalArgumentException("ambiguous source item/block ID "+id);
        if (block!=null) return new ItemStack(block,count,data);
        if (item!=null) return new ItemStack(item,count,data);
        if (id<256) {
            if (id>109 && owner.future.generation()==com.legacybridge.experimental.FutureLegacyNormalization.Generation.B181)
                throw new IllegalArgumentException("no Beta 1.8.1 block "+id);
            block=stockBlock(id);
            if (block!=null && block.legacyId==id && block.vanillaStatic) return new ItemStack(block,count,data);
        } else {
            item=stockItem(id);
            if (item!=null && item.legacyId==id && item.vanillaStatic) return new ItemStack(item,count,data);
        }
        throw new IllegalArgumentException("unregistered source ID "+id+" in "+owner.id);
    }
}
