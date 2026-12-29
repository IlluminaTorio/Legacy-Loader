package com.legacybridge.bridge;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;

public final class Legacy73LocaleFallback {
    private static volatile Map<String,Map<String,String>> tables=Map.of();
    private Legacy73LocaleFallback(){}
    static synchronized void read(File source,String namespace)throws IOException {
        if(!namespace.matches("[a-z0-9_-]+")||namespace.equals("minecraft"))return;
        Map<String,Map<String,String>> merged=new HashMap<>();
        tables.forEach((key,value)->merged.put(key,new HashMap<>(value)));
        try(ZipFile zip=new ZipFile(source)) {
            for(var entry:Collections.list(zip.entries())) {
                String n=entry.getName();String prefix="lang/"+namespace+"/";
                if(!n.regionMatches(true,0,prefix,0,prefix.length())||!n.endsWith(".lang")||entry.getSize()<0||entry.getSize()>1_000_000)continue;
                String relative=n.substring(prefix.length());String locale=relative.contains("/")?relative.substring(0,relative.indexOf('/')):relative.substring(0,relative.length()-5);
                if(!locale.matches("[A-Za-z]{2,3}_[A-Za-z]{2,3}"))continue;
                Properties props=new Properties();try(InputStream in=zip.getInputStream(entry);Reader reader=new InputStreamReader(in,StandardCharsets.UTF_8)){props.load(reader);}
                Map<String,String> values=merged.computeIfAbsent(locale.toLowerCase(Locale.ROOT),k->new HashMap<>());
                for(String key:props.stringPropertyNames())if(key.contains("."+namespace+".")&&key.length()<=300&&props.getProperty(key).length()<=4000)values.putIfAbsent(key,props.getProperty(key));
            }
        }
        Map<String,Map<String,String>> frozen=new HashMap<>();
        merged.forEach((locale,values)-> {
            Map<String,String> aliases=new TreeMap<>();Set<String> ambiguous=new HashSet<>();
            String prefix="tile."+namespace+".";
            for(var entry:values.entrySet())if(entry.getKey().startsWith(prefix)) {
                String suffix=entry.getKey().substring(prefix.length());
                String alias=prefix+suffix.replace('_','.');
                if(alias.equals(entry.getKey())||values.containsKey(alias))continue;
                String previous=aliases.putIfAbsent(alias,entry.getValue());if(previous!=null&&!previous.equals(entry.getValue()))ambiguous.add(alias);
            }
            ambiguous.forEach(aliases::remove);aliases.forEach(values::putIfAbsent);frozen.put(locale,Map.copyOf(values));
        });tables=Map.copyOf(frozen);
    }
    public static String find(String locale,String key){
        if(key==null||locale==null)return null;
        var values=tables.get(locale.toLowerCase(Locale.ROOT));
        if(values==null)return null;
        String exact=values.get(key);if(exact!=null)return exact;
        String original=LegacyEarlyBlockApi.sourceTranslationKey(key);
        return original==null?null:values.get(original);
    }
}
