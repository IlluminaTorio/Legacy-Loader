package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.LegacyContentRegistry;
import com.legacybridge.LegacyModContainer;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.src.Block;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.Objects;

final class LegacyStationBuildcraftRecipeAccess {
    static final String ROOT="net.danygames2014.buildcraft.",ID="buildcraft:",IDENTIFIER="net.modificationstation.stationapi.api.util.Identifier";
    private static final String SHA="cff031cf003e107a16b1f0ed77a6a2fbc9e8cb52cb80806f3c4bc7f122d3901e";
    private LegacyStationBuildcraftRecipeAccess(){}
    static LegacyModContainer owner(String registry){
        var owner=BridgeRuntime.ownerOfClass(registry);
        if(owner==null||!owner.active()||!"babric".equals(owner.kind)||!"buildcraft".equals(owner.id)||!(owner.classLoader instanceof LegacyClassLoader)||!LegacyStationToolTransform.verifiedDistributionPresent())return null;
        if(owner.jar==null||owner.jar.length()!=1250370)return null;
        try(var in=Files.newInputStream(owner.jar.toPath())){
            var digest=MessageDigest.getInstance("SHA-256");var buffer=new byte[32768];long count=0;
            for(int n;(n=in.read(buffer))!=-1;){count+=n;if(count>1250370)return null;digest.update(buffer,0,n);}
            return count==1250370&&SHA.equals(HexFormat.of().formatHex(digest.digest()))?owner:null;
        }catch(java.io.IOException e){return null;}catch(java.security.NoSuchAlgorithmException e){throw new AssertionError(e);}
    }
    static Class<?> type(LegacyModContainer owner,String name)throws ClassNotFoundException{
        Class<?> type=Class.forName(name,false,owner.classLoader);
        if(type.getClassLoader()!=owner.classLoader||BridgeRuntime.ownerOfClass(name)!=owner)throw new IllegalStateException("Foreign original BuildCraft class "+name);
        return type;
    }
    static Class<?> idType(LegacyModContainer owner)throws ClassNotFoundException{
        Class<?> type=Class.forName(IDENTIFIER,false,owner.classLoader);
        if(type.getClassLoader()!=owner.classLoader)throw new IllegalStateException("Foreign original Station identifier");return type;
    }
    static String id(Class<?> idType,Object raw){
        if(!idType.isInstance(raw))throw new IllegalStateException("Foreign source identifier");String id=raw.toString();
        if(!id.startsWith(ID)||id.length()>176||!id.substring(ID.length()).matches("[a-z0-9_][a-z0-9_.-]*")||id.contains(".."))throw new IllegalStateException("Unsupported original BuildCraft path "+id);return id;
    }
    static Map<String,Object> entries(Class<?> idType,Object raw,int maximum){
        if(!(raw instanceof Map<?,?> map)||map.size()>maximum)throw new IllegalStateException("Invalid original source registry");
        Map<String,Object> result=new TreeMap<>();
        for(var e:map.entrySet())if(e.getKey()!=null&&e.getKey().toString().startsWith(ID)){
            if(e.getValue()==null||result.put(id(idType,e.getKey()),e.getValue())!=null)throw new IllegalStateException("Duplicate/null original BuildCraft ID");
        }return result;
    }
    static String path(String id){return id.substring(ID.length());}
    static ItemStack station(LegacyModContainer owner,String field,String path)throws ReflectiveOperationException{
        Object raw=type(owner,ROOT+"Buildcraft").getField(field).get(null);
        if(!(raw instanceof Block block)||!Objects.equals(LegacyStationContent.namedIdentifier(block),ID+path))throw new IllegalStateException("Missing original workstation "+path);
        ItemStack nativeStack=physical(new net.minecraft.src.ItemStack(block,1,0));
        if(!"buildcraft".equals(LegacyContentRegistry.ownerOfItem(nativeStack.getItem())))throw new IllegalStateException("Foreign original workstation "+path);
        return nativeStack;
    }
    static ItemStack physical(Object source){
        if(!(source instanceof net.minecraft.src.ItemStack stack)||stack.stackSize<1)throw new IllegalStateException("Missing actual source stack");
        ItemStack nativeStack=stack.copy().toCore();
        if(!registered(nativeStack)||nativeStack.stackSize!=stack.stackSize||nativeStack.getMetadata()<0)throw new IllegalStateException("Source stack lacks exact physical native representation");
        return nativeStack.copy();
    }
    static boolean registered(ItemStack s){return s!=null&&s.getItem()!=null&&s.getItem().namespaceID!=null&&s.stackSize>0&&Item.getItem(s.getItem().id)==s.getItem();}
    static boolean same(ItemStack a,ItemStack b){return registered(a)&&registered(b)&&a.getItem()==b.getItem()&&a.stackSize==b.stackSize&&a.getMetadata()==b.getMetadata()&&Objects.equals(a.getData(),b.getData());}
}
