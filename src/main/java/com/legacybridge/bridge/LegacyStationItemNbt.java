package com.legacybridge.bridge;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.Tag;
import net.minecraft.core.item.ItemStack;
import java.util.Objects;



public final class LegacyStationItemNbt {
    public static final String KEY="stationapi:item_nbt";
    private LegacyStationItemNbt(){}


    public static final class State {
        private CompoundTag root,payload;
        private Tag<?> attached;
        private boolean initialized,createdRoot;
        private Runnable dirty;
        private CompoundTag beforeDirty;

        private void rebind(CompoundTag current){
            Tag<?> child=current==null?null:current.getTag(KEY);
            if(initialized&&root==current&&attached==child)return;
            if(child!=null&&!(child instanceof CompoundTag))
                throw new IllegalStateException("Invalid "+KEY+" compound");
            root=current;attached=child;
            payload=child instanceof CompoundTag compound?compound:new CompoundTag();
            initialized=true;createdRoot=false;dirty=null;beforeDirty=null;
        }
        private void watch(Runnable callback){
            if(callback==null)return;
            if(dirty==null)beforeDirty=payload.clone();
            dirty=callback;
        }
        public CompoundTag get(CompoundTag current,Runnable callback){
            rebind(current);watch(callback);return payload;
        }


        public CompoundTag set(CompoundTag current,CompoundTag next,Runnable callback){
            rebind(current);watch(callback);
            if(next!=null&&next==root)throw new IllegalArgumentException("Recursive Station item compound");
            payload=next==null?new CompoundTag():next;
            return flush(current);
        }


        public CompoundTag flush(CompoundTag current){
            if(!initialized)return current;



            Tag<?> currentChild=current==null?null:current.getTag(KEY);
            if(currentChild!=null&&!(currentChild instanceof CompoundTag)){
                initialized=false;root=null;payload=null;attached=null;
                dirty=null;beforeDirty=null;createdRoot=false;return current;
            }
            rebind(current);
            if(payload.getValue().isEmpty()){
                if(attached!=null&&root!=null){root.getValue().remove(KEY);attached=null;}
                if(createdRoot&&root!=null&&root.getValue().isEmpty()){root=null;createdRoot=false;}
            }else{
                if(root==null){root=new CompoundTag();createdRoot=true;}
                if(attached!=payload){root.putCompound(KEY,payload);attached=payload;}
            }
            Runnable callback=dirty;
            boolean changed=callback!=null&&!Objects.equals(beforeDirty,payload);





            if(changed){beforeDirty=payload.clone();callback.run();}
            return root;
        }
    }



    public interface Access {
        CompoundTag legacybridge$getStationNbt(Runnable changed);
        void legacybridge$setStationNbt(CompoundTag payload,Runnable changed);
        void legacybridge$flushStationNbt();
    }





    public static Object setter(net.minecraft.src.ItemStack stack,Class<?> sourceInterface){
        String name="net.modificationstation.stationapi.impl.item.StationNBTSetter";
        if(sourceInterface==null||!name.equals(sourceInterface.getName())||!sourceInterface.isInterface()
                ||!LegacyStationAfterContent.verifiedModule(sourceInterface.getClassLoader(),name,"station-items-v0",341285L,
                "5848ee7fe70dd85015962423b1b2fb2881787c18d7f24add438c5c7658560e4f"))
            throw new IllegalArgumentException("Unverified original Station item NBT setter");
        return java.lang.reflect.Proxy.newProxyInstance(sourceInterface.getClassLoader(),new Class<?>[]{sourceInterface},
                (proxy,method,args)->switch(method.getName()){
                    case "setStationNbt"->{
                        if(method.getDeclaringClass()!=sourceInterface||method.getReturnType()!=void.class
                                ||method.getParameterCount()!=1||method.getParameterTypes()[0]!=CompoundTag.class)
                            throw new UnsupportedOperationException("Unexpected source Station setter ABI");
                        stack.setStationNbt((CompoundTag)args[0]);yield null;
                    }
                    case "equals"->proxy==args[0];
                    case "hashCode"->System.identityHashCode(proxy);
                    case "toString"->"Station item NBT setter view";
                    default->throw new UnsupportedOperationException(method.toString());
                });
    }


    public static CompoundTag stored(CompoundTag root){
        if(root==null)return null;
        return root.getTag(KEY) instanceof CompoundTag c&&!c.getValue().isEmpty()?c:null;
    }



    public static boolean equal(CompoundTag a,CompoundTag b){
        return Objects.equals(stored(a),stored(b));
    }
    public static boolean nativeEqual(ItemStack a,ItemStack b){
        if(a==b)return true;
        if(a==null||b==null)return false;
        return equal(a.getData(),b.getData());
    }
    public static void flush(ItemStack stack){
        if((Object)stack instanceof Access source)source.legacybridge$flushStationNbt();
    }



    public static void copyNative(CompoundTag destination,CompoundTag source){
        CompoundTag value=stored(source);
        if(value!=null)destination.putCompound(KEY,value.clone());
        else if(destination.getTag(KEY) instanceof CompoundTag)destination.getValue().remove(KEY);
    }




    public static void writeSource(CompoundTag destination,CompoundTag itemData){
        CompoundTag value=stored(itemData);
        if(value!=null)destination.putCompound(KEY,value.clone());
        else if(destination.getTag(KEY) instanceof CompoundTag)destination.getValue().remove(KEY);
    }


    public static CompoundTag readSource(CompoundTag serialized,CompoundTag itemData){
        CompoundTag source=stored(serialized);
        if(source==null)return itemData;
        if(itemData==null)itemData=new CompoundTag();
        CompoundTag nested=stored(itemData);
        if(nested!=null&&!nested.equals(source))
            com.legacybridge.Logger.warn("[stationapi] Conflicting original item NBT copies; preserving the explicit source payload");
        itemData.putCompound(KEY,source.clone());
        return itemData;
    }
}
