  
                             
   
                                        
                                   
                                  
                                        
                                         
   
package net.minecraft.src;

import com.legacybridge.bridge.LegacyEngineBridge;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Block;
import net.minecraft.src.Material;

public class BlockRail
extends Block {
    public BlockRail(int n, int n2) {
        super(n, n2, Material.circuits);
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.125f, 1.0f);
    }

    public BlockRail(int n, int n2, Material material) {
        this(n, n2);
    }

    @Override
    public boolean canBlockStay(World world, int n, int n2, int n3) {
        return LegacyEngineBridge.isBlockNormalCube(world, n, n2 - 1, n3);
    }

    @Override
    public void onNeighborBlockChange(World world, int n, int n2, int n3, int n4) {
        if (!this.canBlockStay(world, n, n2, n3)) {
            this.dropBlockAsItem(world, n, n2, n3, world.getBlockData((TilePosc)new TilePos(n, n2, n3)));
            world.setBlockTypeData((TilePosc)new TilePos(n, n2, n3), Blocks.AIR, 0);
        }
    }

    @Override
    public int getRenderType() {
        return 9;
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
