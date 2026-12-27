package com.legacybridge;
import forge.IFuelHandler;
import net.minecraft.src.ItemStack;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Set;
import java.util.Collections;
import java.util.IdentityHashMap;

public final class FutureForgeFuel {
    private FutureForgeFuel(){}
    private record Registration(IFuelHandler handler,LegacyModContainer owner){}
    private static final CopyOnWriteArrayList<Registration> handlers=new CopyOnWriteArrayList<>();
    private static final Set<IFuelHandler> failed=Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
    public static void register(IFuelHandler handler){
        if(handler!=null)handlers.add(new Registration(handler,BridgeRuntime.owner(handler.getClass().getClassLoader())));
    }
    public static int burn(ItemStack stack){
        if(stack==null||handlers.isEmpty())return 0;
        for(var r:handlers){
            if(failed.contains(r.handler())||r.owner()!=null&&!r.owner().active())continue;
            if(r.owner()!=null)BridgeRuntime.pushOwner(r.owner());
            try{int ticks=r.handler().getItemBurnTime(stack);if(ticks>0)return ticks;}
            catch(RuntimeException|LinkageError failure){
                if(failed.add(r.handler()))Logger.warn("[forge] fuel handler failed: "+r.handler().getClass().getName()+": "+failure);
            }finally{if(r.owner()!=null)BridgeRuntime.popOwner();}
        }
        return 0;
    }

    public static int furnaceBurn(ItemStack stack){
        if(stack==null)return 0;var nativeStack=stack.toCore();
        return nativeStack==null?0:net.minecraft.core.crafting.LookupFuelFurnace.instance.getFuelYield(nativeStack);
    }
    public static int nativeBurn(net.minecraft.core.item.ItemStack stack){
        if(handlers.isEmpty()||stack==null)return 0;
        return burn(ItemStack.of(stack.copy()));
    }
}
