package net.minecraft.src;

   
                                                                              
                   
                                                                         
                                                                                        
                                                                         
                                                                         
  
                                                                         
                                                                            
                                                                             
                                                                               
   
public class MovingObjectPosition {
        public int blockX, blockY, blockZ;
        public int sideHit;
        public Vec3D hitVec;
        public net.minecraft.core.entity.Entity entityHit;

                                                                                      
        public MovingObjectPosition(net.minecraft.core.entity.Entity entity) {
                this.entityHit = this.entity = entity;
                this.typeOfHit = EnumMovingObjectType.ENTITY;
                if (entity != null) this.hitVec = new Vec3D(entity.x, entity.y, entity.z);
                this.blockX = -1;
                this.blockY = -1;
                this.blockZ = -1;
        }

                                                                                
        public MovingObjectPosition(int blockX, int blockY, int blockZ, int sideHit, Vec3D hitVec) {
                this.blockX = blockX;
                this.blockY = blockY;
                this.blockZ = blockZ;
                this.sideHit = sideHit;
                this.hitVec = hitVec;
        }

        public MovingObjectPosition() {
        }

                                           

                                                     
        public EnumMovingObjectType typeOfHit = EnumMovingObjectType.TILE;

                                        
    public net.minecraft.core.entity.Entity entity;
    public int subHit = -1;                                                         
}
