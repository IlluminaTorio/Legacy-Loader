package com.legacybridge.bridge;

import net.minecraft.src.MCHash;
import net.minecraft.src.MCHashEntry;
import java.lang.reflect.Field;



public final class LegacyServerHash {
    private LegacyServerHash(){}
    interface LiveContains {boolean containsKey(int key);}
    public static boolean contains(MCHash map,int key){
        if(map instanceof LiveContains live)return live.containsKey(key);
        try {
            MCHashEntry[] slots=(MCHashEntry[])HashSlots.FIELD.get(map);
            int hash=key^(key>>>20)^(key>>>12);
            hash=hash^(hash>>>7)^(hash>>>4);
            for(MCHashEntry e=slots[hash&(slots.length-1)];e!=null;e=e.nextEntry)
                if(e.hashEntry==key)return true;
            return false;
        }catch(IllegalAccessException e){throw new IllegalStateException("Legacy hash lookup unavailable",e);}
    }
    private static final class HashSlots {
        static final Field FIELD;
        static {try{FIELD=MCHash.class.getDeclaredField("slots");FIELD.setAccessible(true);}
        catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
    }
}
