package com.legacybridge.bridge;

import org.joml.primitives.AABBd;

   
                                                                             
  
                                                                           
                                                                             
                                                                           
                                                                              
                                                            
   
public final class LegacyAABBBridge {

    private LegacyAABBBridge() {}

                                                                          

                                             
    public static AABBd getBoundingBox(double minX, double minY, double minZ,
                    double maxX, double maxY, double maxZ) {
        return new AABBd(minX, minY, minZ, maxX, maxY, maxZ);
    }

                                                     
    public static AABBd getBoundingBoxFromPool(double minX, double minY, double minZ,
                    double maxX, double maxY, double maxZ) {
        return new AABBd(minX, minY, minZ, maxX, maxY, maxZ);
    }

                                                                            
                                                                          
    public static void clearBoundingBoxes() {
    }

    public static void clearBoundingBoxPool() {
    }

                                                                           

                                                  
    public static AABBd setBounds(AABBd self, double minX, double minY, double minZ,
                    double maxX, double maxY, double maxZ) {
        self.minX = minX; self.minY = minY; self.minZ = minZ;
        self.maxX = maxX; self.maxY = maxY; self.maxZ = maxZ;
        return self;
    }

                                    
    public static AABBd addCoord(AABBd self, double x, double y, double z) {
        double minX = self.minX, minY = self.minY, minZ = self.minZ;
        double maxX = self.maxX, maxY = self.maxY, maxZ = self.maxZ;
        if (x < 0) minX += x; else if (x > 0) maxX += x;
        if (y < 0) minY += y; else if (y > 0) maxY += y;
        if (z < 0) minZ += z; else if (z > 0) maxZ += z;
        return new AABBd(minX, minY, minZ, maxX, maxY, maxZ);
    }

                                  
    public static AABBd expand(AABBd self, double x, double y, double z) {
        return new AABBd(self.minX - x, self.minY - y, self.minZ - z,
                        self.maxX + x, self.maxY + y, self.maxZ + z);
    }

                                    
    public static AABBd contract(AABBd self, double x, double y, double z) {
        return new AABBd(self.minX + x, self.minY + y, self.minZ + z,
                        self.maxX - x, self.maxY - y, self.maxZ - z);
    }

                                                                                 
    public static AABBd offset(AABBd self, double x, double y, double z) {
        self.minX += x; self.minY += y; self.minZ += z;
        self.maxX += x; self.maxY += y; self.maxZ += z;
        return self;
    }

                                                               
    public static AABBd getOffsetBoundingBox(AABBd self, double x, double y, double z) {
        return new AABBd(self.minX + x, self.minY + y, self.minZ + z,
                        self.maxX + x, self.maxY + y, self.maxZ + z);
    }

                             
    public static AABBd copy(AABBd self) {
        return new AABBd(self.minX, self.minY, self.minZ, self.maxX, self.maxY, self.maxZ);
    }

                                                                
    public static void setBB(AABBd self, AABBd other) {
        if (other == null) return;
        self.minX = other.minX; self.minY = other.minY; self.minZ = other.minZ;
        self.maxX = other.maxX; self.maxY = other.maxY; self.maxZ = other.maxZ;
    }

                                          
    public static double getAverageEdgeLength(AABBd self) {
        return (self.maxX - self.minX + self.maxY - self.minY + self.maxZ - self.minZ) / 3.0;
    }

                                        
    public static boolean intersectsWith(AABBd self, AABBd other) {
        return other != null
                        && self.minX < other.maxX && self.maxX > other.minX
                        && self.minY < other.maxY && self.maxY > other.minY
                        && self.minZ < other.maxZ && self.maxZ > other.minZ;
    }

                                                                           

                                                                    
    public static double calculateXOffset(AABBd self, AABBd other, double motion) {
        if (other == null) return motion;
        if (self.maxY > other.minY && self.minY < other.maxY
                        && self.maxZ > other.minZ && self.minZ < other.maxZ) {
            if (motion > 0 && self.maxX <= other.minX) {
                double d = other.minX - self.maxX;
                if (d < motion) motion = d;
            } else if (motion < 0 && self.minX >= other.maxX) {
                double d = other.maxX - self.minX;
                if (d > motion) motion = d;
            }
        }
        return motion;
    }

                                           
    public static double calculateYOffset(AABBd self, AABBd other, double motion) {
        if (other == null) return motion;
        if (self.maxX > other.minX && self.minX < other.maxX
                        && self.maxZ > other.minZ && self.minZ < other.maxZ) {
            if (motion > 0 && self.maxY <= other.minY) {
                double d = other.minY - self.maxY;
                if (d < motion) motion = d;
            } else if (motion < 0 && self.minY >= other.maxY) {
                double d = other.maxY - self.minY;
                if (d > motion) motion = d;
            }
        }
        return motion;
    }

                                           
    public static double calculateZOffset(AABBd self, AABBd other, double motion) {
        if (other == null) return motion;
        if (self.maxX > other.minX && self.minX < other.maxX
                        && self.maxY > other.minY && self.minY < other.maxY) {
            if (motion > 0 && self.maxZ <= other.minZ) {
                double d = other.minZ - self.maxZ;
                if (d < motion) motion = d;
            } else if (motion < 0 && self.minZ >= other.maxZ) {
                double d = other.maxZ - self.minZ;
                if (d > motion) motion = d;
            }
        }
        return motion;
    }

                                                                           

                                     
    public static boolean isVecInside(AABBd self, net.minecraft.src.Vec3D vec) {
        return vec != null
                        && vec.xCoord >= self.minX && vec.xCoord <= self.maxX
                        && vec.yCoord >= self.minY && vec.yCoord <= self.maxY
                        && vec.zCoord >= self.minZ && vec.zCoord <= self.maxZ;
    }

                                   
    public static boolean isVecInYZ(AABBd self, net.minecraft.src.Vec3D vec) {
        return vec != null
                        && vec.yCoord >= self.minY && vec.yCoord <= self.maxY
                        && vec.zCoord >= self.minZ && vec.zCoord <= self.maxZ;
    }

                                   
    public static boolean isVecInXZ(AABBd self, net.minecraft.src.Vec3D vec) {
        return vec != null
                        && vec.xCoord >= self.minX && vec.xCoord <= self.maxX
                        && vec.zCoord >= self.minZ && vec.zCoord <= self.maxZ;
    }

                                   
    public static boolean isVecInXY(AABBd self, net.minecraft.src.Vec3D vec) {
        return vec != null
                        && vec.xCoord >= self.minX && vec.xCoord <= self.maxX
                        && vec.yCoord >= self.minY && vec.yCoord <= self.maxY;
    }

                                                                                  
    public static net.minecraft.src.MovingObjectPosition calculateIntercept(AABBd self,
                    net.minecraft.src.Vec3D from, net.minecraft.src.Vec3D to) {
        if (from == null || to == null) return null;
        double[] t = rayBox(self, from.xCoord, from.yCoord, from.zCoord,
                        to.xCoord, to.yCoord, to.zCoord);
        if (t == null) return null;
        double tNear = t[0];
        int side = (int) t[1];
        double hx = 0, hy = 0, hz = 0;
        if (side == 0) hx = tNear == 0 ? from.xCoord : (t[2] > 0 ? self.maxX : self.minX);
        else hx = from.xCoord + (to.xCoord - from.xCoord) * tNear;
        if (side == 1) hy = tNear == 0 ? from.yCoord : (t[3] > 0 ? self.maxY : self.minY);
        else hy = from.yCoord + (to.yCoord - from.yCoord) * tNear;
        if (side == 2) hz = tNear == 0 ? from.zCoord : (t[4] > 0 ? self.maxZ : self.minZ);
        else hz = from.zCoord + (to.zCoord - from.zCoord) * tNear;
                                                                              
                                                                    
        try {
            return new net.minecraft.src.MovingObjectPosition(
                            (int) Math.floor(hx), (int) Math.floor(hy), (int) Math.floor(hz),
                            side, new net.minecraft.src.Vec3D(hx, hy, hz));
        } catch (Throwable ex) {
            return null;
        }
    }

                                                                                      
    private static double[] rayBox(AABBd box, double ox, double oy, double oz,
                    double tx, double ty, double tz) {
        double dx = tx - ox, dy = ty - oy, dz = tz - oz;
        double tMin = 0.0, tMax = 1.0;
        int side = -1; double sx = 0, sy = 0, sz = 0;
                 
        if (Math.abs(dx) < 1.0E-7) {
            if (ox < box.minX || ox > box.maxX) return null;
        } else {
            sx = Math.signum(dx);
            double t1 = (box.minX - ox) / dx, t2 = (box.maxX - ox) / dx;
            double tn = Math.min(t1, t2), tf = Math.max(t1, t2);
            if (tn > tMin) { tMin = tn; side = 0; }
            tMax = Math.min(tMax, tf);
            if (tMin > tMax) return null;
        }
                 
        if (Math.abs(dy) < 1.0E-7) {
            if (oy < box.minY || oy > box.maxY) return null;
        } else {
            sy = Math.signum(dy);
            double t1 = (box.minY - oy) / dy, t2 = (box.maxY - oy) / dy;
            double tn = Math.min(t1, t2), tf = Math.max(t1, t2);
            if (tn > tMin) { tMin = tn; side = 1; }
            tMax = Math.min(tMax, tf);
            if (tMin > tMax) return null;
        }
                 
        if (Math.abs(dz) < 1.0E-7) {
            if (oz < box.minZ || oz > box.maxZ) return null;
        } else {
            sz = Math.signum(dz);
            double t1 = (box.minZ - oz) / dz, t2 = (box.maxZ - oz) / dz;
            double tn = Math.min(t1, t2), tf = Math.max(t1, t2);
            if (tn > tMin) { tMin = tn; side = 2; }
            tMax = Math.min(tMax, tf);
            if (tMin > tMax) return null;
        }
        if (side < 0) { tMin = 0; side = 0; }
        return new double[]{tMin, side, sx, sy, sz};
    }

                                                                                      
    public static AABBd entityBoundingBox(Object entity) {
        try {
            java.lang.reflect.Field f = entity.getClass().getField("bb");
            Object v = f.get(entity);
            return v instanceof AABBd ? (AABBd) v : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
