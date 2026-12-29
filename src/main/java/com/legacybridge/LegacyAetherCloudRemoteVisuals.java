package com.legacybridge;

import java.lang.reflect.Field;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;



public final class LegacyAetherCloudRemoteVisuals {
    private LegacyAetherCloudRemoteVisuals(){}
    private record State(int ownerId,boolean gold){}
    private record Access(Field owner,Field gold,Field spawn){}
    private static final ClassValue<Access> ACCESS=new ClassValue<>(){
        @Override protected Access computeValue(Class<?> c){try{return new Access(field(c,"entityUsing"),field(c,"gold"),field(c,"justServerSpawned"));}catch(ReflectiveOperationException|RuntimeException e){return null;}}
    };
    private static Field field(Class<?> c,String n)throws NoSuchFieldException{Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}
    static void state(Entity e,int id,boolean gold){if(e instanceof LegacyEntityState a)a.lb$setLegacyAttachment(State.class,new State(id,gold));}
    public static boolean allowTick(Entity e){
        if(e.world==null||!com.legacybridge.bridge.LegacyEngineBridge.spIsRemote(e.world))return true;
        if(!(e instanceof LegacyEntityState a))return false;
        if(!(a.lb$legacyAttachment(State.class) instanceof State s))return false;
        Entity owner=e.world.getEntityByID(s.ownerId);
        if(!(owner instanceof Mob)||owner.world!=e.world||!owner.isAlive()||owner.isRemoved())return false;
        Access f=ACCESS.get(e.getClass());if(f==null)return false;
        try{if(f.owner.get(e)!=owner){f.owner.set(e,owner);f.spawn.setBoolean(e,false);}f.gold.setBoolean(e,s.gold);return true;}catch(ReflectiveOperationException|RuntimeException bad){return false;}
    }
}
