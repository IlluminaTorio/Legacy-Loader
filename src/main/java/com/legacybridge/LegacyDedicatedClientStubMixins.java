package com.legacybridge;

import java.util.*;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;





public final class LegacyDedicatedClientStubMixins {
    private LegacyDedicatedClientStubMixins(){}
    private static Field field(Class<?> type,String name)throws ReflectiveOperationException {
        for(Class<?> c=type;c!=null;c=c.getSuperclass())try{var f=c.getDeclaredField(name);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}
        throw new NoSuchFieldException(name);
    }
    private static boolean ownedStub(String dotted){
        if(!dotted.startsWith("net.minecraft.client."))return false;
        String entry=dotted.replace('.','/')+".class";
        var own=FabricLoader.getInstance().getModContainer("legacybridge");
        return own.isPresent()&&own.get().findPath(entry).isPresent();
    }
    public static void apply(){
        if(FabricLoader.getInstance().getEnvironmentType()!=EnvType.SERVER)return;
        try{
            var env=org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment();
            Object transformer=env.getActiveTransformer();if(transformer==null)return;
            Object processor=field(transformer.getClass(),"processor").get(transformer);
            Collection<?> configs=(Collection<?>)field(processor.getClass(),"configs").get(processor);
            for(Object config:configs){
                var getName=config.getClass().getMethod("getName");getName.setAccessible(true);Object name=getName.invoke(config);if(String.valueOf(name).startsWith("legacybridge."))continue;
                @SuppressWarnings("unchecked") Map<String,?> mapping=(Map<String,?>)field(config.getClass(),"mixinMapping").get(config);
                @SuppressWarnings("unchecked") Set<String> unhandled=(Set<String>)field(config.getClass(),"unhandledTargets").get(config);
                for(String target:new ArrayList<>(mapping.keySet()))if(ownedStub(target)){
                    mapping.remove(target);unhandled.remove(target);Logger.info("[dedicated] native absent client stub excluded from foreign mixin target: "+name+" -> "+target);
                }
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){Logger.warn("[dedicated] client-stub mixin separation unavailable: "+bad);}
    }
}
