package com.legacybridge.bridge;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.src.IBlockAccess;

                                                                                
public final class LegacyNativeTileAccess {
    private LegacyNativeTileAccess(){}
    public static TileEntity getNative(World world,int x,int y,int z) {
        return world==null?null:world.getTileEntity(new TilePos(x,y,z));
    }
    public static TileEntity getNativeViaAccess(IBlockAccess access,int x,int y,int z) {
        if(access instanceof World world)return getNative(world,x,y,z);
        if(access instanceof com.legacybridge.LegacyWorldSourceAccess view)return view.buildCraftTile(x,y,z);
        return access==null?null:access.getBlockTileEntity(x,y,z);
    }
}
