package com.legacybridge.bridge;

import java.util.*;
import net.minecraft.core.item.*;
import net.minecraft.core.data.registry.Registries;
import turniplabs.halplibe.helper.RecipeBuilder;




public final class LegacyEarlyItemApi {
    private LegacyEarlyItemApi(){}
    public static String namespaceKey(String mod,String key){
        if(!mod.matches("[a-z0-9_-]+")||key==null||!key.matches("[A-Za-z0-9_./-]+"))throw new IllegalArgumentException("Unsupported historical item key: "+mod+":"+key);
        return mod+":"+(key.startsWith(mod+".")?key.substring(mod.length()+1):key);
    }
    public static String languageKey(String mod,String key){return key.startsWith(mod+".")?key:mod+"."+key;}
    public static Item createItem(String mod,Item item){
        if(item==null||item.namespaceID==null||!mod.equals(item.namespaceID.namespace())||Item.getItem(item.id)!=item)
            throw new IllegalStateException("Historical ItemHelper cannot claim an unregistered/foreign item: "+mod);
        return item;
    }
    public static Item createItem(String mod,Item item,String language){
        createItem(mod,item);


        if(!item.getKey().equals("item."+languageKey(mod,language)))
            throw new IllegalArgumentException("Unsupported historical ItemHelper texture/different translation key: "+language);
        return item;
    }
    private record Pending(String mod,ItemStack output,String[] shape,Map<Character,Object> inputs){}
    private record OutputKey(String provider,String item,int metadata,int count){}
    private static String recipeKey(OutputKey k,int ordinal){
        String raw=k.item+"|"+k.metadata+"|"+k.count;
        try{
            byte[] digest=java.security.MessageDigest.getInstance("SHA-256").digest(raw.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            String hash=java.util.HexFormat.of().formatHex(digest,0,8);
            String readable=k.item.replaceAll("[^a-z0-9_]","_");
            if(readable.length()>48)readable=readable.substring(0,48);
            return "legacy_"+readable+"_"+k.metadata+"_"+k.count+"_"+hash+"_"+ordinal;
        }catch(java.security.NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}
    }

    private static final List<Pending> QUEUED=new ArrayList<>();
    private record DeferredMethod(Object instance,Class<?> owner,String method){}
    private static final List<DeferredMethod> METHODS=new ArrayList<>();
    public static synchronized void deferRecipeMethod(Object instance,Class<?> owner,String method){
        if(instance==null||!owner.isInstance(instance))throw new IllegalArgumentException("Invalid historical recipe provider");
        METHODS.add(new DeferredMethod(instance,owner,method));
    }

    public static synchronized void createRecipe(ItemStack output,Object[] raw,String mod){
        if(output==null||output.getItem()==null||raw==null)throw new IllegalArgumentException("Missing historical shaped recipe output/input");
        int pos=0;List<String> shape=new ArrayList<>();
        if(raw.length>0&&raw[0] instanceof String[] array){shape.addAll(Arrays.asList(array));pos++;}
        else while(pos<raw.length&&raw[pos] instanceof String row){shape.add(row);pos++;}
        if(shape.isEmpty()||shape.size()>3||shape.get(0).isEmpty()||shape.get(0).length()>3||shape.stream().anyMatch(x->x==null||x.length()!=shape.get(0).length()))throw new IllegalArgumentException("Unsupported shaped recipe dimensions");
        Map<Character,Object> inputs=new LinkedHashMap<>();
        while(pos<raw.length){if(pos+1>=raw.length||!(raw[pos] instanceof Character key)||key==' '||inputs.containsKey(key))throw new IllegalArgumentException("Malformed historical recipe symbols");Object value=raw[pos+1];
            if(value instanceof ItemStack stack)value=stack.copy();else if(!(value instanceof IItemConvertible))throw new IllegalArgumentException("Unsupported historical recipe ingredient: "+value);
            inputs.put(key,value);pos+=2;
        }
        for(String row:shape)for(char c:row.toCharArray())if(c!=' '&&!inputs.containsKey(c))throw new IllegalArgumentException("Unbound historical recipe symbol: "+c);
        QUEUED.add(new Pending(mod,output.copy(),shape.toArray(new String[0]),Collections.unmodifiableMap(inputs)));
    }
    static synchronized boolean flushRecipes(){
        if(Registries.RECIPES==null)return false;
        var methods=List.copyOf(METHODS);METHODS.clear();
        for(var provider:methods)try{
            var method=provider.owner.getDeclaredMethod(provider.method);
            if(!java.lang.reflect.Modifier.isPrivate(method.getModifiers())||method.getReturnType()!=void.class)throw new IllegalStateException("Not a private historical recipe method");
            method.setAccessible(true);method.invoke(provider.instance);
        }catch(ReflectiveOperationException|RuntimeException failure){com.legacybridge.Logger.warn("[bta-early] original deferred recipe provider failed: "+provider.owner.getName()+"."+provider.method+": "+failure);}
        if(QUEUED.isEmpty())return false;
        boolean changed=false;List<Pending> pending=List.copyOf(QUEUED);QUEUED.clear();
        Map<OutputKey,Integer> ordinals=new HashMap<>();Set<String> namespaces=new HashSet<>();
        for(Pending p:pending){try{
            if(namespaces.add(p.mod))RecipeBuilder.initNameSpace(p.mod);
            OutputKey identity=new OutputKey(p.mod,p.output.getItem().namespaceID.toString(),p.output.getMetadata(),p.output.stackSize);
            int number=ordinals.merge(identity,1,Integer::sum)-1;
            var builder=RecipeBuilder.Shaped(p.mod,p.shape);
            for(var e:p.inputs.entrySet())if(e.getValue() instanceof ItemStack stack)builder.addInput(e.getKey(),stack);else builder.addInput(e.getKey(),(IItemConvertible)e.getValue());
            builder.create(recipeKey(identity,number),p.output);changed=true;
        }catch(RuntimeException|LinkageError failure){com.legacybridge.Logger.warn("[bta-early] original shaped recipe not registered for "+p.mod+": "+failure);}}
        return changed;
    }
}
