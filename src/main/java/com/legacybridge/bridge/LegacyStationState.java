package com.legacybridge.bridge;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import net.minecraft.src.Block;

public final class LegacyStationState {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final class Entry {
        Object manager;
        Object defaultState;
        List<?> states=List.of();
        List<Object> ordered=List.of();
        Map<Object,Integer> ordinalByState=Map.of();
        int[] wideSlots;
        List<Map<String,String>> wideVisualProperties=List.of();
        int[] wideVisualOrdinals=new int[]{0};
        ToIntFunction<Object> luminance;
        boolean worldAccessed,layoutLocked;
        volatile int[] nativeEmission;
    }
    private static volatile boolean statefulPresent;
    private static volatile ClassLoader stockSource;
    private record RegistryAccess(ClassLoader source,Object registry,Class<?> reference,java.lang.reflect.Method getEntry,
                                  java.lang.reflect.Method isIn,java.lang.reflect.Method contains,java.lang.reflect.Method streamTags,boolean contextual){}
    private static volatile RegistryAccess registryAccess;
    private static RegistryAccess registryAccess()throws ReflectiveOperationException{
        ClassLoader source=stockSource;RegistryAccess current=registryAccess;
        if(source==null)throw new IllegalStateException("Original Station registry unavailable");
        if(current!=null&&current.source==source)return current;
        return initializeRegistryAccess(source);
    }
    private static synchronized RegistryAccess initializeRegistryAccess(ClassLoader source)throws ReflectiveOperationException{
        RegistryAccess current=registryAccess;if(current!=null&&current.source==source)return current;
        if(stockSource!=source)throw new IllegalStateException("Original Station registry source changed");
        var registry=Class.forName(API+"registry.BlockRegistry",true,source);
        var reference=Class.forName(API+"registry.RegistryEntry$Reference",false,source);
        var entry=Class.forName(API+"registry.RegistryEntry",false,source);
        var list=Class.forName(API+"registry.RegistryEntryList",false,source);
        var tag=Class.forName(API+"tag.TagKey",false,source);
        if(registry.getClassLoader()!=source||reference.getClassLoader()!=source)throw new IllegalStateException("Foreign Station registry");
        if(LegacyStationOldRegistry.verifiedRegistry(source))return registryAccess=new RegistryAccess(source,registry.getField("INSTANCE").get(null),reference,
                registry.getMethod("getEntry",Object.class),reference.getMethod("isIn",tag),list.getMethod("contains",entry),reference.getMethod("streamTags"),false);
        var context=Class.forName(API+"tag.context.TagEvaluationContext",false,source);
        return registryAccess=new RegistryAccess(source,registry.getField("INSTANCE").get(null),reference,
                registry.getMethod("getEntry",Object.class),reference.getMethod("isIn",tag,context),
                list.getMethod("contains",entry,context),reference.getMethod("streamTags",context),true);
    }
    private static Object actualEntry(RegistryAccess a,Object value)throws ReflectiveOperationException{
        Object entry=a.getEntry.invoke(a.registry,sourceBlock(value));
        return a.reference.isInstance(entry)?entry:null;
    }
    private static IllegalStateException registryFailure(ReflectiveOperationException failure){
        Throwable cause=failure instanceof InvocationTargetException&&failure.getCause()!=null?failure.getCause():failure;
        if(cause instanceof Error error)throw error;
        if(cause instanceof RuntimeException runtime)throw runtime;
        return new IllegalStateException("Original Station registry entry access failed",cause);
    }
    public static Object registryEntry(Object value){
        try{return actualEntry(registryAccess(),value);}catch(ReflectiveOperationException failure){throw registryFailure(failure);}
    }
    public static boolean registryIsIn(Object value,Object tag,Object context){
        try{var a=registryAccess();Object entry=actualEntry(a,value);return entry!=null&&Boolean.TRUE.equals((a.contextual?a.isIn.invoke(entry,tag,context):a.isIn.invoke(entry,tag)));}
        catch(ReflectiveOperationException failure){throw registryFailure(failure);}
    }
    public static boolean registryListContains(Object list,Object value,Object context){
        try{var a=registryAccess();Object entry=actualEntry(a,value);return entry!=null&&Boolean.TRUE.equals((a.contextual?a.contains.invoke(list,entry,context):a.contains.invoke(list,entry)));}
        catch(ReflectiveOperationException failure){throw registryFailure(failure);}
    }
    public static java.util.stream.Stream<?> registryStreamTags(Object value,Object context){
        try{var a=registryAccess();Object entry=actualEntry(a,value);return entry==null?java.util.stream.Stream.empty():(java.util.stream.Stream<?>)(a.contextual?a.streamTags.invoke(entry,context):a.streamTags.invoke(entry));}
        catch(ReflectiveOperationException failure){throw registryFailure(failure);}
    }
    static void bindStockSource(ClassLoader source){stockSource=source;}
    static void releaseStockSource(ClassLoader source){if(stockSource==source){stockSource=null;registryAccess=null;LegacyStationNativeStates.release();LegacyStationWorldState.release(source);}}
    private static Block sourceBlock(Object value){
        if(value instanceof Block block&&(LegacyStationContent.namedBlock(block)||LegacyStationNativeStates.authenticReadBlock(block)))return block;
        throw new IllegalStateException("No original or exact native Station block representation");
    }
    static List<?> statesOf(Block block){return entry(sourceBlock(block)).states;}

