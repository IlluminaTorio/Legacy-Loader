package net.minecraft.src;

   
                                                                             
                                                                         
                                          
  
                                    
                                                                            
                                                 
             
                                                               
                                                       
                                         
                                    
                                                     
                                                           
                                        
                                         
                                        
                                                     
                                     
                                     
                                      
                                                     
                                        
                                            
                                            
                                         
   
public class Vec3D {
                                                                                 
        @SuppressWarnings("unused")
        private static java.util.List<?> vectorList = new java.util.ArrayList<Object>();
        @SuppressWarnings("unused")
        private static int nextVector = 0;

        public double xCoord, yCoord, zCoord;

        public Vec3D(double x, double y, double z) {
                this.xCoord = x; this.yCoord = y; this.zCoord = z;
        }

                                                                                  

                            
        public static Vec3D createVectorHelper(double x, double y, double z) {
                return new Vec3D(x, y, z);
        }

                                                                                  

                                                                                 
        public static void func_28215_a() { }
        public static void initialize() { }

                                                                              
                                                                         
        public static Vec3D createVector(double x, double y, double z) {
                return new Vec3D(x, y, z);
        }

                            
        public Vec3D setComponents(double x, double y, double z) {
                this.xCoord = x; this.yCoord = y; this.zCoord = z;
                return this;
        }

                            
        public Vec3D addVector(double x, double y, double z) {
                return new Vec3D(this.xCoord + x, this.yCoord + y, this.zCoord + z);
        }

                             
        public Vec3D subtract(Vec3D other) {
                return new Vec3D(other.xCoord - this.xCoord, other.yCoord - this.yCoord, other.zCoord - this.zCoord);
        }

                         
        public Vec3D normalize() {
                double len = Math.sqrt(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
                if (len < 1.0E-4D) {
                        return new Vec3D(0.0D, 0.0D, 0.0D);
                }
                double inv = 1.0D / len;
                return new Vec3D(this.xCoord * inv, this.yCoord * inv, this.zCoord * inv);
        }

                             
        public Vec3D crossProduct(Vec3D other) {
                return new Vec3D(
                        this.yCoord * other.zCoord - this.zCoord * other.yCoord,
                        this.zCoord * other.xCoord - this.xCoord * other.zCoord,
                        this.xCoord * other.yCoord - this.yCoord * other.xCoord);
        }

                          
        public double distanceTo(Vec3D other) {
                double dx = other.xCoord - this.xCoord;
                double dy = other.yCoord - this.yCoord;
                double dz = other.zCoord - this.zCoord;
                return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

                          
        public double squareDistanceTo(Vec3D other) {
                double dx = other.xCoord - this.xCoord;
                double dy = other.yCoord - this.yCoord;
                double dz = other.zCoord - this.zCoord;
                return dx * dx + dy * dy + dz * dz;
        }

                         
        public double squareDistanceTo(double x, double y, double z) {
                double dx = x - this.xCoord;
                double dy = y - this.yCoord;
                double dz = z - this.zCoord;
                return dx * dx + dy * dy + dz * dz;
        }

                      
        public double lengthVector() {
                return Math.sqrt(this.xCoord * this.xCoord + this.yCoord * this.yCoord + this.zCoord * this.zCoord);
        }

                                                                             
        public void rotateAroundX(float angle) {
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                double y = this.yCoord * cos + this.zCoord * sin;
                double z = this.zCoord * cos - this.yCoord * sin;
                this.yCoord = y;
                this.zCoord = z;
        }

                                                         
        public void rotateAroundY(float angle) {
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                double x = this.xCoord * cos + this.zCoord * sin;
                double z = this.zCoord * cos - this.xCoord * sin;
                this.xCoord = x;
                this.zCoord = z;
        }

                              
        public Vec3D getIntermediateWithXValue(Vec3D other, double targetX) {
                double dx = other.xCoord - this.xCoord;
                double dy = other.yCoord - this.yCoord;
                double dz = other.zCoord - this.zCoord;
                if (dx * dx < 1.0E-7D) return null;
                double t = (targetX - this.xCoord) / dx;
                if (t < 0.0D || t > 1.0D) return null;
                return new Vec3D(this.xCoord + dx * t, this.yCoord + dy * t, this.zCoord + dz * t);
        }

                              
        public Vec3D getIntermediateWithYValue(Vec3D other, double targetY) {
                double dx = other.xCoord - this.xCoord;
                double dy = other.yCoord - this.yCoord;
                double dz = other.zCoord - this.zCoord;
                if (dy * dy < 1.0E-7D) return null;
                double t = (targetY - this.yCoord) / dy;
                if (t < 0.0D || t > 1.0D) return null;
                return new Vec3D(this.xCoord + dx * t, this.yCoord + dy * t, this.zCoord + dz * t);
        }

                              
        public Vec3D getIntermediateWithZValue(Vec3D other, double targetZ) {
                double dx = other.xCoord - this.xCoord;
                double dy = other.yCoord - this.yCoord;
                double dz = other.zCoord - this.zCoord;
                if (dz * dz < 1.0E-7D) return null;
                double t = (targetZ - this.zCoord) / dz;
                if (t < 0.0D || t > 1.0D) return null;
                return new Vec3D(this.xCoord + dx * t, this.yCoord + dy * t, this.zCoord + dz * t);
        }

        @Override
        public String toString() {
                return "(" + this.xCoord + ", " + this.yCoord + ", " + this.zCoord + ")";
        }
}
