package com.legacybridge.client;

import com.legacybridge.LegacyContentRegistry;
import net.minecraft.core.item.ItemStack;
import java.util.Locale;

public final class LegacyEmiSearch {
    private LegacyEmiSearch(){}
    public static String owner(Object stack){
        if(stack==null)return null;
        try{
            Object nativeStack=stack.getClass().getMethod("getItemStack").invoke(stack);
            return nativeStack instanceof ItemStack item?LegacyContentRegistry.ownerOfItem(item.getItem()):null;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return null;}
    }
    public static String withNamespace(Object searchStack,String name){
        if(searchStack==null||name==null)return name;
        try{
            Object emiStack=searchStack.getClass().getField("stack").get(searchStack);
            String owner=owner(emiStack);
            if(owner!=null){
                String key=owner.toLowerCase(Locale.ROOT);
                if(!name.contains(key))return name+" "+key;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        return name;
    }
}