    private LegacyStationState(){}

    private static Block named(Object value) {
        if(!(value instanceof Block block)||!LegacyStationContent.namedBlock(block))
            throw new IllegalStateException("Station state is only supported for original named blocks");
        return block;
    }
    private static Entry entry(Block block) {
        if(block.lb$stationState instanceof Entry e)return e;
        synchronized(block) {
            if(block.lb$stationState instanceof Entry e)return e;
            Entry e=new Entry();
            try {
                ClassLoader source=LegacyStationContent.namedBlock(block)?block.getClass().getClassLoader():stockSource;
                if(source==null)throw new IllegalStateException("Original Station source loader unavailable");
                Class<?> builderClass=Class.forName(API+"state.StateManager$Builder",true,source);
                Class<?> factoryClass=Class.forName(API+"state.StateManager$Factory",true,source);
                Class<?> stateClass=Class.forName(API+"block.BlockState",true,source);
                Class<?> immutableMap=Class.forName("com.google.common.collect.ImmutableMap",true,source);
                Class<?> mapCodec=Class.forName("com.mojang.serialization.MapCodec",true,source);
                Object builder=builderClass.getConstructor(Object.class).newInstance(block);
                if(LegacyStationContent.namedBlock(block))try{block.getClass().getMethod("appendProperties",builderClass).invoke(block,builder);}catch(NoSuchMethodException absent){}
                var properties=builderClass.getDeclaredField("namedProperties");properties.setAccessible(true);
                long count=1;for(Object property:((Map<?,?>)properties.get(builder)).values()){
                    Collection<?> values=(Collection<?>)property.getClass().getMethod("getValues").invoke(property);
                    if(values.isEmpty()||count>4096L/values.size())throw new IllegalStateException("Station block exceeds 4096 bounded source property states");count*=values.size();
                }
                var constructor=stateClass.getConstructor(Block.class,immutableMap,mapCodec);
                Object factory=Proxy.newProxyInstance(source,new Class[]{factoryClass},(proxy,method,args)->{
                    if(method.getName().equals("create")&&args!=null&&args.length==3)return constructor.newInstance(args);
                    throw new UnsupportedOperationException(method.toString());
                });
                Function<Object,Object> lookup=owner->owner==block?e.defaultState:defaultState(owner);
                e.manager=builderClass.getMethod("build",Function.class,factoryClass).invoke(builder,lookup,factory);
                e.defaultState=e.manager.getClass().getMethod("getDefaultState").invoke(e.manager);
                e.states=List.copyOf((List<?>)e.manager.getClass().getMethod("getStates").invoke(e.manager));
                if(e.defaultState==null||e.states.size()!=count)throw new IllegalStateException("Original Station state manager did not build all properties");
                block.lb$stationState=e;if(e.states.size()>1)statefulPresent=true;if(e.states.size()>16&&LegacyStationContent.namedBlock(block))LegacyWideStationState.enable();return e;
            } catch(ReflectiveOperationException ex) {
                Throwable cause=ex instanceof InvocationTargetException&&ex.getCause()!=null?ex.getCause():ex;
                if(cause instanceof Error error)throw error;
                throw new IllegalStateException("Original Station state manager failed",cause);
            }
        }
    }
    public static void prepareLayouts(){
        for(Block block:LegacyStationContent.namedBlocksSnapshot()){
            String id=LegacyStationContent.namedIdentifier(block);
            if(id==null)continue;
            boolean mayHaveProperties=block.lb$stationState instanceof Entry;
            if(!mayHaveProperties){
                try{Class<?> builder=Class.forName(API+"state.StateManager$Builder",false,block.getClass().getClassLoader());
                    block.getClass().getMethod("appendProperties",builder);mayHaveProperties=true;
                }catch(ReflectiveOperationException|LinkageError absent){}
            }
            if(mayHaveProperties||com.legacybridge.LegacyIdMap.hasStationStateLayout(id)){
                Entry e=entry(block);verifyLayout(block,e);prepareEmission(block,e);
            }
        }
    }
    private static void verifyLayout(Block block,Entry e){
        if(e.layoutLocked)return;
        synchronized(block){
            if(e.layoutLocked)return;
            String id=LegacyStationContent.namedIdentifier(block);
            if(id==null)throw new IllegalStateException("Missing original Station block identity");
            if(e.states.size()==1&&!com.legacybridge.LegacyIdMap.hasStationStateLayout(id)){e.ordered=List.of(e.defaultState);e.ordinalByState=Map.of(e.defaultState,0);e.layoutLocked=true;return;}
            try{
                var sha=java.security.MessageDigest.getInstance("SHA-256");
                sha.update("legacybridge-station-state-layout-v1".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                var ordered=new java.util.ArrayList<Object>();ordered.add(e.defaultState);for(Object state:e.states)if(state!=e.defaultState)ordered.add(state);
                Class<?> prop=Class.forName(API+"state.property.Property",false,block.getClass().getClassLoader());
                var name=prop.getMethod("getName");var valueName=prop.getMethod("name",Comparable.class);
                var propertyStates=new java.util.ArrayList<Map<String,String>>(ordered.size());
                for(Object state:ordered){
                    var entries=(Map<?,?>)state.getClass().getMethod("getEntries").invoke(state);var sorted=new java.util.TreeMap<String,String>();
                    for(var entry:entries.entrySet()){
                        String key=(String)name.invoke(entry.getKey()),value=(String)valueName.invoke(entry.getKey(),entry.getValue());
                        if(key==null||value==null||key.length()>128||value.length()>128||sorted.putIfAbsent(key,value)!=null)
                            throw new IllegalStateException("Invalid original Station property name/value");
                    }
                    propertyStates.add(Map.copyOf(sorted));
                    digestText(sha,Integer.toString(sorted.size()));
                    for(var entry:sorted.entrySet()){digestText(sha,entry.getKey());digestText(sha,entry.getValue());}
                }
                if(e.states.size()>16){prepareWideVisualLayout(block,e,ordered,propertyStates);digestText(sha,"wide-station-projection-v1");for(int slot:e.wideSlots)digestText(sha,Integer.toString(slot));}
                com.legacybridge.LegacyIdMap.verifyStationStateLayout(id,e.states.size(),java.util.HexFormat.of().formatHex(sha.digest()));
                e.ordered=List.copyOf(ordered);var map=new java.util.IdentityHashMap<Object,Integer>();for(int i=0;i<ordered.size();i++)map.put(ordered.get(i),i);e.ordinalByState=java.util.Collections.unmodifiableMap(map);
                e.layoutLocked=true;
            }catch(ReflectiveOperationException|java.security.NoSuchAlgorithmException failure){throw new IllegalStateException("Cannot validate original Station property state layout "+id,failure);}
        }
    }
    public static List<Map<String,String>> modelStates(Block block) {
        if(!(block.lb$stationState instanceof Entry e)||e.states.size()<2)return List.of();
        verifyLayout(block,e);if(e.states.size()>16)return e.wideVisualProperties;
        return allModelStates(block);
    }
    static List<Map<String,String>> allModelStates(Block block) {
        Entry e=entry(named(block));verifyLayout(block,e);
        if(e.ordered.size()>512)return List.of();
        var ordered=e.ordered;
        var result=new java.util.ArrayList<Map<String,String>>();
        try {
            Class<?> prop=Class.forName(API+"state.property.Property",false,block.getClass().getClassLoader());
            var name=prop.getMethod("getName");var valueName=prop.getMethod("name",Comparable.class);
            for(Object state:ordered){
                var entries=(Map<?,?>)state.getClass().getMethod("getEntries").invoke(state);var sorted=new java.util.TreeMap<String,String>();
                for(var entry:entries.entrySet())sorted.put((String)name.invoke(entry.getKey()),(String)valueName.invoke(entry.getKey(),entry.getValue()));
                result.add(Map.copyOf(sorted));
            }
            return List.copyOf(result);
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Cannot obtain original Station model properties",failure);}
    }




    private static void prepareWideVisualLayout(Block block,Entry e,List<Object> ordered,List<Map<String,String>> properties)throws ReflectiveOperationException{
        e.wideSlots=new int[ordered.size()];java.util.List<String> keys;
        try{keys=LegacyStationContent.stateVariantKeys(block,properties);}catch(java.io.IOException|RuntimeException bad){keys=java.util.Collections.nCopies(properties.size(),null);}
        var groups=new java.util.LinkedHashMap<String,Integer>();var representatives=new java.util.ArrayList<Integer>();var visualProps=new java.util.ArrayList<Map<String,String>>();String defaultKey=keys.get(0);
        for(int i=0;i<keys.size();i++){
            String visual=keys.get(i);if(visual==null)visual=defaultKey;
            int light=e.luminance==null?block.getLightValue():((Number)ordered.get(i).getClass().getMethod("getLuminance").invoke(ordered.get(i))).intValue();if(light<0||light>15)throw new IllegalStateException("Original Station luminance outside native range");
            String group=(visual==null?"missing":visual)+"#"+light;Integer slot=groups.get(group);
            if(slot==null){if(groups.size()>=16){java.util.Arrays.fill(e.wideSlots,0);e.wideVisualProperties=List.of();e.wideVisualOrdinals=new int[]{0};com.legacybridge.Logger.warn("[stationapi] Wide source state art has more than 16 distinct visual/light variants; source properties remain available but native model is default: "+LegacyStationContent.namedIdentifier(block));return;}
                slot=groups.size();groups.put(group,slot);representatives.add(i);visualProps.add(keys.get(i)==null?properties.get(0):properties.get(i));}
            e.wideSlots[i]=slot;
        }
        e.wideVisualOrdinals=representatives.stream().mapToInt(Integer::intValue).toArray();e.wideVisualProperties=defaultKey==null?List.of():List.copyOf(visualProps);
    }
    private static void digestText(java.security.MessageDigest sha,String text){
        byte[] bytes=text.getBytes(java.nio.charset.StandardCharsets.UTF_8);int n=bytes.length;
        sha.update((byte)(n>>>24));sha.update((byte)(n>>>16));sha.update((byte)(n>>>8));sha.update((byte)n);sha.update(bytes);
    }
    private static void prepareEmission(Block block,Entry e){
        if(e.luminance==null||e.nativeEmission!=null)return;
        var ordered=new java.util.ArrayList<Object>();if(e.states.size()>16){for(int i:e.wideVisualOrdinals)ordered.add(e.ordered.get(i));}else{ordered.add(e.defaultState);for(Object state:e.states)if(state!=e.defaultState)ordered.add(state);}
        int[] values=new int[ordered.size()];
        try{
            for(int i=0;i<values.length;i++){
                Object state=ordered.get(i);values[i]=((Number)state.getClass().getMethod("getLuminance").invoke(state)).intValue();
                if(values[i]<0||values[i]>15)throw new IllegalStateException("Original Station luminance outside native range");
            }
        }catch(ReflectiveOperationException failure){throw new IllegalStateException("Cannot obtain original Station luminance",failure);}
        var nativeBlock=block.handle();if(nativeBlock==null)throw new IllegalStateException("Original Station block is not physically registered");
        e.nativeEmission=values;nativeBlock.withLightEmission(values[0]);net.minecraft.core.block.Blocks.lightEmission[nativeBlock.id()]=values[0];
        boolean dynamic=false;for(int value:values)if(value!=values[0]){dynamic=true;break;}
        if(dynamic)LegacyStationLighting.register(nativeBlock.id());
    }
    public static int emission(Block block,int data,int fallback){
        if(!(block.lb$stationState instanceof Entry e)||e.nativeEmission==null)return fallback;
        int n=(data>>>4)&15;return n<e.nativeEmission.length?e.nativeEmission[n]:e.nativeEmission[0];
    }
    public static int nativeEmission(int id,int data,int fallback){
        var actual=net.minecraft.core.block.Blocks.getBlock(id);if(actual==null)return fallback;
        Object shim=actual.getLogic();if(!(shim instanceof Block))shim=com.legacybridge.LegacyContentRegistry.shimOf(actual);
        return shim instanceof Block block?emission(block,data,fallback):fallback;
    }
    public static Object stateForData(Block block,int data){
        Entry e=entry(named(block));
        verifyLayout(block,e);
        if(e.states.size()>16)throw new IllegalStateException("Wide Station source state requires physical world position");if(data<0||data>255)throw new IllegalStateException("Station state is outside the native high-nibble projection");
        e.worldAccessed=true;int number=com.legacybridge.LegacyOreHostCompat.legacyData(block,data)>>>4;
        if(number==0)return e.defaultState;
        for(Object state:e.states)if(state!=e.defaultState&&--number==0)return state;
        throw new IllegalStateException("Unknown saved Station property state for "+block);
    }
    public static int dataForState(Block block,Object state,int legacyMeta){
        Entry e=entry(named(block));
        verifyLayout(block,e);if(legacyMeta<0||legacyMeta>15)throw new IllegalArgumentException("Station metadata outside native projection");
        e.worldAccessed=true;int n=ordinalOf(block,state);


        int projected=e.states.size()>16?visualSlot(block,n):n;return (projected<<4)|legacyMeta;
    }
    public static int ordinalOf(Block block,Object state){Entry e=entry(named(block));verifyLayout(block,e);Integer n=e.ordinalByState.get(state);if(n==null)throw new IllegalArgumentException("State does not belong to the original named block");return n;}
    public static Object stateAtOrdinal(Block block,int ordinal){Entry e=entry(named(block));verifyLayout(block,e);if(ordinal<0||ordinal>=e.ordered.size())throw new IllegalArgumentException("Unknown original Station state index");e.worldAccessed=true;return e.ordered.get(ordinal);}
    public static boolean wideBlock(Block block){return block!=null&&block.lb$stationState instanceof Entry e&&e.states.size()>16;}
    public static boolean wideNative(net.minecraft.core.block.Block<?> b){if(!statefulPresent||b==null)return false;Object shim=b.getLogic();if(!(shim instanceof Block))shim=com.legacybridge.LegacyContentRegistry.shimOf(b);return shim instanceof Block block&&wideBlock(block);}
    public static int stateCount(net.minecraft.core.block.Block<?> b){Object shim=b==null?null:b.getLogic();if(!(shim instanceof Block))shim=com.legacybridge.LegacyContentRegistry.shimOf(b);return shim instanceof Block block&&block.lb$stationState instanceof Entry e?e.states.size():0;}
    private static int visualSlot(Block block,int n){Entry e=entry(named(block));return e.wideSlots==null?0:e.wideSlots[n];}
    public static Object stateAt(Block block,net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos,int nativeData){return wideBlock(block)?stateAtOrdinal(block,LegacyWideStationState.ordinal(world,pos,block.handle())):stateForData(block,nativeData);}
    public static boolean hasProjectedStates(){return statefulPresent;}
    public static boolean statefulNative(net.minecraft.core.block.Block<?> nativeBlock) {
        if(!statefulPresent||nativeBlock==null)return false;
        Object shim=nativeBlock.getLogic();
        if(!(shim instanceof Block))shim=com.legacybridge.LegacyContentRegistry.shimOf(nativeBlock);
        return shim instanceof Block block&&block.lb$stationState instanceof Entry e&&e.states.size()>1;
    }
    public static int legacyData(net.minecraft.core.block.Block<?> block,int data){
        int original=com.legacybridge.LegacyOreHostCompat.legacyData(block,data);
        return statefulNative(block)?original&15:original;
    }
    public static int preserveLegacyData(net.minecraft.core.world.World world,net.minecraft.core.world.pos.TilePosc pos,int data){
        return statefulPresent&&statefulNative(world.getBlockType(pos))?(world.getBlockData(pos)&240)|(data&15):data;
    }
    public static boolean propertyless(Block block){return entry(named(block)).states.size()==1;}
    public static Object defaultState(Object value){return entry(sourceBlock(value)).defaultState;}
    public static Object manager(Object value){return entry(sourceBlock(value)).manager;}
    public static void setDefaultState(Object value,Object state) {
        Entry e=entry(named(value));if(e.states.stream().noneMatch(s->s==state))throw new IllegalArgumentException("State does not belong to this original block");
        if((e.worldAccessed||e.layoutLocked)&&e.defaultState!=state)throw new IllegalStateException("Cannot change Station default state after native world access");e.defaultState=state;
    }
    public static Block setLuminance(Object value,ToIntFunction<Object> provider){
        Block block=named(value);Entry e=entry(block);if(provider==null)throw new IllegalArgumentException("Missing Station luminance provider");e.luminance=provider;
        return block;
    }
    public static ToIntFunction<Object> luminanceProvider(Block block) {
        Entry e=entry(sourceBlock(block));
        return e.luminance==null?state->block.getLightValue():e.luminance;
    }
}
