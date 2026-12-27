package com.legacybridge;

import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.item.Item;
import java.util.*;




public final class FutureSpawnerRules {
    private FutureSpawnerRules() {}
    public interface Target { String ll$fixedSpawnerTarget(); }

    public static boolean ready() {
        return EntityDispatcher.getInstance().entryForId("minecraft:pig")!=null;
    }
    public static boolean allows(String id) {
        if(id==null||id.isBlank())return false;
        if("none".equalsIgnoreCase(id))return true;
        var dispatcher=EntityDispatcher.getInstance();
        var entry=dispatcher.entryForId(id);
        if(entry==null&&EntityDispatcher.Legacy.isLegacyKey(id)){
            var type=EntityDispatcher.Legacy.getClassFromEncodeID(id);
            if(type!=null)entry=dispatcher.entryForClass(type);
        }


        return entry!=null&&net.minecraft.core.entity.Mob.class.isAssignableFrom(entry.entityClass);
    }
    private static String target(Object original){
        if(!(original instanceof Target target))return null;
        try{
            if(original.getClass().getDeclaredMethod("ll$fixedSpawnerTarget").isSynthetic())
                return target.ll$fixedSpawnerTarget();
        }catch(ReflectiveOperationException|LinkageError ignored){}
        return null;
    }
    public static String unavailable(Object original){
        String id=target(original);
        return id!=null&&ready()&&!allows(id)?id:null;
    }
    static String missingRecipeTarget(Object token) {
        if(token instanceof net.minecraft.src.ItemStack st)token=st.originalRecipeItem();
        if(token instanceof net.minecraft.src.Item) return unavailable(token);
        if(token instanceof Iterable<?> values){


            String absent=null;
            for(Object value:values){String found=missingRecipeTarget(value);if(found==null)return null;absent=found;}
            return absent;
        }
        if(token instanceof Object[] values)for(Object value:values){
            String found=missingRecipeTarget(value);if(found!=null)return found;
        }
        return null;
    }
    static volatile Map<Item,Object> catalog=Map.of();
    static void prepareCatalog() {
        var next=new IdentityHashMap<Item,Object>();
        for(var p:LegacyContentRegistry.items())if(p.registered&&p.btaItem instanceof Item nativeItem
                &&p.shimItem instanceof Target){next.put(nativeItem,p.shimItem);}
        catalog=Collections.unmodifiableMap(next);
    }
    static boolean hidden(Object nativeItem) {
        Object source=catalog.get(nativeItem);
        return source!=null&&unavailable(source)!=null;
    }
}
