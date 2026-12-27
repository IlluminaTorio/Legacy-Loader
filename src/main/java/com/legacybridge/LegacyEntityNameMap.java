package com.legacybridge;

import net.minecraft.core.entity.*;
import net.minecraft.core.entity.animal.*;
import net.minecraft.core.entity.monster.*;
import net.minecraft.core.entity.projectile.*;
import net.minecraft.core.entity.vehicle.*;
import java.util.*;





public final class LegacyEntityNameMap {
    private static final Map<String,Class<?>> BETA;
    static {
        Map<String,Class<?>> m=new LinkedHashMap<>();
        m.put("Arrow",ProjectileArrow.class);m.put("Snowball",ProjectileSnowball.class);
        m.put("Item",EntityItem.class);m.put("Painting",EntityPainting.class);
        m.put("Mob",Mob.class);m.put("Monster",MobMonster.class);
        m.put("Creeper",MobCreeper.class);m.put("Skeleton",MobSkeleton.class);
        m.put("Spider",MobSpider.class);m.put("Giant",MobGiant.class);
        m.put("Zombie",MobZombie.class);m.put("Slime",MobSlime.class);
        m.put("Ghast",MobGhast.class);m.put("PigZombie",MobZombiePig.class);
        m.put("Pig",MobPig.class);m.put("Sheep",MobSheep.class);m.put("Cow",MobCow.class);
        m.put("Chicken",MobChicken.class);m.put("Squid",MobSquid.class);m.put("Wolf",MobWolf.class);
        m.put("PrimedTnt",EntityPrimedTNT.class);m.put("FallingSand",EntityFallingBlock.class);
        m.put("Minecart",EntityMinecart.class);m.put("Boat",EntityBoat.class);
        BETA=Collections.unmodifiableMap(m);
    }
    private static final Map<String,Class<?>> VIEW=new AbstractMap<>(){
        @Override public Set<Entry<String,Class<?>>> entrySet(){return Collections.unmodifiableMap(snapshot()).entrySet();}
        @Override public Class<?> get(Object key){return snapshot().get(key);}
        @Override public boolean containsKey(Object key){return snapshot().containsKey(key);}
        @Override public int size(){return snapshot().size();}
        @Override public Class<?> put(String key,Class<?> value){throw new UnsupportedOperationException("Legacy entity name view is read-only");}
        @Override public Class<?> remove(Object key){throw new UnsupportedOperationException("Legacy entity name view is read-only");}
        @Override public void putAll(Map<? extends String,? extends Class<?>> m){throw new UnsupportedOperationException("Legacy entity name view is read-only");}
        @Override public void clear(){throw new UnsupportedOperationException("Legacy entity name view is read-only");}
    };
    private static final Map<Class<?>,String> REVERSE=new AbstractMap<>(){
        @Override public Set<Entry<Class<?>,String>> entrySet(){
            Map<Class<?>,String> result=new LinkedHashMap<>();
            snapshot().forEach((name,type)->result.put(type,name));
            return Collections.unmodifiableMap(result).entrySet();
        }
    };
    public static Map<Class<?>,String> reverseView(){return REVERSE;}
    private LegacyEntityNameMap(){}
    public static Map<String,Class<?>> view(){return VIEW;}
    private static Map<String,Class<?>> snapshot(){
        Map<String,Class<?>> result=new LinkedHashMap<>();
        EntityDispatcher dispatcher=EntityDispatcher.getInstance();if(dispatcher==null)return result;
        Map<?,?> physical=dispatcher.classToEntryMap;
        for(var e:BETA.entrySet())if(physical.containsKey(e.getValue()))result.put(e.getKey(),e.getValue());
        for(var e:LegacyEntityRegistry.entities())if(e!=null&&e.registered&&!e.failed&&e.name!=null&&!e.name.isEmpty()
                &&e.entityClass!=null&&physical.containsKey(e.entityClass))result.put(e.name,e.entityClass);
        return result;
    }
}
