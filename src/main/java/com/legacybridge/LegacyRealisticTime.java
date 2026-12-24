package com.legacybridge;

import net.minecraft.core.world.World;

                                                                                 
                                                                        
public final class LegacyRealisticTime {
    private static volatile Object provider;
    private static java.lang.reflect.Method angle;
    private static java.lang.reflect.Field enabled;
    private static boolean warned;
    public static boolean install(Object mod){
        if(provider!=null)return true;
        try{
            Class<?> type=mod.getClass();
            Class<?> source=Class.forName("WorldProviderRealistic",true,type.getClassLoader());
            Object o=source.getConstructor(type).newInstance(mod);
            angle=source.getMethod("calculateCelestialAngle",long.class,float.class);
            enabled=type.getField("is_enabled");
            provider=o;
        }catch(Throwable e){if(!warned){warned=true;Logger.warn("[RealisticTime] original provider not available: "+e);}}
        return true;
    }
    public static Float angle(World w,long tick,float partial){
        Object o=provider;
        if(o==null||w==null||w.getDimension()==null||w.getDimension().id!=0)return null;
        try{
            if(!enabled.getBoolean(null))return null;
            return ((Number)angle.invoke(o,tick,partial)).floatValue();
        }catch(Throwable e){if(!warned){warned=true;Logger.warn("[RealisticTime] original celestial callback failed: "+e);}return null;}
    }
}
