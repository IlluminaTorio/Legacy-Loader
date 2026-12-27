package com.legacybridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.world.pos.TilePos;




public final class LegacyPortableWorkbench {
    private static final ThreadLocal<Item> OPENING=new ThreadLocal<>();
    private static final ThreadLocal<java.util.function.Predicate<Player>> SOURCE_OPENING=new ThreadLocal<>();
    private LegacyPortableWorkbench(){}
    public static Item openingItem(){return OPENING.get();}
    public static java.util.function.Predicate<Player> openingSourcePredicate(){return SOURCE_OPENING.get();}
    public static boolean localSourceWorld(net.minecraft.core.world.World world){
        if(world==null)return false;
        for(Class<?> type=world.getClass();type!=null;type=type.getSuperclass()){
            if(type.getName().equals("net.minecraft.client.world.WorldClientMP"))return false;
            if(type.getName().equals("net.minecraft.client.world.WorldClient"))return true;
        }
        return false;
    }
    public static boolean authoritativeSourcePlayer(Player player){
        if(player==null||player.isRemoved()||player.world==null)return false;
        if(localSourceWorld(player.world))return true;
        if(player.world.isClientSide)return false;
        boolean serverPlayer=false,serverWorld=false;
        for(Class<?> type=player.getClass();type!=null;type=type.getSuperclass())if(type.getName().equals("net.minecraft.server.entity.player.PlayerServer")){serverPlayer=true;break;}
        for(Class<?> type=player.world.getClass();type!=null;type=type.getSuperclass())if(type.getName().equals("net.minecraft.server.world.WorldServer")){serverWorld=true;break;}
        return serverPlayer&&serverWorld;
    }
    public static void openSourceCrafting(Player player,Class<?> sourceMenu){
        if(!authoritativeSourcePlayer(player))return;
        if(sourceMenu==null||sourceMenu.getClassLoader()!=LegacyClassLoader.sharedOrNull())return;
        try{
            var method=sourceMenu.getMethod("lb$portableValid",Player.class);
            if(!java.lang.reflect.Modifier.isStatic(method.getModifiers())||method.getReturnType()!=boolean.class||method.getDeclaringClass()!=sourceMenu)return;
            java.util.function.Predicate<Player> valid=p->{try{return Boolean.TRUE.equals(method.invoke(null,p));}catch(ReflectiveOperationException|LinkageError|RuntimeException failure){return false;}};
            if(!valid.test(player))return;
            SOURCE_OPENING.set(valid);
            try{player.displayWorkbenchScreen(new TilePos((int)Math.floor(player.x),(int)Math.floor(player.y),(int)Math.floor(player.z)));}
            finally{SOURCE_OPENING.remove();}
        }catch(ReflectiveOperationException|LinkageError|RuntimeException failure){Logger.warn("[portable] source crafting callback unavailable: "+failure);}
    }
    public static void displayWorkbench(Player player,int x,int y,int z){
        if(player==null)return;
        var held=player.inventory.getCurrentItem();
        Item kit=held==null?null:held.getItem();
        boolean portable=x==0&&y==0&&z==0&&kit!=null&&"ItemWorkKit".equals(kit.getClass().getName());
        if(portable)OPENING.set(kit);
        try{player.displayWorkbenchScreen(new TilePos(portable?(int)java.lang.Math.floor(player.x):x,portable?(int)java.lang.Math.floor(player.y):y,portable?(int)java.lang.Math.floor(player.z):z));}
        finally{if(portable)OPENING.remove();}
    }
}
