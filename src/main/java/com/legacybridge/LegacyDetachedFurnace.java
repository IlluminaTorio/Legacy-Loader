package com.legacybridge;

import com.mojang.nbt.tags.CompoundTag;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;

public final class LegacyDetachedFurnace {
    private static final String KEY="PT$Furnace";
    private static final String SOURCE="me.alphamode.portabletables.tables.PortableFurnace";
    private LegacyDetachedFurnace(){}
    public interface Access { Detached lb$detachedFurnace(); void lb$detachedFurnace(Detached furnace); }
    public static boolean isPortable(ItemStack stack){return stack!=null&&stack.getItem()!=null&&stack.getItem().getClass().getName().equals(SOURCE)&&stack.getItem().getClass().getClassLoader()==LegacyClassLoader.sharedOrNull();}
    private static boolean present(Player player,ItemStack stack){
        if(player==null||stack==null||stack.stackSize!=1||!LegacyPortableWorkbench.authoritativeSourcePlayer(player))return false;
        for(int i=0;i<36;i++)if(player.inventory.getItem(i)==stack)return true;
        return false;
    }
    private static Detached state(ItemStack stack){
        if(!isPortable(stack)||stack.stackSize!=1||!((Object)stack instanceof Access a))return null;
        Detached old=a.lb$detachedFurnace();if(old!=null)return old;
        try{Detached created=new Detached(stack);a.lb$detachedFurnace(created);return created;}
        catch(RuntimeException failure){Logger.warn("[portable] Could not restore native detached furnace");return null;}
    }
    public static void tick(net.minecraft.src.ItemStack legacy,World world,Entity holder){
        if(legacy==null||!(holder instanceof Player player)||world!=player.world||!LegacyPortableWorkbench.authoritativeSourcePlayer(player))return;
        ItemStack core=legacy.backing;if(!present(player,core))return;
        Detached furnace=state(core);if(furnace!=null)furnace.tick();
    }
    public static void open(Player player,net.minecraft.src.ItemStack legacy){
        if(legacy==null||player==null||!LegacyPortableWorkbench.authoritativeSourcePlayer(player))return;
        ItemStack core=legacy.backing;if(!present(player,core))return;
        Detached furnace=state(core);if(furnace!=null)player.displayFurnaceScreen(furnace);
    }



    public static ItemStack copyServerHeldStack(Player player,ItemStack original){
        ItemStack replacement=ItemStack.copyItemStack(original);
        if(original==null||replacement==null||!LegacyPortableWorkbench.authoritativeSourcePlayer(player)
                ||player.inventory.getCurrentItem()!=original||!isPortable(original)||original.stackSize!=1
                ||!((Object)original instanceof Access from)||!((Object)replacement instanceof Access to))return replacement;
        Detached state=from.lb$detachedFurnace();
        if(state==null||state.owner!=original||replacement.getItem()!=original.getItem()||replacement.stackSize!=1)return replacement;
        state.owner=replacement;from.lb$detachedFurnace(null);to.lb$detachedFurnace(state);state.save();
        return replacement;
    }
    public static final class Detached extends TileEntityFurnace {
        private ItemStack owner;
        private boolean ready;
        Detached(ItemStack owner){
            this.owner=owner;CompoundTag data=owner.getData();
            if(data.containsKey(KEY)){
                CompoundTag saved=data.getCompound(KEY);
                if(saved.getList("Items").tagCount()>3)throw new IllegalArgumentException("Invalid detached furnace");
                super.readAdditionalData(saved);
                for(int i=0;i<3;i++)if(isPortable(getItem(i)))throw new IllegalArgumentException("Nested portable furnace");
            }
            ready=true;
        }
        private void save(){if(!ready)return;CompoundTag tag=new CompoundTag();super.writeAdditionalData(tag);owner.getData().putCompound(KEY,tag);}
        @Override public boolean stillValid(Player player){return present(player,owner);}
        @Override public void setItem(int slot,ItemStack value){if(isPortable(value))throw new IllegalArgumentException("Nested portable furnace");super.setItem(slot,value);save();}
        @Override public ItemStack removeItem(int slot,int amount){ItemStack value=super.removeItem(slot,amount);if(value!=null)save();return value;}
        @Override public void setChanged(){save();}
        @Override public void tick(){
            int burn=currentBurnTime,cook=currentCookTime,max=maxBurnTime;
            super.tick();
            if(burn!=currentBurnTime||cook!=currentCookTime||max!=maxBurnTime)save();
        }
    }
}
