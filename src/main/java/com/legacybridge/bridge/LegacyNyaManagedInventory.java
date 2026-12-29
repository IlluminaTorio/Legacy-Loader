package com.legacybridge.bridge;

import com.legacybridge.BridgeRuntime;
import com.legacybridge.LegacyClassLoader;
import com.legacybridge.Logger;
import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import java.lang.reflect.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import net.minecraft.core.block.entity.TileEntity;

public final class LegacyNyaManagedInventory {
    private static final String P="net.danygames2014.nyalib.";
    private static final String MANAGED=P+"item.block.ManagedItemHandler";
    private static final String KEY="ManagedInventoryData";
    private static final String MODULE_SHA="11107d70fba8e4b9ab5d0fbeec0dbcd1f7b5ea65e085f5ba436528ea56d02ba1";
    private record Hooks(ClassLoader source,Class<?> managed,Class<?> manager,Constructor<?> constructor,Method write,Method read,Method slots){}
    private static volatile Hooks hooks;
    private static final Set<String> REPORTED=new HashSet<>();
    public interface Access {Object lb$nyaManagedInventory();void lb$nyaManagedInventory(Object inventory);}
    private LegacyNyaManagedInventory(){}
    private static synchronized Hooks hooks(ClassLoader source)throws ReflectiveOperationException{
        Hooks old=hooks;if(old!=null&&old.source==source)return old;
        if(!(source instanceof LegacyClassLoader))return null;
        var owner=BridgeRuntime.ownerOfClass(MANAGED);
        if(owner==null||owner.classLoader!=source||!"nyalib-item".equals(owner.id)||owner.jar==null||owner.jar.length()!=79890L)return null;
        Path path=owner.jar.toPath();if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS))return null;
        try(var in=Files.newInputStream(path,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){
            byte[] data=in.readNBytes(79891);
            if(data.length!=79890||!MODULE_SHA.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data))))return null;
        }catch(java.io.IOException|GeneralSecurityException failure){return null;}
        Class<?> managed=Class.forName(MANAGED,false,source),manager=Class.forName(P+"item.InventoryManager",true,source),
                direction=Class.forName("net.modificationstation.stationapi.api.util.math.Direction",false,source);
        if(managed.getClassLoader()!=source||manager.getClassLoader()!=source||direction.getClassLoader()!=source||!managed.isInterface())throw new IllegalStateException("Foreign source NyaLib managed inventory API");
        Hooks next=new Hooks(source,managed,manager,manager.getConstructor(),manager.getMethod("writeNbt",CompoundTag.class),manager.getMethod("readNbt",CompoundTag.class),manager.getMethod("getItemSlots",direction));
        hooks=next;return next;
    }
    public static Object get(Object owner,Class<?> sourceInterface){
        if(!(owner instanceof TileEntity tile)||!(owner instanceof Access)||sourceInterface==null||!MANAGED.equals(sourceInterface.getName())||tile.getClass().getClassLoader()!=sourceInterface.getClassLoader())throw new IllegalArgumentException("Expected original source NyaLib managed tile");
        try{
            Hooks h=hooks(sourceInterface.getClassLoader());if(h==null||h.managed!=sourceInterface||!h.managed.isInstance(tile))throw new IllegalStateException("Original source NyaLib managed inventory API unavailable");
            return inventory(tile,h);
        }catch(ReflectiveOperationException e){Throwable reason=cause(e);fatal(reason);throw new IllegalStateException("Original NyaLib InventoryManager construction failed",reason);}
    }
    private static Object inventory(TileEntity tile,Hooks h)throws ReflectiveOperationException{
        Access a=(Access)tile;
        synchronized(tile){
            Object value=a.lb$nyaManagedInventory();
            if(value==null){value=h.constructor.newInstance();a.lb$nyaManagedInventory(value);}
            if(!h.manager.isInstance(value))throw new IllegalStateException("Foreign managed inventory");
            return value;
        }
    }
    private static Hooks forTile(TileEntity tile)throws ReflectiveOperationException{
        ClassLoader source=LegacyClassLoader.sharedOrNull();
        if(tile==null||source==null||tile.getClass().getClassLoader()!=source||!(tile instanceof Access))return null;
        Hooks h=hooks(source);return h!=null&&h.managed.isInstance(tile)?h:null;
    }



    public static boolean changed(boolean success,Object owner){
        if(!success||!(owner instanceof TileEntity tile))return success;
        try{
            var world=tile.worldObj;var pos=tile.tilePos;
            if(world==null||pos==null||tile.isInvalid()||tile.carriedBlock!=null||LegacyWorldBridge.isRemote(world)||forTile(tile)==null)return success;
            int x=Math.floorDiv(pos.x(),16),z=Math.floorDiv(pos.z(),16);
            if(!world.isBlockLoaded(pos)||!world.isChunkLoaded(x,z))return success;
            var chunk=world.getChunk(new net.minecraft.core.world.pos.ChunkPos(x,z),false);
            if(chunk!=null&&chunk.world==world&&chunk.isLoaded&&chunk.pos.x==x&&chunk.pos.z==z&&chunk.tileEntityMap.get(new net.minecraft.core.world.pos.ChunkTilePos(pos))==tile)chunk.setChunkModified();
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){report(tile,"dirty",cause(failure));}
        return success;
    }
    public static void write(TileEntity tile,CompoundTag tag){
        try{
            Hooks h=forTile(tile);if(h==null)return;
            CompoundTag managed=new CompoundTag();h.write.invoke(inventory(tile,h),managed);tag.putCompound(KEY,managed);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){report(tile,"save",cause(failure));}
    }
    public static void read(TileEntity tile,CompoundTag tag){
        if(!tag.containsKey(KEY))return;
        try{
            Hooks h=forTile(tile);if(h==null)return;
            if(!(tag.getTagOrDefault(KEY,null) instanceof CompoundTag managed)||!(managed.getTagOrDefault("ItemSlots",null) instanceof ListTag list))throw new IllegalArgumentException("Invalid original ManagedInventoryData");
            Object inventory=inventory(tile,h);int count=((Number)h.slots.invoke(inventory,new Object[]{null})).intValue();
            if(count<0||count>4096||list.tagCount()>count)throw new IllegalArgumentException("Invalid original managed inventory slot count");
            Set<Integer> slots=new HashSet<>();
            for(int i=0;i<list.tagCount();i++){
                if(!(list.tagAt(i) instanceof CompoundTag row)||!row.containsKey("Slot"))throw new IllegalArgumentException("Invalid original managed inventory slot row");
                int slot=row.getInteger("Slot");if(slot<0||slot>=count||!slots.add(slot))throw new IllegalArgumentException("Invalid original managed inventory index "+slot);
                if(row.containsKey("ItemStack")){
                    if(!(row.getTagOrDefault("ItemStack",null) instanceof CompoundTag stack)||!stack.containsKey("id")||!stack.containsKey("Count")||!stack.containsKey("Damage")||stack.getShort("Count")<=0)throw new IllegalArgumentException("Invalid original managed stack");
                }
            }
            h.read.invoke(inventory,managed);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){report(tile,"load",cause(failure));}
    }
    private static Throwable cause(Throwable failure){while((failure instanceof InvocationTargetException||failure instanceof ExceptionInInitializerError)&&failure.getCause()!=null&&failure.getCause()!=failure)failure=failure.getCause();return failure;}
    private static void fatal(Throwable failure){if(failure instanceof VirtualMachineError v)throw v;if(failure instanceof ThreadDeath d)throw d;if(failure instanceof InterruptedException)Thread.currentThread().interrupt();}
    private static void report(TileEntity tile,String op,Throwable failure){fatal(failure);String key=tile.getClass().getName()+"|"+op+"|"+failure.getClass().getName();synchronized(REPORTED){if(REPORTED.size()<128&&REPORTED.add(key))Logger.error("[stationapi] Original NyaLib managed inventory "+op+" incomplete for "+tile.getClass().getName(),failure);}}
}
