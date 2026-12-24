package net.minecraft.src;

import com.mojang.nbt.tags.CompoundTag;

   
                                                                           
                                                                        
                                                                             
                                                                             
                                                                              
         
  
                                            
                                                                          
                                                                         
                                                
                                                                              
                                                                         
                                                                            
                                                           
   
public class TileEntity extends net.minecraft.core.block.entity.TileEntity {

        public TileEntity() {
        }

                                                                                
        public int xCoord;
        public int yCoord;
        public int zCoord;

                                                                                                
        @Override
        public void writeAdditionalData(CompoundTag tag) {
        }

                                                                                              
        @Override
        public void readAdditionalData(CompoundTag tag) {
        }

                                                                               
                                                                                  
                                                                            

                                                    
        public void onInventoryChanged() {
                setChanged();
        }

                                                             
        public net.minecraft.core.world.World getWorldObj() {
                return worldObj;
        }

                                     

                                                                                  
        public static TileEntity createAndLoadEntity(com.mojang.nbt.tags.CompoundTag compoundTag) {
                return null;
        }

                                          
        public int getBlockMetadata() {
                return worldObj == null ? 0 : worldObj.getBlockData(tilePos);
        }

}
