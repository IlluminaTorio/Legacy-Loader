package com.legacybridge;

import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;


public final class FuturePlayerActions {
    private FuturePlayerActions(){}
    public static boolean creative(Player p){return p.getGamemode().canInteract()&&!p.getGamemode().hasBlockConsumption();}
    public static boolean invulnerable(Player p){return p.getGamemode().hasInvulnerablePlayer();}
    public static boolean canFly(Player p){return p.getGamemode().hasPlayerFlight();}

    private static final ThreadLocal<Drop> ACTIVE=new ThreadLocal<>();
    private static final class Drop {
        final Player player;
        final ItemStack stack;
        EntityItem result;
        Drop(Player player,ItemStack stack){this.player=player;this.stack=stack;}
    }



    public static EntityItem capture(Player player,EntityItem entity){
        Drop active=ACTIVE.get();
        if(active!=null&&active.player==player&&active.result==null&&entity!=null&&entity.item==active.stack)
            active.result=entity;
        return entity;
    }
    public static EntityItem drop(Player player,net.minecraft.src.ItemStack stack){return drop(player,stack,false);}
    public static EntityItem drop(Player player,net.minecraft.src.ItemStack stack,boolean around){
        if(player==null||stack==null||stack.stackSize<=0)return null;
        ItemStack core=stack.toCore();
        if(core==null||core.stackSize<=0)return null;
        Drop previous=ACTIVE.get(),current=new Drop(player,core);
        ACTIVE.set(current);
        try{
            player.dropItem(core,around);
            return current.result;
        }finally{
            if(previous==null)ACTIVE.remove();else ACTIVE.set(previous);
        }
    }
}
