package com.legacybridge.bridge;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Set;
import java.util.function.IntFunction;
import net.minecraft.src.Block;
import net.minecraft.src.Item;

public final class LegacyStationBlockItems {
    private static final String API="net.modificationstation.stationapi.api.";
    private static volatile java.lang.ref.WeakReference<ClassLoader> pending;
    private static final Set<String> attemptedFactories=new java.util.HashSet<>();
    private static ClassLoader tokenSource;
    private static volatile Set<net.minecraft.core.item.Item> automaticItemExcluded=Set.of();
    public static boolean automaticItemExcluded(Object item){return item!=null&&automaticItemExcluded.contains(item);}
    private static void prepareAutomaticItemVisibility(RegistryAccess a){
        if(!(a.items instanceof Iterable<?> registered))return;
        Set<net.minecraft.core.item.Item> explicit=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        try{for(Object value:registered)if(value instanceof Item token){
            var actual=token.toCore();if(actual!=null&&net.minecraft.core.item.Item.getItem(actual.id)==actual)explicit.add(actual);
        }}catch(RuntimeException|LinkageError unavailable){com.legacybridge.Logger.warn("[stationapi] Original item visibility unavailable: "+unavailable);return;}
        Set<net.minecraft.core.item.Item> hidden=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
        for(Block block:LegacyStationContent.namedBlocksSnapshot()){
            if(block.vanillaStatic||!LegacyStationContent.isAutoItemRegistrationDisabled(block)||!(block.handle() instanceof net.minecraft.core.block.Block<?> actual))continue;
            var item=actual.asItem();
            if(!(item instanceof net.minecraft.core.item.block.ItemBlock<?> ib)||ib.getBlock()!=actual||net.minecraft.core.item.Item.getItem(item.id)!=item||explicit.contains(item)||com.legacybridge.LegacyContentRegistry.originalBlockItem(actual)!=null)continue;
            hidden.add(item);
        }
        automaticItemExcluded=java.util.Collections.unmodifiableSet(hidden);
        com.legacybridge.Logger.info("[stationapi] Original disabled automatic block items excluded from catalogue="+hidden.size());
    }




    public static boolean matchesRegisteredBlockToken(Item expected,net.minecraft.src.ItemStack input){
        if(expected==input.getItem())return true;
        if(expected==null||com.legacybridge.LegacyClassLoader.sharedOrNull()==null)return false;
        net.minecraft.core.item.Item physical=expected.toCore();
        if(!(physical instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem)||net.minecraft.core.item.Item.getItem(physical.id)!=physical||input.originalRecipeItem()!=physical)return false;
        var block=nativeItem.getBlock();int stockId=com.legacybridge.VanillaBlocks.legacyIdOf(block);
        var stock=Block.ll$betaStock(stockId);
        if(stock==null||!stock.vanillaStatic||com.legacybridge.VanillaBlocks.byLegacyId(stockId)!=block||block.asItem()!=physical||stock.asItem()!=expected)return false;
        var nativeStack=input.copy().toCore();return nativeStack!=null&&nativeStack.getItem()==physical;
    }



    public static Item alternateStockRecipeBlockToken(net.minecraft.src.ItemStack input){
        if(input==null)return null;var actual=input.originalRecipeItem();
        if(!(actual instanceof net.minecraft.core.item.block.ItemBlock<?> nativeItem)||net.minecraft.core.item.Item.getItem(nativeItem.id)!=nativeItem)return null;
        var block=nativeItem.getBlock();int id=com.legacybridge.VanillaBlocks.legacyIdOf(block);var source=Block.ll$betaStock(id);
        if(source==null||!source.vanillaStatic||com.legacybridge.VanillaBlocks.byLegacyId(id)!=block||block.asItem()!=actual)return null;
        Item alternate=source.asItem();return alternate!=null&&matchesRegisteredBlockToken(alternate,input)?alternate:null;
    }
    private static final java.util.IdentityHashMap<net.minecraft.core.item.Item,Item> nativeSourceItems=new java.util.IdentityHashMap<>();
    private static synchronized void remember(ClassLoader source,Block block,Item item){
        if(block.vanillaStatic||LegacyStationContent.namedIdentifier(block)==null)return;
        net.minecraft.core.item.Item nativeItem=item.toCore();
        if(nativeItem==null||block.handle()==null||block.handle().asItem()!=nativeItem)return;
        if(tokenSource!=source){nativeSourceItems.clear();tokenSource=source;}
        Item existing=nativeSourceItems.putIfAbsent(nativeItem,item);
        if(existing!=null&&existing!=item)throw new IllegalStateException("Conflicting original Station block item identity");
    }
    public static synchronized Item sourceForNative(net.minecraft.core.item.Item nativeItem){
        if(tokenSource==null||tokenSource!=com.legacybridge.LegacyClassLoader.sharedOrNull()||nativeItem==null)return null;
        Item token=nativeSourceItems.get(nativeItem);
        return token!=null&&token.toCore()==nativeItem&&net.minecraft.core.item.Item.getItem(nativeItem.id)==nativeItem?token:null;
    }
    static synchronized void release(ClassLoader source){if(tokenSource==source){nativeSourceItems.clear();tokenSource=null;automaticItemExcluded=Set.of();}LegacyStationAnnotatedBlockItems.release(source);}
    private LegacyStationBlockItems(){}
    private record RegistryAccess(Class<?> registry,Class<?> id,Object blocks,Object items,Method lookup,Method ids,Method register) {}

