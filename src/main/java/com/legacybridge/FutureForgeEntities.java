package com.legacybridge;
import forge.EntityTrackerInfo;
import forge.NetworkMod;
import net.minecraft.core.entity.Entity;
import java.util.LinkedHashMap;
import java.util.Map;



public final class FutureForgeEntities {
    private FutureForgeEntities(){}
    private static final Map<Class<?>,EntityTrackerInfo> types=new LinkedHashMap<>();
    public static synchronized boolean register(Class<?> type,NetworkMod mod,int id,int range,int frequency,boolean velocity){
        if(type==null||mod==null||!Entity.class.isAssignableFrom(type)||types.containsKey(type))return false;
        EntityTrackerInfo info=new EntityTrackerInfo(mod,id,range,frequency,velocity);
        types.put(type,info);
        BridgeRuntime.shimRegisterEntityID(mod.getClass().getClassLoader(),type,type.getSimpleName(),id);
        return true;
    }
    public static synchronized EntityTrackerInfo info(Entity e,boolean supers){
        if(e==null)return null;
        for(var entry:types.entrySet())
            if(entry.getKey()==e.getClass()||supers&&entry.getKey().isInstance(e))return entry.getValue();
        return null;
    }
    public static synchronized EntityTrackerInfo exact(Class<?> type){return types.get(type);}
}
