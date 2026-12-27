package com.legacybridge;
import forge.IHoeHandler;
import net.minecraft.src.ItemStack;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Set;
import java.util.Collections;
import java.util.IdentityHashMap;

public final class FutureForgeHoe {
    private FutureForgeHoe(){}
    private record Registration(IHoeHandler handler,LegacyModContainer owner){}
    private static final CopyOnWriteArrayList<Registration> handlers=new CopyOnWriteArrayList<>();
    private static final Set<IHoeHandler> failed=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    public static void register(IHoeHandler h){if(h!=null)handlers.add(new Registration(h,BridgeRuntime.owner(h.getClass().getClassLoader())));}
    public static boolean hasHandlers(){return !handlers.isEmpty();}
    public static boolean use(ItemStack hoe,Player player,World world,int x,int y,int z){
        for(var r:handlers){
            if(failed.contains(r.handler())||r.owner()!=null&&!r.owner().active())continue;
            if(r.owner()!=null)BridgeRuntime.pushOwner(r.owner());
            try{if(r.handler().onUseHoe(hoe,player,world,x,y,z))return true;}
            catch(RuntimeException|LinkageError bad){if(failed.add(r.handler()))Logger.warn("[forge] hoe handler failed: "+r.handler().getClass().getName()+": "+bad);}
            finally{if(r.owner()!=null)BridgeRuntime.popOwner();}
        }
        return false;
    }
}
