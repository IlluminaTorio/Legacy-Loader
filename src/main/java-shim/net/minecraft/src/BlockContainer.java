package net.minecraft.src;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;

   
                                                                         
                                                                           
                                                                        
                                      
   
public class BlockContainer extends Block {
        public BlockContainer(int id, Material material) {
                super(id, material);
                this.blockIsContainer = true;
        }

        public BlockContainer(int id, int textureIndex, Material material) {
                super(id, material);
                this.blockIndexInTexture = textureIndex;
                this.blockIsContainer = true;
        }

        @Override
        public TileEntity getBlockEntity() {
                return createNewBlockEntity();
        }

                                                                           
        public TileEntity getBlockEntity(int metadata) {
                return null;
        }

                                                       
        public TileEntity createNewBlockEntity() {
                return getBlockEntity(0);
        }

        @Override
        public void onBlockAddedLegacy(World world, int x, int y, int z) {
                super.onBlockAddedLegacy(world, x, y, z);
                TileEntity te = getBlockEntity();
                if (te != null) {
                        world.setTileEntity(new TilePos(x, y, z), te);
                }
        }

                                                                      
                                                                               
                                                                            
                                                                                 
                                                                          
                                                                               
        public net.minecraft.core.block.entity.TileEntity lb$getBlockEntityShim() {
                return createNewBlockEntity();
        }
}
