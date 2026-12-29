package com.legacybridge;

import java.lang.reflect.Method;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;


public final class LegacyAetherWhirlyRemoteVisuals {
    private LegacyAetherWhirlyRemoteVisuals(){}
    private static final class State {boolean smoke,failed; State(boolean s){smoke=s;}}
    private static final ClassValue<Method> VISUAL=new ClassValue<>(){
        @Override protected Method computeValue(Class<?> c){try{return c.getMethod("legacybridge$remoteWhirlyParticles",boolean.class);}catch(NoSuchMethodException|LinkageError absent){return null;}}
    };
    static void mode(Entity e,boolean smoke){
        if(e instanceof LegacyEntityState a){Object old=a.lb$legacyAttachment(State.class);if(old instanceof State s)s.smoke=smoke;else a.lb$setLegacyAttachment(State.class,new State(smoke));}
    }
    public static void tick(Mob e){
        if(!e.getClass().getName().equals("Whirly")||!com.legacybridge.bridge.LegacyEngineBridge.spIsRemote(e.world)||!e.isAlive()||!(e instanceof LegacyEntityState a))return;
        Object old=a.lb$legacyAttachment(State.class);if(!(old instanceof State s)||s.failed)return;
        Method m=VISUAL.get(e.getClass());if(m==null)return;
        try{m.invoke(e,s.smoke);}catch(ReflectiveOperationException|RuntimeException|LinkageError failure){s.failed=true;Logger.warn("[aether] remote original Whirly visual unavailable: "+failure);}
    }
}
