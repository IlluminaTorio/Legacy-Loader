package com.legacybridge;

import net.minecraft.core.item.Item;
import net.minecraft.core.item.Items;
import net.minecraft.src.ItemStack;

public final class LegacyRecipeInputs {
    private LegacyRecipeInputs(){}

    public static int stockRawOreId(Item item){
        if(item==null)return -1;
        if(item==Items.ORE_RAW_IRON)return 15;
        if(item==Items.ORE_RAW_GOLD)return 14;
        return -1;
    }





    public static int lookupId(ItemStack stack){
        if(stack==null)return -1;
        Item original=stack.originalRecipeItem();
        int stock=stockRawOreId(original);
        if(stock>0)return stock;



        if(original instanceof net.minecraft.core.item.block.ItemBlock<?> block){
            int ore=VanillaBlocks.stockOreId(block.getBlock());
            if(ore>0)return ore;
        }
        return stack.itemID;
    }





    public static int lookupItemKey(ItemStack stack){
        if(stack==null)return -1;
        Item original=stack.originalRecipeItem();
        int raw=stockRawOreId(original);
        if(raw>0)return raw;
        if(original instanceof net.minecraft.core.item.block.ItemBlock<?> block){
            int ore=VanillaBlocks.stockOreId(block.getBlock());
            if(ore>0)return ore;
        }
        return stack.getItem().shiftedIndex;
    }





    public static boolean isCharcoal(ItemStack stack){
        if(stack==null)return false;
        Item physical=stack.originalRecipeItem();
        if(physical==Items.COAL&&stack.getItemDamage()==1)return true;
        net.minecraft.src.Item original=stack.getItem();
        return original!=null&&"item.charcoal".equals(original.getItemNameIS(stack));
    }




    private record OreKey(int key,Item item){}
    private record MaceratorKeys(LegacyModContainer owner,java.util.List<OreKey> keys){}
    private static volatile MaceratorKeys maceratorKeys;
    private static MaceratorKeys maceratorKeys(){
        var owner=BridgeRuntime.ownerOfClass("mod_IC2");
        if(owner==null||!owner.active())return null;
        MaceratorKeys cached=maceratorKeys;if(cached!=null&&cached.owner()==owner)return cached;
        synchronized(LegacyRecipeInputs.class){
            cached=maceratorKeys;if(cached!=null&&cached.owner()==owner)return cached;
            java.util.List<OreKey> verified=new java.util.ArrayList<>();
            try{
                String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(java.nio.file.Files.readAllBytes(owner.jar.toPath())));
                if("2e1a6263bbb85842674ac2d2366dc6667516c8b128bb4daa86c29b4e1f9139d0".equals(hash)){
                    var mod=Class.forName("mod_IC2",false,owner.classLoader);var machine=Class.forName("ic2.TileEntityMacerator",false,owner.classLoader);
                    var table=(java.util.Map<?,?>)machine.getField("recipes").get(null);
                    for(String metal:new String[]{"Tin","Copper"}){
                        Object source=mod.getField("blockOre"+metal).get(null);
                        Object dust=mod.getField("itemDust"+metal).get(null);
                        if(!(source instanceof net.minecraft.src.Block block)||!(dust instanceof net.minecraft.src.Item out))continue;
                        for(var p:LegacyContentRegistry.blocks()){
                            if(!owner.id.equals(p.modId)||p.shimBlock!=block||!p.registered||!(p.btaBlock instanceof net.minecraft.core.block.Block<?> b))continue;
                            for(int key:new int[]{p.legacyId,block.blockID}){
                                Object recipe=table.get(key);
                                if(recipe instanceof ItemStack result&&result.stackSize==2&&result.toCore()!=null&&result.toCore().getItem()==out.toCore()){
                                    verified.add(new OreKey(key,b.asItem()));break;
                                }
                            }
                            break;
                        }
                    }
                }
            }catch(Exception|LinkageError failure){Logger.warn("[recipe-input] IC2 configured ore identity unavailable: "+failure);}
            return maceratorKeys=new MaceratorKeys(owner,java.util.List.copyOf(verified));
        }
    }



    public static int lookupMaceratorId(ItemStack stack){
        if(stack==null)return -1;
        int key=lookupId(stack);var verified=maceratorKeys();if(verified==null||verified.keys().isEmpty())return key;
        Item physical=stack.originalRecipeItem();
        if(physical==null){var nativeStack=stack.toCore();if(nativeStack!=null)physical=nativeStack.getItem();}
        for(var ore:verified.keys())if(ore.item()==physical)return ore.key();
        for(var ore:verified.keys())if(ore.key()==key)return -1;
        return key;
    }





    public static int lookupBeeCombId(ItemStack stack){
        if(stack==null)return -1;
        Item physical=stack.originalRecipeItem();
        if(physical==null){var nativeStack=stack.toCore();if(nativeStack!=null)physical=nativeStack.getItem();}
        if(physical instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem
                && "beekeeping".equals(LegacyContentRegistry.ownerOfItem(physical))){
            var sourceItem=LegacyContentRegistry.originalBlockItem(nativeItem.getBlock());
            if(sourceItem!=null){
                var p=LegacyContentRegistry.blockByLegacyId("beekeeping",sourceItem.blockLegacyId);
                if(p!=null&&p.btaBlock==nativeItem.getBlock()&&p.shimBlock instanceof net.minecraft.src.Block original
                        &&"BlockCombBee".equals(original.getClass().getSimpleName()))return original.blockID;
            }
        }
        return stack.itemID;
    }



    public static net.minecraft.core.item.ItemStack maceratorOreInput(int key){
        var verified=maceratorKeys();if(verified==null)return null;
        for(var ore:verified.keys())if(ore.key()==key&&ore.item()!=null)return new net.minecraft.core.item.ItemStack(ore.item(),1,0);
        return null;
    }

    public static boolean hasContainerItem(ItemStack stack){
        Item original=stack.originalRecipeItem();
        if(stockRawOreId(original)>0)return original.hasContainerItem();


        if(original!=null&&!(original instanceof net.minecraft.src.Item)
                &&!(original instanceof net.minecraft.core.item.ItemBucket)
                &&VanillaItems.legacyIdOf(original)<0
                &&(!(original instanceof net.minecraft.core.item.block.ItemBlock<?> block)
                    ||VanillaBlocks.legacyIdOf(block.getBlock())<0)
                &&LegacyContentRegistry.ownerOfItem(original)==null)return original.hasContainerItem();
        return stack.getItem().hasContainerItem();
    }
}
