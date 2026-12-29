package com.legacybridge.bridge;

import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.Logger;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.src.StringTranslate;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;




public final class LegacyStationLanguage {
    private static final String EVENT="net.modificationstation.stationapi.api.event.resource.language.TranslationInvalidationEvent";
    private static final Map<ClassLoader,Map<String,Change>> ACTIVE=new IdentityHashMap<>();
    private record Change(Object before,Object after){}
    private LegacyStationLanguage(){}
    public static synchronized void initialize(ClassLoader shared,List<BabricBridge.BabricMod> ordered,
            Map<BabricBridge.BabricMod,? extends ModContainer> providers){
        if(shared==null||ACTIVE.containsKey(shared))return;
        if(!ordered.stream().anyMatch(m->m.id.equals("station-localization-api-v0")||m.id.equals("stationapi")))return;
        Properties table=StringTranslate.getInstance().getTranslations();
        Map<Object,Object> before=new HashMap<>(table);
        ClassLoader previous=Thread.currentThread().getContextClassLoader();Thread.currentThread().setContextClassLoader(shared);
        try{
            String lang=StringTranslate.getInstance().getCurrentLanguage();
            if(lang==null||!lang.matches("[A-Za-z0-9_]{2,20}"))lang="en_US";
            int entries=0;
            for(var mod:ordered){
                if(!(providers.get(mod) instanceof LegacyBabricFabricContainer source))continue;
                entries+=load(source,mod.id,"en_US",table,65536-entries);
                if(!"en_US".equals(lang))entries+=load(source,mod.id,lang,table,65536-entries);
                if(entries>=65536)break;
            }
            Class<?> type=Class.forName(EVENT,true,shared);
            Object builder=type.getMethod("builder").invoke(null);var build=builder.getClass().getMethod("build");build.setAccessible(true);
            Object event=build.invoke(builder);
            Object bus=Class.forName("net.modificationstation.stationapi.api.StationAPI",true,shared).getField("EVENT_BUS").get(null);
            Object result=Class.forName("net.mine_diver.unsafeevents.EventBus",true,shared)
                    .getMethod("post",Class.forName("net.mine_diver.unsafeevents.Event",true,shared)).invoke(bus,event);
            if(result!=event)throw new IllegalStateException("Unexpected original translation invalidation result");
            int names=0;
            for(var p:LegacyContentRegistry.items())if(p.registered&&p.stationNamed&&p.slug!=null){
                String original=LegacyStationContent.declaredTranslationKey(p.shimItem);
                String actual="item."+p.modId+"."+p.slug+".name";
                String value=table.getProperty(original==null?actual:original);
                if(value!=null&&!value.isBlank()&&value.length()<=4096){p.display=value;LegacyContentRegistry.putTranslation(actual,value);names++;}
            }
            for(var p:LegacyContentRegistry.blocks())if(p.registered&&p.stationNamed&&p.slug!=null){
                String original=LegacyStationContent.declaredTranslationKey(p.shimBlock);
                String actual="tile."+p.modId+"."+p.slug+".name";
                String value=table.getProperty(original==null?actual:original);
                if(value!=null&&!value.isBlank()&&value.length()<=4096){p.display=value;LegacyContentRegistry.putTranslation(actual,value);names++;}
            }
            Logger.info("[stationapi] original translation invalidation: "+entries+" source entries, "+names+" registered labels");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError bad){
            Logger.warn("[stationapi] original translation invalidation unavailable: "+bad);
        }finally{
            Thread.currentThread().setContextClassLoader(previous);
            Map<String,Change> changed=new HashMap<>();
            Set<Object> keys=new HashSet<>(before.keySet());keys.addAll(table.keySet());
            for(Object key:keys)if(key instanceof String s){Object old=before.get(key),now=table.get(key);if(!Objects.equals(old,now))changed.put(s,new Change(old,now));}
            ACTIVE.put(shared,changed);
        }
    }
    private static int load(LegacyBabricFabricContainer source,String namespace,String lang,Properties table,int remaining){
        if(remaining<=0)return 0;
        try{
            var resource=source.findPath("assets/"+namespace+"/stationapi/lang/"+lang+".lang");
            if(resource.isEmpty()||Files.size(resource.get())>1<<20)return 0;
            Properties props=new Properties();
            try(var in=Files.newBufferedReader(resource.get(),StandardCharsets.UTF_8)){props.load(in);}
            int n=0;
            for(String raw:props.stringPropertyNames()){
                String val=props.getProperty(raw);if(raw.length()>256||val.length()>4096)continue;
                String[] parts=raw.split("\\.",-1);for(int i=0;i<parts.length;i++)if(parts[i].equals("@"))parts[i]=namespace;
                String key=String.join(".",parts);table.setProperty(key,val);
                if("en_US".equalsIgnoreCase(lang))LegacyContentRegistry.rememberStationSourceName(namespace,key,val);
                if(++n>=remaining)break;
            }
            return n;
        }catch(java.io.IOException|RuntimeException failed){return 0;}
    }
    public static synchronized void release(ClassLoader loader){
        var changed=ACTIVE.remove(loader);if(changed==null)return;
        Properties table=StringTranslate.getInstance().getTranslations();
        for(var e:changed.entrySet()){
            var old=e.getValue();if(!Objects.equals(table.get(e.getKey()),old.after()))continue;
            if(old.before()==null)table.remove(e.getKey());else table.put(e.getKey(),old.before());
        }
    }
}
