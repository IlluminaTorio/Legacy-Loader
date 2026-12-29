package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.world.World;
import net.minecraft.src.TileEntity;
import java.util.HashMap;
import java.util.Map;



public final class FutureTileData {
    private FutureTileData() {}



    private static final Map<String,Map<String,Class<?>>> localNames=new HashMap<>();
    static synchronized void register(String owner,String name,Class<?> type){
        if(owner==null || name==null || name.isEmpty() || !TileEntity.class.isAssignableFrom(type))return;
        var names=localNames.computeIfAbsent(owner,k->new HashMap<>());
        names.merge(name,type,(a,b)->a==b?a:Void.class);
    }
    private static synchronized Class<?> local(String owner,String name){
        var names=localNames.get(owner);
        return names==null?null:names.get(name);
    }
    public static TileEntity create(CompoundTag tag){
        if(tag==null || !tag.containsKey("id"))return null;
        String id=tag.getString("id");
        if(id==null || id.isEmpty())return null;
        var caller=BridgeRuntime.owner(null);
        Class<?> type=null;
        if(!id.startsWith("legacybridge:") && caller!=null)type=local(caller.id,id);
        if(type==null)type=TileEntityDispatcher.getClassFromID(id);
        if(type==null || !TileEntity.class.isAssignableFrom(type))return null;
        var owner=BridgeRuntime.ownerOfClass(type.getName());
        if(owner!=null && !owner.active())return null;
        var thread=Thread.currentThread();
        var loader=thread.getContextClassLoader();
        if(owner!=null)BridgeRuntime.pushOwner(owner);
        try{
            if(owner!=null && owner.classLoader!=null)thread.setContextClassLoader(owner.classLoader);
            TileEntity tile=type.asSubclass(TileEntity.class).getDeclaredConstructor().newInstance();
            read(tile,tag);
            return tile;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){
            Logger.warn("[TE] Cannot restore "+type.getName()+" from source NBT: "+failure);
            return null;
        }finally{
            if(owner!=null)BridgeRuntime.popOwner();
            if(loader!=thread.getContextClassLoader())thread.setContextClassLoader(loader);
        }
    }



    public static void write(TileEntity tile,CompoundTag tag){
        tile.writeToNBT(tag);
        String raw=TileEntityDispatcher.Legacy.getIDFromClass(tile.getClass());
        if(raw!=null && TileEntityDispatcher.getClassFromID(raw)==tile.getClass())tag.putString("id",raw);
    }
    public static void read(TileEntity tile,CompoundTag tag){
        tile.xCoord=tag.getInteger("x");tile.yCoord=tag.getInteger("y");tile.zCoord=tag.getInteger("z");
        tile.readFromNBT(tag);
    }
    public static void setX(TileEntity tile,int x){tile.tilePos.x=tile.xCoord=x;}
    public static void setY(TileEntity tile,int y){tile.tilePos.y=tile.yCoord=y;}
    public static void setZ(TileEntity tile,int z){tile.tilePos.z=tile.zCoord=z;}
    public static void setWorld(TileEntity tile,World world){tile.worldObj=world;}
}
