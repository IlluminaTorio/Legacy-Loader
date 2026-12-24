package com.legacybridge;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

   
                                                                           
                                                                                
                                                                              
                                                                              
                          
   
public final class ReflectionHelper {

    private ReflectionHelper() {
    }

                                                               
    public static Class<?> classForName(String... names) {
        for (String n : names) {
            try {
                return Class.forName(n, false, ReflectionHelper.class.getClassLoader());
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

                                                                                           
    public static Method findStaticMethod(Class<?> owner, String name, Object... args) {
        if (owner == null) return null;
        for (Method m : owner.getDeclaredMethods()) {
            if (!Modifier.isStatic(m.getModifiers())) continue;
            if (!m.getName().equals(name)) continue;
            if (matches(m.getParameterTypes(), args)) return m;
        }
        return null;
    }

                                                                                     
    public static Method findStaticMethodByShape(Class<?> owner, Object... args) {
        if (owner == null) return null;
        List<Method> found = new ArrayList<Method>();
        for (Method m : owner.getDeclaredMethods()) {
            if (!Modifier.isStatic(m.getModifiers())) continue;
            if (matches(m.getParameterTypes(), args)) found.add(m);
        }
        if (found.size() == 1) return found.get(0);
                                                              
        for (Method m : found) {
            if (m.getReturnType() == int.class) return m;
        }
        return found.isEmpty() ? null : found.get(0);
    }

                                                                  
    public static Method findMethod(Class<?> owner, String name, Object... args) {
        if (owner == null) return null;
        for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(name) && matches(m.getParameterTypes(), args)) return m;
            }
        }
        return null;
    }

                                                              
    public static Field findStaticField(Class<?> owner, String name, Class<?> type) {
        if (owner == null) return null;
        for (Field f : owner.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers())) continue;
            if (name != null && !f.getName().equals(name)) continue;
            if (type != null && !type.isAssignableFrom(f.getType())) continue;
            f.setAccessible(true);
            return f;
        }
        return null;
    }

    public static boolean matches(Class<?>[] params, Object[] args) {
        if (params.length != args.length) return false;
        for (int i = 0; i < params.length; i++) {
            Object a = args[i];
            if (a == null) {
                if (params[i].isPrimitive()) return false;
                continue;
            }
            Class<?> p = params[i];
            if (p.isPrimitive()) p = box(p);
            if (!p.isAssignableFrom(a.getClass())) return false;
        }
        return true;
    }

    private static Class<?> box(Class<?> p) {
        if (p == int.class) return Integer.class;
        if (p == long.class) return Long.class;
        if (p == boolean.class) return Boolean.class;
        if (p == float.class) return Float.class;
        if (p == double.class) return Double.class;
        if (p == short.class) return Short.class;
        if (p == byte.class) return Byte.class;
        if (p == char.class) return Character.class;
        return p;
    }

    public static Object invoke(Method m, Object target, Object... args) {
        if (m == null) return null;
        try {
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (Throwable t) {
            Logger.error("invoke failed: " + m, t);
            return null;
        }
    }

                                                          
    public static Field accessible(Field f) {
        if (f != null) {
            f.setAccessible(true);
        }
        return f;
    }

    public static Object getStatic(Field f) {
        if (f == null) return null;
        try {
            return f.get(null);
        } catch (Throwable t) {
            Logger.error("getStatic failed: " + f, t);
            return null;
        }
    }
}
