package com.legacybridge.bridge;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.legacybridge.LegacyBabricFabricContainer;
import com.legacybridge.LegacyModContainer;
import com.legacybridge.LegacyModManager;
import com.legacybridge.Logger;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipFile;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.src.ItemStack;




final class LegacyStationJsonRecipes {
    private static final String API="net.modificationstation.stationapi.api.";
    private record Entry(LegacyModContainer owner,String resource,JsonObject json,String phase){}
    private final ClassLoader source;
    private final List<Entry> entries;
    private final Gson gson=new Gson();
    private LegacyStationJsonRecipes(ClassLoader source,List<Entry> entries){this.source=source;this.entries=List.copyOf(entries);}
    static LegacyStationJsonRecipes discover(ClassLoader source){
        List<Entry> recipes=new ArrayList<>();Map<String,Entry> ids=new LinkedHashMap<>();Set<String> conflicts=new HashSet<>();long bytes=0;
        for(var mod:LegacyModManager.loaded()){
            if(!mod.active()||!"babric".equals(mod.kind)||mod.classLoader!=source)continue;
            var provider=FabricLoader.getInstance().getModContainer(mod.id).orElse(null);
            if(!(provider instanceof LegacyBabricFabricContainer p)||p.legacyContainer()!=mod)continue;
            try(ZipFile zip=new ZipFile(mod.jar)){
                if(zip.size()>100000)throw new IOException("Too many original archive entries");
                var matching=new ArrayList<java.util.zip.ZipEntry>();var all=zip.entries();
                while(all.hasMoreElements()){
                    var entry=all.nextElement();String name=entry.getName();
                    if(!entry.isDirectory()&&name.length()<=300&&name.matches("(?:data|assets)/[a-z0-9_.-]+/stationapi/recipes/[a-z0-9_./-]+\\.json"))matching.add(entry);
                    if(matching.size()>1024)throw new IOException("Too many original source recipes in archive");
                }
                matching.sort(Comparator.comparing(java.util.zip.ZipEntry::getName));
                for(var entry:matching){
                    String name=entry.getName();String resource=name.substring(name.indexOf('/')+1);boolean valid=true;
                    for(String part:resource.split("/",-1))if(part.isEmpty()||part.equals(".")||part.equals("..")){valid=false;break;}
                    if(!valid){LegacyStationRecipes.rejected(mod,"json",new IllegalArgumentException("Invalid source recipe path"));continue;}
                    if(ids.size()>=1024||entry.getSize()<1||entry.getSize()>65536||(bytes+=entry.getSize())>(8L<<20))throw new IOException("Bounded original recipe resource limit");
                    byte[] data;try(var in=zip.getInputStream(entry)){data=in.readNBytes(65537);}
                    if(data.length!=entry.getSize()||data.length>65536)throw new IOException("Changed or oversized original recipe resource");
                    try{
                        JsonObject json=object(JsonParser.parseString(new String(data,StandardCharsets.UTF_8)),"recipe root");
                        String type=string(json.get("type"),"recipe type");String phase=switch(type){case "minecraft:crafting_shaped"->"CRAFTING_SHAPED";case "minecraft:crafting_shapeless"->"CRAFTING_SHAPELESS";case "minecraft:smelting"->"SMELTING";default->throw new IllegalArgumentException("Unsupported original recipe type "+type);};
                        Entry candidate=new Entry(mod,resource,json,phase),previous=ids.putIfAbsent(resource,candidate);
                        if(previous!=null){
                            conflicts.add(resource);LegacyStationRecipes.rejected(previous.owner,"json",new IllegalArgumentException("Ambiguous source recipe resource "+resource));
                            LegacyStationRecipes.rejected(mod,"json",new IllegalArgumentException("Ambiguous source recipe resource "+resource));
                        }
                    }catch(RuntimeException malformed){LegacyStationRecipes.rejected(mod,"json",new IllegalArgumentException(resource+": "+malformed.getMessage(),malformed));}
                }
            }catch(IOException|RuntimeException failure){LegacyStationRecipes.rejected(mod,"json",new IllegalArgumentException("Cannot read original recipe resources: "+failure.getMessage(),failure));}
        }
        for(var e:ids.values())if(!conflicts.contains(e.resource))recipes.add(e);
        return new LegacyStationJsonRecipes(source,recipes);
    }
    void register(String phase){
        int accepted=0;
        for(Entry entry:entries)if(entry.phase.equals(phase))try{
            JsonObject j=entry.json;
            Set<String> allowed=switch(phase){case "CRAFTING_SHAPED"->Set.of("type","pattern","key","result");case "CRAFTING_SHAPELESS"->Set.of("type","ingredients","result");default->Set.of("type","ingredient","result");};
            if(!allowed.containsAll(j.keySet()))throw new IllegalArgumentException("Unsupported original recipe field/condition");
            ItemStack output=(ItemStack)itemKey(j.get("result"),true);
            if(phase.equals("CRAFTING_SHAPED")){
                var pattern=j.getAsJsonArray("pattern");var keys=j.getAsJsonObject("key");
                if(pattern==null||keys==null||pattern.isEmpty()||pattern.size()>3||keys.size()>9)throw new IllegalArgumentException("Invalid source shaped recipe");
                List<Object> parts=new ArrayList<>();Set<Character> used=new HashSet<>();int width=-1;
                for(var row:pattern){String line=string(row,"source shape row");if(line.isEmpty()||line.length()>3||(width!=-1&&line.length()!=width))throw new IllegalArgumentException("Invalid source shaped width");width=line.length();parts.add(line);for(char c:line.toCharArray())if(c!=' ')used.add(c);}
                if(used.isEmpty()||keys.size()!=used.size())throw new IllegalArgumentException("Unbound source shaped symbols");
                for(var key:keys.entrySet()){String name=key.getKey();if(name.length()!=1||!used.contains(name.charAt(0)))throw new IllegalArgumentException("Invalid source shaped symbol");parts.add(name.charAt(0));parts.add(itemKey(key.getValue(),false));}
                LegacyStationRecipes.addShapedRecipeFor(entry.owner,output,parts.toArray());
            }else if(phase.equals("CRAFTING_SHAPELESS")){
                var ingredients=j.getAsJsonArray("ingredients");if(ingredients==null||ingredients.isEmpty()||ingredients.size()>9)throw new IllegalArgumentException("Invalid source shapeless ingredients");
                Object[] values=new Object[ingredients.size()];for(int i=0;i<values.length;i++)values[i]=itemKey(ingredients.get(i),false);
                LegacyStationRecipes.addShapelessRecipeFor(entry.owner,output,values);
            }else LegacyStationRecipes.addSmeltingRecipeFor(entry.owner,itemKey(j.get("ingredient"),false),output);
            accepted++;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Throwable cause=failure instanceof InvocationTargetException&&failure.getCause()!=null?failure.getCause():failure;
            if(cause instanceof VirtualMachineError v)throw v;if(cause instanceof ThreadDeath d)throw d;
            LegacyStationRecipes.rejected(entry.owner,"json",new IllegalArgumentException(entry.resource+": "+cause.getMessage(),cause));
        }
        if(accepted>0)Logger.info("[stationapi] Original "+phase+" JSON recipe definitions processed="+accepted);
    }
    private Object itemKey(JsonElement value,boolean result)throws ReflectiveOperationException {
        JsonObject key=object(value,"source item key");if(!Set.of("item","tag","count","damage").containsAll(key.keySet())||key.has("item")==key.has("tag")||result&&key.has("tag"))throw new IllegalArgumentException("Unsupported source recipe item key");
        String id=string(key.get(key.has("item")?"item":"tag"),"source item identifier");if(id.length()>192||!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+"))throw new IllegalArgumentException("Invalid source item identifier");
        int count=integer(key,"count",1,1,64),damage=integer(key,"damage",0,result?0:-1,32767);
        if(key.has("tag")&&(count!=1||damage!=0))throw new IllegalArgumentException("Unsupported source tag count/damage");
        Class<?> type=Class.forName(API+"item.json.JsonItemKey",true,source);
        if(type.getClassLoader()!=source)throw new IllegalArgumentException("Foreign source JsonItemKey owner");
        Object original=gson.fromJson(key,type);
        Object typed=type.getMethod(key.has("item")?"getItemStack":"getTag").invoke(original);
        if(key.has("tag")){if(!LegacyStationRecipeTags.isTag(typed))throw new IllegalArgumentException("Original source tag conversion failed");return typed;}
        if(!(typed instanceof ItemStack stack)||stack.stackSize!=count||stack.itemDamage!=damage||stack.getItem()==null)throw new IllegalArgumentException("Original source physical item conversion failed: "+id);
        return stack;
    }
    private static JsonObject object(JsonElement e,String label){if(e==null||!e.isJsonObject())throw new IllegalArgumentException("Invalid "+label);return e.getAsJsonObject();}
    private static String string(JsonElement e,String label){if(e==null||!e.isJsonPrimitive()||!e.getAsJsonPrimitive().isString())throw new IllegalArgumentException("Invalid "+label);return e.getAsString();}
    private static int integer(JsonObject o,String key,int fallback,int min,int max){if(!o.has(key))return fallback;var e=o.get(key);if(!e.isJsonPrimitive())throw new IllegalArgumentException("Invalid source "+key);
        var primitive=e.getAsJsonPrimitive();




        if(!primitive.isNumber()&&!(primitive.isString()&&primitive.getAsString().matches("-?[0-9]{1,8}")))throw new IllegalArgumentException("Invalid source "+key);
        int n=e.getAsBigDecimal().intValueExact();if(n<min||n>max)throw new IllegalArgumentException("Bounded source "+key);return n;}
}
