package com.legacybridge.bridge;
import net.minecraft.core.world.pos.TilePos;
public final class Legacy73CoordinateWrap {
    private Legacy73CoordinateWrap(){}
    public static Object[] pack(Object[] oldArgs,int firstCoordinate){
        if(oldArgs==null||firstCoordinate<0||firstCoordinate+2>=oldArgs.length
          ||!(oldArgs[firstCoordinate] instanceof Integer x)||!(oldArgs[firstCoordinate+1] instanceof Integer y)||!(oldArgs[firstCoordinate+2] instanceof Integer z))return oldArgs;
        Object[] nativeArgs=new Object[oldArgs.length-2];
        System.arraycopy(oldArgs,0,nativeArgs,0,firstCoordinate);
        nativeArgs[firstCoordinate]=new TilePos(x,y,z);
        System.arraycopy(oldArgs,firstCoordinate+3,nativeArgs,firstCoordinate+1,oldArgs.length-firstCoordinate-3);
        return nativeArgs;
    }
}
