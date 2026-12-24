package net.minecraft.src;

   
                                                                                     
                                                                               
                                  
  
                                    
                                                                   
                                                    
             
                                                           
                                  
                                                 
                                     
                                            
                                        
                                          
                                                      
                                
                                                         
                                   
                               
                                          
                                              
                                              
                                   
                                   
                                          
                              
                                
                                   
                                  
   
public class AxisAlignedBB {
                                                                          
        @SuppressWarnings("unused")
        private static java.util.List<?> boundingBoxes = new java.util.ArrayList<Object>();
        @SuppressWarnings("unused")
        private static int numBoundingBoxesInUse = 0;

        public double minX, minY, minZ, maxX, maxY, maxZ;

        public AxisAlignedBB(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
                this.minX = minX; this.minY = minY; this.minZ = minZ;
                this.maxX = maxX; this.maxY = maxY; this.maxZ = maxZ;
        }

                                                                                  

                               
        public static AxisAlignedBB getBoundingBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
                return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
        }

                                                                     
        public static AxisAlignedBB getBoundingBoxFromPool(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
                return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
        }

                                                          
        public void clearBoundingBoxes() { }
        public void clearBoundingBoxPool() { }

                                                                                  

                                                         
        public AxisAlignedBB setBounds(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
                this.minX = minX; this.minY = minY; this.minZ = minZ;
                this.maxX = maxX; this.maxY = maxY; this.maxZ = maxZ;
                return this;
        }

                         
        public AxisAlignedBB copy() {
                return new AxisAlignedBB(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
        }

                                                             
        public void setBB(AxisAlignedBB other) {
                this.minX = other.minX; this.minY = other.minY; this.minZ = other.minZ;
                this.maxX = other.maxX; this.maxY = other.maxY; this.maxZ = other.maxZ;
        }

                                                                                                
        public AxisAlignedBB addCoord(double x, double y, double z) {
                double minX = this.minX, minY = this.minY, minZ = this.minZ;
                double maxX = this.maxX, maxY = this.maxY, maxZ = this.maxZ;
                if (x < 0.0D) minX += x;
                else if (x > 0.0D) maxX += x;
                if (y < 0.0D) minY += y;
                else if (y > 0.0D) maxY += y;
                if (z < 0.0D) minZ += z;
                else if (z > 0.0D) maxZ += z;
                return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
        }

                                                             
        public AxisAlignedBB expand(double x, double y, double z) {
                return new AxisAlignedBB(this.minX - x, this.minY - y, this.minZ - z,
                                this.maxX + x, this.maxY + y, this.maxZ + z);
        }

                                      
        public AxisAlignedBB contract(double x, double y, double z) {
                return new AxisAlignedBB(this.minX + x, this.minY + y, this.minZ + z,
                                this.maxX - x, this.maxY - y, this.maxZ - z);
        }

                            
        public AxisAlignedBB offset(double x, double y, double z) {
                return new AxisAlignedBB(this.minX + x, this.minY + y, this.minZ + z,
                                this.maxX + x, this.maxY + y, this.maxZ + z);
        }

                            
        public AxisAlignedBB getOffsetBoundingBox(double x, double y, double z) {
                return offset(x, y, z);
        }

                      
        public double getAverageEdgeLength() {
                return (this.maxX - this.minX + this.maxY - this.minY + this.maxZ - this.minZ) / 3.0D;
        }

                          
        public boolean intersectsWith(AxisAlignedBB other) {
                return other.maxX > this.minX && other.minX < this.maxX
                                && other.maxY > this.minY && other.minY < this.maxY
                                && other.maxZ > this.minZ && other.minZ < this.maxZ;
        }

                          
        public boolean isVecInside(Vec3D vec) {
                return vec == null ? false
                                : vec.xCoord >= this.minX && vec.xCoord <= this.maxX
                                && vec.yCoord >= this.minY && vec.yCoord <= this.maxY
                                && vec.zCoord >= this.minZ && vec.zCoord <= this.maxZ;
        }

                          
        public boolean isVecInYZ(Vec3D vec) {
                return vec == null ? false
                                : vec.yCoord >= this.minY && vec.yCoord <= this.maxY
                                && vec.zCoord >= this.minZ && vec.zCoord <= this.maxZ;
        }

                          
        public boolean isVecInXZ(Vec3D vec) {
                return vec == null ? false
                                : vec.xCoord >= this.minX && vec.xCoord <= this.maxX
                                && vec.zCoord >= this.minZ && vec.zCoord <= this.maxZ;
        }

                          
        public boolean isVecInXY(Vec3D vec) {
                return vec == null ? false
                                : vec.xCoord >= this.minX && vec.xCoord <= this.maxX
                                && vec.yCoord >= this.minY && vec.yCoord <= this.maxY;
        }

                                                                                  
                                                                         
                                                                             
                               

                           
        public double calculateXOffset(AxisAlignedBB other, double dx) {
                if (other.maxY > this.minY && other.minY < this.maxY
                                && other.maxZ > this.minZ && other.minZ < this.maxZ) {
                        if (dx > 0.0D && other.maxX <= this.minX) {
                                double gap = this.minX - other.maxX;
                                if (gap < dx) dx = gap;
                        } else if (dx < 0.0D && other.minX >= this.maxX) {
                                double gap = this.maxX - other.minX;
                                if (gap > dx) dx = gap;
                        }
                }
                return dx;
        }

                           
        public double calculateYOffset(AxisAlignedBB other, double dy) {
                if (other.maxX > this.minX && other.minX < this.maxX
                                && other.maxZ > this.minZ && other.minZ < this.maxZ) {
                        if (dy > 0.0D && other.maxY <= this.minY) {
                                double gap = this.minY - other.maxY;
                                if (gap < dy) dy = gap;
                        } else if (dy < 0.0D && other.minY >= this.maxY) {
                                double gap = this.maxY - other.minY;
                                if (gap > dy) dy = gap;
                        }
                }
                return dy;
        }

                           
        public double calculateZOffset(AxisAlignedBB other, double dz) {
                if (other.maxX > this.minX && other.minX < this.maxX
                                && other.maxY > this.minY && other.minY < this.maxY) {
                        if (dz > 0.0D && other.maxZ <= this.minZ) {
                                double gap = this.minZ - other.maxZ;
                                if (gap < dz) dz = gap;
                        } else if (dz < 0.0D && other.minZ >= this.maxZ) {
                                double gap = this.maxZ - other.minZ;
                                if (gap > dz) dz = gap;
                        }
                }
                return dz;
        }

                                                                                  

                                                             
        public MovingObjectPosition calculateIntercept(Vec3D from, Vec3D to) {
                Vec3D hitX = from.getIntermediateWithXValue(to, this.minX);
                Vec3D hitX2 = from.getIntermediateWithXValue(to, this.maxX);
                Vec3D hitY = from.getIntermediateWithYValue(to, this.minY);
                Vec3D hitY2 = from.getIntermediateWithYValue(to, this.maxY);
                Vec3D hitZ = from.getIntermediateWithZValue(to, this.minZ);
                Vec3D hitZ2 = from.getIntermediateWithZValue(to, this.maxZ);

                if (!this.isVecInYZ(hitX)) hitX = null;
                if (!this.isVecInYZ(hitX2)) hitX2 = null;
                if (!this.isVecInXZ(hitY)) hitY = null;
                if (!this.isVecInXZ(hitY2)) hitY2 = null;
                if (!this.isVecInXY(hitZ)) hitZ = null;
                if (!this.isVecInXY(hitZ2)) hitZ2 = null;

                Vec3D best = null;
                double bestDist = Double.MAX_VALUE;

                if (hitX != null) { double d = from.squareDistanceTo(hitX); if (d < bestDist) { bestDist = d; best = hitX; } }
                if (hitX2 != null) { double d = from.squareDistanceTo(hitX2); if (d < bestDist) { bestDist = d; best = hitX2; } }
                if (hitY != null) { double d = from.squareDistanceTo(hitY); if (d < bestDist) { bestDist = d; best = hitY; } }
                if (hitY2 != null) { double d = from.squareDistanceTo(hitY2); if (d < bestDist) { bestDist = d; best = hitY2; } }
                if (hitZ != null) { double d = from.squareDistanceTo(hitZ); if (d < bestDist) { bestDist = d; best = hitZ; } }
                if (hitZ2 != null) { double d = from.squareDistanceTo(hitZ2); if (d < bestDist) { bestDist = d; best = hitZ2; } }

                if (best == null) return null;

                                                                                
                int side;
                if (best == hitX) side = 4;
                else if (best == hitX2) side = 5;
                else if (best == hitY) side = 0;
                else if (best == hitY2) side = 1;
                else if (best == hitZ) side = 2;
                else side = 3;

                MovingObjectPosition mop = new MovingObjectPosition();
                mop.hitVec = best;
                mop.sideHit = side;
                mop.blockX = -1;
                mop.blockY = -1;
                mop.blockZ = -1;
                return mop;
        }

        @Override
        public String toString() {
                return "box[" + this.minX + ", " + this.minY + ", " + this.minZ + " -> "
                                + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
        }

                                                               
    public boolean isVecInXYZ(Vec3D vec) {
        return vec != null
                        && vec.xCoord >= minX && vec.xCoord <= maxX
                        && vec.yCoord >= minY && vec.yCoord <= maxY
                        && vec.zCoord >= minZ && vec.zCoord <= maxZ;
    }
}
