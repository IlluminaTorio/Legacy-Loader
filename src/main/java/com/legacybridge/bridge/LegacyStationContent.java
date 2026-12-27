package com.legacybridge.bridge;

import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyIdMap;
import com.legacybridge.LegacyModContainer;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.Block;
import net.minecraft.src.Item;

public final class LegacyStationContent {
    private record Named(boolean item,int raw,String namespace,String path,LegacyModContainer owner,LegacyBabricFabricContainer provider,Class<?> constructor) {}
    private static final StackWalker CALLERS=StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    private static final ThreadLocal<ArrayDeque<Named>> CONSTRUCTION=new ThreadLocal<>();
    private static final Map<Object,Named> VALUES=Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Set<String> ALLOCATED=Collections.synchronizedSet(new HashSet<>());
    private static final Map<Object,String> TRANSLATION_KEYS=Collections.synchronizedMap(new IdentityHashMap<>());
    private static volatile boolean hasNamedContent;
    private static final Set<ClassLoader> POSTED=Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private LegacyStationContent() {}

    public static int allocateItem(Object identifier){return allocate(identifier,true);}
    public static int allocateBlock(Object identifier){return allocate(identifier,false);}
    private static synchronized int allocate(Object identifier,boolean item) {
        if(identifier==null||!identifier.getClass().getName().equals("net.modificationstation.stationapi.api.util.Identifier"))throw new IllegalArgumentException("Expected original StationAPI Identifier");
        String id=identifier.toString();int colon=id.indexOf(':');
        if(colon<=0||colon!=id.lastIndexOf(':')||id.length()>192)throw new IllegalArgumentException("Invalid StationAPI identifier "+id);
        String namespace=id.substring(0,colon),path=id.substring(colon+1);




        if(!namespace.matches("[a-z0-9_.-]+")||!path.matches(item?"[A-Za-z0-9_./-]+":"[a-z0-9_./-]+"))throw new IllegalArgumentException("Invalid StationAPI identifier "+id);
        for(String component:path.split("/",-1))if(component.isEmpty()||component.equals(".")||component.equals(".."))throw new IllegalArgumentException("Invalid StationAPI identifier path "+id);
        var mod=FabricLoader.getInstance().getModContainer(namespace).orElseThrow(()->new IllegalArgumentException("No source mod for StationAPI identifier "+id));
        if(!(mod instanceof LegacyBabricFabricContainer provider))throw new IllegalArgumentException("StationAPI identifier is not owned by a loaded Babric source "+id);
        LegacyModContainer owner=provider.legacyContainer();
        Class<?> constructor=CALLERS.walk(frames->frames.filter(f->f.getMethodName().equals("<init>")&&f.getDeclaringClass().getClassLoader() instanceof LegacyClassLoader).map(StackWalker.StackFrame::getDeclaringClass).findFirst().orElse(null));
        boolean owned=CALLERS.walk(frames->frames.limit(40).anyMatch(f->provider.ownsClass(f.getClassName())));
        if(constructor==null||!owned)throw new IllegalArgumentException("StationAPI content constructor does not belong to "+namespace);
        String key=(item?"i/":"b/")+id;
        if(ALLOCATED.contains(key))throw new IllegalStateException("Duplicate StationAPI identifier "+id);
        if(item){synchronized(ALLOCATED){for(String used:ALLOCATED)
            if(!used.equals(key)&&used.equalsIgnoreCase(key))throw new IllegalStateException("Case-colliding StationAPI identifier "+id);}}

        int raw=LegacyIdMap.allocStationContent(item,owner.id,id);
        ALLOCATED.add(key);hasNamedContent=true;
        ArrayDeque<Named> stack=CONSTRUCTION.get();if(stack==null){stack=new ArrayDeque<>();CONSTRUCTION.set(stack);}
        stack.push(new Named(item,raw,namespace,path,owner,provider,constructor));
        return raw;
    }

    public static java.util.List<Block> namedBlocksSnapshot(){
        var out=new java.util.ArrayList<Block>();
        synchronized(VALUES){for(var value:VALUES.entrySet())if(!value.getValue().item&&value.getKey() instanceof Block block)out.add(block);}
        return java.util.List.copyOf(out);
    }
    public static String namedIdentifier(Block block){Named named=VALUES.get(block);return named==null||named.item?null:named.namespace+":"+named.path;}
    public static boolean namedBlock(Object block){if(!hasNamedContent)return false;Named named=VALUES.get(block);return named!=null&&!named.item;}
    public static LegacyModContainer currentConstructionOwner(){if(!hasNamedContent)return null;Named current=current();return current==null?null:current.owner;}
    private static Named current() {
        var stack=CONSTRUCTION.get();if(stack==null)return null;
        while(!stack.isEmpty()) {
            Named n=stack.peek();
            boolean active=CALLERS.walk(frames->frames.limit(40).anyMatch(f->f.getMethodName().equals("<init>")&&f.getDeclaringClass()==n.constructor));
            if(active)return n;
            stack.pop();
        }
        CONSTRUCTION.remove();return null;
    }
    public static void finishConstruction(Object value,int raw,boolean item,boolean success) {
        Named n=current();if(n==null||n.raw!=raw||n.item!=item)return;
        if(success)VALUES.put(value,n);
        var stack=CONSTRUCTION.get();stack.pop();if(stack.isEmpty())CONSTRUCTION.remove();
    }
    public static void clearConstruction(){CONSTRUCTION.remove();}

