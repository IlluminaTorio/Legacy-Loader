package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.world.World;




public final class LegacyEntityFactory {
    private LegacyEntityFactory(){}
    private static final java.util.Set<String> REPORTED=new java.util.LinkedHashSet<>();


    public static Entity constructRegistered(Class<?> type,World world,boolean declaredAssignable,String mapping){
        if(type==null||world==null||!Entity.class.isAssignableFrom(type))return null;
        try {
            java.lang.reflect.Constructor<?> chosen=null;
            if(declaredAssignable){
                for(var c:type.getDeclaredConstructors()){Class<?>[] p=c.getParameterTypes();if(p.length==1&&p[0].isInstance(world)){chosen=c;break;}}
                if(chosen==null)throw new NoSuchMethodException(type.getName()+"(World)");chosen.setAccessible(true);
            }else chosen=type.getConstructor(World.class);
            return (Entity)chosen.newInstance(world);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure;
            for(int i=0;i<16&&(cause instanceof java.lang.reflect.InvocationTargetException||cause instanceof java.lang.reflect.UndeclaredThrowableException||cause instanceof ExceptionInInitializerError)&&cause.getCause()!=null&&cause.getCause()!=cause;i++)cause=cause.getCause();
            if(cause instanceof VirtualMachineError fatal)throw fatal;if(cause instanceof ThreadDeath fatal)throw fatal;
            if(cause instanceof InterruptedException)Thread.currentThread().interrupt();
            String key=mapping+"|"+type.getName()+"|"+cause.getClass().getName();boolean report;
            synchronized(REPORTED){report=REPORTED.size()<128&&REPORTED.add(key);}
            if(report)Logger.error("[entity] source factory failed for "+mapping+" ("+type.getName()+")",cause);
            return null;
        }
    }
    @SuppressWarnings("unchecked")
    private static Entity fromClass(Class<?> clazz,World world){
        if(clazz==null||world==null||!Entity.class.isAssignableFrom(clazz))return null;
        Class<? extends Entity> type=(Class<? extends Entity>)clazz;
        return EntityDispatcher.getInstance().createEntityInWorld(type,world);
    }
    public static Entity createByName(String name,World world){
        if(name==null||world==null)return null;
        Class<?> clazz=LegacyEntityRegistry.byLegacyName(name);
        if(clazz!=null){Entity e=fromClass(clazz,world);if(e!=null)return e;}
        return EntityDispatcher.getInstance().createEntityInWorld(name,world);
    }
    public static Entity createById(int id,World world){
        var entries=LegacyEntityRegistry.entities();
        var owner=BridgeRuntime.owner(null);
        if(owner!=null)for(int i=entries.size()-1;i>=0;i--){var e=entries.get(i);if(e.legacyId==id&&e.registered&&owner.id.equals(e.modId))return fromClass(e.entityClass,world);}
        for(int i=entries.size()-1;i>=0;i--){var e=entries.get(i);if(e.legacyId==id&&e.registered)return fromClass(e.entityClass,world);}
        return fromClass(EntityDispatcher.Legacy.getClassFromID(id),world);
    }
    public static Entity createFromNbt(CompoundTag tag,World world){
        if(tag==null||world==null)return null;
        Entity e=createByName(tag.getStringOrDefault("id",""),world);
        if(e!=null)e.load(tag);
        return e;
    }
    public static int getId(Entity entity){
        if(entity==null)return 0;var entries=LegacyEntityRegistry.entities();
        for(int i=entries.size()-1;i>=0;i--){var e=entries.get(i);if(e.entityClass==entity.getClass()&&e.registered)return e.legacyId;}
        return EntityDispatcher.Legacy.getEntityID(entity);
    }
    public static String getName(Entity entity){
        if(entity==null)return null;var entries=LegacyEntityRegistry.entities();
        for(int i=entries.size()-1;i>=0;i--){var e=entries.get(i);if(e.entityClass==entity.getClass()&&e.registered)return e.name;}
        return EntityDispatcher.Legacy.getEncodeId(entity);
    }
}
