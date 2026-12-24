package com.legacybridge.bridge;
import net.minecraft.core.entity.monster.MobCreeper;
import java.lang.reflect.Field;
                                                                      
                                                                          
public final class LegacyCreeperCompat {
 private static final Field FUSE=field("timeSinceIgnited"),PREVIOUS=field("lastActiveTime");
 private LegacyCreeperCompat(){}
 private static Field field(String n){try{Field f=MobCreeper.class.getDeclaredField(n);f.setAccessible(true);return f;}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
 private static int get(Field f,MobCreeper m){try{return f.getInt(m);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
 private static void set(Field f,MobCreeper m,int value){try{f.setInt(m,value);}catch(IllegalAccessException e){throw new IllegalStateException(e);}}
 public static int timeSinceIgnited(MobCreeper m){return get(FUSE,m);}
 public static void timeSinceIgnited(MobCreeper m,int value){set(FUSE,m,value);}
 public static int lastActiveTime(MobCreeper m){return get(PREVIOUS,m);}
 public static void lastActiveTime(MobCreeper m,int value){set(PREVIOUS,m,value);}
}
