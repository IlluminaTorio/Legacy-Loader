package com.legacybridge.bridge;

import com.legacybridge.Logger;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.core.entity.vehicle.EntityMinecart;



public final class LegacyMinecartRecorderBridge {
    private LegacyMinecartRecorderBridge() {}
    public static void attach(EntityMinecart cart,Object recorder){
        if(cart==null||recorder==null||!"MinecartSpeedRecorder".equals(recorder.getClass().getName())||!(cart instanceof LegacyMinecartMotionObserver.Attachment target))return;
        try{target.legacybridge$observeMinecart(new Adapter(recorder));}
        catch(ReflectiveOperationException|LinkageError failure){Logger.warn("[minecart recorder] original observer API unavailable: "+failure);}
    }
    private static final class Adapter implements LegacyMinecartMotionObserver {
        final Object recorder; final Method cartMethod,update; final Constructor<?> pos,speed;
        Adapter(Object recorder)throws ReflectiveOperationException{
            this.recorder=recorder;Class<?> c=recorder.getClass();ClassLoader cl=c.getClassLoader();
            Class<?> p=Class.forName(c.getName()+"$Pos",false,cl),s=Class.forName(c.getName()+"$Speed",false,cl);
            cartMethod=c.getMethod("getCart");update=c.getMethod("onCartTickUpdate",p,s);
            pos=p.getConstructor(double.class,double.class);speed=s.getConstructor(double.class,double.class,double.class,double.class);
        }
        @Override public boolean onMotion(EntityMinecart cart,double fromX,double fromZ,double requestedX,double requestedZ,double limitedX,double limitedZ){
            try{
                if(cartMethod.invoke(recorder)!=cart)return false;
                update.invoke(recorder,pos.newInstance(fromX,fromZ),speed.newInstance(requestedX,requestedZ,limitedX,limitedZ));
                return cartMethod.invoke(recorder)==cart;
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                Logger.warn("[minecart recorder] original observer detached after callback failure: "+failure);return false;
            }
        }
    }
}
