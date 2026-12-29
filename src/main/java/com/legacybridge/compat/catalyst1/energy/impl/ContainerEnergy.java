package com.legacybridge.compat.catalyst1.energy.impl;
import java.util.*;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.slot.Slot;
import it.unimi.dsi.fastutil.ints.*;

public class ContainerEnergy extends MenuAbstract {
    public int energy,capacity,maxProvide,maxReceive;public TileEntity tile;
    public void updateClientEnergy(int e,int c,int receive,int provide){var t=(TileEntityEnergyConductor)tile;t.energy=e;t.capacity=c;t.maxProvide=provide;t.maxReceive=receive;}
    public void updateInventory(){super.broadcastChanges();if(tile instanceof TileEntityEnergyConductor t){energy=t.energy;capacity=t.capacity;maxProvide=t.maxProvide;maxReceive=t.maxReceive;}}
    @Override public void broadcastChanges(){updateInventory();}
    public List<Integer> legacyMoveSlots(InventoryAction action,Slot slot,int target,Player player){return null;}
    public List<Integer> legacyTargetSlots(InventoryAction action,Slot slot,int target,Player player){return null;}
    public List<Integer> legacySlots(int start,int length,boolean reverse){return new ArrayList<Integer>(super.getSlots(start,length,reverse));}
    @Override public IntList getMoveSlots(InventoryAction action,Slot slot,int target,Player player){var list=legacyMoveSlots(action,slot,target,player);return list==null?null:new IntArrayList(list);}
    @Override public IntList getTargetSlots(InventoryAction action,Slot slot,int target,Player player){var list=legacyTargetSlots(action,slot,target,player);return list==null?null:new IntArrayList(list);}
    public boolean isUsableByPlayer(Player p){return true;}
    @Override public boolean stillValid(Player p){return isUsableByPlayer(p);}
    public void updateClientProgressBar(int id,int value){}
    @Override public void setData(int id,int value){updateClientProgressBar(id,value);}
}
