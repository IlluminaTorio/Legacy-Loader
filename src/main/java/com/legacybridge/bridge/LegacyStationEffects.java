package com.legacybridge.bridge;

import com.legacybridge.LegacyEntityState;
import com.legacybridge.Logger;
import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.entity.Entity;




public final class LegacyStationEffects {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final String EVENT=API+"event.effect.EntityEffectTypeRegistryEvent",NBT="stationapi:effects";
    private static final int LIMIT=256;
    private static volatile Session active;
    private LegacyStationEffects(){}
    private static final class Session{
        final ClassLoader source;
        final Class<?> typeClass,effectClass;
        final Object registry;
        final Field factory,entity;
        final Method create,getType,getIdentifier,get,of,added,removed,tick,ticks,write,read;
        final Set<Class<?>> faulty=Collections.newSetFromMap(new IdentityHashMap<>());
        Session(ClassLoader source)throws ReflectiveOperationException{
            this.source=source;
            typeClass=Class.forName(API+"effect.EntityEffectType",true,source);
            effectClass=Class.forName(API+"effect.EntityEffect",true,source);
            Class<?> register=Class.forName(API+"effect.EntityEffectTypeRegistry",true,source),id=Class.forName(API+"util.Identifier",true,source),factoryType=Class.forName(API+"effect.EntityEffect$Factory",true,source);
            if(typeClass.getClassLoader()!=source||effectClass.getClassLoader()!=source||register.getClassLoader()!=source||factoryType.getClassLoader()!=source||id.getClassLoader()!=source)throw new IllegalStateException("Foreign Station effect classes");
            registry=register.getField("INSTANCE").get(null);factory=typeClass.getField("factory");entity=effectClass.getDeclaredField("entity");entity.setAccessible(true);
            create=factoryType.getMethod("create",Entity.class,int.class);
            getType=effectClass.getMethod("getType");getIdentifier=typeClass.getMethod("getIdentifier");get=register.getMethod("get",id);of=id.getMethod("of",String.class);
            added=effectClass.getMethod("onAdded",boolean.class);removed=effectClass.getMethod("onRemoved");tick=effectClass.getMethod("tick");ticks=effectClass.getMethod("getTicks");
            write=effectClass.getMethod("write",CompoundTag.class);read=effectClass.getMethod("read",CompoundTag.class);
            Logger.info("[stationapi] Original entity effect registry available, entries="+register.getMethod("size").invoke(registry));
        }
        boolean registered(Object type)throws ReflectiveOperationException{
            if(type==null||!typeClass.isInstance(type)||type.getClass().getClassLoader()!=source)return false;
            Object id=getIdentifier.invoke(type);return id!=null&&get.invoke(registry,id)==type;
        }
        Object create(Entity owner,Object type,int time)throws ReflectiveOperationException{
            if(!registered(type))throw new IllegalArgumentException("Unregistered source effect");
            Object effect=create.invoke(factory.get(type),owner,time);
            if(effect==null||!effectClass.isInstance(effect)||effect.getClass().getClassLoader()!=source||entity.get(effect)!=owner||getType.invoke(effect)!=type)throw new IllegalStateException("Invalid original effect factory identity");
            return effect;
        }
        void warn(Object object,Throwable failure){
            Throwable cause=failure instanceof java.lang.reflect.InvocationTargetException i&&i.getCause()!=null?i.getCause():failure;
            if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;
            synchronized(faulty){Class<?> key=object==null?Session.class:object.getClass();if(faulty.add(key))Logger.error("[stationapi] Original entity effect callback failed: "+cause,cause);}
        }
    }
    private record EffectEntry(Object type,Object effect){}
    private static final class State{
        final Session session;
        final Map<Object,Object> effects=new IdentityHashMap<>();
        State(Session s){session=s;}
    }
    static synchronized void install(ClassLoader source)throws ReflectiveOperationException{
        if(active!=null&&active.source==source)return;
        if(!LegacyStationAfterContent.verifiedModule(source,EVENT,"station-effects-api-v0",251427L,"9f73536ad82092e6888e4af24921c3537560ccbe5662981c4d2b5414808de02d"))return;
        if(active!=null)throw new IllegalStateException("Another Station effect source session is active");
        active=new Session(source);
    }
    static synchronized void release(ClassLoader source){if(active!=null&&active.source==source)active=null;}
    private static Entity actual(Object value){if(!(value instanceof Entity e))throw new IllegalArgumentException("Expected native entity");return e;}
    private static boolean authority(Entity e){return e.world!=null&&!LegacyWorldBridge.isRemote(e.world);}
    private static State state(Entity e,Session s,boolean create){
        if(!(e instanceof LegacyEntityState attached))return null;
        Object old=attached.lb$legacyAttachment(LegacyStationEffects.class);
        if(old instanceof State st&&st.session==s)return st;
        if(!create||s==null){if(old!=null)attached.lb$setLegacyAttachment(LegacyStationEffects.class,null);return null;}
        State st=new State(s);attached.lb$setLegacyAttachment(LegacyStationEffects.class,st);return st;
    }
    private static Session requireSource(Class<?> caller){
        Session s=active;if(s==null||caller==null||caller.getClassLoader()!=s.source)throw new IllegalStateException("Original Station effect source not initialized");return s;
    }
    public static void addEffect(Object receiver,Object type,int time,Class<?> caller){
        Entity e=actual(receiver);Session s=requireSource(caller);if(!authority(e))return;
        if(time==0||time<-1)return;
        try{
            Object effect=s.create(e,type,time);State st=state(e,s,true);if(st==null)return;
            synchronized(st){
                if(!st.effects.containsKey(type)&&st.effects.size()>=LIMIT)throw new IllegalStateException("Source effect limit");
                st.effects.put(type,effect);
                try{s.added.invoke(effect,true);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){st.effects.remove(type,effect);throw failure;}
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){s.warn(type,failure);}
    }
    public static void addInfiniteEffect(Object receiver,Object type,Class<?> caller){addEffect(receiver,type,-1,caller);}
    public static Object getEffect(Object receiver,Object type,Class<?> caller){
        Entity e=actual(receiver);Session s=requireSource(caller);State st=state(e,s,false);
        if(st==null)return null;synchronized(st){return st.effects.get(type);}
    }
    public static Collection<?> getEffects(Object receiver,Class<?> caller){
        Entity e=actual(receiver);Session s=requireSource(caller);State st=state(e,s,false);
        if(st==null)return List.of();synchronized(st){return List.copyOf(st.effects.values());}
    }
    public static boolean hasEffect(Object receiver,Object type,Class<?> caller){return getEffect(receiver,type,caller)!=null;}
    public static void removeEffect(Object receiver,Object type,Class<?> caller){
        Entity e=actual(receiver);Session s=requireSource(caller);if(!authority(e))return;
        State st=state(e,s,false);if(st==null)return;
        synchronized(st){Object effect=st.effects.remove(type);if(effect!=null)removed(s,effect);}
    }
    public static void removeAllEffects(Object receiver,Class<?> caller){
        Entity e=actual(receiver);Session s=requireSource(caller);if(!authority(e))return;
        State st=state(e,s,false);if(st==null)return;
        synchronized(st){List<Object> all=new ArrayList<>(st.effects.values());st.effects.clear();for(Object effect:all)removed(s,effect);}
    }
    private static void removed(Session s,Object effect){try{s.removed.invoke(effect);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){s.warn(effect,failure);}}
    public static void tick(Entity e){
        Session s=active;if(s==null||!authority(e))return;
        State st=state(e,s,false);if(st==null)return;
        synchronized(st){List<EffectEntry> snapshot=new ArrayList<>(st.effects.size());st.effects.forEach((type,effect)->snapshot.add(new EffectEntry(type,effect)));for(EffectEntry entry:snapshot){
            if(st.effects.get(entry.type)!=entry.effect)continue;
            try{s.tick.invoke(entry.effect);}
            catch(ReflectiveOperationException|RuntimeException|LinkageError failure){st.effects.remove(entry.type,entry.effect);s.warn(entry.effect,failure);}
        }}
    }
    public static void write(Entity e,CompoundTag tag){
        Session s=active;if(s==null||!authority(e))return;
        State st=state(e,s,false);if(st==null)return;
        ListTag list=new ListTag();
        synchronized(st){for(var entry:st.effects.entrySet())try{
            if(!s.registered(entry.getKey()))continue;
            CompoundTag row=new CompoundTag();s.write.invoke(entry.getValue(),row);
            row.putString("id",String.valueOf(s.getIdentifier.invoke(entry.getKey())));
            row.putInt("ticks",((Number)s.ticks.invoke(entry.getValue())).intValue());list.addTag(row);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){s.warn(entry.getValue(),failure);}}
        if(list.tagCount()>0)tag.putList(NBT,list);
    }
    public static void read(Entity e,CompoundTag tag){
        Session s=active;if(s==null||!authority(e))return;
        State st=state(e,s,tag.containsKey(NBT));if(st==null)return;
        synchronized(st){
            st.effects.clear();if(!tag.containsKey(NBT))return;
            ListTag list=tag.getList(NBT);
            if(list.tagCount()>LIMIT){Logger.warn("[stationapi] Oversized original entity effect list skipped");return;}
            for(int i=0;i<list.tagCount();i++)if(list.tagAt(i) instanceof CompoundTag row)try{
                String id=row.getString("id");if(id.length()>192||!id.matches("[a-z0-9_.-]+:[A-Za-z0-9_./-]+"))continue;
                int time=row.getInteger("ticks");if(time==0||time<-1)continue;
                Object type=s.get.invoke(s.registry,s.of.invoke(null,id));if(type==null||st.effects.containsKey(type))continue;
                Object effect=s.create(e,type,time);s.read.invoke(effect,row);st.effects.put(type,effect);


            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){s.warn(null,failure);}
        }
    }
}
