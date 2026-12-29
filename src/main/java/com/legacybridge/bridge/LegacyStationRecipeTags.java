package com.legacybridge.bridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyModManager;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;



final class LegacyStationRecipeTags {
    private static final String API="net.modificationstation.stationapi.api.";
    private static final int MAX_TAGS=256, MAX_ALTERNATIVES=256;
    private static final ThreadLocal<Session> SESSION=new ThreadLocal<>();
    private static final ThreadLocal<Boolean> DISPATCH=new ThreadLocal<>();
    private LegacyStationRecipeTags() {}
    static boolean isTag(Object input){return input!=null&&input.getClass().getName().equals(API+"tag.TagKey");}
    static void begin(){DISPATCH.set(Boolean.TRUE);}
    static void end(){SESSION.remove();DISPATCH.remove();}
    static List<ItemStack> alternatives(Object input) {
        if(!isTag(input))throw new IllegalArgumentException("Not an original StationAPI item tag");
        try {
            ClassLoader loader=input.getClass().getClassLoader();
            if(loader==null||!(loader instanceof com.legacybridge.LegacyClassLoader))throw new IllegalArgumentException("Foreign Station tag owner");
            boolean scoped=Boolean.TRUE.equals(DISPATCH.get());
            Session s=scoped?SESSION.get():null;
            if(s==null||s.loader!=loader){s=new Session(loader);if(scoped)SESSION.set(s);}
            if(input.getClass()!=s.tagClass||input.getClass().getMethod("registry").invoke(input)!=s.itemKey)
                throw new IllegalArgumentException("Only original StationAPI item tags are supported");
            String id=s.identifier(input.getClass().getMethod("id").invoke(input));
            var items=s.resolve(id,new LinkedHashSet<>(),false);
            if(items.isEmpty())throw new IllegalArgumentException("Empty/unavailable source item tag "+id);
            List<ItemStack> out=new ArrayList<>(items.size());for(Member member:items)out.add(new ItemStack(member.item,1,member.damage));
            return List.copyOf(out);
        }catch(ReflectiveOperationException|IOException|LinkageError failure){
            Throwable cause=failure instanceof InvocationTargetException&&failure.getCause()!=null?failure.getCause():failure;
            if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;
            throw new IllegalArgumentException("Original StationAPI tag unavailable: "+cause,failure);
        }catch(RuntimeException malformed){
            if(malformed instanceof IllegalArgumentException invalid)throw invalid;
            throw new IllegalArgumentException("Original StationAPI tag data invalid: "+malformed.getMessage(),malformed);
        }
    }
    private static String valid(String id){
        if(id==null||id.length()>192||!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Invalid source item tag identifier: "+(id==null?"null":id.replaceAll("[^a-zA-Z0-9_:.@/#-]","?").substring(0,Math.min(id.length(),192))));
        for(String part:id.substring(id.indexOf(':')+1).split("/",-1))if(part.isEmpty()||part.equals(".")||part.equals(".."))throw new IllegalArgumentException("Invalid source item tag path");
        return id;
    }
    private record Ref(String id,boolean tag,boolean required,int damage){}
    private record Member(Item item,int damage){}
    private record Definition(List<Ref> values, boolean replace){}
    private static final class Session {
        final ClassLoader loader;
        final Class<?> tagClass,idClass;
        final Object registry,itemKey;
        final java.lang.reflect.Method of,get,getId;
        final List<LegacyBabricFabricContainer> providers;
        final Map<String,List<Member>> resolved=new HashMap<>();
        Boolean damageSupported;
        final Set<String> missing=new HashSet<>();
        long bytes;
        Session(ClassLoader loader)throws ReflectiveOperationException {
            this.loader=loader;
            tagClass=Class.forName(API+"tag.TagKey",false,loader);idClass=Class.forName(API+"util.Identifier",false,loader);
            Class<?> type=Class.forName(API+"registry.ItemRegistry",true,loader);
            if(type.getClassLoader()!=loader||tagClass.getClassLoader()!=loader||idClass.getClassLoader()!=loader)throw new IllegalArgumentException("Station type ownership mismatch");
            registry=type.getField("INSTANCE").get(null);itemKey=type.getField("KEY").get(null);
            of=idClass.getMethod("of",String.class);get=type.getMethod("get",idClass);getId=type.getMethod("getId",Object.class);
            List<LegacyBabricFabricContainer> actual=new ArrayList<>();
            for(var mod:LegacyModManager.loaded())if(mod.active()&&"babric".equals(mod.kind)&&mod.classLoader==loader){
                var provider=FabricLoader.getInstance().getModContainer(mod.id).orElse(null);
                if(provider instanceof LegacyBabricFabricContainer p&&p.legacyContainer()==mod)actual.add(p);
                if(actual.size()>256)throw new IllegalArgumentException("Too many original tag providers");
            }
            providers=List.copyOf(actual);
        }
        boolean damageShorthand(){
            if(damageSupported!=null)return damageSupported;
            final String fingerprint="c580e61b80128ec822c5429b19611dd97b0f4e0b850e8959b1f310b7091cd1d1";
            for(var provider:providers){
                var owner=provider.legacyContainer();if(!"station-items-v0".equals(owner.id)||owner.jar==null)continue;
                try(var archive=new java.util.zip.ZipFile(owner.jar)){
                    var entry=archive.getEntry("net/modificationstation/stationapi/impl/tag/conditional/ItemTagConditionsImpl.class");
                    if(entry==null||entry.getSize()<1||entry.getSize()>65536)continue;
                    byte[] data;try(var in=archive.getInputStream(entry)){data=in.readNBytes(65537);}
                    if(data.length==entry.getSize()&&fingerprint.equals(java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(data))))return damageSupported=true;
                }catch(IOException|java.security.GeneralSecurityException|RuntimeException ignored){}
            }
            return damageSupported=false;
        }
        String identifier(Object id){if(id==null||id.getClass()!=idClass)throw new IllegalArgumentException("Foreign Station identifier");return valid(id.toString());}
        Item physical(String id)throws ReflectiveOperationException {
            Object key=of.invoke(null,id);Object value=get.invoke(registry,key);
            if(value==null)return null;
            if(!(value instanceof Item item)||getId.invoke(registry,item)!=key)throw new IllegalArgumentException("Source registry identity mismatch: "+id);
            return item;
        }
        List<Member> resolve(String id,Set<String> stack,boolean optional)throws ReflectiveOperationException,IOException {
            if(resolved.containsKey(id))return resolved.get(id);
            if(missing.contains(id)){if(optional)return List.of();throw new IllegalArgumentException("Missing required source tag "+id);}
            if(stack.size()>=16||!stack.add(id))throw new IllegalArgumentException("Cyclic/deep source tag "+id);
            if(resolved.size()+missing.size()+stack.size()>MAX_TAGS)throw new IllegalArgumentException("Too many source tags");
            try {
                int colon=id.indexOf(':');String path="data/"+id.substring(0,colon)+"/stationapi/tags/items/"+id.substring(colon+1)+".json";
                ArrayList<Definition> defs=new ArrayList<>();
                for(var provider:providers){var file=provider.findPath(path);if(file.isEmpty())continue;
                    if(!Files.isRegularFile(file.get()))throw new IOException("Non-file source tag "+id);
                    long size=Files.size(file.get());if(size<1||size>65536||(bytes+=size)>(4L<<20))throw new IOException("Source tag size bound "+id);
                    byte[] data;try(var in=Files.newInputStream(file.get())){data=in.readNBytes(65537);}
                    if(data.length!=size||data.length>65536)throw new IOException("Changed/oversized source tag "+id);
                    defs.add(parse(JsonParser.parseString(new String(data,StandardCharsets.UTF_8)),id,this));
                }
                if(defs.isEmpty()){missing.add(id);if(optional)return List.of();throw new IllegalArgumentException("Missing required source tag "+id);}
                if(defs.size()>1&&defs.stream().anyMatch(Definition::replace))throw new IllegalArgumentException("Ambiguous source tag override order: "+id);
                Map<Item,Set<Integer>> items=new java.util.IdentityHashMap<>();List<Member> ordered=new ArrayList<>();
                for(Definition d:defs)for(Ref ref:d.values){
                    if(ref.tag){for(Member member:resolve(ref.id,stack,!ref.required)){
                        if(ref.damage>=0&&member.damage>=0&&ref.damage!=member.damage)continue;
                        add(items,ordered,new Member(member.item,ref.damage<0?member.damage:ref.damage));
                    }}
                    else {Item item=physical(ref.id);if(item!=null)add(items,ordered,new Member(item,ref.damage));else if(ref.required)throw new IllegalArgumentException("Missing required source item "+ref.id+" in "+id);}
                    if(ordered.size()>MAX_ALTERNATIVES)throw new IllegalArgumentException("Too many source tag alternatives "+id);
                }
                List<Member> result=List.copyOf(ordered);resolved.put(id,result);return result;
            } finally {stack.remove(id);}
        }
    }
    private static void add(Map<Item,Set<Integer>> items,List<Member> ordered,Member member){
        if(items.computeIfAbsent(member.item,x->new HashSet<>()).add(member.damage))ordered.add(member);
    }
    private static Definition parse(JsonElement value,String id,Session session){
        if(!value.isJsonObject())throw new IllegalArgumentException("Invalid source tag "+id);JsonObject root=value.getAsJsonObject();
        if(!Set.of("values","replace").containsAll(root.keySet())||!root.has("values")||!root.get("values").isJsonArray())throw new IllegalArgumentException("Unsupported source tag conditions/format "+id);
        boolean replace=root.has("replace")&&bool(root.get("replace"));var values=root.getAsJsonArray("values");
        if(values.size()>256)throw new IllegalArgumentException("Too many source tag values "+id);
        ArrayList<Ref> refs=new ArrayList<>();
        for(JsonElement e:values){String name;boolean required=true;
            if(e.isJsonPrimitive()&&e.getAsJsonPrimitive().isString())name=e.getAsString();
            else if(e.isJsonObject()) {var obj=e.getAsJsonObject();if(!Set.of("id","required").containsAll(obj.keySet())||!obj.has("id")||!obj.get("id").isJsonPrimitive()||!obj.getAsJsonPrimitive("id").isString())throw new IllegalArgumentException("Unsupported source tag entry/conditions "+id);name=obj.get("id").getAsString();if(obj.has("required"))required=bool(obj.get("required"));}
            else throw new IllegalArgumentException("Invalid source tag entry "+id);
            int damage=-1;
            if(e.isJsonPrimitive()&&name.indexOf('@')>=0){
                int pos=name.lastIndexOf('@');String suffix=name.substring(pos+1);
                if(!session.damageShorthand()||name.indexOf('@')!=pos||!suffix.matches("[0-9]{1,5}"))throw new IllegalArgumentException("Unsupported source damage tag condition in "+id);
                damage=Integer.parseInt(suffix);if(damage>=32767)throw new IllegalArgumentException("Unsupported exact source damage in "+id);
                name=name.substring(0,pos);
            }
            boolean tag=name.startsWith("#");String key=tag?name.substring(1):name;

            if(key.indexOf(':')<0)key="minecraft:"+key;
            refs.add(new Ref(valid(key),tag,required,damage));
        }
        return new Definition(List.copyOf(refs),replace);
    }
    private static boolean bool(JsonElement e){if(!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isBoolean())throw new IllegalArgumentException("Non-boolean source tag option");return e.getAsBoolean();}
}