    public static synchronized void dispatch(ClassLoader shared,java.util.List<BabricBridge.BabricMod> ordered) {
        if(shared==null)return;
        var base=ordered.stream().filter(m->m.id.equals("station-api-base")&&!m.failures.containsKey("stationapi:init")&&!m.successful.isEmpty()).findFirst().orElse(null);
        var flattening=ordered.stream().filter(m->m.id.equals("station-flattening-v0")).findFirst().orElse(null);
        if(base==null||flattening==null||!POSTED.add(shared))return;
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(shared);
        try {
            Class<?> station=Class.forName("net.modificationstation.stationapi.api.StationAPI",true,shared);
            Object bus=station.getField("EVENT_BUS").get(null);
            Class<?> eventBase=Class.forName("net.mine_diver.unsafeevents.Event",true,shared);
            Class<?> busType=Class.forName("net.mine_diver.unsafeevents.EventBus",true,shared);
            LegacyStationState.bindStockSource(shared);
            for(String type:java.util.List.of("Block","Item")) {
                Class<?> eventType=null;
                try {
                    String registryName="net.modificationstation.stationapi.api.registry."+type+"Registry";
                    LegacyModContainer registryOwner=com.legacybridge.BridgeRuntime.ownerOfClass(registryName);
                    if(registryOwner==null||!registryOwner.id.equals("station-flattening-v0")) throw new IllegalStateException("Original StationAPI registry ownership unavailable");
                    Class<?> registryType=Class.forName(registryName,true,shared);
                    Object registry=registryType.getField("INSTANCE").get(null);
                    eventType=Class.forName("net.modificationstation.stationapi.api.event.registry."+type+"RegistryEvent",true,shared);
                    Object event=eventType.getConstructor().newInstance();
                    Object result=busType.getMethod("post",eventBase).invoke(bus,event);
                    if(result!=event)throw new IllegalStateException("Unexpected StationAPI registry event result");
                    com.legacybridge.Logger.info("[stationapi] Original "+type+"RegistryEvent dispatched, entries="+registryType.getMethod("size").invoke(registry));
                    if(type.equals("Block")){LegacyStationNativeStates.prepare(shared,registry);LegacyStationState.prepareLayouts();}
                } catch(Throwable failure) {
                    Throwable reason=failure;while(reason.getCause()!=null&&reason.getCause()!=reason)reason=reason.getCause();
                    if(reason instanceof VirtualMachineError fatal)throw fatal;if(reason instanceof ThreadDeath fatal)throw fatal;
                    String message="Original "+type+"RegistryEvent incomplete: "+reason;
                    flattening.fail("stationapi:"+type+"RegistryEvent",message);
                    if(eventType!=null)for(var candidate:ordered)if(listens(candidate,eventType,shared)) candidate.fail("stationapi:"+type+"RegistryEvent",message);
                    com.legacybridge.Logger.error("[stationapi] "+message,failure);
                } finally {clearConstruction();}
            }
            try {LegacyRetroFurnaceCompat.registerSourceTile(shared,ordered);}
            catch(ReflectiveOperationException|java.io.IOException|RuntimeException|LinkageError failure){
                for(var candidate:ordered)if(candidate.id.equals("retroblocks"))candidate.fail("stationapi:RetroFurnaceTile",String.valueOf(failure));
                com.legacybridge.Logger.error("[stationapi] Original RetroBlocks tile registration incomplete",failure);
            }
            try {LegacyStationBlockItems.dispatch(shared,bus,busType,eventBase);}
            catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                String message="Original BlockItemRegistryEvent incomplete: "+failure;
                for(var candidate:ordered)if(candidate.id.equals("station-blockitems-v0")||candidate.id.equals("station-vanilla-fix-v0"))candidate.fail("stationapi:BlockItemRegistryEvent",message);
                com.legacybridge.Logger.error("[stationapi] "+message,failure);
            }
        } catch(Throwable failure) {
            if(failure instanceof VirtualMachineError fatal)throw fatal;
            if(failure instanceof ThreadDeath fatal)throw fatal;
            flattening.fail("stationapi:registries",String.valueOf(failure));com.legacybridge.Logger.error("[stationapi] Registry lifecycle unavailable",failure);
        } finally {clearConstruction();Thread.currentThread().setContextClassLoader(previous);}
    }

    public static void completeNativeStates(){
        try{LegacyStationNativeStates.complete();}
        catch(ReflectiveOperationException|RuntimeException|LinkageError failure){com.legacybridge.Logger.error("[stationapi] Original native state registration incomplete",failure);}
    }

    static boolean listens(BabricBridge.BabricMod mod,Class<?> event,ClassLoader shared) {
        for(String key:mod.entrypoints.keySet())if(key.startsWith("stationapi:event_bus"))for(String name:mod.entrypoints.get(key)) {
            if(!mod.successful.contains(key+":"+name))continue;
            try {
                for(Class<?> type=Class.forName(name,false,shared);type!=null&&type!=Object.class;type=type.getSuperclass())
                    for(var method:type.getDeclaredMethods())if(method.getParameterCount()==1&&method.getParameterTypes()[0]==event)return true;
            } catch(LinkageError|ReflectiveOperationException ignored){}
        }
        return false;
    }

    public static void release(ClassLoader loader) {
        LegacyStationItemTags.release(loader);LegacyStationState.releaseStockSource(loader);LegacyStationWorldGen.release(loader);LegacyStationLayeredItemArt.release(loader);LegacyStationLanguage.release(loader);
        synchronized(VALUES){var it=VALUES.entrySet().iterator();while(it.hasNext()){var entry=it.next();var named=entry.getValue();if(named.owner.classLoader==loader){ALLOCATED.remove((named.item?"i/":"b/")+named.namespace+":"+named.path);TRANSLATION_KEYS.remove(entry.getKey());it.remove();}}}
        var stack=CONSTRUCTION.get();if(stack!=null){stack.removeIf(n->n.owner.classLoader==loader);if(stack.isEmpty())CONSTRUCTION.remove();}
    }

    public static void reserveRegistryEntry(Object registry,int requested,Object value) {
        String type=registry.getClass().getName();int raw;
        if(type.equals("net.modificationstation.stationapi.api.registry.ItemRegistry")&&value instanceof Item item)raw=item.legacyId;
        else if(type.equals("net.modificationstation.stationapi.api.registry.BlockRegistry")&&value instanceof Block block)raw=block.legacyId;
        else return;
        if(raw<0)throw new IllegalStateException("No assigned StationAPI legacy content ID");
        try {
            if(((Number)registry.getClass().getMethod("getRawId",Object.class).invoke(registry,value)).intValue()<0)
                registry.getClass().getMethod("createReservedEntry",int.class,Object.class).invoke(registry,raw,value);
        } catch(ReflectiveOperationException e) {throw new IllegalStateException("Cannot reserve original StationAPI registry entry",e.getCause()==null?e:e.getCause());}
    }
    public static Block disableAutoItemRegistration(Block block) {if(block!=null)block.lb$stationAutoItemDisabled=true;return block;}
    public static boolean isAutoItemRegistrationDisabled(Block block) {return block==null||block.lb$stationAutoItemDisabled;}

    static String declaredTranslationKey(Object value){return TRANSLATION_KEYS.get(value);}
    public static Item setItemTranslationKey(Object value,Object namespace,String key) {
        if(!(value instanceof Item item))throw new IllegalArgumentException("Not a legacy StationAPI item");
        Named named=VALUES.get(item);if(named==null) return item.setItemName(namespace+"."+key);
        var pending=LegacyContentRegistry.itemOf(item);if(pending==null)throw new IllegalStateException("No native pending StationAPI item");
        String raw=namespace+"."+key;
        pending.stationNamed=true;pending.slug=named.path;
        if(!pending.registered)pending.display=localName(named,"item."+raw+".name",key);
        Item result=item.setItemName(raw);
        if(!pending.registered)throw new IllegalStateException("Native StationAPI item registration failed: "+named.namespace+":"+named.path);
        TRANSLATION_KEYS.put(item,"item."+raw+".name");return result;
    }
    public static Block setBlockTranslationKey(Object value,Object namespace,String key) {
        if(!(value instanceof Block block))throw new IllegalArgumentException("Not a legacy StationAPI block");
        Named named=VALUES.get(block);if(named==null)return block.setBlockName(namespace+"."+key);
        var pending=LegacyContentRegistry.blockOf(block);if(pending==null)throw new IllegalStateException("No native pending StationAPI block");
        String raw=namespace+"."+key;
        pending.stationNamed=true;pending.slug=named.path;
        if(!pending.registered)pending.display=localName(named,"tile."+raw+".name",key);
        Block result=block.setBlockName(raw);
        if(!pending.registered)throw new IllegalStateException("Native StationAPI block registration failed: "+named.namespace+":"+named.path);
        TRANSLATION_KEYS.put(block,"tile."+raw+".name");return result;
    }
    public static Item setItemTranslationIdentifier(Object value,Object identifier){String[] id=identifier.toString().split(":",2);return setItemTranslationKey(value,id[0],id[1]);}
    public static Block setBlockTranslationIdentifier(Object value,Object identifier){String[] id=identifier.toString().split(":",2);return setBlockTranslationKey(value,id[0],id[1]);}
    private static String localName(Named named,String key,String fallback) {
        try {
            var path=named.provider.findPath("assets/"+named.namespace+"/stationapi/lang/en_US.lang");
            if(path.isPresent()&&java.nio.file.Files.size(path.get())<=(1<<20))try(var reader=java.nio.file.Files.newBufferedReader(path.get(),java.nio.charset.StandardCharsets.UTF_8)) {
                java.util.Properties props=new java.util.Properties();props.load(reader);
                String text=props.getProperty(key);



                if(text==null){
                    String kind=named.item?"item.":"tile.", prefix=kind+named.namespace+".";
                    if(key.startsWith(prefix))text=props.getProperty(kind+"@."+key.substring(prefix.length()));
                }
                if(text!=null&&!text.isBlank())return text;
            }
        } catch(java.io.IOException|RuntimeException ignored){}
        StringBuilder text=new StringBuilder();for(String word:fallback.replace('/','_').split("_")){if(word.isEmpty())continue;if(text.length()>0)text.append(' ');text.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));}return text.length()==0?fallback:text.toString();
    }
    public static LegacyStationModelArt.Projection blockArt(Object block) {
        Named named=VALUES.get(block);if(named==null||named.item||FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return null;
        try {
            var result=LegacyStationModelArt.projectCube(named.namespace,named.path,named.provider);
            if(result==null)com.legacybridge.Logger.warn("[stationapi] Original model outside supported full-cube projection: "+named.namespace+":"+named.path);
            return result;
        } catch(java.io.IOException|RuntimeException failure) {
            com.legacybridge.Logger.warn("[stationapi] Original model unavailable for "+named.namespace+":"+named.path+": "+failure.getMessage());
            return null;
        }
    }
    public static LegacyStationModelArt.Projection[] stateArts(Object block) {
        Named named=VALUES.get(block);if(named==null||named.item||!(block instanceof net.minecraft.src.Block shim)||FabricLoader.getInstance().getEnvironmentType()!=net.fabricmc.api.EnvType.CLIENT)return null;
        try {
            var states=LegacyStationState.modelStates(shim);if(states.isEmpty())return null;
            var art=new LegacyStationModelArt.Projection[states.size()];
            var budget=new LegacyStationModelArt.PixelBudget(16L*1024*1024);
            for(int i=0;i<art.length;i++) {
                art[i]=LegacyStationModelArt.projectCube(named.namespace,named.path,named.provider,states.get(i),budget);
                if(art[i]==null){com.legacybridge.Logger.warn("[stationapi] Original state model outside supported full-cube projection: "+named.namespace+":"+named.path+" "+states.get(i));return null;}
            }
            return art;
        }catch(java.io.IOException|RuntimeException failure){com.legacybridge.Logger.warn("[stationapi] Original state models unavailable: "+named.namespace+":"+named.path+": "+failure.getMessage());return null;}
    }
    public static BufferedImage itemArt(Object item) {
        Named named=VALUES.get(item);if(named==null||!named.item)return null;
        try {
            String texturePath=named.path;
            if(LegacyPaxelsCompat.verified(named.owner.jar))texturePath=LegacyPaxelsCompat.texturePath(texturePath);
            var path=named.provider.findPath("assets/"+named.namespace+"/stationapi/textures/item/"+texturePath+".png");
            if(path.isPresent()&&java.nio.file.Files.size(path.get())<=(16L<<20))try(var in=java.nio.file.Files.newInputStream(path.get());var imageIn=ImageIO.createImageInputStream(in)) {
                if(imageIn==null)return null;var readers=ImageIO.getImageReaders(imageIn);if(!readers.hasNext())return null;var reader=readers.next();
                try {reader.setInput(imageIn,true,true);int w=reader.getWidth(0),h=reader.getHeight(0);if(w<1||h<1||w>4096||h>4096)return null;return reader.read(0);}finally{reader.dispose();}
            }
        } catch(java.io.IOException|RuntimeException ignored){}
        if(item instanceof Item source&&FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.CLIENT)
            return LegacyStationLayeredItemArt.project(source,named.namespace,named.path,named.owner.classLoader);
        return null;
    }
}
