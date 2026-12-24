package net.minecraft.src;

   
                                                                         
                                                                             
                                                      
   
public class WorldRenderer {
                                                                   
        public int posX, posY, posZ;
        public boolean needsUpdate;

                                                                                                    
        public WorldRenderer(net.minecraft.core.world.World world, java.util.List<?> tileEntities,
                        int x, int y, int z, int size, int renderPass) {
        }

                                   
        public void markDirty() {
                this.needsUpdate = true;
        }

                                                       
        public void func_1204_c() {
        }

                                           

                                   
        public boolean isInFrustum = true;
                                  
        public int chunkIndex;
                                 
        public boolean isVisible = true;
                                                 
        public boolean isWaitingOnOcclusionQuery;
                                        
        public int glOcclusionQuery;

}
