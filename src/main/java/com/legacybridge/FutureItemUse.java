package com.legacybridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.src.EnumAction;
import net.minecraft.src.ItemStack;






public final class FutureItemUse {
    private FutureItemUse(){}
    private static final class Use {
        final World world;
        final int slot,id,count,duration;
        int meta;
        boolean inventoryUpdate;
        final net.minecraft.core.item.ItemStack nativeStack;
        final ItemStack view;
        int remaining;
        boolean started=true;
        Use(Player p,net.minecraft.core.item.ItemStack nativeStack,ItemStack view,int duration){
            world=p.world;slot=p.inventory.getCurrentSlot();this.nativeStack=nativeStack;this.view=view;
            id=nativeStack.itemID;meta=nativeStack.getMetadata();count=nativeStack.stackSize;
            this.duration=duration;remaining=duration;
        }
    }
    private static LegacyEntityState state(Player p){return (Object)p instanceof LegacyEntityState s?s:null;}
    private static Use use(Player p){var s=state(p);return s==null?null:(Use)s.lb$legacyAttachment(FutureItemUse.class);}
    private static void set(Player p,Use use){var s=state(p);if(s!=null)s.lb$setLegacyAttachment(FutureItemUse.class,use);}
    private static boolean local(Player p){
        if(p.world==null||p.world.isClientSide)return false;
        for(Class<?> type=p.getClass();type!=null;type=type.getSuperclass())
            if(type.getName().equals("net.minecraft.client.entity.player.PlayerLocal"))return true;
        return false;
    }
    public static boolean isFutureItem(net.minecraft.core.item.Item nativeItem){
        if(nativeItem==null)return false;
        String id=LegacyContentRegistry.ownerOfItem(nativeItem);
        if(id==null)return false;
        for(LegacyModContainer c:LegacyModManager.loaded())if(c.active()&&c.future!=null&&c.id.equals(id))return true;
        return false;
    }
    private static boolean sameSelectedStack(Player p,Use use){
        if(p.world!=use.world||!p.isAlive()||!p.getGamemode().canInteract()||p.inventory.getCurrentSlot()!=use.slot)return false;
        var held=p.inventory.getCurrentItem();
        return held==use.nativeStack&&held.itemID==use.id&&held.stackSize==use.count&&held.stackSize>0;
    }
    private static boolean valid(Player p,Use use){
        return sameSelectedStack(p,use)&&(use.inventoryUpdate||use.nativeStack.getMetadata()==use.meta);
    }




    public static ItemStack beginInventoryUpdate(net.minecraft.core.entity.Entity entity,
            net.minecraft.core.item.ItemStack stack,int slot,boolean selected){
        if(!selected||!(entity instanceof Player p))return null;
        Use u=checked(p);
        if(u==null||u.inventoryUpdate||u.nativeStack!=stack||u.slot!=slot)return null;
        u.inventoryUpdate=true;
        return u.view;
    }
    public static void endInventoryUpdate(net.minecraft.core.entity.Entity entity,
            net.minecraft.core.item.ItemStack stack,ItemStack view,boolean succeeded){
        if(!(entity instanceof Player p))return;
        Use u=use(p);
        if(u==null||!u.inventoryUpdate||u.nativeStack!=stack||u.view!=view)return;
        try{
            if(!succeeded||p.world!=u.world||p.inventory.getCurrentSlot()!=u.slot
                    ||p.inventory.getItem(u.slot)!=stack){set(p,null);return;}


            if(view.stackSize==u.count)view.stackSize=stack.stackSize;
            if(view.itemDamage==u.meta)view.itemDamage=stack.getMetadata();
            LegacyCompat.syncBack(view);
            if(stack.stackSize<=0){p.inventory.setItem(u.slot,null);set(p,null);return;}
            if(!sameSelectedStack(p,u)){set(p,null);return;}
            if(u.meta!=stack.getMetadata()){
                u.meta=stack.getMetadata();
                p.inventory.setChanged();
            }
        }finally{u.inventoryUpdate=false;}
    }
    private static Use checked(Player p){
        if(p==null)return null;Use u=use(p);
        if(u!=null&&!valid(p,u)){set(p,null);return null;}
        return u;
    }
    public static boolean start(Player p,ItemStack view,int duration){
        if(!local(p)||view==null||duration<=0)return false;
        var held=p.inventory.getCurrentItem();
        if(held==null||held.stackSize<=0||!view.ll$backsNative(held)||!isFutureItem(held.getItem()))return false;
        Use old=checked(p);if(old!=null&&old.nativeStack==held)return true;
        set(p,new Use(p,held,view,duration));return true;
    }
    public static ItemStack current(Player p){Use u=checked(p);return u==null?null:u.view;}
    public static int remaining(Player p){Use u=checked(p);return u==null?0:u.remaining;}
    public static int elapsed(Player p){Use u=checked(p);return u==null?0:u.duration-u.remaining;}
    public static boolean active(Player p){return checked(p)!=null;}
    public static boolean active(Player p,net.minecraft.core.item.ItemStack stack){Use u=checked(p);return u!=null&&u.nativeStack==stack;}
    public static boolean blocking(Player p){Use u=checked(p);return u!=null&&u.view.getItemUseAction()==EnumAction.block;}
    public static boolean consumeStarted(Player p,net.minecraft.core.item.ItemStack stack){
        Use u=checked(p);if(u==null||u.nativeStack!=stack||!u.started)return false;u.started=false;return true;
    }
    public static void clear(Player p){if(p!=null)set(p,null);}
    public static void stop(Player p){
        Use u=checked(p);if(u==null)return;set(p,null);
        try{
            var item=u.view.getItem();
            if(item!=null)item.onPlayerStoppedUsing(u.view,u.world,p,u.remaining);
            if(p.inventory.getItem(u.slot)==u.nativeStack){
                LegacyCompat.syncBack(u.view);
                if(u.nativeStack.stackSize<=0)p.inventory.setItem(u.slot,null);
                p.inventory.setChanged();
            }
        }catch(Throwable bad){Logger.warn("[future-use] stop callback failed: "+bad);}
    }
    public static void tick(Player p,boolean holding,boolean contextValid){
        Use u=checked(p);if(u==null)return;
        if(!contextValid){clear(p);return;}
        if(!holding){stop(p);return;}
        if(--u.remaining==0)complete(p,u);
    }
    private static void complete(Player p,Use u){
        set(p,null);
        try {


            var sourceInventory=com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(p);
            sourceInventory.syncFromCore();
            ItemStack result;
            try{result=u.view.onFoodEaten(u.world,p);}
            finally{sourceInventory.syncFromCore();}
            if(p.inventory.getItem(u.slot)!=u.nativeStack)return;
            if(result==u.view){
                LegacyCompat.syncBack(u.view);
                if(u.nativeStack.stackSize<=0)p.inventory.setItem(u.slot,null);
            }else if(result==null||result.stackSize<=0)p.inventory.setItem(u.slot,null);
            else{
                var nativeResult=LegacyCompat.btaStackOf(result);
                if(nativeResult==null){Logger.warn("[future-use] completion returned unresolved stack; original held stack retained");return;}
                p.inventory.setItem(u.slot,nativeResult);
            }
            p.inventory.setChanged();
        }catch(Throwable bad){Logger.warn("[future-use] completion callback failed: "+bad);}
    }
}
