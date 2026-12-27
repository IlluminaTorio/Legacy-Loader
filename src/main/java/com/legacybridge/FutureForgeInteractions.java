package com.legacybridge;

import forge.IEntityInteractHandler;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Set;
import java.util.Collections;
import java.util.IdentityHashMap;



public final class FutureForgeInteractions {
    private FutureForgeInteractions(){}
    private record Registration(IEntityInteractHandler handler,LegacyModContainer owner){}
    private static final CopyOnWriteArrayList<Registration> handlers=new CopyOnWriteArrayList<>();
    private static final Set<IEntityInteractHandler> failed=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    public static void register(IEntityInteractHandler handler){
        if(handler==null)return;
        var owner=BridgeRuntime.owner(handler.getClass().getClassLoader());
        handlers.add(new Registration(handler,owner));
    }
    public static boolean allow(Player player,Entity target,boolean attack){
        if(handlers.isEmpty()||player==null||target==null)return true;
        for(var r:handlers){
            if(failed.contains(r.handler())||r.owner()!=null&&!r.owner().active())continue;
            if(r.owner()!=null)BridgeRuntime.pushOwner(r.owner());
            try{if(!r.handler().onEntityInteract(player,target,attack))return false;}
            catch(RuntimeException|LinkageError failure){
                if(failed.add(r.handler()))Logger.warn("[forge] entity interaction handler disabled after failure: "+r.handler().getClass().getName()+": "+failure);
            }finally{if(r.owner()!=null)BridgeRuntime.popOwner();}
        }
        return true;
    }
}
