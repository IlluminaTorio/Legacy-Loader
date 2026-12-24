package net.minecraft.src;

import java.util.HashMap;
import java.util.Map;

   
                                                                    
                                                                           
   
public class DataWatcher {
        private final Map<Integer, Object> watched = new HashMap<Integer, Object>();
        private final net.minecraft.core.world.data.SynchedEntityData nativeData;
        private final java.util.Set<Integer> nativeIds = new java.util.HashSet<>();

                                                                                     
        public DataWatcher(net.minecraft.core.entity.Entity owner) {
                nativeData=owner==null?null:owner.getEntityData();
                                                                          
                                                                            
                                                                    
                if(owner instanceof net.minecraft.core.entity.monster.MobCreeper&&nativeData!=null){
                    for(int id:new int[]{16,17})try{nativeData.getByte(id);nativeIds.add(id);}catch(RuntimeException absent){}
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
                        try { nativeData.define(id,value,(Class)value.getClass());nativeIds.add(id);return; }
                        catch(IllegalArgumentException conflictingNativeSlot) {                                      }
                }
                watched.put(Integer.valueOf(id), value);
        }

                                                         
        public void updateObject(int id, Object value) {
                if(nativeIds.contains(id)) {nativeData.set(id,value);return;}
                watched.put(Integer.valueOf(id), value);
        }

                                                                
    public void watch(int id, Object value) {
        updateObject(id,value);
    }
}
