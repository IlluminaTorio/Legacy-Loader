package com.legacybridge.bridge;

import com.legacybridge.Logger;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Items;
import net.minecraft.core.world.World;
import net.minecraft.core.world.saveddata.maps.ItemMapSavedData;
import net.minecraft.src.ItemStack;
import java.io.File;
import java.util.Map;

public final class LegacyNativeMapAllocation {
    private LegacyNativeMapAllocation(){}
    public static String key(int id,int scale){return "map_"+id+"_scale_"+scale;}
    private static boolean counterAvailable(World world){
        try{
            var storage=world.getLevelStorage().getSavedDataStorage();if(storage==null)return false;
            var field=net.minecraft.core.world.saveddata.SavedDataStorage.class.getDeclaredField("idCounts");
            if(!field.trySetAccessible()||!(field.get(storage) instanceof Map<?,?> ids))return false;
            Object old=ids.get("map");return old==null||old instanceof Short n&&n>=0&&n<Short.MAX_VALUE;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError failure){return false;}
    }
    private static boolean unoccupied(World world,String name){
        var level=world.getLevelStorage();if(level==null)return false;
        File file=level.getDataFile(name);return file!=null&&java.nio.file.Files.notExists(file.toPath(),java.nio.file.LinkOption.NOFOLLOW_LINKS)&&world.getSavedData(ItemMapSavedData.class,name)==null;
    }
    public static ItemStack create(World world,Player player,int scale){
        if(world==null||player==null||player.world!=world||LegacyWorldBridge.isRemote(world)||scale<0||scale>4||world.dimension==null||!Double.isFinite(player.x)||!Double.isFinite(player.z)||player.x<Integer.MIN_VALUE||player.x>Integer.MAX_VALUE||player.z<Integer.MIN_VALUE||player.z>Integer.MAX_VALUE||Items.MAP==null)return null;
        try{
            var level=world.getLevelStorage();if(level==null||level.getSavedDataStorage()==null||level.getDataFile("idcounts")==null)return null;
            int id=-1;
            for(int attempt=0;attempt<64;attempt++){
                if(!counterAvailable(world))break;int next=world.getUniqueDataId("map");if(next<0||next>Short.MAX_VALUE)break;
                boolean empty=unoccupied(world,"map_"+next);for(int s=0;empty&&s<=4;s++)if(!unoccupied(world,key(next,s)))empty=false;
                if(empty){id=next;break;}
            }
            if(id<0){Logger.warn("[stationapi] original source map creation refused: no available native map ID");return null;}
            var nativeStack=new net.minecraft.core.item.ItemStack(Items.MAP,1,id);nativeStack.getData().putByte("scale",(byte)scale);nativeStack.getData().putBoolean("initialized",true);
            int x=(int)Math.floor(player.x),z=(int)Math.floor(player.z);ItemMapSavedData[] records=new ItemMapSavedData[5];
            for(int s=0;s<=4;s++){var data=new ItemMapSavedData(key(id,s));data.x=x;data.z=z;data.dimension=world.dimension.id;data.scale=(byte)s;data.setDirty();records[s]=data;}
            for(int s=0;s<=4;s++)world.setSavedData(key(id,s),records[s]);
            return ItemStack.of(nativeStack);
        }catch(RuntimeException|LinkageError failure){Logger.warn("[stationapi] original source map native allocation failed: "+failure);return null;}
    }
}
