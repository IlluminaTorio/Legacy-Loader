package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import java.lang.reflect.*;
import java.util.*;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.block.Block;



public final class LegacyPlayerBases {
    private LegacyPlayerBases(){}
    public interface Access{
        List<Object> legacy$playerBases();
        Set<Class<?>> legacy$attemptedBases();
        void legacy$rememberMenu(Object menu);
    }
    private static final Set<Class<?>> registered=Collections.synchronizedSet(new LinkedHashSet<>());
    private static final Set<String> warned=Collections.synchronizedSet(new HashSet<>());
    public static void register(Class<?> c){registered.add(c);}
    public static List<Object> bases(Player p){return p instanceof Access a&&a.legacy$playerBases()!=null?a.legacy$playerBases():List.of();}
    public static Object get(Player p,Class<?> c){for(var base:bases(p))if(c.isInstance(base))return base;return null;}
    public static void setLegacyMenu(Player p,Object menu){
        if(p instanceof Access a)a.legacy$rememberMenu(menu);
    }
    private static void warn(String key,Throwable cause){
        if(warned.add(key)){while(cause instanceof InvocationTargetException it&&it.getCause()!=null)cause=it.getCause();Logger.warn("[PlayerAPI] "+key+": "+cause);cause.printStackTrace();}
    }
    private static Object invokeOwned(Object base,Method method,Object... args)throws ReflectiveOperationException{
        LegacyModContainer container=BridgeRuntime.ownerOfClass(base.getClass().getName());
        if(container!=null)BridgeRuntime.pushOwner(container);
        try{return method.invoke(base,args);}finally{if(container!=null)BridgeRuntime.popOwner();}
    }


    public static void initialize(Player p){
        if(!(p instanceof Access a))return;
        LinkedHashSet<Class<?>> types=new LinkedHashSet<>();
        ClassLoader loader=LegacyClassLoader.sharedOrNull();
        if(loader!=null){
            try{
                Class<?> api=Class.forName("PlayerAPI",false,loader);
                Object classes=api.getField("playerBaseClasses").get(null);
                if(classes instanceof List<?> list)for(Object o:list)if(o instanceof Class<?> c)types.add(c);
            }catch(ClassNotFoundException ignored){}
            catch(Throwable t){warn("original PlayerAPI registration lookup",t);}
        }
        synchronized(registered){types.addAll(registered);}
        for(Class<?> c:types){
            if(!a.legacy$attemptedBases().add(c))continue;



            if(c.getName().equals("PlayerBaseAether")&&com.legacybridge.bridge.LegacyEngineBridge.spIsRemote(p.world)){
                Logger.info("[aether] remote accessory inventory requires server synchronization; retaining native inventory");continue;
            }
            LegacyModContainer container=BridgeRuntime.ownerOfClass(c.getName());
            if(container!=null)BridgeRuntime.pushOwner(container);
            try{
                Constructor<?> constructor=c.getDeclaredConstructor(Player.class);constructor.setAccessible(true);
                Object base=constructor.newInstance(p);
                a.legacy$playerBases().add(base);
                Method init=c.getMethod("playerInit");init.invoke(base);
                Logger.info("[PlayerAPI] attached original "+c.getName()+" to "+p.uuid);
            }catch(Throwable t){warn("construct "+c.getName(),t);}
            finally{if(container!=null)BridgeRuntime.popOwner();}
        }
    }
    private static boolean eligible(Object base,String hook){




        return !("PlayerBaseSAPI".equals(base.getClass().getName())&&("onLivingUpdate".equals(hook)||"respawn".equals(hook)));
    }
    public static boolean override(Player p,String hook,Class<?>[] sig,Object... args){
        boolean handled=false;
        for(Object base:List.copyOf(bases(p))){
            if(!eligible(base,hook))continue;
            try{
                Method m=base.getClass().getMethod(hook,sig);
                handled|=Boolean.TRUE.equals(invokeOwned(base,m,args));
            }catch(NoSuchMethodException ignored){}
            catch(Throwable e){warn(base.getClass().getName()+"."+hook,e);}
        }
        return handled;
    }

