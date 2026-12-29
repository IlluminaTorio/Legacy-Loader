package com.legacybridge;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.item.Item;
import net.minecraft.core.world.World;
import net.minecraft.server.entity.player.PlayerServer;


public final class LegacyAetherCloudServer {
    private static final String SOURCE="ce61528130eda2482d65ee0a6c50e810688563d2dc51acefd8076b0d2498d2b9";
    private static LegacyModContainer cachedOwner;
    private static Support cached;
    private record Support(Method current,Method room,Method smoke,Method die,Constructor<?> create,Item blue,Item gold){}
    private LegacyAetherCloudServer(){}
    private static synchronized Support support(){
        LegacyModContainer owner=BridgeRuntime.ownerOfClass("mod_Aether");
        if(owner==cachedOwner)return cached;
        cachedOwner=owner;cached=null;
        try{
            if(owner==null||!SOURCE.equals(LegacyArchiveCache.fingerprint(owner.jar.toPath())))return null;
            Class<?> cloud=Class.forName("EntityCloudParachute",true,owner.classLoader),items=Class.forName("AetherItems",true,owner.classLoader);
            Item blue=(Item)LegacyContentRegistry.itemOf(items.getField("CloudParachute").get(null)).btaItem;
            Item gold=(Item)LegacyContentRegistry.itemOf(items.getField("CloudParachuteGold").get(null)).btaItem;
            cached=new Support(cloud.getMethod("getCloudBelongingToEntity",Mob.class),cloud.getMethod("entityHasRoomForCloud",World.class,Mob.class),cloud.getMethod("doCloudSmoke",World.class,Mob.class),cloud.getMethod("die"),cloud.getConstructor(World.class,Mob.class,boolean.class),blue,gold);
            return cached;
        }catch(ReflectiveOperationException|java.io.IOException|RuntimeException|LinkageError bad){Logger.warn("[aether] dedicated original cloud unavailable: "+bad);return null;}
    }
    private record Lifetime(java.lang.reflect.Field owner,Method die){}
    private static final ClassValue<Lifetime> LIFETIME=new ClassValue<>(){
        @Override protected Lifetime computeValue(Class<?> c){try{var f=c.getDeclaredField("entityUsing");f.setAccessible(true);return new Lifetime(f,c.getMethod("die"));}catch(ReflectiveOperationException|RuntimeException bad){return null;}}
    };



    public static boolean keepTick(Entity cloud){
        if(cloud.isRemoved())return false;
        Lifetime l=LIFETIME.get(cloud.getClass());if(l==null)return true;
        try{
            Object a=l.owner.get(cloud);if(!(a instanceof Entity e))return true;
            boolean gone=e.isRemoved()||!e.isAlive()||e.world!=cloud.world;
            if(e instanceof PlayerServer p)gone|=p.mcServer==null||p.mcServer.playerList==null||!p.mcServer.playerList.playerEntities.contains(p);
            if(!gone)return true;
            l.die.invoke(cloud);return false;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[aether] original cloud owner cleanup unavailable: "+failure);return true;}
    }



    public static void discardMapped(PlayerServer p,boolean staleWorldOnly){
        Support s=support();if(s==null)return;
        try{Object prior=s.current.invoke(null,p);if(prior instanceof Entity e&&(!staleWorldOnly||e.world!=p.world))s.die.invoke(e);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError bad){Logger.warn("[aether] source cloud detach unavailable: "+bad);}
    }
    public static boolean beforeVoid(PlayerServer p){
        Support s=support();if(s==null)return false;
        try{Object prior=s.current.invoke(null,p);if(prior instanceof Entity e&&!e.isRemoved()&&e.world==p.world){s.die.invoke(e);return true;}}catch(ReflectiveOperationException|RuntimeException|LinkageError bad){Logger.warn("[aether] original active cloud transition unavailable: "+bad);}
        return false;
    }
    public static void afterVoid(PlayerServer p,boolean priorBlue){
        Support s=support();if(s==null||p.dimension!=0)return;
        try{
            if(priorBlue){if(room(s,p))spawn(s,p,false,32);return;}


            for(int i=0;i<p.inventory.mainInventory.length;i++){
                var stack=p.inventory.mainInventory[i];if(stack==null||stack.getItem()!=s.blue||stack.stackSize<=0)continue;
                if(--stack.stackSize<=0)p.inventory.setItem(i,null);else p.inventory.setItem(i,stack);
                if(room(s,p))spawn(s,p,false,32);
                p.broadcastFullState(p.inventoryMenu);return;
            }

            for(int i=0;i<p.inventory.getContainerSize();i++){
                var stack=p.inventory.getItem(i);if(stack==null||stack.getItem()!=s.gold||stack.stackSize<=0||!room(s,p))continue;
                spawn(s,p,true,1);stack.damageItem(1,p);p.inventory.setItem(i,stack.stackSize<=0?null:stack);
            }
            p.broadcastFullState(p.inventoryMenu);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){Logger.warn("[aether] original dedicated auto-cloud failed: "+bad);}
    }
    private static boolean room(Support s,PlayerServer p)throws ReflectiveOperationException{return (Boolean)s.room.invoke(null,p.world,p);}
    private static void spawn(Support s,PlayerServer p,boolean gold,int smoke)throws ReflectiveOperationException{
        for(int i=0;i<smoke;i++)s.smoke.invoke(null,p.world,p);
        com.legacybridge.bridge.LegacyEngineBridge.playSoundAtEntity(p.world,p,"cloud",1f,p.world.rand.nextFloat()*.1f+.95f);
        Entity cloud=(Entity)s.create.newInstance(p.world,p,gold);
        if(!p.world.entityJoinedWorld(cloud))s.die.invoke(cloud);
    }
}
