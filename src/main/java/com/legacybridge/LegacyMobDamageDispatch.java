package com.legacybridge;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.util.helper.DamageType;

                                                                               
                                                                               
                                                                              
                                                                                
                                                                             
public final class LegacyMobDamageDispatch {
    private LegacyMobDamageDispatch(){}
    private static final class Frame {final DamageType type;Boolean applied;Frame(DamageType t){type=t;}}
    private static final ThreadLocal<IdentityHashMap<Entity,Frame>> ACTIVE=ThreadLocal.withInitial(IdentityHashMap::new);
    private static final Set<String> warned=Collections.synchronizedSet(new HashSet<>());
    private static final ClassValue<Optional<Method>> CALLBACK=new ClassValue<>(){
        @Override protected Optional<Method> computeValue(Class<?> type){
            if(!(type.getClassLoader() instanceof LegacyClassLoader)||net.minecraft.src.hook.EntityLivingHook.class.isAssignableFrom(type))return Optional.empty();
            for(Class<?> c=type;c!=null&&c.getClassLoader() instanceof LegacyClassLoader;c=c.getSuperclass())try{
                Method m=c.getDeclaredMethod("attackEntityFrom",Entity.class,int.class);
                if(m.getReturnType()==boolean.class&&!Modifier.isStatic(m.getModifiers())){m.setAccessible(true);return Optional.of(m);}
            }catch(NoSuchMethodException ignored){}catch(RuntimeException inaccessible){return Optional.empty();}
            return Optional.empty();
        }
    };
                                                                                  
    public static Boolean dispatch(Mob self,Entity source,int amount,DamageType type){
        Optional<Method> callback=CALLBACK.get(self.getClass());if(callback.isEmpty())return null;
        var active=ACTIVE.get();if(active.containsKey(self))return null;
        Frame frame=new Frame(type);active.put(self,frame);
        LegacyModContainer owner=BridgeRuntime.ownerOfClass(callback.get().getDeclaringClass().getName());
        try{
            if(owner!=null)BridgeRuntime.pushOwner(owner);
            return (Boolean)callback.get().invoke(self,source,amount);
        }catch(Throwable failure){
            Throwable cause=failure instanceof InvocationTargetException e&&e.getCause()!=null?e.getCause():failure;
            if(warned.add(self.getClass().getName()))Logger.warn("[entity] original damage callback failed "+self.getClass().getName()+": "+cause);
            return frame.applied;                                                        
        }finally{
            if(owner!=null)BridgeRuntime.popOwner();active.remove(self);if(active.isEmpty())ACTIVE.remove();
        }
    }
    public static DamageType typeFor(Entity e){Frame f=ACTIVE.get().get(e);return f==null?DamageType.GENERIC:f.type;}
    public static void recordNativeResult(Entity e,boolean applied){Frame f=ACTIVE.get().get(e);if(f!=null)f.applied=applied;}
}