    public static void notify(Player p,String hook,Class<?>[] sig,Object... args){
        for(Object base:List.copyOf(bases(p)))try{
            Method m=base.getClass().getMethod(hook,sig);invokeOwned(base,m,args);
        }catch(NoSuchMethodException ignored){}catch(Throwable e){warn(base.getClass().getName()+"."+hook,e);}
    }
    public static boolean booleanValue(Player p,String hook,boolean value){
        for(Object base:List.copyOf(bases(p)))try{
            Method m=base.getClass().getMethod(hook,boolean.class);Object result=invokeOwned(base,m,value);if(result instanceof Boolean b)value=b;
        }catch(NoSuchMethodException ignored){}catch(Throwable e){warn(base.getClass().getName()+"."+hook,e);}
        return value;
    }
    public static void tick(Player p){initialize(p);override(p,"onLivingUpdate",new Class<?>[0]);}
    public static boolean heal(Player p,int amount){return override(p,"heal",new Class<?>[]{int.class},amount);}
    public static boolean hurt(Player p,Entity attacker,int amount){return override(p,"attackEntityFrom",new Class<?>[]{Entity.class,int.class},attacker,amount);}
    public static void read(Player p,CompoundTag tag){override(p,"readEntityFromNBT",new Class<?>[]{CompoundTag.class},tag);}
    public static void write(Player p,CompoundTag tag){override(p,"writeEntityToNBT",new Class<?>[]{CompoundTag.class},tag);}
    public static void death(Player p,Entity killer){LegacyAetherKeepItems.beforeDeath(p);override(p,"onDeath",new Class<?>[]{Entity.class},killer);LegacyAetherKeepItems.afterDeath(p);}
    public static int maxHealth(Player p,int nativeHealth){
        for(Object base:bases(p))if("PlayerBaseAether".equals(base.getClass().getName())){
            try{return Math.max(nativeHealth,base.getClass().getField("maxHealth").getInt(base));}
            catch(Throwable e){warn("Aether.maxHealth",e);}
        }return nativeHealth;
    }
    private static net.minecraft.src.Block legacyBlock(Block<?> block){
        for(var entry:LegacyContentRegistry.blocks())if(entry.registered&&entry.btaBlock==block&&entry.shimBlock instanceof net.minecraft.src.Block b)return b;
        Object b=VanillaBlocks.byLegacyId(LegacyIdMap.blockLegacy(block.id()));return b instanceof net.minecraft.src.Block shim?shim:null;
    }
    public static float strength(Player p,Block<?> block,float value){
        if(bases(p).isEmpty())return value;var b=legacyBlock(block);if(b==null)return value;
        for(Object base:List.copyOf(bases(p)))try{
            Method m=base.getClass().getMethod("getCurrentPlayerStrVsBlock",net.minecraft.src.Block.class,float.class);
            Object result=invokeOwned(base,m,b,value);if(result instanceof Number n)value=n.floatValue();
        }catch(NoSuchMethodException ignored){}catch(Throwable e){warn(base.getClass().getName()+".strength",e);}
        return value;
    }
    public static boolean inWater(Player p,boolean value){
        for(Object base:List.copyOf(bases(p)))try{
            Method m=base.getClass().getMethod("isInWater",boolean.class);
            Object result=invokeOwned(base,m,value);if(result instanceof Boolean b)value=b;
        }catch(NoSuchMethodException ignored){}catch(Throwable e){warn(base.getClass().getName()+".isInWater",e);}
        return value;
    }




    private static final ClassValue<Method> DISTANCE_METHOD = new ClassValue<>(){
        @Override protected Method computeValue(Class<?> type){
            try{return type.getMethod("getDistanceSq",double.class,double.class,double.class,double.class);}
            catch(NoSuchMethodException absent){return null;}
        }
    };
    static Method distanceMethod(Class<?> type){return DISTANCE_METHOD.get(type);}
    public static double distance(Player p,double x,double y,double z,double value){
        for(Object base:List.copyOf(bases(p)))try{
            Method m=distanceMethod(base.getClass());if(m==null)continue;
            Object result=invokeOwned(base,m,x,y,z,value);if(result instanceof Number n)value=n.doubleValue();
        }catch(NoSuchMethodException ignored){}catch(Throwable e){warn(base.getClass().getName()+".distance",e);}
        return value;
    }
}
