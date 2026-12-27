package com.legacybridge.bridge;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.pathfinder.Path;
import org.joml.Vector3dc;
import org.joml.Vector3d;
public final class LegacyEarlyVec3 {
    public double xCoord,yCoord,zCoord;
    private LegacyEarlyVec3(double x,double y,double z){xCoord=x;yCoord=y;zCoord=z;}
    public static LegacyEarlyVec3 createVectorHelper(double x,double y,double z){return createVector(x,y,z);}
    public static LegacyEarlyVec3 createVector(double x,double y,double z){return new LegacyEarlyVec3(x,y,z);}
    public LegacyEarlyVec3 addVector(double x,double y,double z){return createVector(xCoord+x,yCoord+y,zCoord+z);}
    public double squareDistanceTo(double x,double y,double z){double a=xCoord-x,b=yCoord-y,c=zCoord-z;return a*a+b*b+c*c;}
    public LegacyEarlyVec3 subtract(LegacyEarlyVec3 other){return createVector(other.xCoord-xCoord,other.yCoord-yCoord,other.zCoord-zCoord);}
    public LegacyEarlyVec3 crossProduct(LegacyEarlyVec3 other){return createVector(yCoord*other.zCoord-zCoord*other.yCoord,zCoord*other.xCoord-xCoord*other.zCoord,xCoord*other.yCoord-yCoord*other.xCoord);}
    public LegacyEarlyVec3 normalize(){double l=Math.sqrt(xCoord*xCoord+yCoord*yCoord+zCoord*zCoord);return l<1.0E-4?createVector(0,0,0):createVector(xCoord/l,yCoord/l,zCoord/l);}
    public double distanceTo(LegacyEarlyVec3 o){return Math.sqrt(squareDistanceTo(o.xCoord,o.yCoord,o.zCoord));}
    public Vector3dc nativeVector(){return new Vector3d(xCoord,yCoord,zCoord);}
    public static LegacyEarlyVec3 fromNative(Vector3dc v){return v==null?null:createVector(v.x(),v.y(),v.z());}
    public static LegacyEarlyVec3 look(Entity e){return fromNative(e.getViewVector(1.0F));}
    public static LegacyEarlyVec3 pathPos(Path p,Entity e){return fromNative(p.getPos(e));}
}