    private static RegistryAccess access(ClassLoader source)throws ReflectiveOperationException {
        Class<?> registry=Class.forName(API+"registry.Registry",true,source);
        Class<?> id=Class.forName(API+"util.Identifier",true,source);
        Class<?> blocksType=Class.forName(API+"registry.BlockRegistry",true,source);
        Class<?> itemsType=Class.forName(API+"registry.ItemRegistry",true,source);
        Object blocks=blocksType.getField("INSTANCE").get(null),items=itemsType.getField("INSTANCE").get(null);
        return new RegistryAccess(registry,id,blocks,items,registry.getMethod("get",id),registry.getMethod("getIds"),registry.getMethod("register",registry,id,Object.class));
    }

    public static synchronized void dispatch(ClassLoader shared,Object bus,Class<?> busType,Class<?> eventBase)throws ReflectiveOperationException {
        attemptedFactories.clear();
        registerAvailable(shared,bus,busType,eventBase);
        pending=new java.lang.ref.WeakReference<>(shared);
    }

    public static synchronized void complete(){
        var requested=pending;ClassLoader shared=requested==null?null:requested.get();
        if(shared==null||shared!=com.legacybridge.LegacyClassLoader.sharedOrNull())return;
        pending=null;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(shared);
        try{
            Class<?> station=Class.forName(API+"StationAPI",true,shared);
            Class<?> busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,shared),eventBase=Class.forName("net.mine_diver.unsafeevents.Event",true,shared);
            Object bus=station.getField("EVENT_BUS").get(null);
            registerAvailable(shared,bus,busType,eventBase);
            Class<?> eventType=Class.forName(API+"event.registry.BlockItemRegistryEvent",true,shared);
            Object event=eventType.getConstructor().newInstance();Object result=busType.getMethod("post",eventBase).invoke(bus,event);
            if(result!=event)throw new IllegalStateException("Unexpected original BlockItemRegistryEvent result");
            RegistryAccess a=access(shared);
            LegacyStationHarvestTags.applyItems(shared,a.items);
            prepareAutomaticItemVisibility(a);
            com.legacybridge.Logger.info("[stationapi] Original BlockItemRegistryEvent dispatched after native block items initialized; total item registry="+((Set<?>)a.ids.invoke(a.items)).size());
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            com.legacybridge.Logger.error("[stationapi] Original BlockItemRegistryEvent incomplete after native block initialization",failure);
        }finally{attemptedFactories.clear();Thread.currentThread().setContextClassLoader(previous);}
    }

    private static void registerAvailable(ClassLoader shared,Object bus,Class<?> busType,Class<?> eventBase)throws ReflectiveOperationException {
        RegistryAccess a=access(shared);
        var ids=new ArrayList<>((Set<?>)a.ids.invoke(a.blocks));ids.sort(Comparator.comparing(Object::toString));
        Class<?> factoryEvent=Class.forName(API+"event.block.BlockItemFactoryEvent",true,shared);
        Method post=busType.getMethod("post",eventBase);
        int automatic=0,unsupported=0;
        for(Object id:ids) {
            Object value=a.lookup.invoke(a.blocks,id);
            if(!(value instanceof Block block)||LegacyStationContent.isAutoItemRegistrationDisabled(block))continue;
            Item old=physicalItem(block,false);
            if(old==null)continue;
            if(((Set<?>)a.ids.invoke(a.items)).contains(id)){
                if(a.lookup.invoke(a.items,id)!=old)throw new IllegalStateException("Conflicting original Station item identifier "+id);
                remember(shared,block,old);continue;
            }
            if(!attemptedFactories.add(id.toString()))continue;
            IntFunction<Object> original=ignored->old;
            Object builder=factoryEvent.getMethod("builder").invoke(null);
            invokeBuilder(builder,"block",Block.class,block);
            invokeBuilder(builder,"currentFactory",IntFunction.class,original);
            Method build=builder.getClass().getMethod("build");build.setAccessible(true);
            Object event=build.invoke(builder);
            post.invoke(bus,event);
            if(Boolean.TRUE.equals(factoryEvent.getMethod("isCanceled").invoke(event)))continue;
            Object replacement=factoryEvent.getField("currentFactory").get(event);
            if(replacement!=original){
                net.minecraft.src.ItemBlock annotated=null;
                try{annotated=LegacyStationAnnotatedBlockItems.construct(shared,block,old,replacement);}
                catch(ReflectiveOperationException|RuntimeException|LinkageError failure){com.legacybridge.Logger.warn("[stationapi] Original annotated block item construction failed: "+id+" "+failure);}
                if(annotated==null){unsupported++;com.legacybridge.Logger.warn("[stationapi] Original custom block item factory not projected: "+id);continue;}
                if(register(a,id,annotated)){LegacyStationAnnotatedBlockItems.publish(shared,block,annotated);remember(shared,block,annotated);automatic++;
                    com.legacybridge.Logger.info("[stationapi] Original annotated block item token projected: "+id+" "+annotated.getClass().getName());}
                continue;
            }
            if(register(a,id,old)){automatic++;remember(shared,block,old);}
        }
        com.legacybridge.Logger.info("[stationapi] "+automatic+" available physical block items projected; unsupported custom factories="+unsupported);
    }

    private static void invokeBuilder(Object builder,String name,Class<?> param,Object value)throws ReflectiveOperationException {
        Method method=builder.getClass().getMethod(name,param);method.setAccessible(true);method.invoke(builder,value);
    }

    private static Item physicalItem(Block block,boolean unobtainable) {
        Item token=block.asItem();if(token==null)return null;
        Object actual=block.vanillaStatic?com.legacybridge.VanillaBlocks.byLegacyId(block.legacyId):block.handle();
        if(!(actual instanceof net.minecraft.core.block.Block<?> nativeBlock))return null;
        net.minecraft.core.item.Item nativeItem=token.toCore();
        if(nativeItem==null||nativeItem!=nativeBlock.asItem())return null;
        if(unobtainable&&nativeItem.id!=nativeBlock.id())return null;
        return token;
    }

    private static boolean register(RegistryAccess a,Object id,Item item)throws ReflectiveOperationException {
        if(id==null||item==null)return false;
        Set<?> known=(Set<?>)a.ids.invoke(a.items);
        if(known.contains(id)) {
            if(a.lookup.invoke(a.items,id)!=item)throw new IllegalStateException("Conflicting original Station item identifier "+id);
            return false;
        }
        Object result=a.register.invoke(null,a.items,id,item);
        if(result!=item)throw new IllegalStateException("Original Station item registry changed physical item "+id);
        return true;
    }

    public static void registerVanilla(Object event,Block block,boolean unobtainable) {
        if(event==null||!event.getClass().getName().equals(API+"event.registry.BlockItemRegistryEvent")||block==null)return;
        registerVanillaSource(event.getClass().getClassLoader(),block,unobtainable);
    }
    public static void registerVanillaOld(Block block,Class<?> sourceOwner,boolean unobtainable){
        if(block==null||!LegacyStationOldRegistry.verifiedVanillaFix(sourceOwner))throw new IllegalArgumentException("Foreign old source block-item registration");
        registerVanillaSource(sourceOwner.getClassLoader(),block,unobtainable);
    }
    private static void registerVanillaSource(ClassLoader source,Block block,boolean unobtainable){
        try{
            RegistryAccess a=access(source);
            Object id=a.registry.getMethod("getId",Object.class).invoke(a.blocks,block);
            Item item=physicalItem(block,unobtainable);
            if(id==null||item==null)return;
            if(unobtainable)id=a.id.getMethod("withSuffixedPath",String.class).invoke(id,"_unobtainable");
            register(a,id,item);
        }catch(ReflectiveOperationException failure){
            Throwable cause=failure instanceof InvocationTargetException&&failure.getCause()!=null?failure.getCause():failure;
            throw new IllegalStateException("Cannot project original vanilla block item",cause);
        }
    }
}
