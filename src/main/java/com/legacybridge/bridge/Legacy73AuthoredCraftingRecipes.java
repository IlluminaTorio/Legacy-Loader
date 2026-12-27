package com.legacybridge.bridge;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.*;
import net.minecraft.core.data.registry.recipe.adapter.*;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCraftingShaped;
import net.minecraft.core.item.ItemStack;

final class Legacy73AuthoredCraftingRecipes {
    private Legacy73AuthoredCraftingRecipes(){}
    static boolean replay(File source,String modId){
        if(source==null||modId==null||Registries.RECIPES==null||Registries.RECIPE_TYPES==null)return false;
        boolean changed=false;int files=0,rows=0;
        String prefix="assets/"+modId+"/recipes/";
        try(ZipFile jar=new ZipFile(source)){
            ArrayList<ZipEntry> entries=new ArrayList<>();
            for(var all=jar.entries();all.hasMoreElements();){ZipEntry entry=all.nextElement();String name=entry.getName();
                if(!entry.isDirectory()&&name.length()<300&&name.startsWith(prefix)&&name.endsWith(".json")&&!name.contains("..")&&entry.getSize()>=0&&entry.getSize()<=1048576)entries.add(entry);}
            entries.sort(Comparator.comparing(ZipEntry::getName));
            for(ZipEntry entry:entries){if(++files>64||rows>256)break;
                try(InputStream in=jar.getInputStream(entry)){
                    byte[] data=in.readNBytes(1048577);if(data.length>1048576)continue;
                    JsonElement parsed=JsonParser.parseString(new String(data,StandardCharsets.UTF_8));if(!parsed.isJsonArray())continue;
                    for(JsonElement value:parsed.getAsJsonArray()){
                        if(++rows>256)break;
                        if(!value.isJsonObject())continue;
                        try{changed|=replaceOwnedPlaceholder(jar,modId,value.getAsJsonObject());}
                        catch(Exception|LinkageError failure){com.legacybridge.Logger.warn("[bta73] authored custom crafting row not replayed for "+modId+": "+failure);}
                    }
                }catch(Exception|LinkageError bad){com.legacybridge.Logger.warn("[bta73] authored crafting asset skipped "+entry.getName()+": "+bad);}
            }
        }catch(Exception|LinkageError failure){com.legacybridge.Logger.warn("[bta73] authored crafting scan failed for "+modId+": "+failure);}
        return changed;
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    private static boolean replaceOwnedPlaceholder(ZipFile jar,String id,JsonObject json)throws Exception{
        if(!json.has("type")||!json.has("name"))return false;
        String type=json.get("type").getAsString(),name=json.get("name").getAsString();
        if(!name.matches("[a-z0-9_.-]+:[a-z0-9_.-]+/[a-z0-9_.-]+"))return false;
        Object registered=Registries.RECIPE_TYPES.getItem(type);
        if(!(registered instanceof Class<?> clazz)||clazz==RecipeEntryCraftingShaped.class||!RecipeEntryCraftingShaped.class.isAssignableFrom(clazz)||!HasJsonAdapter.class.isAssignableFrom(clazz)||jar.getEntry(clazz.getName().replace('.','/')+".class")==null)return false;
        if(clazz.getMethod("getCraftingResult",net.minecraft.core.player.inventory.container.ContainerCrafting.class).getDeclaringClass()==RecipeEntryCraftingShaped.class)return false;
        int colon=name.indexOf(':'),slash=name.indexOf('/');String namespace=name.substring(0,colon),groupName=name.substring(colon+1,slash),leaf=name.substring(slash+1);
        var owner=Registries.RECIPES.getItem(id);var target=Registries.RECIPES.getItem(namespace);
        if(owner==null||target==null)return false;RecipeGroup ownerGroup=owner.getItem(groupName),targetGroup=target.getItem(groupName);
        if(ownerGroup==null||targetGroup==null)return false;
        Object existing=ownerGroup.getItem(leaf),atTarget=targetGroup.getItem(leaf);
        if(!(existing instanceof RecipeEntryCraftingShaped plain)||existing.getClass()!=RecipeEntryCraftingShaped.class||(atTarget!=null&&atTarget!=existing))return false;
        if(!(plain.getOutput() instanceof ItemStack output)||output.getItem()==null||output.getItem().namespaceID==null||!id.equals(output.getItem().namespaceID.namespace()))return false;


        HasJsonAdapter prototype=(HasJsonAdapter)clazz.getConstructor().newInstance();
        RecipeJsonAdapter adapter=prototype.getAdapter();if(adapter==null||jar.getEntry(adapter.getClass().getName().replace('.','/')+".class")==null)return false;
        Gson gson=new GsonBuilder().registerTypeAdapter(clazz,adapter).registerTypeAdapter(ItemStack.class,new ItemStackJsonAdapter()).registerTypeAdapter(RecipeSymbol.class,new RecipeSymbolJsonAdapter()).create();
        Object loaded=gson.fromJson(json,clazz);if(!(loaded instanceof RecipeEntryCraftingShaped authored)||loaded.getClass()!=clazz||!equivalent(plain,authored))return false;


        if(ownerGroup==targetGroup){ownerGroup.unregister(leaf);try{ownerGroup.register(leaf,authored);}catch(RuntimeException|LinkageError failure){ownerGroup.register(leaf,plain);throw failure;}}
        else{targetGroup.register(leaf,authored);try{ownerGroup.unregister(leaf);}catch(RuntimeException|LinkageError failure){targetGroup.unregister(leaf);throw failure;}}
        Registries.RECIPES.invalidateCaches();
        com.legacybridge.Logger.info("[bta73] restored authored custom crafting recipe "+name+" over "+id+":"+groupName+"/"+leaf);
        return true;
    }
    private static boolean equivalent(RecipeEntryCraftingShaped plain,RecipeEntryCraftingShaped authored)throws Exception{
        if(!ItemStack.areItemStacksEqual((ItemStack)plain.getOutput(),(ItemStack)authored.getOutput()))return false;
        for(String field:List.of("recipeWidth","recipeHeight","allowMirrored")){var f=RecipeEntryCraftingShaped.class.getDeclaredField(field);f.setAccessible(true);if(!Objects.equals(f.get(plain),f.get(authored)))return false;}
        RecipeSymbol[] a=(RecipeSymbol[])plain.getInput(),b=(RecipeSymbol[])authored.getInput();if(a.length!=b.length)return false;
        for(int i=0;i<a.length;i++){RecipeSymbol x=a[i],y=b[i];if(x==null||y==null){if(x!=y)return false;continue;}
            if(x.getSymbol()!=y.getSymbol()||x.getAmount()!=y.getAmount()||!Objects.equals(x.getItemGroup(),y.getItemGroup())||!ItemStack.areItemStacksEqual(x.getStack(),y.getStack()))return false;
            List<ItemStack> xr=x.resolve(),yr=y.resolve();if(xr==null||yr==null||xr.size()!=yr.size()||xr.size()>1024)return false;
            for(int j=0;j<xr.size();j++){ItemStack u=xr.get(j),v=yr.get(j);if(!ItemStack.areItemStacksEqual(u,v))return false;if(plain.consumesContainer()!=authored.consumesContainer()&&u!=null&&u.getItem()!=null&&u.getItem().hasContainerItem())return false;}
        }
        return true;
    }
}
