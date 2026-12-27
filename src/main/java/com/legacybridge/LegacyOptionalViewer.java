package com.legacybridge;
import java.util.ArrayList;
import java.lang.reflect.InvocationTargetException;


public final class LegacyOptionalViewer {
    private LegacyOptionalViewer(){}
    public static ArrayList<?> hmiTabs(){
        LegacyClassLoader loader=LegacyClassLoader.sharedOrNull();
        if(loader==null)return new ArrayList<>();
        final Class<?> hmi;
        try{hmi=Class.forName("mod_HowManyItems",false,loader);}
        catch(ClassNotFoundException absent){return new ArrayList<>();}
        try{return (ArrayList<?>)hmi.getMethod("getTabs").invoke(null);}
        catch(InvocationTargetException failed){
            Throwable cause=failed.getCause();
            if(cause instanceof RuntimeException runtime)throw runtime;
            if(cause instanceof Error error)throw error;
            throw new IllegalStateException(cause);
        }catch(ReflectiveOperationException failed){throw new IllegalStateException(failed);}
    }
}
