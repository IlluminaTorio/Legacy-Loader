package com.legacybridge.bridge;

import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyVanillaVariants;
import com.legacybridge.VanillaBlocks;
import net.minecraft.core.block.Blocks;
import net.minecraft.src.Block;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;

public final class LegacyNfcWoodRecipeToken {
    private LegacyNfcWoodRecipeToken(){}



    public static Item alternate(ItemStack input){
        Item existing=LegacyStationBlockItems.alternateStockRecipeBlockToken(input);if(existing!=null)return existing;
        if(input==null||LegacyClassLoader.sharedOrNull()==null||input.itemID!=17)return null;
        var actual=input.originalRecipeItem();int meta=input.getItemDamage();
        if(meta<0||meta>2||!(actual instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem)||net.minecraft.core.item.Item.getItem(nativeItem.id)!=nativeItem||LegacyVanillaVariants.itemFamily(nativeItem)!=17)return null;
        var physical=nativeItem.getBlock();if(LegacyVanillaVariants.itemTarget(17,meta)!=physical||physical.asItem()!=nativeItem)return null;
        var stock=Block.ll$betaStock(17);if(stock==null||stock!=Block.wood||!stock.vanillaStatic||VanillaBlocks.byLegacyId(17)!=Blocks.LOG_OAK)return null;
        var token=stock.asItem();if(token==null||token.toCore()!=Blocks.LOG_OAK.asItem()||net.minecraft.core.item.Item.getItem(token.toCore().id)!=token.toCore())return null;
        var nativeStack=input.toCore();return nativeStack!=null&&nativeStack.getItem()==nativeItem&&LegacyVanillaVariants.itemMetadata(nativeItem,nativeStack.getMetadata())==meta?token:null;
    }
}
