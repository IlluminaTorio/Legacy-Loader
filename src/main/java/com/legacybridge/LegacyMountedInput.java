package com.legacybridge;

import java.lang.reflect.Field;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;



public final class LegacyMountedInput {
    private LegacyMountedInput(){}
    public static final String CHANNEL="LL:MountedInput";
    private static final String AETHER="ce61528130eda2482d65ee0a6c50e810688563d2dc51acefd8076b0d2498d2b9";
    public record Input(float forward,float strafe,boolean jump){
        public static final Input ZERO=new Input(0,0,false);
    }
    private static final ClassValue<Boolean> SOURCE=new ClassValue<>(){
        @Override protected Boolean computeValue(Class<?> c){
            if(!(c.getClassLoader() instanceof LegacyClassLoader)||!LegacyMountedInputRemap.names(c.getName()))return false;
            try{var owner=BridgeRuntime.ownerOfClass(c.getName());return owner!=null&&owner.jar!=null&&AETHER.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath()));}
            catch(java.io.IOException|RuntimeException e){return false;}
        }
    };
    public static boolean supported(Entity e){return e!=null&&SOURCE.get(e.getClass());}
    public static void clear(Entity rider){if(rider!=null&&rider.world!=null&&!rider.world.isClientSide&&net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER)LegacyMountedInputServer.clear(rider);}
    private static final class NativeFields {
        static final Field FORWARD=field("moveForward"),STRAFE=field("moveStrafing"),JUMP=field("isJumping");
        static Field field(String n){try{Field f=Mob.class.getDeclaredField(n);f.setAccessible(true);return f;}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
        static float number(Field f,Mob m){try{return f.getFloat(m);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
        static boolean flag(Field f,Mob m){try{return f.getBoolean(m);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
    }
    private static Input authoritative(Mob actor){
        return net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER?LegacyMountedInputServer.read(actor):null;
    }
    public static float forward(Mob actor){Input i=authoritative(actor);return i==null?NativeFields.number(NativeFields.FORWARD,actor):i.forward();}
    public static float strafe(Mob actor){Input i=authoritative(actor);return i==null?NativeFields.number(NativeFields.STRAFE,actor):i.strafe();}
    public static boolean jump(Mob actor){Input i=authoritative(actor);return i==null?NativeFields.flag(NativeFields.JUMP,actor):i.jump();}
}
