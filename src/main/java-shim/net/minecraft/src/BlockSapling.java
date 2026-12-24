package net.minecraft.src;

import com.legacybridge.bridge.LegacyEngineBridge;
import java.util.Random;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;

   
                                                                          
                                                                            
                                                                        
                                                                             
                                                                     
   
public class BlockSapling extends BlockFlower {

        public BlockSapling(int id, int texture) {
                this(id, texture, Material.plants);
        }

        public BlockSapling(int id, int texture, Material material) {
                super(id, texture, material);
                this.setTickOnLoad(true);
                float f = 0.4f;
                this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, f * 2.0f, 0.5f + f);
        }

        public BlockSapling(int id, int texture, Material material, boolean fancyGraphics) {
                this(id, texture, material);
        }

        public BlockSapling(int id, Material material) {
                this(id, 0, material);
        }

        @Override
        public void updateTick(World world, int x, int y, int z, Random random) {
                checkBlockStay(world, x, y, z);
                int light = world.getBlockLightValue((TilePosc) new TilePos(x, y + 1, z));
                if (light >= 9 && random.nextInt(7) == 0) {
                        int data = world.getBlockData((TilePosc) new TilePos(x, y, z));
                        if ((data & 8) == 0) {
                                                                      
                                world.setBlockData((TilePosc) new TilePos(x, y, z), data + 1);
                        } else {
                                growTree(world, x, y, z, random);
                        }
                }
        }

                                                                          
                                                                     
        @Override
        public void growTree(World world, int x, int y, int z, Random random) {
                try {
                        int logId = 17;
                        int leavesId = 18;
                        for (int h = 0; h < 5; h++) {
                                LegacyEngineBridge.setBlockWithNotify(world, x, y + h, z, logId);
                        }
                        for (int ly = 3; ly <= 5; ly++) {
                                int r = ly == 5 ? 1 : 2;
                                for (int lx = -r; lx <= r; lx++) {
                                        for (int lz = -r; lz <= r; lz++) {
                                                if (Math.abs(lx) == r && Math.abs(lz) == r && random.nextBoolean()) {
                                                        continue;
                                                }
                                                LegacyEngineBridge.setBlockWithNotify(world, x + lx, y + ly, z + lz, leavesId);
                                        }
                                }
                        }
                } catch (Throwable ignored) {
                }
        }

        @Override
        public int getRenderType() {
                return 1;
        }
}
