package net.minecraft.src;

import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.joml.primitives.AABBd;



public class FutureFence extends Block implements com.legacybridge.FutureFenceRules.Fence {
    public FutureFence(int id,int texture){super(id,texture,Material.wood);}
    @Override public boolean isOpaqueCube(){return false;}
    @Override public boolean renderAsNormalBlock(){return false;}
    @Override public boolean isCubeShaped(){return false;}
    @Override public int getRenderType(){return 11;}
    @Override public boolean canPlaceBlockAt(World world,int x,int y,int z){
        if(y<=0)return false;var below=world.getBlockType(new TilePos(x,y-1,z));
        return below==lb$handleBlock()||(below.getMaterial().isSolid()&&super.canPlaceBlockAt(world,x,y,z));
    }
    @Override public AABBd getCollisionBoundingBoxFromPool(World world,int x,int y,int z){
        return new AABBd(x,y,z,x+1,y+1.5,z+1);
    }
}
