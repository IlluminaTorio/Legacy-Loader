package net.minecraft.src;

import java.util.HashMap;
import java.util.Map;





public class DataWatcher {
        private final Map<Integer, Object> watched = new HashMap<Integer, Object>();
        private static final HashMap<Class<?>,Integer> dataTypes=new HashMap<>();
        static {dataTypes.put(Byte.class,0);dataTypes.put(Short.class,1);dataTypes.put(Integer.class,2);dataTypes.put(Float.class,3);dataTypes.put(String.class,4);dataTypes.put(ItemStack.class,5);dataTypes.put(net.minecraft.core.world.chunk.ChunkCoordinates.class,6);}
        public final Map<Integer,WatchableObject> watchedObjects=new HashMap<>();
        private boolean objectChanged;

        private final net.minecraft.core.world.data.SynchedEntityData nativeData;
        private final java.util.Set<Integer> nativeIds = new java.util.HashSet<>();


        public DataWatcher(net.minecraft.core.entity.Entity owner) {
                nativeData=owner==null?null:owner.getEntityData();



                if(owner instanceof net.minecraft.core.entity.monster.MobCreeper&&nativeData!=null){
                    for(int id:new int[]{16,17})try{byte value=nativeData.getByte(id);nativeIds.add(id);bindWatchable(id,value);}catch(RuntimeException absent){}
                }

        }


        public byte getWatchableObjectByte(int id) {
                if(nativeIds.contains(id))return nativeData.getByte(id);
                Object v = watched.get(Integer.valueOf(id));
                return v instanceof Byte ? (Byte) v : 0;
        }


        public int getWatchableObjectInt(int id) {
                if(nativeIds.contains(id))return nativeData.getInt(id);
                Object v = watched.get(Integer.valueOf(id));
                return v instanceof Integer ? (Integer) v : 0;
        }

        public String getWatchableObjectString(int id) {
                if(nativeIds.contains(id))return nativeData.getString(id);
                Object v=watched.get(Integer.valueOf(id));return v instanceof String?(String)v:"";
        }


        @SuppressWarnings({"rawtypes","unchecked"})
        public void addObject(int id, Object value) {
                if(nativeData!=null && value!=null && !nativeIds.contains(id)) {
                        try { nativeData.define(id,value,(Class)value.getClass());nativeIds.add(id);bindWatchable(id,value);return; }
                        catch(IllegalArgumentException conflictingNativeSlot) {   }
                }
                watched.put(Integer.valueOf(id), value);
                bindWatchable(id,value);
        }
        private void bindWatchable(int id,Object value){
            if(watchedObjects.containsKey(id)||value==null)return;
            Integer type=dataTypes.get(value.getClass());
            if(type==null)return;
            watchedObjects.put(id,new WatchableObject(type,id,value,
                  ()->nativeIds.contains(id)?((com.legacybridge.bridge.LegacyNativeWatchData)(Object)nativeData).legacybridge$getWatchedValue(id):watched.get(id),
                  v->{if(nativeIds.contains(id))nativeData.set(id,v);else watched.put(id,v);}));
        }


        public void updateObject(int id, Object value) {
                if(nativeIds.contains(id))nativeData.set(id,value);
                else watched.put(Integer.valueOf(id), value);
                bindWatchable(id,value);
                WatchableObject entry=watchedObjects.get(id);
                if(entry!=null)entry.setWatching(true);
                objectChanged=true;
        }


    public void watch(int id, Object value) {
        updateObject(id,value);
    }
}
