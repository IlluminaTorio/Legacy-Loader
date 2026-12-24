package com.legacybridge;

import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.core.entity.Mob;

   
                                                                          
                                                                           
                                                                          
                                                                      
                                                                        
   
public final class LegacyEntityTextureSelector {
    private record Callback(Method method,boolean verifyOwned){}
    private static final Map<Class<?>,List<Callback>> CALLBACKS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<String,Boolean> OWNED_IMAGES=new java.util.concurrent.ConcurrentHashMap<>();
    private static final ThreadLocal<Set<Mob>> IN_CALLBACK=ThreadLocal.withInitial(()->Collections.newSetFromMap(new IdentityHashMap<>()));
    private LegacyEntityTextureSelector(){}
    private static List<Callback> callbacks(Class<?> type){
        var out=new ArrayList<Callback>();
        for(String name:List.of("q_","getEntityTexture","p_")){
            for(Class<?> c=type;c!=null&&c.getClassLoader() instanceof LegacyClassLoader;c=c.getSuperclass()){
                try{
                    Method m=c.getDeclaredMethod(name);
                    if(m.getReturnType()==String.class&&!java.lang.reflect.Modifier.isStatic(m.getModifiers())){
                        m.setAccessible(true);out.add(new Callback(m,name.equals("p_")));
                    }
                    break;
                }catch(NoSuchMethodException ignored){}catch(RuntimeException|LinkageError bad){break;}
            }
        }
        return List.copyOf(out);
    }
    private static boolean owned(Mob mob,String path){
        if(!path.toLowerCase(Locale.ROOT).endsWith(".png")||LegacyResources.normalize(path)==null)return false;
        LegacyModContainer owner=BridgeRuntime.ownerOfClass(mob.getClass().getName());
        if(owner==null)return false;
        String key=owner.id+"\t"+path;
        return OWNED_IMAGES.computeIfAbsent(key,k->BridgeRuntime.textures().loadImageForModStrict(owner.id,path)!=null);
    }
    public static boolean inCallback(Mob mob){return IN_CALLBACK.get().contains(mob);}
    public static String select(Mob mob){
        if(mob==null||!(mob.getClass().getClassLoader() instanceof LegacyClassLoader))return null;
        List<Callback> methods=CALLBACKS.computeIfAbsent(mob.getClass(),LegacyEntityTextureSelector::callbacks);
        if(methods.isEmpty())return null;
        Set<Mob> active=IN_CALLBACK.get();
        if(!active.add(mob))return null;
        try{
            for(Callback callback:methods)try{
                Object result=callback.method.invoke(mob);
                if(result instanceof String path&&!path.isBlank()&&(!callback.verifyOwned||owned(mob,path)))return path;
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            return null;
        }finally{active.remove(mob);if(active.isEmpty())IN_CALLBACK.remove();}
    }
}
