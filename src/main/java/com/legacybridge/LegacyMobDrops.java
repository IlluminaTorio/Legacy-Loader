package com.legacybridge;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
                                                                     
                                                                         
public final class LegacyMobDrops {
 private LegacyMobDrops(){}
 private static final ClassValue<Optional<Method>> CALLBACK=new ClassValue<>(){
  @Override protected Optional<Method> computeValue(Class<?> type){
   if(!(type.getClassLoader() instanceof LegacyClassLoader))return Optional.empty();
   for(Class<?> c=type;c!=null&&c.getClassLoader() instanceof LegacyClassLoader;c=c.getSuperclass())try{
    Method m=c.getDeclaredMethod("getDropItemId");if(m.getReturnType()==int.class&&!Modifier.isStatic(m.getModifiers())){m.setAccessible(true);return Optional.of(m);}
   }catch(NoSuchMethodException ignored){}catch(RuntimeException e){return Optional.empty();}
   return Optional.empty();
  }
 };
 private static final ClassValue<Field> RANDOM=new ClassValue<>(){
  @Override protected Field computeValue(Class<?> ignored){try{Field f=Entity.class.getDeclaredField("random");f.setAccessible(true);return f;}catch(Exception e){throw new IllegalStateException(e);}}
 };
 public static boolean drop(Mob mob){
  var method=CALLBACK.get(mob.getClass());if(method.isEmpty())return false;
  LegacyModContainer owner=BridgeRuntime.ownerOfClass(method.get().getDeclaringClass().getName());
  try{if(owner!=null)BridgeRuntime.pushOwner(owner);var selected=LegacyDropProvenance.query(()->{try{return (Integer)method.get().invoke(mob);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}});int id=selected.id();if(id<=0)return true;
   Random random=(Random)RANDOM.get(mob.getClass()).get(mob);int count=random.nextInt(3);
   for(int i=0;i<count;i++){var stack=selected.exact()?selected.stack(1,0):new net.minecraft.src.ItemStack(id,1,0).toCore();if(stack!=null)mob.dropItem(stack,0);else Logger.warn("[drops] unresolved legacy mob drop ID "+id);}
   return true;
  }catch(Exception e){Logger.warn("[drops] original beta drop callback failed "+mob.getClass().getName()+": "+e);return false;}
  finally{if(owner!=null)BridgeRuntime.popOwner();}
 }
}
