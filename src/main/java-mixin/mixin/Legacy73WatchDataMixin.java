package com.legacybridge.mixin;
import com.legacybridge.bridge.Legacy73WatchAccess;
import net.minecraft.core.world.data.SynchedEntityData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import java.util.Map;
import java.util.HashMap;
@Mixin(SynchedEntityData.class)
public abstract class Legacy73WatchDataMixin implements Legacy73WatchAccess {
    @Unique private Map<String,Integer> lb$legacy73WatchValues;
    @Unique private Map<String,Integer> lb$legacy73WatchSnapshot;
    @Override public synchronized void lb$watchDefine(String token,int value) {
        if(lb$legacy73WatchValues==null)lb$legacy73WatchValues=new HashMap<>();
        if(lb$legacy73WatchValues.containsKey(token))throw new IllegalArgumentException("Duplicate legacy synchronized data declaration "+token);
        if(lb$legacy73WatchValues.size()>=32)throw new IllegalStateException("Legacy synchronized data slot limit");
        lb$legacy73WatchValues.put(token,value);
        lb$legacy73WatchSnapshot=null;
    }
    @Override public synchronized int lb$watchGet(String token){
        Integer v=lb$legacy73WatchValues==null?null:lb$legacy73WatchValues.get(token);
        if(v==null)throw new IllegalStateException("Undefined legacy synchronized data "+token);
        return v;
    }
    @Override public synchronized void lb$watchSet(String token,int value){
        if(lb$legacy73WatchValues==null||!lb$legacy73WatchValues.containsKey(token))
            throw new IllegalStateException("Undefined legacy synchronized data "+token);
        if(!java.util.Objects.equals(lb$legacy73WatchValues.get(token),value)){
            lb$legacy73WatchValues.put(token,value);
            lb$legacy73WatchSnapshot=null;
        }
    }
    @Override public synchronized Map<String,Integer> lb$watchSnapshot(){
        if(lb$legacy73WatchValues==null||lb$legacy73WatchValues.isEmpty())return Map.of();
        if(lb$legacy73WatchSnapshot==null)lb$legacy73WatchSnapshot=Map.copyOf(lb$legacy73WatchValues);
        return lb$legacy73WatchSnapshot;
    }
    @Override public synchronized boolean lb$watchApply(Map<String,Integer> values){
        if(lb$legacy73WatchValues==null||!lb$legacy73WatchValues.keySet().containsAll(values.keySet()))return false;
        for(var entry:values.entrySet())if(!java.util.Objects.equals(lb$legacy73WatchValues.get(entry.getKey()),entry.getValue())){
            lb$legacy73WatchValues.put(entry.getKey(),entry.getValue());
            lb$legacy73WatchSnapshot=null;
        }
        return true;
    }
}
