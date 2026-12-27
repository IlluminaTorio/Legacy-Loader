package com.legacybridge;

import java.lang.reflect.Field;
import java.util.IdentityHashMap;
import java.util.ArrayDeque;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;




public final class LegacyPlayerAPIMovement {
    private LegacyPlayerAPIMovement() {}
    private static final Class<?>[] EMPTY=new Class<?>[0], MOVE={double.class,double.class,double.class}, HEADING={float.class,float.class};
    private static final ThreadLocal<IdentityHashMap<Player,Integer>> BYPASS=ThreadLocal.withInitial(IdentityHashMap::new);
    private static final ThreadLocal<IdentityHashMap<Player,Origin>> ORIGINS=ThreadLocal.withInitial(IdentityHashMap::new);
    private static final ThreadLocal<IdentityHashMap<Player,ArrayDeque<Boolean>>> MOVE_STACK=ThreadLocal.withInitial(IdentityHashMap::new);
    private static final ThreadLocal<IdentityHashMap<Player,Boolean>> INPUT_ACTIVE=ThreadLocal.withInitial(IdentityHashMap::new), HEADING_ACTIVE=ThreadLocal.withInitial(IdentityHashMap::new), SNEAK_ACTIVE=ThreadLocal.withInitial(IdentityHashMap::new);
    private record Origin(float offset,double oldYo) {}
    private static boolean local(Player p){
        if(net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return false;
        for(Class<?> c=p.getClass();c!=null;c=c.getSuperclass())if(c.getName().equals("net.minecraft.client.entity.player.PlayerLocal"))return true;
        return false;
    }
    public static boolean active(Player p){
        return local(p)&&!LegacyPlayerBases.bases(p).isEmpty()&&!p.hasNoPhysics()&&!p.isDwarf()
                &&p.vehicle==null&&!p.isPlayerSleeping()&&!p.canSkate()&&!p.isInAcid();
    }
    private static Object smartMoving(Player p){
        for(Object base:LegacyPlayerBases.bases(p))if(base.getClass().getName().equals("net.minecraft.move.SmartMovingPlayerBase"))try{
            return base.getClass().getField("moving").get(base);
        }catch(ReflectiveOperationException e){return null;}
        return null;
    }
    private static float sourceOffset(Object moving){
        if(moving==null)return 0f;
        try{Field f=moving.getClass().getDeclaredField("heightOffset");f.setAccessible(true);return f.getFloat(moving);}
        catch(ReflectiveOperationException e){return 0f;}
    }
    private static boolean beginOrigin(Player p){
        Object moving=smartMoving(p);
        if(moving==null||ORIGINS.get().containsKey(p))return false;
        float offset=sourceOffset(moving);
        if(!Float.isFinite(offset)||offset < -1f||offset > 0f)return false;



        Origin original=new Origin(p.heightOffset,p.yo);ORIGINS.get().put(p,original);
        p.bbHeight=1.8f+offset;p.bb.maxY=p.bb.minY+p.bbHeight;
        p.heightOffset=1.62f;
        p.y=p.bb.minY+p.heightOffset-p.ySlideOffset+offset;
        p.yo=p.yo+1.62f-original.offset()+offset;
        return true;
    }
    private static void endOrigin(Player p,boolean owner){
        if(!owner)return;
        Origin old=ORIGINS.get().remove(p);if(old==null)return;
        p.heightOffset=old.offset();p.yo=old.oldYo();


        p.y=p.bb.minY+p.heightOffset-p.ySlideOffset;
        if(ORIGINS.get().isEmpty())ORIGINS.remove();
    }
    static boolean inLegacyOrigin(Player p){return ORIGINS.get().containsKey(p);}
    public static boolean updateInput(Player p){
        if(!active(p)||INPUT_ACTIVE.get().put(p,Boolean.TRUE)!=null)return false;boolean owner=beginOrigin(p);
        try{return LegacyPlayerBases.override(p,"updatePlayerActionState",EMPTY);}finally{endOrigin(p,owner);INPUT_ACTIVE.get().remove(p);if(INPUT_ACTIVE.get().isEmpty())INPUT_ACTIVE.remove();}
    }
    public static boolean heading(Player p,float strafe,float forward){
        if(!active(p)||HEADING_ACTIVE.get().put(p,Boolean.TRUE)!=null)return false;boolean owner=beginOrigin(p);
        try{return LegacyPlayerBases.override(p,"moveEntityWithHeading",HEADING,strafe,forward);}finally{endOrigin(p,owner);HEADING_ACTIVE.get().remove(p);if(HEADING_ACTIVE.get().isEmpty())HEADING_ACTIVE.remove();}
    }
    public static void beforeUpdate(Player p){if(active(p))LegacyPlayerBases.notify(p,"beforeUpdate",EMPTY);}
    public static void afterUpdate(Player p){if(active(p)){boolean owner=beginOrigin(p);try{LegacyPlayerBases.notify(p,"afterUpdate",EMPTY);}finally{endOrigin(p,owner);}}}
    public static boolean pushOut(Player p,double x,double y,double z){
        if(!active(p))return false;boolean owner=beginOrigin(p);
        try{return LegacyPlayerBases.override(p,"pushOutOfBlocks",MOVE,x,y,z);}finally{endOrigin(p,owner);}
    }
    public static boolean isSneaking(Player p,boolean nativeValue){
        if(!active(p)||SNEAK_ACTIVE.get().put(p,Boolean.TRUE)!=null)return nativeValue;
        try{return LegacyPlayerBases.booleanValue(p,"isSneaking",nativeValue);}finally{SNEAK_ACTIVE.get().remove(p);if(SNEAK_ACTIVE.get().isEmpty())SNEAK_ACTIVE.remove();}
    }
    public static void applySourceHeight(Player p){
        if(!active(p))return;Object moving=smartMoving(p);float offset=sourceOffset(moving);
        if(moving==null||!Float.isFinite(offset)||offset>=0f||offset < -1f)return;
        p.bbHeight=1.8f+offset;p.bb.maxY=p.bb.minY+p.bbHeight;
    }
    private static void popMove(Player p,ArrayDeque<Boolean> stack){
        stack.pop();if(stack.isEmpty())MOVE_STACK.get().remove(p);if(MOVE_STACK.get().isEmpty())MOVE_STACK.remove();
    }
    public static boolean beforeMove(Entity e,double x,double y,double z){
        if(!(e instanceof Player p)||BYPASS.get().containsKey(p))return false;
        ArrayDeque<Boolean> stack=MOVE_STACK.get().get(p);
        if(stack!=null&&!stack.isEmpty()){stack.push(Boolean.FALSE);return false;}
        if(!active(p))return false;
        if(stack==null){stack=new ArrayDeque<>();MOVE_STACK.get().put(p,stack);}
        stack.push(Boolean.TRUE);
        boolean owner=beginOrigin(p);
        try{
            LegacyPlayerBases.notify(p,"beforeMoveEntity",MOVE,x,y,z);
            boolean handled=LegacyPlayerBases.override(p,"moveEntity",MOVE,x,y,z);
            if(handled){LegacyPlayerBases.notify(p,"afterMoveEntity",MOVE,x,y,z);popMove(p,stack);}
            return handled;
        }finally{endOrigin(p,owner);}
    }
    public static void afterMove(Entity e,double x,double y,double z){
        if(!(e instanceof Player p)||BYPASS.get().containsKey(p))return;
        ArrayDeque<Boolean> stack=MOVE_STACK.get().get(p);if(stack==null||stack.isEmpty())return;
        if(!stack.peek()){popMove(p,stack);return;}
        boolean owner=beginOrigin(p);
        try{LegacyPlayerBases.notify(p,"afterMoveEntity",MOVE,x,y,z);}finally{endOrigin(p,owner);popMove(p,stack);}
    }
    public static void superMove(Player p,double x,double y,double z){
        var bypass=BYPASS.get();bypass.put(p,bypass.getOrDefault(p,0)+1);
        try{p.move(x,y,z);}finally{int count=bypass.getOrDefault(p,1)-1;if(count==0)bypass.remove(p);else bypass.put(p,count);if(bypass.isEmpty())BYPASS.remove();}
    }
}
