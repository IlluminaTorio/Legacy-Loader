package com.legacybridge.bridge;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.util.phys.HitResult;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

public final class LegacyNyaFluidBuckets {
    private static final String ORIGINAL_TEMPLATE="net.modificationstation.stationapi.api.template.item.TemplateBucketItem";
    private LegacyNyaFluidBuckets(){}

    public static ItemStack pickup(ItemStack empty,World world,Player player){
        if(empty==null||world==null||player==null||empty.stackSize<=0||empty.getItem()!=Items.BUCKET_IRON||!ItemBucket.STATE_EMPTY.equals(ItemBucket.getState(empty))||ItemBucket.getCharges(empty)!=0||!LegacyNyaFluidPairs.any())return null;
        HitResult hit=player.rayCast(player.getGamemode().getBlockReachDistance(),1F,true,false,false);
        if(!(hit instanceof HitResult.Tile tile))return null;
        var pair=LegacyNyaFluidPairs.at(world.getBlockType(tile.tilePos));if(pair==null)return null;
        if(LegacyWorldBridge.isRemote(world)||!pair.ready()||!loaded(world,tile.tilePos)||!world.canMineBlock(player,tile.tilePos)||world.getBlockData(tile.tilePos)!=0)return empty;
        Item filled=pair.bucket();if(filled==null||filled==Items.BUCKET_IRON||filled==Items.BUCKET_STEEL||pair.failed)return empty;
        Object sound=pair.invoke(pair.fillSound);if(pair.failed)return empty;
        if(!world.setBlockTypeNotify(tile.tilePos,Blocks.AIR))return empty;
        if(sound instanceof String name&&!name.isBlank())LegacyEngineBridge.playSoundAtEntity(world,player,name,1F,1F);
        player.swingItem();return exchangeOne(empty,new ItemStack(filled,1,0),player);
    }



    public static ItemStack place(ItemStack filled,World world,Player player){
        if(filled==null||world==null||player==null||filled.stackSize<=0||filled.getItem()==null||!ORIGINAL_TEMPLATE.equals(filled.getItem().getClass().getName()))return null;
        var pair=LegacyNyaFluidPairs.bucket(filled.getItem());if(pair==null)return null;
        if(LegacyWorldBridge.isRemote(world)||!pair.ready())return filled;
        if(!Boolean.TRUE.equals(pair.invoke(pair.placeable))||pair.invoke(pair.bucketFluid)!=pair.flowShim||pair.failed)return filled;
        HitResult hit=player.rayCast(player.getGamemode().getBlockReachDistance(),1F,false,false,false);
        if(!(hit instanceof HitResult.Tile tile)||!loaded(world,tile.tilePos)||!world.canMineBlock(player,tile.tilePos))return filled;
        Side side=tile.side;if(side==null)return filled;TilePos destination=tile.tilePos.add(side,new TilePos());
        if(!loaded(world,destination)||!world.canMineBlock(player,destination))return filled;
        Block<?> target=world.getBlockType(destination);


        if(target!=Blocks.AIR&&target.getMaterial().isSolid())return filled;
        if(!world.canBlockIdBePlacedAt(pair.flowing.id(),destination,true,side))return filled;
        Object sound=pair.invoke(pair.emptySound);if(pair.failed)return filled;
        if(!world.setBlockTypeDataNotify(destination,pair.flowing,0))return filled;
        if(sound instanceof String name&&!name.isBlank())LegacyEngineBridge.playSoundEffect(world,player.x,player.y,player.z,name,.5F,1F);
        player.swingItem();return exchangeOne(filled,ItemBucket.createItemStack(Items.BUCKET_IRON,ItemBucket.STATE_EMPTY,0),player);
    }
    private static boolean loaded(World w,TilePosc pos){return w.isChunkLoaded(Math.floorDiv(pos.x(),16),Math.floorDiv(pos.z(),16));}
    private static ItemStack exchangeOne(ItemStack original,ItemStack replacement,Player player){
        if(original.stackSize==1)return replacement;
        original.stackSize--;player.inventory.insertItem(replacement,true);if(replacement.stackSize>0)player.dropPlayerItem(replacement);return original;
    }
}
