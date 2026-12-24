package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.Logger;
import com.mojang.nbt.tags.CompoundTag;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Objects;
import net.minecraft.core.world.World;
import net.minecraft.core.world.saveddata.SavedData;
import net.minecraft.src.MapDataBase;

   
                                                                            
                                                                         
                                                                            
                                                  
   
public final class LegacySavedDataBridge {
    private LegacySavedDataBridge() {}
    private static String ownerKey(Class<?> type){
        var owner=type==null?null:BridgeRuntime.ownerOfClass(type.getName());
        if(owner==null)owner=BridgeRuntime.owner(type==null?null:type.getClassLoader());
        return owner!=null?"mod:"+owner.id:type==null?"bridge":"class:"+type.getName();
    }
    private static String key(String owner,String name){
        try {
            byte[] digest=MessageDigest.getInstance("SHA-256").digest((owner+"\0"+name).getBytes(StandardCharsets.UTF_8));
            return "legacybridge_data_"+HexFormat.of().formatHex(digest);
        } catch(java.security.NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
    }
    public static MapDataBase loadItemData(World world,Class<?> type,String name){
        if(world==null||type==null||name==null||!MapDataBase.class.isAssignableFrom(type))return null;
        String id=key(ownerKey(type),name);
        SavedData raw=world.getSavedData(Envelope.class,id);
        if(!(raw instanceof Envelope record))return null;
        return record.bind(type.asSubclass(MapDataBase.class),name);
    }
    public static void setItemData(World world,String name,MapDataBase data){
        if(world==null)return;
        Objects.requireNonNull(name,"name");Objects.requireNonNull(data,"data");
        String id=key(ownerKey(data.getClass()),name);
        SavedData previous=world.getSavedData(Envelope.class,id);
        if(previous!=null && (!(previous instanceof Envelope prev)||!prev.accepts(data.getClass()))) {
            Logger.warn("[saved-data] refused incompatible replacement of "+name+" by "+data.getClass().getName());
            return;
        }
        Envelope envelope=new Envelope(id);
        envelope.attach(data);
        world.setSavedData(id,envelope);
    }
    public static int getUniqueDataId(World world,String name){
        Objects.requireNonNull(name,"name");
        var owner=BridgeRuntime.owner(null);
        return world.getUniqueDataId(owner==null?name:key("mod:"+owner.id,"counter:"+name));
    }

                                                                                   
                                                                                  
    public static final class Envelope extends SavedData {
        private MapDataBase data;
        private CompoundTag payload;
        private String expectedClass;
        public Envelope(String id){super(id);}
        private boolean accepts(Class<?> type){return expectedClass==null||expectedClass.equals(type.getName());}
        private void attach(MapDataBase value){this.data=value;this.expectedClass=value.getClass().getName();}
        private MapDataBase bind(Class<? extends MapDataBase> type,String name){
            if(!accepts(type)) {
                Logger.warn("[saved-data] type mismatch for "+name+": "+expectedClass+" != "+type.getName());
                return null;
            }
            if(data!=null)return type.isInstance(data)?data:null;
            if(payload==null)return null;
            try {
                var ctor=type.getDeclaredConstructor(String.class);
                if(!ctor.trySetAccessible())return null;
                MapDataBase value=ctor.newInstance(name);
                value.readFromNBT(payload.clone());
                attach(value);
                payload=null;
                return value;
            }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
                Logger.warn("[saved-data] cannot restore "+type.getName()+": "+failure);
                return null;
            }
        }
        @Override public void load(CompoundTag tag){
            expectedClass=tag.getString("legacyClass");
            payload=tag.getCompound("payload").clone();
        }
        @Override public void save(CompoundTag tag){
            CompoundTag content=payload==null?new CompoundTag():payload.clone();
            if(data!=null){content=new CompoundTag();data.writeToNBT(content);}
            tag.putString("legacyClass",expectedClass==null?"":expectedClass);
            tag.putCompound("payload",content);
        }
        @Override public boolean isDirty(){return super.isDirty()||data!=null&&data.isDirty();}
        @Override public void setDirty(boolean dirty){super.setDirty(dirty);if(data!=null)data.setDirty(dirty);}
    }
}
