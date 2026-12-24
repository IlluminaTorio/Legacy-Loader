package com.legacybridge.bridge;

import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

                                                                             
                                                                          
                                                                               
public final class LegacyNativeChestBridge {
    private LegacyNativeChestBridge(){}
                                                                              
    public static TileEntity getNativeSpawner(World world,int x,int y,int z){
        if(world==null)return null;
        TilePos pos=new TilePos(x,y,z);
        TileEntity current=world.getTileEntity(pos);
        if(current!=null)return current;
        if(world.getBlockType(pos)!=net.minecraft.core.block.Blocks.MOBSPAWNER)return null;
        world.setTileEntity(pos,new net.minecraft.core.block.entity.TileEntityMobSpawner());
        return world.getTileEntity(pos);
    }
    public static TileEntity getBlockTileEntity(World world,int x,int y,int z){
        if(world==null)return null;
        TilePos pos=new TilePos(x,y,z);
        TileEntity current=world.getTileEntity(pos);
        if(current!=null)return current;
        var block=world.getBlockType(pos);
        if(!LegacyContentRegistry.hasLegacyTileFactory(block))return null;
        Object created=LegacyContentRegistry.createTileEntity(block,world.getBlockData(pos));
                                                                              
                                                                            
        if(!(created instanceof TileEntityChest chest))return null;
        world.setTileEntity(pos,chest);
        return world.getTileEntity(pos);
    }
}
