package com.legacybridge;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;




public final class WeakValueIndex<K,V> {
    private static final class Entry<K,V> extends WeakReference<V> {
        final K key;
        Entry(K key,V value,ReferenceQueue<V> queue){super(value,queue);this.key=key;}
    }
    private final Map<K,Entry<K,V>> entries=new HashMap<>();
    private final ReferenceQueue<V> collected=new ReferenceQueue<>();
    @SuppressWarnings("unchecked")
    private void drain(){
        for(Entry<K,V> e;(e=(Entry<K,V>)collected.poll())!=null;)entries.remove(e.key,e);
    }
    public V get(K key){
        drain();
        Entry<K,V> e=entries.get(key);
        V value=e==null?null:e.get();
        if(e!=null&&value==null)entries.remove(key,e);
        return value;
    }
    public void put(K key,V value){
        if(value==null)throw new NullPointerException("weak index value");
        if(get(key)!=value)entries.put(key,new Entry<>(key,value,collected));
    }
    public void remove(K key,V expected){
        if(get(key)==expected)entries.remove(key);
    }
}
