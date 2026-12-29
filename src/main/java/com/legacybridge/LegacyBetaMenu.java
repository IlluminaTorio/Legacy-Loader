package com.legacybridge;

import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.block.entity.TileEntity;




public final class LegacyBetaMenu extends MenuAbstract {
    public final net.minecraft.src.Container legacy;
    public final TileEntity tile;
    public final Player owner;
    public net.minecraft.src.ItemStack cursor;
    private boolean progressFailure;
    public LegacyBetaMenu(Player owner, TileEntity tile, net.minecraft.src.Container legacy) {
        this.owner=owner;this.tile=tile;this.legacy=legacy;
        for (var source : legacy.slots) addSlot(new Slot(owner.inventory,0,source.xDisplayPosition,source.yDisplayPosition) {
            @Override public ItemStack getItemStack(){var s=source.getStack();return s==null?null:s.toCore();}
            @Override public void set(ItemStack item){source.putStack(net.minecraft.src.ItemStack.of(item));}
            @Override public ItemStack remove(int count){var s=source.decrStackSize(count);return s==null?null:s.toCore();}
            @Override public boolean mayPlace(ItemStack s){return source.isItemValid(net.minecraft.src.ItemStack.of(s));}
            @Override public int getMaxStackSize(){return source.getSlotStackLimit();}
            @Override public void setChanged(){source.onSlotChanged();}
        });
    }
    @Override public void broadcastChanges(){
        if(!owner.world.isClientSide&&!progressFailure)try{legacy.updateCraftingResults();}catch(RuntimeException|LinkageError e){progressFailure=true;Logger.warn("[beta-gui] original progress dispatch failed: "+e);}
        if(!owner.world.isClientSide&&net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType()==net.fabricmc.api.EnvType.SERVER)LegacyBetaGuiServer.wheelProgress(this);
        super.broadcastChanges();
    }
    @Override public boolean stillValid(Player p){return p==owner&&com.legacybridge.compat.catalyst1.TileGuiProtocol.validTarget(p,tile);}
    @Override public IntList getMoveSlots(InventoryAction a,Slot s,int target,Player p){return new IntArrayList();}
    @Override public IntList getTargetSlots(InventoryAction a,Slot s,int target,Player p){return new IntArrayList();}
    @Override public ItemStack clicked(InventoryAction a,int[] slots,Player p){return null;}
    @Override public void onCraftGuiClosed(Player p){
        if(!p.world.isClientSide){legacy.onCraftGuiClosed(p);if(cursor!=null&&cursor.stackSize>0){storeOrDropItem(p,cursor.toCore());cursor=null;}p.inventory.setHeldItemStack(null);}
        super.onCraftGuiClosed(p);
    }
}
