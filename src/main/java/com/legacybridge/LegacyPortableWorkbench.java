package com.legacybridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.world.pos.TilePos;

                                                                  
                                                                           
                                                                                 
public final class LegacyPortableWorkbench {
    private static final ThreadLocal<Item> OPENING=new ThreadLocal<>();
    private LegacyPortableWorkbench(){}
    public static Item openingItem(){return OPENING.get();}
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
