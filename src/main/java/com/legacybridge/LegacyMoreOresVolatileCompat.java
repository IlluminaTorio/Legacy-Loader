package com.legacybridge;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.Explosion;

                                                                          
                                                                       
                                                                               
public final class LegacyMoreOresVolatileCompat {
    private LegacyMoreOresVolatileCompat(){}
    static boolean authoritative(World world){
        if(world==null)return false;
        for(Class<?> c=world.getClass();c!=null;c=c.getSuperclass()){
            String name=c.getName();
            if(name.equals("net.minecraft.client.world.WorldClientMP"))return false;
            if(name.equals("net.minecraft.client.world.WorldClient"))return true;
        }
        return !world.isClientSide;
    }
    public static boolean spawn(World world,Entity entity){
        return authoritative(world)&&world.entityJoinedWorld(entity);
    }
    public static Explosion explode(World world,Entity source,double x,double y,double z,float size){
        return authoritative(world)?world.createExplosion(source,x,y,z,size):null;
    }
}
