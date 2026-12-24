package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyIdMap;
import com.legacybridge.Logger;
import com.legacybridge.VanillaBlocks;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;
import java.lang.reflect.*;
import java.util.List;

                                                                             
                                                                                  
public final class LegacySapiWorldBridge {
    private LegacySapiWorldBridge() {}
    private static volatile boolean menuActive;
    public static boolean menuActive(){return menuActive;}
    public static void menuActive(boolean value){menuActive=value;}
    private record Hooks(Field interceptors,Constructor<?> loc,Method can,Method intercept) {}
    private static volatile Hooks hooks;
    private static final ThreadLocal<Boolean> ACTIVE=ThreadLocal.withInitial(()->false);
    private static int errors;
    private record Applied(World world,int x,int y,int z,Block<?> block) {}
    private static final ThreadLocal<Applied> APPLIED=new ThreadLocal<>();
    public static boolean afterSet(World world,TilePosc pos,boolean success) {
        Applied a=APPLIED.get();
        if(a==null||a.world()!=world||a.x()!=pos.x()||a.y()!=pos.y()||a.z()!=pos.z())return success;
        APPLIED.remove();return success||world.getBlockType(pos)==a.block();
    }

                                                                                      
    public static void bind() {
        var c=BridgeRuntime.ownerOfClass("SAPI");
        if(c==null)return;
        try {
            Class<?> sapi=Class.forName("SAPI",false,c.classLoader);
            Field list=sapi.getDeclaredField("setIntercepts");list.setAccessible(true);
            Class<?> iface=Class.forName("IInterceptBlockSet",false,c.classLoader);
            Method can=null,intercept=null;
            for(Method m:iface.getMethods()) {
                if(m.getName().equals("canIntercept")&&m.getParameterCount()==3)can=m;
                if(m.getName().equals("intercept")&&m.getParameterCount()==3)intercept=m;
            }
            if(can==null||intercept==null)return;
            Constructor<?> loc=can.getParameterTypes()[1].getConstructor(int.class,int.class,int.class);
            hooks=new Hooks(list,loc,can,intercept);
            Logger.info("[sapi] real original block-set interceptors bound");
        }catch(ReflectiveOperationException|LinkageError ex){Logger.warn("[sapi] bind failed: "+ex);}
    }

                                                                           
                                                                                  
    public static Block<?> beforeSet(World world,TilePosc pos,Block<?> original) {
        Hooks h=hooks;
        if(h==null||original==null||pos==null||ACTIVE.get())return original;
        int id=LegacyIdMap.legacyBlockId(original);if(id<0)return original;
        try {
            Object list=h.interceptors.get(null);
            if(!(list instanceof List<?> callbacks)||callbacks.isEmpty())return original;
            ACTIVE.set(true);
            Object loc=h.loc.newInstance(pos.x(),pos.y(),pos.z());
            for(Object callback:callbacks.toArray()) {
                if(!Boolean.TRUE.equals(h.can.invoke(callback,world,loc,id)))continue;
                Block<?> previous=world.getBlockType(pos);
                int replaced=((Number)h.intercept.invoke(callback,world,loc,id)).intValue();
                if(replaced==id)return original;
                if(replaced==0)return Blocks.AIR;
                var owner=BridgeRuntime.ownerOfClass(callback.getClass().getName());
                Object target=owner!=null?LegacyIdMap.blockHandleById(owner.id,replaced):null;
                if(target==null)target=VanillaBlocks.byLegacyId(replaced);
                if(target==null&&!LegacyIdMap.blockIdConflicted(replaced))target=LegacyIdMap.blockHandleById(replaced);
                if(target instanceof Block<?> b){if(previous!=b&&world.getBlockType(pos)==b)APPLIED.set(new Applied(world,pos.x(),pos.y(),pos.z(),b));Logger.info("[sapi] original intercept "+id+" -> "+replaced+" at "+pos);return b;}
                return original;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ex){if(errors++<8)Logger.warn("[sapi] original set-intercept failed: "+ex);}
        finally {ACTIVE.remove();}
        return original;
    }
}
