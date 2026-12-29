package com.legacybridge.bridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.src.Block;
import net.minecraft.src.Material;

final class LegacyStationNativeStates {
    private static final String API="net.modificationstation.stationapi.api.";
    private static volatile Block[] stock=new Block[97];
    private static final Map<net.minecraft.core.block.Block<?>,Block> projections=new IdentityHashMap<>();
    private static volatile ClassLoader loader;
    private static Object pendingRegistry;
    private static ClassLoader registrationSource;
    private static Object registrationRegistry;
    private static java.lang.reflect.Method registrationRawId;
    static synchronized void beginBlockRegistration(ClassLoader source,Object registry)throws ReflectiveOperationException {
        if(loader!=null||registrationSource!=null||registry==null||registry.getClass().getClassLoader()!=source||!registry.getClass().getName().equals(API+"registry.BlockRegistry"))throw new IllegalStateException("Foreign original Station block registry");
        registrationRawId=registry.getClass().getMethod("getRawId",Object.class);registrationRegistry=registry;registrationSource=source;
    }
    static synchronized void endBlockRegistration(){registrationSource=null;registrationRegistry=null;registrationRawId=null;}
    private static synchronized boolean authenticRegistrationBlock(Block block){
        var source=registrationSource;var registry=registrationRegistry;var raw=registrationRawId;if(source==null||registry==null||raw==null||!block.vanillaStatic)return false;
        int id=block.legacyId;boolean canonical=id==0?block.getClass().getName().equals(API+"block.Air")&&block.getClass().getClassLoader()==source:id>0&&id<97&&Block.ll$betaStock(id)==block&&com.legacybridge.VanillaBlocks.byLegacyId(id) instanceof net.minecraft.core.block.Block<?>;
        if(!canonical)return false;
        try{return ((Number)raw.invoke(registry,block)).intValue()==id;}catch(ReflectiveOperationException failure){throw new IllegalStateException("Original stock block registration identity unavailable",failure);}
    }
    private record Entry(int id,Block block){}
    private static final class NativeProjection extends Block {
        final net.minecraft.core.block.Block<?> actual;
        NativeProjection(net.minecraft.core.block.Block<?> actual){super(-1,Material.lb$nativeMaterial(actual.getMaterial()),true);this.actual=actual;}
        @Override public boolean isOpaqueCube(){return actual.isSolidRender();}
        @Override public int getLightValue(){return actual.lightEmission();}
    }
    private LegacyStationNativeStates(){}
    static boolean authenticReadBlock(Block block){
        if(block==null)return false;
        if(block instanceof NativeProjection)return true;
        int id=block.legacyId;
        Block[] originals=stock;
        if(id>=0&&id<originals.length&&originals[id]==block)return true;
        return id==0&&block.vanillaStatic&&block.getClass().getName().equals(API+"block.Air")&&block.getClass().getClassLoader()==loader||authenticRegistrationBlock(block);
    }
    static synchronized void prepare(ClassLoader source,Object registry)throws ReflectiveOperationException {
        if(loader!=null)return;
        loader=source;
        var raw=registry.getClass().getMethod("getRawId",Object.class);
        Block[] originals=new Block[97];
        if(!(registry instanceof Iterable<?> values))throw new IllegalStateException("Original Station block registry is not iterable");
        for(Object value:values)if(value instanceof Block block){
            int id=((Number)raw.invoke(registry,block)).intValue();if(id<0)continue;
            if(id<originals.length&&block.vanillaStatic&&block.legacyId==id)originals[id]=block;
        }
        if(originals[0]==null||!originals[0].getClass().getName().equals(API+"block.Air"))throw new IllegalStateException("Original Station AIR was not registered");
        stock=originals;pendingRegistry=registry;
    }
    static synchronized void complete()throws ReflectiveOperationException {
        ClassLoader source=loader;Object registry=pendingRegistry;if(source==null||registry==null)return;
        pendingRegistry=null;
        Class<?> statesClass=Class.forName(API+"block.States",true,source);
        Object ids=statesClass.getField("STATE_IDS").get(null);
        Class<?> idList=Class.forName(API+"util.collection.IdList",true,source);
        var raw=registry.getClass().getMethod("getRawId",Object.class);
        var blocks=new ArrayList<Entry>();
        for(Object value:(Iterable<?>)registry)if(value instanceof Block block){int id=((Number)raw.invoke(registry,block)).intValue();if(id>=0)blocks.add(new Entry(id,block));}
        blocks.sort(Comparator.comparingInt(Entry::id));
        var preparedStates=new ArrayList<Object>();
        for(Entry entry:blocks)preparedStates.addAll(LegacyStationState.statesOf(entry.block));
        var clear=idList.getMethod("clear");var add=idList.getMethod("add",Object.class);clear.invoke(ids);
        for(Object state:preparedStates)add.invoke(ids,state);
        var tracker=Class.forName(API+"registry.sync.trackers.StateIdTracker",true,source);
        var registryType=Class.forName(API+"registry.Registry",false,source);
        Function<Block,Collection<?>> getter=LegacyStationState::statesOf;
        tracker.getMethod("register",registryType,idList,Function.class).invoke(null,registry,ids,getter);
        com.legacybridge.Logger.info("[stationapi] Original state registry initialized: "+idList.getMethod("size").invoke(ids)+" states, "+blocks.size()+" source blocks");
        LegacyStationHarvestTags.apply(source,registry);
        LegacyStationWorldGen.prepare(source);
    }
    static net.minecraft.core.block.Block<?> nativeOf(Block block){
        int id=block.legacyId;Block[] originals=stock;
        if(id<0||id>=originals.length||originals[id]!=block)return null;
        if(id==0)return net.minecraft.core.block.Blocks.AIR;
        Object actual=com.legacybridge.VanillaBlocks.byLegacyId(id);
        return actual instanceof net.minecraft.core.block.Block<?> b?b:null;
    }
    static net.minecraft.src.Item stockItem(net.minecraft.core.item.Item actual,int expectedId){
        if(!(actual instanceof net.minecraft.core.item.block.ItemBlock<?> item)||actual!=item.getBlock().asItem())return null;
        var nativeBlock=item.getBlock();int family=com.legacybridge.LegacyVanillaVariants.itemFamily(actual);
        int id=family>0?family:com.legacybridge.VanillaBlocks.legacyIdOf(nativeBlock);
        Block[] originals=stock;
        if(id!=expectedId||id<=0||id>=originals.length||originals[id]==null)return null;
        var canonical=nativeOf(originals[id]);
        if(canonical==null||canonical!=nativeBlock&&com.legacybridge.LegacyVanillaVariants.family(canonical)!=id)return null;
        return originals[id].asItem();
    }
    static Object air(){Block block=stock[0];if(block==null)throw new IllegalStateException("Original Station air state unavailable");return LegacyStationState.defaultState(block);}
    static Object state(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos,net.minecraft.core.block.Block<?> actual,int data){
        if(actual==null||actual==net.minecraft.core.block.Blocks.AIR)return air();
        Object raw=actual.getLogic();if(!(raw instanceof Block))raw=com.legacybridge.LegacyContentRegistry.shimOf(actual);
        if(raw instanceof Block named&&LegacyStationContent.namedBlock(named)&&named.handle()==actual)return LegacyStationState.stateAt(named,world,pos,data);
        int old=com.legacybridge.VanillaBlocks.legacyIdOf(actual);Block[] source=stock;
        if(old>0&&old<source.length&&source[old]!=null)return LegacyStationState.defaultState(source[old]);
        Block read;synchronized(projections){read=projections.computeIfAbsent(actual,NativeProjection::new);}
        return LegacyStationState.defaultState(read);
    }
    static synchronized void release(){
        for(Block block:stock)if(block!=null)block.lb$stationState=null;
        stock=new Block[97];synchronized(projections){projections.clear();}loader=null;pendingRegistry=null;endBlockRegistration();
    }
}
