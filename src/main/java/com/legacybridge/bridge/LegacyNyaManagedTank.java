package com.legacybridge.bridge;

import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.block.entity.TileEntity;

public final class LegacyNyaManagedTank {
    private static final String P="net.danygames2014.nyalib.",MANAGED=P+"fluid.block.ManagedFluidHandler",KEY="ManagedTankData";
    private record Hooks(ClassLoader source,Class<?> managed,Class<?> tank,Constructor<?> constructor,Method write,Method read,Method slots,Method registry){}
    private static volatile Hooks hooks;
    private static final Set<String> REPORTED=new HashSet<>();
    public interface Access {
        Object lb$nyaManagedTank();
        void lb$nyaManagedTank(Object tank);
    }
    private LegacyNyaManagedTank(){}
    private static synchronized Hooks hooks(ClassLoader source)throws ReflectiveOperationException{
        Hooks found=hooks;if(found!=null&&found.source==source)return found;
        if(source==null||!LegacyNyaFluidLifecycle.verified(source))return null;
        Class<?> managed=Class.forName(MANAGED,false,source),tank=Class.forName(P+"fluid.TankManager",true,source),direction=Class.forName("net.modificationstation.stationapi.api.util.math.Direction",false,source),registry=Class.forName(P+"fluid.FluidRegistry",false,source);
        if(managed.getClassLoader()!=source||tank.getClassLoader()!=source||registry.getClassLoader()!=source||direction.getClassLoader()!=source)throw new IllegalStateException("Foreign source NyaLib managed tank API");
        found=new Hooks(source,managed,tank,tank.getConstructor(),tank.getMethod("writeNbt",CompoundTag.class),tank.getMethod("readNbt",CompoundTag.class),tank.getMethod("getFluidSlots",direction),registry.getMethod("getRegistry"));hooks=found;return found;
    }
    public static Object get(Object owner,Class<?> sourceInterface){
        if(!(owner instanceof TileEntity tile)||!(owner instanceof Access)||sourceInterface==null||!MANAGED.equals(sourceInterface.getName())||tile.getClass().getClassLoader()!=sourceInterface.getClassLoader())throw new IllegalArgumentException("Expected real source NyaLib managed tile");
        try{
            Hooks h=hooks(sourceInterface.getClassLoader());if(h==null||h.managed!=sourceInterface||!h.managed.isInstance(tile))throw new IllegalStateException("Original NyaLib managed tank source API unavailable");
            return tank(tile,h);
        }catch(ReflectiveOperationException e){Throwable reason=cause(e);fatal(reason);throw new IllegalStateException("Original NyaLib TankManager construction failed",reason);}
    }
    private static Object tank(TileEntity tile,Hooks h)throws ReflectiveOperationException{
        Access access=(Access)tile;
        synchronized(tile){Object tank=access.lb$nyaManagedTank();if(tank==null){tank=h.constructor.newInstance();access.lb$nyaManagedTank(tank);}if(!h.tank.isInstance(tank))throw new IllegalStateException("Foreign managed tank");return tank;}
    }
    private static Hooks forTile(TileEntity tile)throws ReflectiveOperationException{
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(tile==null||source==null||tile.getClass().getClassLoader()!=source||!(tile instanceof Access))return null;
        Hooks h=hooks(source);return h!=null&&h.managed.isInstance(tile)?h:null;
    }
    public static void write(TileEntity tile,CompoundTag tag){
        try{Hooks h=forTile(tile);if(h==null)return;CompoundTag managed=new CompoundTag();h.write.invoke(tank(tile,h),managed);tag.putCompound(KEY,managed);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){report(tile,"save",cause(failure));}
    }
    public static void read(TileEntity tile,CompoundTag tag){
        if(!tag.containsKey(KEY))return;
        try{
            Hooks h=forTile(tile);if(h==null)return;
            if(!(tag.getTagOrDefault(KEY,null) instanceof CompoundTag managed)||!(managed.getTagOrDefault("FluidSlots",null) instanceof ListTag list))throw new IllegalArgumentException("Invalid original ManagedTankData");
            Object tank=tank(tile,h);int count=((Number)h.slots.invoke(tank,new Object[]{null})).intValue();
            if(count<0||count>4096||list.tagCount()>count)throw new IllegalArgumentException("Invalid original managed tank slot count");
            Set<Integer> slots=new HashSet<>();Map<?,?> registry=(Map<?,?>)h.registry.invoke(null);Set<String> ids=new HashSet<>();for(Object key:registry.keySet())ids.add(String.valueOf(key));
            for(int i=0;i<list.tagCount();i++){
                if(!(list.tagAt(i) instanceof CompoundTag row)||!row.containsKey("Slot"))throw new IllegalArgumentException("Invalid original managed tank slot row");
                int slot=row.getInteger("Slot");if(slot<0||slot>=count||!slots.add(slot))throw new IllegalArgumentException("Invalid original managed tank slot index "+slot);
                if(row.containsKey("FluidStack")){
                    if(!(row.getTagOrDefault("FluidStack",null) instanceof CompoundTag stack)||!stack.containsKey("fluid")||!stack.containsKey("amount")||stack.getInteger("amount")<0||!ids.contains(stack.getString("fluid")))throw new IllegalArgumentException("Unknown or invalid original managed tank fluid");
                }
            }
            h.read.invoke(tank,managed);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){report(tile,"load",cause(failure));}
    }
    private static Throwable cause(Throwable failure){while((failure instanceof java.lang.reflect.InvocationTargetException||failure instanceof ExceptionInInitializerError)&&failure.getCause()!=null&&failure.getCause()!=failure)failure=failure.getCause();return failure;}
    private static void fatal(Throwable failure){if(failure instanceof VirtualMachineError v)throw v;if(failure instanceof ThreadDeath d)throw d;if(failure instanceof InterruptedException)Thread.currentThread().interrupt();}
    private static void report(TileEntity tile,String operation,Throwable failure){fatal(failure);String key=tile.getClass().getName()+"|"+operation+"|"+failure.getClass().getName();synchronized(REPORTED){if(REPORTED.size()<128&&REPORTED.add(key))Logger.error("[stationapi] Original NyaLib managed tank "+operation+" incomplete for "+tile.getClass().getName(),failure);}}
}
