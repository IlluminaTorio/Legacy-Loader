  
                             
   
                                        
                                  
                                        
                                         
   
package net.minecraft.src;

import com.legacybridge.bridge.LegacyEngineBridge;
import java.util.Random;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.BlockFlower;
import net.minecraft.src.Material;

public class BlockCrops
extends BlockFlower {
    public BlockCrops(int n, int n2) {
        super(n, n2);
        this.setTickRandomly(true);
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.25f, 1.0f);
    }

    public BlockCrops(int n, int n2, Material material) {
        super(n, n2, material);
        this.setTickRandomly(true);
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.25f, 1.0f);
    }

    @Override
    public boolean canBlockStay(World world, int n, int n2, int n3) {
        int n4 = LegacyEngineBridge.getBlockId(world, n, n2 - 1, n3);
        return n4 == 60;
    }

    @Override
    public void updateTick(World world, int n, int n2, int n3, Random random) {
        int n4;
        if (world.getBlockLightValue((TilePosc)new TilePos(n, n2 + 1, n3)) >= 9 && (n4 = world.getBlockData((TilePosc)new TilePos(n, n2, n3))) < 7 && random.nextInt(this.isFertile(world, n, n2, n3) ? 2 : 5) == 0) {
            world.setBlockData((TilePosc)new TilePos(n, n2, n3), n4 + 1);
        }
    }

    private boolean isFertile(World world, int n, int n2, int n3) {
        try {
            int n4 = world.getBlockData((TilePosc)new TilePos(n, n2 - 1, n3));
            return n4 > 0;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    @Override
    public int getRenderType() {
        return 6;
    }

    @Override
    public int idDropped(int n, Random random, int n2) {
        return n == 7 ? this.idDroppedMature(random) : 0;
    }

    protected int idDroppedMature(Random random) {
        return 0;
    }

    @Override
    public int quantityDropped(Random random) {
        return 1;
    }

                                                                             
                                            
    public void fertilize(World world, int x, int y, int z) {
        try {
            world.setBlockData((TilePosc) new TilePos(x, y, z), 7);
        } catch (Throwable ignored) {}
    }

                                                                          
                                                                         
                                                               
    public float getGrowthRate(World world, int x, int y, int z) {
        float rate = 1.0f;
        try {
            int same = 0;
            for (int i = x - 1; i <= x + 1; i++) {
                for (int j = z - 1; j <= z + 1; j++) {
                    int belowId = LegacyEngineBridge.getBlockId(world, i, y - 1, j);
                    int id = LegacyEngineBridge.getBlockId(world, i, y, j);
                    if (id == this.blockID) same++;
                    if (belowId == net.minecraft.src.Block.tilledField.blockID
                                    || belowId == net.minecraft.src.Block.dirt.blockID
                                    || belowId == net.minecraft.src.Block.grass.blockID) {
                        rate += 1.0f;
                    }
                }
            }
            if (same >= 9) rate /= 4.0f;                               
        } catch (Throwable ignored) {}
        return Math.max(0.25f, rate);
    }
}
