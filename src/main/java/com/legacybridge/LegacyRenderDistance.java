package com.legacybridge;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.entity.Entity;

public final class LegacyRenderDistance {
    private LegacyRenderDistance(){}
    private record Callback(MethodHandle handle,AtomicBoolean warned){}
    private static final Callback NONE=new Callback(null,new AtomicBoolean());
    private static final ClassValue<Callback> OVERRIDE=new ClassValue<>(){
        @Override protected Callback computeValue(Class<?> type){
            if(!(type.getClassLoader() instanceof LegacyClassLoader))return NONE;
            for(Class<?> c=type;c!=null&&c.getClassLoader() instanceof LegacyClassLoader;c=c.getSuperclass()){
                try{
                    var modern=c.getDeclaredMethod("shouldRenderAtSqrDistance",double.class,double.class);
                    if(!Modifier.isStatic(modern.getModifiers())&&!Modifier.isPrivate(modern.getModifiers())&&modern.getReturnType()==boolean.class)return NONE;
                }catch(NoSuchMethodException absent){}catch(RuntimeException inaccessible){return NONE;}
            }
            for(Class<?> c=type;c!=null&&c.getClassLoader() instanceof LegacyClassLoader;c=c.getSuperclass())try{
                var method=c.getDeclaredMethod("isInRangeToRenderDist",double.class);
                if(method.getReturnType()!=boolean.class||Modifier.isStatic(method.getModifiers())||!Modifier.isPublic(method.getModifiers()))continue;
                var handle=MethodHandles.publicLookup().unreflect(method).asType(MethodType.methodType(boolean.class,Entity.class,double.class));
                return new Callback(handle,new AtomicBoolean());
            }catch(NoSuchMethodException absent){}catch(IllegalAccessException|RuntimeException inaccessible){return NONE;}
            return NONE;
        }
    };
    public static Boolean override(Entity entity,double squaredDistance,double viewDistanceModifier){
        if(!(entity.getClass().getClassLoader() instanceof LegacyClassLoader)||!(viewDistanceModifier>0)||!Double.isFinite(viewDistanceModifier))return null;
        Callback callback=OVERRIDE.get(entity.getClass());if(callback.handle==null)return null;
        double scaled=squaredDistance/(viewDistanceModifier*viewDistanceModifier);
        try{return (boolean)callback.handle.invokeExact(entity,scaled);}catch(Throwable failure){
            if(callback.warned.compareAndSet(false,true))Logger.warn("[entity] original render-distance callback failed "+entity.getClass().getName()+": "+failure);
            return null;
        }
    }
}
