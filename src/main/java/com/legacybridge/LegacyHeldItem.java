package com.legacybridge;

import java.lang.reflect.Method;
import java.util.*;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;




public final class LegacyHeldItem {
    private static final Map<Class<?>,Optional<Method>> GETTERS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final ThreadLocal<Set<Mob>> ACTIVE=ThreadLocal.withInitial(()->Collections.newSetFromMap(new IdentityHashMap<>()));
    private LegacyHeldItem(){}
    public static net.minecraft.core.item.ItemStack nativeStack(net.minecraft.src.ItemStack stack){return stack==null?null:stack.toCore();}
    private static Optional<Method> find(Class<?> type){
        for(Class<?> c=type;c!=null&&c.getClassLoader() instanceof LegacyClassLoader;c=c.getSuperclass()){
            Method nativeFallback=null;
            for(Method m:c.getDeclaredMethods())if((m.getName().equals("getHeldItem")||m.getName().equals("r_"))&&
                    m.getParameterCount()==0&&!java.lang.reflect.Modifier.isStatic(m.getModifiers())&&
                    (m.getReturnType()==net.minecraft.src.ItemStack.class||m.getReturnType()==net.minecraft.core.item.ItemStack.class)){
                try{m.setAccessible(true);if(m.getReturnType()==net.minecraft.src.ItemStack.class)return Optional.of(m);nativeFallback=m;}catch(RuntimeException denied){}
            }
            if(nativeFallback!=null)return Optional.of(nativeFallback);
        }
        return Optional.empty();
    }
    public static net.minecraft.src.ItemStack get(Mob mob){
        if(mob==null)return null;
        if(mob instanceof Player p)return net.minecraft.src.ItemStack.of(p.getCurrentEquippedItem());
        var m=GETTERS.computeIfAbsent(mob.getClass(),LegacyHeldItem::find);
        if(m.isEmpty())return null;
        var active=ACTIVE.get();if(!active.add(mob))return null;
        try{
            Object v=m.get().invoke(mob);
            if(v instanceof net.minecraft.src.ItemStack stack)return stack;
            if(v instanceof net.minecraft.core.item.ItemStack stack)return net.minecraft.src.ItemStack.of(stack);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        finally{active.remove(mob);if(active.isEmpty())ACTIVE.remove();}
        return null;
    }
}
