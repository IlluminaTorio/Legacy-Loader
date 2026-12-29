package com.legacybridge.bridge;
import java.util.*;
import net.minecraft.core.item.*;
import net.minecraft.core.util.collection.NamespaceID;

public final class LegacyEarlyItemConstruction {
    private record Definition(String mod,String key){}
    private record Late(Object instance,Class<?> source,String name){}
    private static final List<Late> LATE=new ArrayList<>();
    public static synchronized void deferLate(Object instance,Class<?> type,String name){if(!type.isInstance(instance))throw new IllegalArgumentException("Invalid source late item owner");LATE.add(new Late(instance,type,name));}
    public static synchronized void flushLate(){var copy=List.copyOf(LATE);LATE.clear();for(var row:copy)try{var method=row.source.getDeclaredMethod(row.name);if(!java.lang.reflect.Modifier.isPrivate(method.getModifiers())||method.getReturnType()!=void.class)throw new IllegalStateException("Not original private tag method");method.setAccessible(true);method.invoke(row.instance);}catch(ReflectiveOperationException|RuntimeException e){com.legacybridge.Logger.warn("[bta-early] original late item tags failed: "+row.source.getName()+"."+row.name+": "+e);}}
    private static final ThreadLocal<Definition> NEXT=new ThreadLocal<>();
    private static final Map<Item,String> ICONS=Collections.synchronizedMap(new IdentityHashMap<>());
    private static final Map<String,Map<String,Integer>> tokens=new HashMap<>();private static final Map<String,Map<Integer,String>> names=new HashMap<>();
    private LegacyEarlyItemConstruction(){}
    public static void begin(String mod,String key){if(mod==null||!mod.matches("[a-z0-9_-]+")||key==null||!key.matches("[a-zA-Z0-9_./-]+")||key.contains(".."))throw new IllegalArgumentException("Invalid historical item key");NEXT.set(new Definition(mod,key));}
    public static void beginVerified(String mod,String expected,String key){if(!expected.equals(mod))throw new IllegalArgumentException("Historical ItemHelper owner mismatch");begin(mod,key);}
    private static Definition next(){return Objects.requireNonNull(NEXT.get(),"Old numeric Item constructor without proven source ItemHelper key");}
    public static NamespaceID namespace(){var d=next();return NamespaceID.getPermanent(d.mod,"item/"+d.key);}
    public static String explicitName(String name){var d=next();if(!d.key.equals(name))throw new IllegalArgumentException("Historical food constructor key mismatch");return LegacyEarlyItemApi.languageKey(d.mod,d.key);}
    public static String namespaceStringAndClear(){return namespace().toString();}
    public static String translation(){var d=next();return LegacyEarlyItemApi.languageKey(d.mod,d.key);}
    public static int id(int requested){var d=next();NEXT.remove();return com.legacybridge.LegacyIdMap.allocEarlyNativeContent(true,d.mod,d.key,requested);}
    public static Item createItem(String mod,Item item,String key){NEXT.remove();return LegacyEarlyItemApi.createItem(mod,item,key);}
    public static Item createItem(String mod,Item item,String key,String asset){Item result=createItem(mod,item,key);int[] ignored=getOrCreateItemTexture(mod,asset);ICONS.put(result,mod+":item/"+asset.substring(0,asset.length()-4));return result;}
    public static synchronized int[] getOrCreateItemTexture(String mod,String asset){if(mod==null||!mod.matches("[a-z0-9_-]+")||asset==null||!asset.matches("[a-zA-Z0-9_./-]+\\.png")||asset.contains(".."))throw new IllegalArgumentException("Invalid historical item asset");
        if(LegacyEarlyItemConstruction.class.getClassLoader().getResource("assets/"+mod+"/textures/item/"+asset)==null)throw new IllegalArgumentException("Missing old item asset "+asset);
        var ownerTokens=tokens.computeIfAbsent(mod,k->new LinkedHashMap<>());var ownerNames=names.computeIfAbsent(mod,k->new HashMap<>());Integer id=ownerTokens.get(asset);if(id==null){if(ownerTokens.size()>=8192)throw new IllegalStateException("Legacy item texture budget");id=1024+ownerTokens.size();ownerTokens.put(asset,id);ownerNames.put(id,mod+":item/"+asset.substring(0,asset.length()-4));}return new int[]{id&31,id>>>5};}
    public static int iconCoordToIndex(int x,int y){return x+y*32;}
    public static synchronized String asset(String mod,int token){var map=names.get(mod);return map==null?null:map.get(token);}
    public static synchronized boolean hasTextures(){return !names.isEmpty()||!ICONS.isEmpty();}
    public static String explicit(Item item){return ICONS.get(item);}
    public static synchronized boolean owns(Item item){return item!=null&&item.namespaceID!=null&&names.containsKey(item.namespaceID.namespace());}
}
