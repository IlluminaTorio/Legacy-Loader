package com.legacybridge.bridge;

import com.legacybridge.LegacyClassLoader;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;

public final class LegacyStationItemTags {
    private static final String API="net.modificationstation.stationapi.api.";
    private static volatile Access cached;
    private LegacyStationItemTags(){}
    private record Access(ClassLoader source,Object registry,Class<?> reference,Class<?> tag,Class<?> context,Method getEntry,Method itemContext,Method merge,Method wrap,Method isIn,Method stream,Object defaultContext,Object bypassed,boolean contextual){}
    private static Access access()throws ReflectiveOperationException{
        ClassLoader source=LegacyClassLoader.sharedOrNull();Access a=cached;
        if(source==null)return null;if(a!=null&&a.source==source)return a;return initialize(source);
    }
    private static synchronized Access initialize(ClassLoader source)throws ReflectiveOperationException{
        Access a=cached;if(a!=null&&a.source==source)return a;if(LegacyClassLoader.sharedOrNull()!=source)return null;
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass(API+"registry.ItemRegistry");
        if(owner==null||owner.classLoader!=source||!owner.active()||!"station-flattening-v0".equals(owner.id))return null;
        Class<?> registryType=Class.forName(API+"registry.ItemRegistry",true,source),reference=Class.forName(API+"registry.RegistryEntry$Reference",false,source),tag=Class.forName(API+"tag.TagKey",false,source);
        if(LegacyStationOldRegistry.verifiedRegistry(source)){
            if(registryType.getClassLoader()!=source||reference.getClassLoader()!=source)return null;
            cached=new Access(source,registryType.getField("INSTANCE").get(null),reference,tag,null,registryType.getMethod("getEntry",Object.class),null,null,null,reference.getMethod("isIn",tag),reference.getMethod("streamTags"),null,null,false);return cached;
        }
        Class<?> context=Class.forName(API+"tag.context.TagEvaluationContext",false,source),itemContext=Class.forName(API+"item.context.ItemContext",false,source),baseContext=Class.forName(API+"util.context.Context",false,source);
        if(registryType.getClassLoader()!=source||reference.getClassLoader()!=source||itemContext.getClassLoader()!=source)return null;
        a=new Access(source,registryType.getField("INSTANCE").get(null),reference,tag,context,registryType.getMethod("getEntry",Object.class),itemContext.getMethod("of",ItemStack.class),itemContext.getMethod("with",baseContext),context.getMethod("of",baseContext),reference.getMethod("isIn",tag,context),reference.getMethod("streamTags",context),context.getField("DEFAULT").get(null),context.getField("BYPASSED").get(null),true);
        cached=a;return a;
    }
    static synchronized void release(ClassLoader source){Access a=cached;if(a!=null&&a.source==source)cached=null;}
    private static Object entry(Access a,Object value)throws ReflectiveOperationException{
        Object item=value instanceof ItemStack stack?stack.getItem():value;
        if(a==null||!(item instanceof Item))return null;
        Object ref=a.getEntry.invoke(a.registry,item);
        if(a.reference.isInstance(ref))return ref;



        if(!(item instanceof Item old)||!old.vanillaStatic)return null;
        net.minecraft.core.item.Item nativeItem;
        int id=old.legacyId;
        if(value instanceof ItemStack stack){
            if(stack.itemID!=id)return null;
            if(stack.backing!=null)nativeItem=stack.backing.getItem();
            else {var physical=stack.toCore();if(physical==null)return null;nativeItem=physical.getItem();}
        }else nativeItem=old.toCore();
        Item canonical=LegacyStationNativeStates.stockItem(nativeItem,id);
        if(canonical==null||canonical==item)return null;
        ref=a.getEntry.invoke(a.registry,canonical);return a.reference.isInstance(ref)?ref:null;
    }
    public static Object registryEntry(Object value){try{return entry(access(),value);}catch(ReflectiveOperationException e){throw failure(e);}}
    private static Object context(Access a,ItemStack stack,Object context)throws ReflectiveOperationException{
        return a.wrap.invoke(null,a.merge.invoke(a.itemContext.invoke(null,stack),context));
    }
    public static boolean isIn(ItemStack stack,Object tag){return isIn(stack,tag,null);}
    public static boolean isIn(ItemStack stack,Object tag,Object ctx){
        try{Access a=access();Object ref=entry(a,stack);if(ref==null||!a.tag.isInstance(tag))return false;
            if(!a.contextual)return ctx==null&&Boolean.TRUE.equals(a.isIn.invoke(ref,tag));
            Object c=ctx==null?a.defaultContext:ctx;if(!a.context.isInstance(c))return false;
            return Boolean.TRUE.equals(a.isIn.invoke(ref,tag,context(a,stack,c)));
        }catch(ReflectiveOperationException e){throw failure(e);}
    }
    public static Stream<?> streamTags(ItemStack stack){return streamTags(stack,null);}
    public static Stream<?> streamTags(ItemStack stack,Object ctx){
        try{Access a=access();Object ref=entry(a,stack);if(ref==null)return Stream.empty();
            if(!a.contextual)return ctx==null?(Stream<?>)a.stream.invoke(ref):Stream.empty();
            Object c=ctx==null?a.bypassed:ctx;if(!a.context.isInstance(c))return Stream.empty();return (Stream<?>)a.stream.invoke(ref,context(a,stack,c));
        }catch(ReflectiveOperationException e){throw failure(e);}
    }
    private static RuntimeException failure(ReflectiveOperationException e){Throwable cause=e instanceof java.lang.reflect.InvocationTargetException x?x.getCause():e;if(cause instanceof Error error)throw error;if(cause instanceof RuntimeException runtime)return runtime;return new IllegalStateException("Original Station item tag ABI unavailable",cause);}
}
