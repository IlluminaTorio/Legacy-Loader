package com.legacybridge.bridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyModManager;
import com.legacybridge.Logger;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.data.tag.Tag;
import net.minecraft.core.item.tool.ItemToolPickaxe;
import net.minecraft.src.Block;
import net.minecraft.src.Item;



final class LegacyStationHarvestTags {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final List<String> TOOLS=List.of("pickaxe","axe","shovel","hoe","sword","shears");
    private static final List<String> LEVELS=List.of("needs_stone_tool","needs_iron_tool","needs_diamond_tool");
    private static final int MAX_TAGS=256, MAX_ENTRIES=1024, MAX_TOTAL_ENTRIES=8192;
    private static final int MAX_DISCOVERY_PATHS=8192, MAX_DISCOVERED_TAGS=1024;
    private LegacyStationHarvestTags(){}
    static void apply(ClassLoader source,Object registry) {
        try {
            if(!owned(source,API+"registry.BlockRegistry","station-flattening-v0")
                    ||!owned(source,API+"tag.TagFile","station-registry-api-v0"))return;
            boolean tools=owned(source,API+"item.tool.ToolLevel","station-tools-api-v1");
            Session<Block> s=new Session<>(source,registry,"blocks",MAX_TAGS,Block.class);


            if(tools){for(String tool:TOOLS)s.read("minecraft:mineable/"+tool);
                for(String level:LEVELS)s.read("minecraft:"+level);}
            s.readAuthored();
            s.resolve();
            if(s.resolved.isEmpty())return;
            s.bind();
            if(tools)s.project();else Logger.info("[stationapi] Original authored block tags bound: "+s.resolved.size()+"; native tools API inactive");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.warn("[stationapi] Original mining tags incomplete: "+failure);
        }
    }
    static void applyItems(ClassLoader source,Object registry){
        try{
            if(!owned(source,API+"registry.ItemRegistry","station-flattening-v0")||!owned(source,API+"tag.TagFile","station-registry-api-v0"))return;
            Session<Item> s=new Session<>(source,registry,"items",512,Item.class);
            s.readAuthored();s.resolve();if(s.resolved.isEmpty())return;s.bind();
            Logger.info("[stationapi] Original authored item tag membership bound via native source codec: "+s.resolved.size()+" tags");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){Logger.warn("[stationapi] Original item tags incomplete: "+failure);}
    }
    private static boolean owned(ClassLoader source,String type,String id){
        var owner=com.legacybridge.BridgeRuntime.ownerOfClass(type);
        return owner!=null&&owner.classLoader==source&&id.equals(owner.id)&&owner.active();
    }
    private record Definition(String provider,List<?> entries,List<?> remove,boolean replace){}
    private static final class Limit extends IllegalArgumentException{Limit(String message){super(message);}}
    private static final class Session<T>{
        final Class<T> valueType; final String plural; final int maxTags; final boolean old;
        final Object registry,registryKey,codec,jsonOps,always;
        final Class<?> idClass,tagClass,keyClass,referenceClass,tagEntryClass;
        final Method of,get,getId,getEntry,tagOf,parse,result,entries,remove,replace,requiredTags,optionalTags,buildGroup;
        final Constructor<?> trackedConstructor,groupConstructor;
        final List<LegacyBabricFabricContainer> providers;
        final Map<Object,List<Object>> tracked=new LinkedHashMap<>();
        final Map<String,Map<T,Predicate<?>>> resolved=new LinkedHashMap<>();
        final Set<String> missing=new HashSet<>();
        long bytes;int totalEntries;
        Session(ClassLoader source,Object registry,String plural,int maxTags,Class<T> valueType)throws ReflectiveOperationException{
            this.registry=registry;this.plural=plural;this.maxTags=maxTags;this.valueType=valueType;old=LegacyStationOldRegistry.verifiedRegistry(source);
            var registryType=Class.forName(API+"registry."+(valueType==Block.class?"BlockRegistry":"ItemRegistry"),true,source);
            idClass=Class.forName(API+"util.Identifier",false,source);
            tagClass=Class.forName(API+"tag.TagKey",false,source);
            keyClass=Class.forName(API+"registry.RegistryKey",false,source);
            referenceClass=Class.forName(API+"registry.RegistryEntry$Reference",false,source);
            if(registryType.getClassLoader()!=source||idClass.getClassLoader()!=source||tagClass.getClassLoader()!=source
                    ||registry!=registryType.getField("INSTANCE").get(null))throw new IllegalArgumentException("Source block tag registry ownership mismatch");
            registryKey=old?registryType.getMethod("getKey").invoke(registry):registryType.getField("KEY").get(null);
            of=idClass.getMethod("of",String.class);get=registryType.getMethod("get",idClass);
            getId=registryType.getMethod("getId",Object.class);getEntry=registryType.getMethod("getEntry",Object.class);
            tagOf=tagClass.getMethod("of",keyClass,idClass);
            Class<?> codecType=Class.forName("com.mojang.serialization.Codec",false,source);
            Class<?> opsType=Class.forName("com.mojang.serialization.DynamicOps",false,source);
            Class<?> resultType=Class.forName("com.mojang.serialization.DataResult",false,source);
            Class<?> tagFile=Class.forName(API+"tag.TagFile",true,source);
            tagEntryClass=Class.forName(API+"tag.TagEntry",false,source);
            Class<?> group=Class.forName(API+"tag.TagGroupLoader",false,source);
            Class<?> trackedEntry=Class.forName(API+"tag.TagGroupLoader$TrackedEntry",false,source);
            if(tagFile.getClassLoader()!=source||group.getClassLoader()!=source||tagEntryClass.getClassLoader()!=source)throw new IllegalArgumentException("Foreign Station tag codec");
            codec=old?tagFile.getField("CODEC").get(null):tagFile.getMethod("createCodec",codecType,Iterable.class).invoke(null,
                    registryType.getMethod("getTagConditionCodec").invoke(registry),registryType.getMethod("getTagConditionTypes").invoke(registry));
            jsonOps=Class.forName("com.mojang.serialization.JsonOps",true,source).getField("INSTANCE").get(null);

            always=old?(Predicate<Object>)ignored->true:Class.forName(API+"tag.TagConditions",true,source).getField("ALWAYS").get(null);
            parse=codecType.getMethod("parse",opsType,Object.class);result=resultType.getMethod("result");
            entries=tagFile.getMethod("entries");remove=old?null:tagFile.getMethod("remove");replace=tagFile.getMethod("replace");
            requiredTags=tagEntryClass.getMethod("forEachRequiredTagId",Consumer.class);
            optionalTags=tagEntryClass.getMethod("forEachOptionalTagId",Consumer.class);
            trackedConstructor=old?trackedEntry.getConstructor(tagEntryClass,String.class):trackedEntry.getConstructor(tagEntryClass,boolean.class,String.class);
            groupConstructor=old?group.getConstructor(Function.class,String.class):group.getConstructor(Function.class,String.class,codecType);
            buildGroup=group.getMethod("buildGroup",Map.class);
            ArrayList<LegacyBabricFabricContainer> found=new ArrayList<>();
            for(var mod:LegacyModManager.loaded())if(mod.active()&&"babric".equals(mod.kind)&&mod.classLoader==source){
                var p=FabricLoader.getInstance().getModContainer(mod.id).orElse(null);
                if(p instanceof LegacyBabricFabricContainer provider&&provider.legacyContainer()==mod)found.add(provider);
                if(found.size()>256)throw new IllegalArgumentException("Too many original tag providers");
            }
            providers=List.copyOf(found);
        }
        void readAuthored()throws ReflectiveOperationException{
            TreeSet<String> authored=new TreeSet<>();int visited=0,invalid=0;boolean limited=false;
            discovery:for(var provider:providers){
                try{
                    for(Path root:provider.getRootPaths()){
                        Path data=root.resolve("data");
                        if(!Files.isDirectory(data,LinkOption.NOFOLLOW_LINKS))continue;
                        try(var namespaces=Files.newDirectoryStream(data)){
                            for(Path namespace:namespaces){
                                if(++visited>MAX_DISCOVERY_PATHS){limited=true;break discovery;}
                                if(!Files.isDirectory(namespace,LinkOption.NOFOLLOW_LINKS))continue;
                                String ns=namespace.getFileName().toString();
                                Path directory=namespace.resolve("stationapi").resolve("tags").resolve(plural);
                                if(!Files.isDirectory(directory,LinkOption.NOFOLLOW_LINKS))continue;
                                try(var paths=Files.walk(directory,17)){
                                    var iterator=paths.iterator();
                                    while(iterator.hasNext()){
                                        Path file=iterator.next();
                                        if(++visited>MAX_DISCOVERY_PATHS){limited=true;break discovery;}
                                        if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS))continue;
                                        String relative=directory.relativize(file).toString();
                                        if(!relative.endsWith(".json"))continue;
                                        String id;
                                        try{id=valid(ns+":"+relative.substring(0,relative.length()-5));}
                                        catch(IllegalArgumentException unsafe){invalid++;continue;}
                                        if(!authored.contains(id)&&authored.size()>=MAX_DISCOVERED_TAGS){limited=true;break discovery;}
                                        authored.add(id);
                                    }
                                }
                            }
                        }
                    }
                }catch(IOException|RuntimeException unavailable){
                    Logger.warn("[stationapi] Original authored tag discovery unavailable for "+provider.legacyContainer().id+": "+unavailable.getMessage());
                }
            }
            int requested=0;
            for(String id:authored){
                if(tracked.size()+missing.size()>=maxTags){limited=true;break;}
                read(id);requested++;
            }
            Logger.info("[stationapi] Original authored "+(valueType==Block.class?"block":"item")+" tag discovery: "+authored.size()+" identifiers, "+requested+" queried, "+invalid+" invalid paths ignored"+(limited?"; bounded discovery/resolve limit reached":""));
        }
        void read(String id)throws ReflectiveOperationException{
            try{gather(id,new LinkedHashSet<>());}
            catch(IOException|IllegalArgumentException invalid){Logger.warn("[stationapi] Original "+(valueType==Block.class?"block":"item")+" tag "+id+" unsupported: "+invalid.getMessage());}
        }
        T exact(Object key)throws ReflectiveOperationException{
            if(key==null||key.getClass()!=idClass)return null;
            valid(key.toString());Object value=get.invoke(registry,key);
            return valueType.isInstance(value)&&getId.invoke(registry,value)==key?valueType.cast(value):null;
        }
        void gather(String id,Set<String> stack)throws ReflectiveOperationException,IOException{
            Object key=of.invoke(null,id);
            if(tracked.containsKey(key)||missing.contains(id))return;
            if(stack.size()>=16||!stack.add(id))throw new IllegalArgumentException("Cyclic/deep source tag "+id);
            if(tracked.size()+missing.size()+stack.size()>maxTags)throw new IllegalArgumentException("Too many source tags");
            try{
                int c=id.indexOf(':');String path="data/"+id.substring(0,c)+"/stationapi/tags/"+plural+"/"+id.substring(c+1)+".json";
                List<Definition> defs=new ArrayList<>();
                for(var provider:providers){
                    var file=provider.findPath(path);if(file.isEmpty())continue;
                    Definition definition;
                    try{
                        if(!Files.isRegularFile(file.get()))throw new IOException("Non-file source tag "+id);
                        long size=Files.size(file.get());
                        if(size<1||size>65536)throw new IOException("Source tag file size bound "+id);
                        bytes+=size;if(bytes>(4L<<20))throw new Limit("Source tag total byte bound");
                        byte[] data;try(var in=Files.newInputStream(file.get())){data=in.readNBytes(65537);}
                        if(data.length!=size||data.length>65536)throw new IOException("Changed/oversized source tag "+id);
                        JsonElement json=JsonParser.parseString(new String(data,StandardCharsets.UTF_8));validate(json,id);if(old)validateOld(json,id);
                        Object decoded=parse.invoke(codec,jsonOps,json);var answer=(Optional<?>)result.invoke(decoded);
                        if(answer.isEmpty())throw new IllegalArgumentException("Original Station TagFile codec rejected "+id+": "+decoded);
                        Object actual=answer.get();List<?> add=(List<?>)entries.invoke(actual),subtract=old?List.of():(List<?>)remove.invoke(actual);
                        if(add.size()+subtract.size()>MAX_ENTRIES)throw new IllegalArgumentException("Too many source tag entries");
                        totalEntries+=add.size()+subtract.size();if(totalEntries>MAX_TOTAL_ENTRIES)throw new Limit("Source tag total entry bound");
                        definition=new Definition(provider.legacyContainer().id,add,subtract,Boolean.TRUE.equals(replace.invoke(actual)));
                    }catch(Limit limit){throw limit;}
                    catch(java.lang.reflect.InvocationTargetException invalid){
                        Throwable cause=invalid.getCause();if(cause instanceof Error error)throw error;
                        Logger.warn("[stationapi] Original "+(valueType==Block.class?"block":"item")+" tag "+id+" from "+provider.legacyContainer().id+" ignored: "+cause);continue;
                    }
                    catch(IOException|RuntimeException invalid){


                        Logger.warn("[stationapi] Original "+(valueType==Block.class?"block":"item")+" tag "+id+" from "+provider.legacyContainer().id+" ignored: "+invalid.getMessage());continue;
                    }
                    defs.add(definition);
                }
                if(defs.isEmpty()){missing.add(id);return;}


                if(defs.size()>1&&defs.stream().anyMatch(d->d.replace||!d.remove.isEmpty()))throw new IllegalArgumentException("Ambiguous source tag override order: "+id);
                ArrayList<Object> list=new ArrayList<>();
                for(var d:defs){
                    for(Object entry:d.entries)track(entry,false,d.provider,stack,list);
                    for(Object entry:d.remove)track(entry,true,d.provider,stack,list);
                }
                tracked.put(key,List.copyOf(list));
            }finally{stack.remove(id);}
        }
        void track(Object entry,boolean removal,String provider,Set<String> stack,List<Object> list)throws ReflectiveOperationException,IOException{
            if(entry==null||entry.getClass()!=tagEntryClass)throw new IllegalArgumentException("Foreign original tag entry");
            ArrayList<Object> dependencies=new ArrayList<>();
            Consumer<Object> collect=dependencies::add;
            requiredTags.invoke(entry,collect);optionalTags.invoke(entry,collect);
            for(Object dependency:dependencies){
                if(dependency==null||dependency.getClass()!=idClass)throw new IllegalArgumentException("Foreign original nested tag identifier");
                gather(valid(dependency.toString()),stack);
            }
            list.add(old?trackedConstructor.newInstance(entry,provider):trackedConstructor.newInstance(entry,removal,provider));
        }
        void resolve()throws ReflectiveOperationException{
            if(tracked.isEmpty())return;
            Function<Object,Optional<T>> find=key->{try{return Optional.ofNullable(exact(key));}catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}};
            Object loader=old?groupConstructor.newInstance(find,"tags/"+plural):groupConstructor.newInstance(find,"tags/"+plural,codec);
            Map<?,?> group=(Map<?,?>)buildGroup.invoke(loader,tracked);
            for(var e:group.entrySet()){
                if(e.getKey()==null||e.getKey().getClass()!=idClass)throw new IllegalArgumentException("Invalid resolved original tag identifier");
                Map<T,Predicate<?>> members=new LinkedHashMap<>();
                if(old){
                    if(!(e.getValue() instanceof Collection<?> values)||values.size()>MAX_ENTRIES)throw new IllegalArgumentException("Invalid/oversized old original tag");
                    for(Object v:values){if(!valueType.isInstance(v))throw new IllegalArgumentException("Invalid old original tag member");members.put(valueType.cast(v),(Predicate<?>)always);}
                }else{
                    if(!(e.getValue() instanceof Map<?,?> values)||values.size()>MAX_ENTRIES)throw new IllegalArgumentException("Invalid/oversized resolved original tag");
                    for(var v:values.entrySet()){
                        if(!valueType.isInstance(v.getKey())||!(v.getValue() instanceof Predicate<?> predicate))throw new IllegalArgumentException("Invalid original tag member");
                        members.put(valueType.cast(v.getKey()),predicate);
                    }
                }
                resolved.put(valid(e.getKey().toString()),members);
            }
            for(Object requested:tracked.keySet())if(!group.containsKey(requested))Logger.warn("[stationapi] Original source tag unresolved: "+requested);
        }
        void bind()throws ReflectiveOperationException{
            if(old){bindOld();return;}
            var field=referenceClass.getDeclaredField("tags");field.setAccessible(true);
            Map<Object,Map<Object,Predicate<?>>> merged=new IdentityHashMap<>();
            for(Object value:(Iterable<?>)registry){
                Object ref=getEntry.invoke(registry,value);
                if(!referenceClass.isInstance(ref))throw new IllegalStateException("Original source registry reference unavailable");
                Map<?,?> membership=(Map<?,?>)field.get(ref);
                for(var e:membership.entrySet()){
                    if(e.getKey().getClass()!=tagClass||!(e.getValue() instanceof Predicate<?> predicate))throw new IllegalStateException("Unexpected original source tag predicate");
                    merged.computeIfAbsent(e.getKey(),ignored->new LinkedHashMap<>()).put(ref,predicate);
                }
            }
            for(var e:resolved.entrySet()){
                Object key=tagOf.invoke(null,registryKey,of.invoke(null,e.getKey()));
                Map<Object,Predicate<?>> members=new LinkedHashMap<>();
                for(var v:e.getValue().entrySet())members.put(getEntry.invoke(registry,v.getKey()),v.getValue());
                merged.put(key,members);
            }
            registry.getClass().getMethod("populateTags",Map.class).invoke(registry,merged);
        }
        void bindOld()throws ReflectiveOperationException{
            var field=referenceClass.getDeclaredField("tags");field.setAccessible(true);
            Map<Object,List<Object>> merged=new IdentityHashMap<>();
            for(Object value:(Iterable<?>)registry){
                Object ref=getEntry.invoke(registry,value);
                if(!referenceClass.isInstance(ref))throw new IllegalStateException("Original old source registry reference unavailable");
                Object membership=field.get(ref);if(!(membership instanceof Set<?> tags))throw new IllegalStateException("Unexpected old source tag membership");
                for(Object tag:tags){if(tag.getClass()!=tagClass)throw new IllegalStateException("Foreign old source tag");merged.computeIfAbsent(tag,ignored->new ArrayList<>()).add(ref);}
            }
            for(var e:resolved.entrySet()){
                Object key=tagOf.invoke(null,registryKey,of.invoke(null,e.getKey()));List<Object> values=new ArrayList<>();
                for(T value:e.getValue().keySet()){
                    Object ref=getEntry.invoke(registry,value);if(!referenceClass.isInstance(ref))throw new IllegalStateException("Original old source tag member lost registry identity");values.add(ref);
                }
                merged.put(key,List.copyOf(values));
            }
            registry.getClass().getMethod("populateTags",Map.class).invoke(registry,merged);
        }
        void project(){
            Map<String,Tag<net.minecraft.core.block.Block<?>>> nativeTags=Map.of(
                "pickaxe",BlockTags.MINEABLE_BY_PICKAXE,"axe",BlockTags.MINEABLE_BY_AXE,
                "shovel",BlockTags.MINEABLE_BY_SHOVEL,"hoe",BlockTags.MINEABLE_BY_HOE,
                "sword",BlockTags.MINEABLE_BY_SWORD,"shears",BlockTags.MINEABLE_BY_SHEARS);
            int tagged=0,tiers=0,conditional=0;
            for(var tool:nativeTags.entrySet()){
                var original=resolved.get("minecraft:mineable/"+tool.getKey());if(original==null)continue;
                for(var e:original.entrySet()){
                    if(!(e.getKey() instanceof Block b))continue;if(!LegacyStationContent.namedBlock(b)||b.handle()==null)continue;
                    if(e.getValue()==always){b.handle().withTags(tool.getValue());tagged++;}else conditional++;
                }
            }
            var pick=resolved.get("minecraft:mineable/pickaxe");
            if(pick!=null&&LEVELS.stream().allMatch(level->resolved.containsKey("minecraft:"+level)))for(var e:pick.entrySet()){
                if(!(e.getKey() instanceof Block b))continue;if(e.getValue()!=always||!LegacyStationContent.namedBlock(b)||b.handle()==null)continue;
                int level=0;boolean conditioned=false;
                for(int i=0;i<LEVELS.size();i++){var p=resolved.get("minecraft:"+LEVELS.get(i)).get(b);if(p==always)level=i+1;else if(p!=null)conditioned=true;}
                if(level>0){ItemToolPickaxe.miningLevels.put(b.handle(),level);tiers++;}
                if(conditioned)conditional++;
            }
            Logger.info("[stationapi] Original authored block tag membership bound via native source codec: "+resolved.size()+" tags, "+tagged+" named block/tool pairs, "+tiers+" explicit native pickaxe tiers, "+conditional+" conditional named memberships not projected to block-wide native tags");
        }
    }
    private static String valid(String id){
        if(id!=null&&id.indexOf(':')<0)id="minecraft:"+id;
        if(id==null||id.length()>192||!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Invalid source block tag identifier");
        for(String part:id.substring(id.indexOf(':')+1).split("/",-1))if(part.isEmpty()||part.equals(".")||part.equals(".."))throw new IllegalArgumentException("Invalid source block tag path");
        return id;
    }
    private static void validateOld(JsonElement json,String id){
        var root=json.getAsJsonObject();if(!Set.of("values","replace").containsAll(root.keySet()))throw new IllegalArgumentException("Unsupported alpha.1.1 source tag shape "+id);
        for(JsonElement entry:root.getAsJsonArray("values"))if(entry.isJsonObject()&&!Set.of("id","required").containsAll(entry.getAsJsonObject().keySet()))throw new IllegalArgumentException("Unsupported alpha.1.1 source tag entry");
    }
    private static void validate(JsonElement json,String id){
        if(!json.isJsonObject())throw new IllegalArgumentException("Invalid source tag "+id);var root=json.getAsJsonObject();
        if(!Set.of("values","remove","replace").containsAll(root.keySet())||!root.has("values")||!root.get("values").isJsonArray())throw new IllegalArgumentException("Unsupported source tag shape "+id);
        if(root.has("replace")&&(!root.get("replace").isJsonPrimitive()||!root.get("replace").getAsJsonPrimitive().isBoolean()))throw new IllegalArgumentException("Invalid source replace flag");
        for(String key:List.of("values","remove"))if(root.has(key)){
            if(!root.get(key).isJsonArray()||root.getAsJsonArray(key).size()>MAX_ENTRIES)throw new IllegalArgumentException("Invalid/oversized source tag entries "+id);
            for(JsonElement e:root.getAsJsonArray(key)){
                if(e.isJsonPrimitive()&&e.getAsJsonPrimitive().isString()){if(e.getAsString().length()>512)throw new IllegalArgumentException("Oversized source tag entry");}
                else if(e.isJsonObject()){var obj=e.getAsJsonObject();if(!Set.of("id","required","conditions").containsAll(obj.keySet())||!obj.has("id")||!obj.get("id").isJsonPrimitive()||!obj.get("id").getAsJsonPrimitive().isString()||obj.get("id").getAsString().length()>512)throw new IllegalArgumentException("Unsupported source tag entry shape");
                    if(obj.has("required")&&(!obj.get("required").isJsonPrimitive()||!obj.get("required").getAsJsonPrimitive().isBoolean()))throw new IllegalArgumentException("Invalid source required flag");
                    if(obj.has("conditions")&&(!obj.get("conditions").isJsonArray()||obj.getAsJsonArray("conditions").size()>32))throw new IllegalArgumentException("Invalid/oversized original tag conditions");
                }else throw new IllegalArgumentException("Invalid source tag entry");
            }
        }
    }
}
