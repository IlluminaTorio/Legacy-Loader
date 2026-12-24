package com.legacybridge;

import java.lang.reflect.Field;
import java.util.Map;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.Item;
import net.minecraft.core.util.collection.NamespaceID;

   
                                                           
  
                                                                       
                                                                       
                                                                
                                                                         
                                                                          
                                                        
  
                                                                        
                                                                    
                                                                           
                                                              
  
                                                                         
                                                                          
                                                                            
                                                      
   
public final class LegacyIdentity {

    private static Object unsafe;
    private static boolean unsafeTried;

    private LegacyIdentity() {}

    private static Object theUnsafe() {
        if (!unsafeTried) {
            unsafeTried = true;
            try {
                Class<?> u = Class.forName("sun.misc.Unsafe");
                Field f = u.getDeclaredField("theUnsafe");
                f.setAccessible(true);
                unsafe = f.get(null);
            } catch (Throwable t) {
                Logger.warn("[identity] sun.misc.Unsafe unavailable, identity rename degraded: " + t);
            }
        }
        return unsafe;
    }

    private static void putObject(Object owner, Field field, Object value) throws Throwable {
        Object u = theUnsafe();
        if (u == null) throw new IllegalStateException("no Unsafe");
        @SuppressWarnings("unchecked")
        java.lang.reflect.Method offset = u.getClass().getMethod("objectFieldOffset", Field.class);
        long off = (Long) offset.invoke(u, field);
        @SuppressWarnings("unchecked")
        java.lang.reflect.Method put = u.getClass().getMethod("putObject", Object.class, long.class, Object.class);
        put.invoke(u, owner, off, value);
    }

    private static Field findField(Class<?> c, String name) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static void mapRemove(Object mapObj, Object key) {
        if (mapObj instanceof Map) ((Map<Object, Object>) mapObj).remove(key);
    }

    @SuppressWarnings("unchecked")
    private static void mapPut(Object mapObj, Object key, Object value) {
        if (mapObj instanceof Map) ((Map<Object, Object>) mapObj).put(key, value);
    }

                                                                               

                                                                                   
    public static boolean renameItem(Item item, String namespace, String slug, String nsidValue) {
        try {
            NamespaceID oldId = item.namespaceID;
            if (oldId != null && namespace.equals(oldId.namespace()) && nsidValue.equals(oldId.value())) {
                return true;                   
            }
            NamespaceID newId = new NamespaceID(namespace, nsidValue).makePermanent();

                                     
            mapRemove(Item.itemsMap, oldId);
            mapPut(Item.itemsMap, newId, item);

                                                 
            String oldKey = null;
            Field keyField = findField(Item.class, "key");
            if (keyField != null) {
                oldKey = (String) keyField.get(item);
                keyField.set(item, "item." + namespace + "." + slug);
            }
            if (oldKey != null) mapRemove(Item.nameToIdMap, oldKey);
            mapPut(Item.nameToIdMap, "item." + namespace + "." + slug, item.id);

                                                                 
            Field nsField = findField(Item.class, "namespaceID");
            if (nsField == null) throw new NoSuchFieldException("Item.namespaceID");
            putObject(item, nsField, newId);
            return true;
        } catch (Throwable t) {
            Logger.warn("[identity] item rename failed for " + namespace + ":" + slug + " (" + t + ")");
            return false;
        }
    }

                                                                               

                                                                                    
    public static boolean renameBlock(Block<?> block, String namespace, String slug, String nsidValue) {
        try {
            Field nsField = findField(Block.class, "namespaceID");
            if (nsField == null) throw new NoSuchFieldException("Block.namespaceID");
            NamespaceID oldId = (NamespaceID) nsField.get(block);
            if (oldId != null && namespace.equals(oldId.namespace()) && nsidValue.equals(oldId.value())) {
                return true;
            }
            NamespaceID newId = new NamespaceID(namespace, nsidValue).makePermanent();

            mapRemove(Blocks.blockMap, oldId);
            mapPut(Blocks.blockMap, newId, block);

            String oldKey = null;
            Field keyField = findField(Block.class, "key");
            if (keyField != null) {
                oldKey = (String) keyField.get(block);
                keyField.set(block, "tile." + namespace + "." + slug);
            }
            if (oldKey != null) Blocks.keyToIdMap.remove(oldKey);
            Blocks.keyToIdMap.put("tile." + namespace + "." + slug, block.id());

            putObject(block, nsField, newId);
            return true;
        } catch (Throwable t) {
            Logger.warn("[identity] block rename failed for " + namespace + ":" + slug + " (" + t + ")");
            return false;
        }
    }
}
