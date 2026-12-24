  
                             
   
                                        
                                   
                                  
                                        
                                         
   
package net.minecraft.src;

import com.legacybridge.bridge.LegacyEngineBridge;
import java.util.Random;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Block;
import net.minecraft.src.Material;

public class BlockFlower
extends Block {
    public BlockFlower(int n, int n2, Material material) {
        super(n, n2, material);
        this.setTickOnLoad(true);
        this.setBlockBounds(0.3f, 0.0f, 0.3f, 0.7f, 0.6f, 0.7f);
    }

    public BlockFlower(int n, int n2) {
        this(n, n2, Material.plants);
    }

    public BlockFlower(int n, Material material) {
        super(n, 0, material);
        this.setTickOnLoad(true);
        this.setBlockBounds(0.3f, 0.0f, 0.3f, 0.7f, 0.6f, 0.7f);
    }

                                                                          
    @Override public boolean canPlaceBlockAt(World world,int x,int y,int z) {
        return super.canPlaceBlockAt(world,x,y,z)
                && canThisPlantGrowOnThisBlockID(LegacyEngineBridge.getBlockId(world,x,y-1,z));
    }

                                                                                           
    protected boolean canThisPlantGrowOnThisBlockID(int id) {
        return id==2||id==3||id==60;
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        TilePos pos=new TilePos(x,y,z);
        return (world.getFullBlockLightValue(pos)>=8 || world.canBlockSeeSky(pos))
            && canThisPlantGrowOnThisBlockID(LegacyEngineBridge.getBlockId(world,x,y-1,z));
    }

    protected final void checkFlowerChange(World world,int x,int y,int z) {
        checkBlockStay(world,x,y,z);
    }

    protected void checkBlockStay(World world, int n, int n2, int n3) {
        if (!this.canBlockStay(world, n, n2, n3)) {
            this.dropBlockAsItem(world, n, n2, n3, world.getBlockData((TilePosc)new TilePos(n, n2, n3)));
            world.setBlockTypeData((TilePosc)new TilePos(n, n2, n3), Blocks.AIR, 0);
        }
    }

    @Override
    public void updateTick(World world, int n, int n2, int n3, Random random) {
        this.checkBlockStay(world, n, n2, n3);
    }

    @Override
    public void onNeighborBlockChange(World world, int n, int n2, int n3, int n4) {
        super.onNeighborBlockChange(world,n,n2,n3,n4);
        this.checkBlockStay(world, n, n2, n3);
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }
}
