package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.world.World;

                                                                      
                                                                         
                                                                           
public final class LegacyEntityFactory {
    private LegacyEntityFactory(){}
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
