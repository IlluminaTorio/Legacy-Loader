package net.minecraft.src;

import java.util.Random;
import net.minecraft.core.block.Blocks;
import com.legacybridge.bridge.LegacyWorldBridge;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.core.world.WorldSource;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import org.joml.primitives.AABBd;
import org.joml.primitives.AABBdc;

   
                                                                           
                                                                           
                                                                         
                                                                          
                                                                           
         
   
public class BlockDoor extends Block {

        public BlockDoor(int id, int texture, Material material) {
                super(id, texture, material);
                this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
        }

        public BlockDoor(int id, int texture, int textureTop, Material material) {
                this(id, texture, material);
        }

        public BlockDoor(int id, int texture) {
                this(id, texture, Material.wood);
        }

        public BlockDoor(int id, int texture, Material material, boolean fancyGraphics) {
                this(id, texture, material);
        }

        public BlockDoor(int id, Material material) {
                this(id, 0, material);
        }

        private boolean isTop(int data) {
                return (data & 8) != 0;
        }

        @Override
        public boolean blockActivated(World world, int x, int y, int z, Player player) {
                                                                              
                if (this.blockMaterial == Material.iron) return true;
                int data = world.getBlockData(new TilePos(x, y, z));
                onPoweredBlockChange(world, x, y, z, !isOpen(data));
                return true;
        }

        @Override
        public void onNeighborBlockChange(World world, int x, int y, int z, int neighborId) {
                if (world.isClientSide || LegacyWorldBridge.editingBlocks(world)) return;
                TilePos here = new TilePos(x, y, z);
                int data = world.getBlockData(here);
                int baseY = isTop(data) ? y - 1 : y;
                TilePos lower = new TilePos(x, baseY, z);
                TilePos upper = new TilePos(x, baseY + 1, z);
                boolean lowerExists = world.getBlockType(lower) == handle();
                boolean upperExists = world.getBlockType(upper) == handle();
                if (isTop(data) && !lowerExists) {
                        world.setBlockTypeDataNotify(here, Blocks.AIR, 0);
                        return;
                }
                if (!upperExists || !world.isBlockNormalCube(new TilePos(x, baseY - 1, z))) {
                                                                            
                                                                              
                        if (lowerExists) {
                                int lowerData = world.getBlockData(lower);
                                world.setBlockTypeDataNotify(lower, Blocks.AIR, 0);
                                dropBlockAsItem(world, x, baseY, z, lowerData);
                        }
                        if (upperExists) world.setBlockTypeDataNotify(upper, Blocks.AIR, 0);
                        return;
                }
                                                                            
                                                                            
                                                      
                boolean powered = world.hasNeighborSignal(lower) || world.hasNeighborSignal(upper);
                net.minecraft.core.block.Block<?> neighbor = Blocks.getBlock(neighborId);
                if (powered || (neighbor != null && neighbor.isSignalSource())) {
                        onPoweredBlockChange(world, x, baseY, z, powered);
                }
        }

        @Override
        public boolean canPlaceBlockAt(World world, int x, int y, int z) {
                return world.isBlockNormalCube(new TilePos(x, y - 1, z))
                                && super.canPlaceBlockAt(world, x, y, z)
                                && super.canPlaceBlockAt(world, x, y + 1, z);
        }

        @Override
        public boolean isCubeShaped() {
                return false;
        }

        @Override
        public int getRenderType() {
                return 7;
        }

        @Override
        public boolean isOpaqueCube() {
                return false;
        }

        @Override
        public boolean renderAsNormalBlock() {
                return false;
        }

        @Override
        public AABBdc getBoundsFromState(WorldSource source, TilePosc pos) {
                int data = 0;
                try {
                        data = source.getBlockData(pos);
                } catch (Throwable ignored) {
                }
                                                                    
                                                          
                switch (getState(data)) {
                        case 0: return new AABBd(0, 0, 0, 1, 1, .1875);
                        case 1: return new AABBd(.8125, 0, 0, 1, 1, 1);
                        case 2: return new AABBd(0, 0, .8125, 1, 1, 1);
                        default: return new AABBd(0, 0, 0, .1875, 1, 1);
                }
        }

        @Override
        public int idDropped(int meta, Random random, int fortune) {
                return isTop(meta) ? 0 : super.idDropped(meta, random, fortune);
        }

                                                                         
                                                                   
        public void setDoorRotation(int state) {
                float f = 0.1875f;
                if (state == 0) {
                        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, f);
                } else if (state == 1) {
                        this.setBlockBounds(1.0f - f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
                } else if (state == 2) {
                        this.setBlockBounds(0.0f, 0.0f, 1.0f - f, 1.0f, 1.0f, 1.0f);
                } else {
                        this.setBlockBounds(0.0f, 0.0f, 0.0f, f, 1.0f, 1.0f);
                }
        }

                                                                               
                                                                             
        public int getState(int data) {
                if ((data & 4) == 0) {
                        return (data - 1) & 3;
                }
                return data & 3;
        }

                                                                           
        public static boolean isOpen(int data) {
                return (data & 4) != 0;
        }

                                                                          
                                                                           
        public void onPoweredBlockChange(World world, int x, int y, int z, boolean powered) {
                TilePos here = new TilePos(x, y, z);
                int data = world.getBlockData(here);
                int baseY = isTop(data) ? y - 1 : y;
                TilePos lower = new TilePos(x, baseY, z);
                TilePos upper = new TilePos(x, baseY + 1, z);
                if (world.getBlockType(lower) != handle() || world.getBlockType(upper) != handle()) return;
                int lowerData = world.getBlockData(lower);
                if (isOpen(lowerData) == powered) return;
                int newData = lowerData ^ 4;
                                                                            
                                                                             
                world.setBlockData(lower, newData);
                world.setBlockData(upper, newData | 8);
                world.markBlockNeedsUpdate(lower);
                world.markBlockNeedsUpdate(upper);
                world.playBlockEvent(lower, 1003, 0);
        }
}
