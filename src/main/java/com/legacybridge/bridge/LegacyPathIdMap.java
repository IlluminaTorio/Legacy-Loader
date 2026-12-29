package com.legacybridge.bridge;
import java.util.HashMap;

public final class LegacyPathIdMap {
    private final HashMap<Integer,Object> values=new HashMap<>();
    public Object get(int id){return values.get(id);}
    public void add(int id,Object node){values.put(id,node);}
    public void put(int id,Object node){values.put(id,node);}
    public void clear(){values.clear();}
}
