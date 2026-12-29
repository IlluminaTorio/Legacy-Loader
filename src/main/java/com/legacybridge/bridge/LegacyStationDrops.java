package com.legacybridge.bridge;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.pos.TilePosc;
import net.minecraft.src.Block;

public final class LegacyStationDrops {
    private static final String API="net.modificationstation.stationapi.";
    private record Hooks(Method source,Method dispatch,Class<?> provider,Class<?> invoker,Method requiresTool) {}
    private record Lookup(Hooks hooks,Throwable failure) {}
    private static final ClassValue<Lookup> LOOKUP=new ClassValue<>() {
        @Override protected Lookup computeValue(Class<?> sourceClass) {
            try{
                ClassLoader source=sourceClass.getClassLoader();
                Class<?> state=Class.forName(API+"api.block.BlockState",false,source);
                Method sourceMethod;
                try{sourceMethod=sourceClass.getMethod("getDropList",World.class,int.class,int.class,int.class,state,int.class);}
                catch(NoSuchMethodException absent){return new Lookup(null,null);}
                Class<?> provider=Class.forName(API+"api.block.DropListProvider",false,source);
                Class<?> invoker=Class.forName(API+"impl.block.BlockDropListImpl$DropInvoker",false,source);
                Class<?> runtime=Class.forName(API+"impl.block.BlockDropListImpl",false,source);
                Method dispatch=runtime.getMethod("drop",World.class,int.class,int.class,int.class,state,int.class,float.class,invoker,provider);
                return new Lookup(new Hooks(sourceMethod,dispatch,provider,invoker,state.getMethod("isToolRequired")),null);
            }catch(ReflectiveOperationException|LinkageError failure){return new Lookup(null,failure);}
        }
    };
    private static final ClassValue<java.util.concurrent.atomic.AtomicBoolean> LOGGED=new ClassValue<>(){@Override protected java.util.concurrent.atomic.AtomicBoolean computeValue(Class<?> c){return new java.util.concurrent.atomic.AtomicBoolean();}};
    private LegacyStationDrops(){}

    public static ItemStack[] collect(Block block,World world,EnumDropCause cause,TilePosc pos,int meta) {
        if(cause==EnumDropCause.PICK_BLOCK||cause==EnumDropCause.SILK_TOUCH||!LegacyStationContent.namedBlock(block))return null;
        List<ItemStack> out=new ArrayList<>();
        Boolean handled=dispatch(block,world,pos.x(),pos.y(),pos.z(),meta,1f,cause==EnumDropCause.IMPROPER_TOOL,out::add);
        return handled==null?null:out.toArray(ItemStack[]::new);
    }
    public static boolean emit(Block block,World world,int x,int y,int z,int meta,float chance) {
        if(!LegacyStationContent.namedBlock(block))return false;
        return dispatch(block,world,x,y,z,meta,chance,false,stack->world.dropItem(new TilePos(x,y,z),stack))!=null;
    }
    private static Boolean dispatch(Block block,World world,int x,int y,int z,int meta,float chance,boolean improper,Consumer<ItemStack> output) {
        if(world==null||LegacyWorldBridge.isRemote(world))return true;
        Lookup found=LOOKUP.get(block.getClass());
        if(found.hooks==null){if(found.failure!=null)log(block,found.failure);return null;}
        try {
            Hooks hooks=found.hooks;
            Object state=LegacyStationHarvest.activeState(block,world,x,y,z);if(state==null)state=LegacyStationState.stateAt(block,world,new TilePos(x,y,z),meta);
            int legacyMeta=LegacyStationState.legacyData(block.handle(),meta);
            if(improper&&Boolean.TRUE.equals(hooks.requiresTool.invoke(state)))return true;
            ClassLoader source=block.getClass().getClassLoader();
            Object provider=Proxy.newProxyInstance(source,new Class[]{hooks.provider},(proxy,method,args)->{
                if(!method.getName().equals("getDropList"))throw new UnsupportedOperationException(method.toString());
                return hooks.source.invoke(block,args);
            });
            Object invoker=Proxy.newProxyInstance(source,new Class[]{hooks.invoker},(proxy,method,args)->{
                if(!method.getName().equals("drop"))throw new UnsupportedOperationException(method.toString());
                if(!(args[4] instanceof net.minecraft.src.ItemStack legacy))throw new IllegalStateException("Original Station drop is not a legacy ItemStack");
                ItemStack nativeStack=com.legacybridge.LegacyCompat.btaStackOf(legacy);
                if(nativeStack==null)throw new IllegalStateException("Cannot resolve original Station drop to native item");
                output.accept(nativeStack);return null;
            });
            boolean handled=Boolean.TRUE.equals(hooks.dispatch.invoke(null,world,x,y,z,state,legacyMeta,chance,invoker,provider));
            return handled?Boolean.TRUE:null;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){log(block,failure);return true;}
    }

    private static void log(Block block,Throwable failure) {
        Throwable reason=failure;while(reason instanceof InvocationTargetException&&reason.getCause()!=null)reason=reason.getCause();
        if(reason instanceof VirtualMachineError fatal)throw fatal;
        if(reason instanceof ThreadDeath fatal)throw fatal;
        if(LOGGED.get(block.getClass()).compareAndSet(false,true))com.legacybridge.Logger.warn("[stationapi] Original drop callback failed "+block.getClass().getName()+": "+reason);
    }
}
