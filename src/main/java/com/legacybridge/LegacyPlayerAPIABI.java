package com.legacybridge;

import com.legacybridge.bridge.LegacyEntityBridge;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Random;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.src.Material;




public final class LegacyPlayerAPIABI {
    private LegacyPlayerAPIABI() {}
    private static final class State {
        static final Field RANDOM = randomField();
        static Field randomField() {
            try {
                Field field = Entity.class.getDeclaredField("random");
                field.setAccessible(true);
                return field;
            } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); }
        }
        static final MethodHandle JUMP = playerMethod("jump",MethodType.methodType(void.class));
        static final MethodHandle FALL = playerMethod("causeFallDamage",MethodType.methodType(void.class,float.class));
        static MethodHandle playerMethod(String name,MethodType type) {
            try { return MethodHandles.privateLookupIn(Player.class,MethodHandles.lookup()).findVirtual(Player.class,name,type); }
            catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); }
        }
    }

    private static final class ClientParent {
        static final MethodHandle UPDATE = updateHandle();
        static MethodHandle updateHandle() {
            try {
                Class<?> local=Class.forName("net.minecraft.client.entity.player.PlayerLocal");
                return MethodHandles.privateLookupIn(local,MethodHandles.lookup())
                        .findSpecial(Player.class,"updateAI",MethodType.methodType(void.class),local);
            } catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); }
        }
    }
    public static boolean getSleeping(Player p) { return p.isPlayerSleeping(); }
    public static boolean getJumping(Player p) { return p.isJumping(); }
    public static float getFallDistance(Player p) { return p.fallDistance; }
    public static Random getRandom(Player p) {
        try { return (Random) State.RANDOM.get(p); }
        catch (IllegalAccessException e) { throw new IllegalStateException("native player random",e); }
    }
    public static void setFallDistance(Player p,float value) { p.fallDistance=value; }

    public static void setYSize(Player p,float value) { p.ySlideOffset=value; }
    public static void setMoveForward(Player p,float value) { LegacyEntityBridge.moveForward(p,value); }
    public static void setMoveStrafing(Player p,float value) { LegacyEntityBridge.moveStrafing(p,value); }
    public static void setIsJumping(Player p,boolean value) {
        try { LegacyEntityBridge.setJumping(p,value); }
        catch (IllegalAccessException e) { throw new IllegalStateException("native player jump input",e); }
    }
    public static void superUpdatePlayerActionState(Player p) {



        try { ClientParent.UPDATE.invoke(p); }
        catch (Throwable e) { throw new IllegalStateException("native parent updateAI",e); }
    }
    public static void superMoveEntity(Player p,double x,double y,double z) { LegacyPlayerAPIMovement.superMove(p,x,y,z); }
    public static void doFall(Player p,float distance) {
        try { State.FALL.invoke(p,distance); }
        catch (Throwable e) { throw new IllegalStateException("native fall action",e); }
    }
    public static void doJump(Player p) {
        try { State.JUMP.invoke(p); }
        catch (Throwable e) { throw new IllegalStateException("native jump action",e); }
    }
    public static float superGetEntityBrightness(Player p,float partial) { return p.getBrightness(partial); }
    public static boolean superIsInsideOfMaterial(Player p,Material material) { return LegacyEntityBridge.isInsideOfMaterial(p,material); }
    public static void superMoveFlying(Player p,float strafe,float forward,float speed) { p.moveRelative(strafe,forward,speed); }
}
