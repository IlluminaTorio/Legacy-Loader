package com.legacybridge.bridge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.container.Container;

   
                                                                         
                                                                        
                          
  
                                                                            
                                                                             
                                                                             
                                                                         
                                                                        
                                                  
  
                                                                           
                                                                          
                                                                     
                                                                           
                 
   
public final class LegacyChestContainer implements Container {

    private final net.minecraft.src.IInventory legacy;
    private final boolean yatcBackpack;

    public LegacyChestContainer(net.minecraft.src.IInventory legacy) {
        this.legacy = legacy;
        this.yatcBackpack=com.legacybridge.LegacyYatCCompat.backpack(legacy);
    }

    public static boolean isLegacyInventory(Object o) {
        return o instanceof net.minecraft.src.IInventory && !(o instanceof Container);
    }

    @Override
    public int getContainerSize() {
        try {
            return yatcBackpack ? 18 : legacy == null ? 0 : legacy.getSizeInventory();
        } catch (Throwable t) {
            return 0;
        }
    }

    @Override
    public ItemStack getItem(int slot) {
        if(locked(slot))return null;
        try {
            net.minecraft.src.ItemStack s = legacy == null ? null : legacy.getStackInSlot(slot);
            return s == null ? null : s.toCore();
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        if(locked(slot))return null;
        try {
            net.minecraft.src.ItemStack s = legacy == null ? null : legacy.decrStackSize(slot, count);
            return s == null ? null : s.toCore();
        } catch (Throwable t) {
            return null;
        }
    }

    @Override
    public void setItem(int slot, ItemStack coreStack) {
        if(locked(slot))return;
        try {
            net.minecraft.src.ItemStack view = coreStack == null
                            ? null : net.minecraft.src.ItemStack.of(coreStack);
            if (legacy != null) legacy.setInventorySlotContents(slot, view);
        } catch (Throwable t) {
            com.legacybridge.Logger.warn("[gui] LegacyChestContainer.setItem failed: " + t);
        }
    }

    @Override
    public String getNameTranslationKey() {
                                                                            
                                                                             
        try {
            return yatcBackpack ? "container.yatc.backpack" : legacy == null ? "container.chest.name" : String.valueOf(legacy.getInvName());
        } catch (Throwable t) {
            return "container.chest.name";
        }
    }

    @Override public boolean locked(int slot){return yatcBackpack&&(slot<0||slot>=10);}

    @Override
    public int getMaxStackSize() {
        try {
            return legacy == null ? 64 : legacy.getInventoryStackLimit();
        } catch (Throwable t) {
            return 64;
        }
    }

    @Override
    public void setChanged() {
        try {
            if (legacy != null) legacy.onInventoryChanged();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean stillValid(Player player) {
        try {
            if (legacy != null) return legacy.isUseableByPlayer(player);
        } catch (Throwable ignored) {
        }
        return true;
    }

    @Override
    public void sort() {
                                                                                
    }
}
