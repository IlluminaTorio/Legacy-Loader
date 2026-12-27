package com.legacybridge;

import net.minecraft.src.IBlockAccess;










public final class LegacyTerrainLight {
    private static final ThreadLocal<Scope> CURRENT=new ThreadLocal<>();
    private LegacyTerrainLight(){}
    public static Scope begin(IBlockAccess access,int x,int y,int z){
        Scope scope=new Scope(access,x,y,z,CURRENT.get());
        CURRENT.set(scope);
        return scope;
    }
    public static boolean includes(IBlockAccess access,int x,int y,int z){
        Scope scope=CURRENT.get();
        return scope!=null && scope.access==access && scope.x==x && scope.y==y && scope.z==z;
    }
    public static final class Scope implements AutoCloseable{
        private final IBlockAccess access;
        private final int x,y,z;
        private final Scope prior;
        private Scope(IBlockAccess access,int x,int y,int z,Scope prior){
            this.access=access;this.x=x;this.y=y;this.z=z;this.prior=prior;
        }
        @Override public void close(){
            if(prior==null) CURRENT.remove(); else CURRENT.set(prior);
        }
    }
}
