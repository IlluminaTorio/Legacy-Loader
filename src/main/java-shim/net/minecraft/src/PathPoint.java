package net.minecraft.src;

                                                                              
public class PathPoint {
    public final int xCoord, yCoord, zCoord;
    private final int hash;
    int index = -1;
    float totalPathDistance, distanceToNext, distanceToTarget;
    PathPoint previous;
    public boolean isFirst;
    public PathPoint(int x,int y,int z) {
        xCoord=x;yCoord=y;zCoord=z;hash=func_22329_a(x,y,z);
    }
    public PathPoint(double x,double y,double z) {
        this((int)Math.floor(x),(int)Math.floor(y),(int)Math.floor(z));
    }
    public static int func_22329_a(int x,int y,int z) {
        return y&255 | (x&32767)<<8 | (z&32767)<<24 | (x<0?Integer.MIN_VALUE:0) | (z<0?32768:0);
    }
    public float distanceTo(PathPoint other) {
        float x=other.xCoord-xCoord,y=other.yCoord-yCoord,z=other.zCoord-zCoord;
        return (float)Math.sqrt(x*x+y*y+z*z);
    }
    public boolean equals(Object other) {
        return other instanceof PathPoint n && n.hash==hash && n.xCoord==xCoord && n.yCoord==yCoord && n.zCoord==zCoord;
    }
    public int hashCode(){return hash;}
    public boolean isAssigned(){return index>=0;}
    public String toString(){return xCoord+", "+yCoord+", "+zCoord;}
}
