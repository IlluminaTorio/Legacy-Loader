package com.legacybridge.mixin;

import net.minecraft.core.block.entity.TileEntityChest;
import net.minecraft.core.block.entity.TileEntityFurnace;
import net.minecraft.core.block.entity.TileEntityDispenser;
import net.minecraft.core.entity.vehicle.EntityMinecart;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

                                                                      
                                                                     
@Mixin(value={TileEntityChest.class,TileEntityFurnace.class,TileEntityDispenser.class,EntityMinecart.class},remap=false)
public abstract class LegacyNativeChestMixin implements IInventory {
                                                                             
                                                                                 
                                                                             
                                                                       
    @Unique private ItemStack[] legacy$views=new ItemStack[27];
    @Unique private int[] legacy$counts=new int[27],legacy$damage=new int[27],legacy$ids=new int[27],legacy$nativeDamage=new int[27];
    @Unique private Container legacy$native(){return (Container)(Object)this;}
    @Unique private boolean legacy$validSlot(int i){legacy$ensureViews();return i>=0&&i<legacy$native().getContainerSize();}
    @Unique private void legacy$ensureViews(){
        int size=legacy$native().getContainerSize();if(size<=legacy$views.length)return;
        legacy$views=java.util.Arrays.copyOf(legacy$views,size);
        legacy$counts=java.util.Arrays.copyOf(legacy$counts,size);
        legacy$damage=java.util.Arrays.copyOf(legacy$damage,size);
        legacy$ids=java.util.Arrays.copyOf(legacy$ids,size);
        legacy$nativeDamage=java.util.Arrays.copyOf(legacy$nativeDamage,size);
    }
    @Override public int getSizeInventory(){return legacy$native().getContainerSize();}
    @Override public ItemStack getStackInSlot(int i){
        if(!legacy$validSlot(i))return null;
        var core=legacy$native().getItem(i);
        if(core==null){legacy$views[i]=null;return null;}
        ItemStack existing=legacy$views[i];
        if(existing!=null&&existing.backing==core&&legacy$counts[i]==core.stackSize&&legacy$nativeDamage[i]==core.getMetadata())return existing;
        ItemStack view=ItemStack.ofLiveInventory(core,()->legacy$liveChanged(i,core));legacy$views[i]=view;
        legacy$counts[i]=core.stackSize;legacy$damage[i]=view.itemDamage;legacy$ids[i]=view.itemID;legacy$nativeDamage[i]=core.getMetadata();
        return view;
    }
    @Unique private void legacy$liveChanged(int i,net.minecraft.core.item.ItemStack core){
        if(!legacy$validSlot(i)||legacy$native().getItem(i)!=core)return;
        if(core.stackSize<=0){
            legacy$views[i]=null;
            legacy$native().setItem(i,null);
        }else{
                                                                          
            ItemStack actual=ItemStack.of(core);
            legacy$counts[i]=core.stackSize;legacy$nativeDamage[i]=core.getMetadata();
            legacy$damage[i]=actual.itemDamage;legacy$ids[i]=actual.itemID;
        }
        legacy$native().setChanged();
    }
    @Override public ItemStack decrStackSize(int i,int amount){
        if(!legacy$validSlot(i)||amount<=0)return null;
        legacy$flushSlot(i);legacy$views[i]=null;
        return ItemStack.of(legacy$native().removeItem(i,amount));
    }
    @Override public void setInventorySlotContents(int i,ItemStack stack){
        if(legacy$validSlot(i)){legacy$views[i]=null;legacy$native().setItem(i,stack==null?null:stack.toCore());}
    }
    @Override public String getInvName(){Object o=this;return o instanceof TileEntityFurnace?"Furnace":o instanceof TileEntityDispenser?"Dispenser":o instanceof EntityMinecart?"Minecart":"Chest";}
    @Override public int getInventoryStackLimit(){return legacy$native().getMaxStackSize();}
    @Unique private void legacy$flushSlot(int i){
        ItemStack view=legacy$views[i];if(view==null)return;
        var core=legacy$native().getItem(i);
        if(core==null||view.backing!=core||legacy$counts[i]!=core.stackSize||legacy$nativeDamage[i]!=core.getMetadata()){legacy$views[i]=null;return;}
        if(view.stackSize!=legacy$counts[i]||view.itemDamage!=legacy$damage[i]||view.itemID!=legacy$ids[i]){
            if(view.stackSize<=0){legacy$native().setItem(i,null);legacy$views[i]=null;return;}
            if(view.itemID!=legacy$ids[i]){legacy$native().setItem(i,view.toCore());legacy$views[i]=null;return;}
            view.syncToBacking();
            if(core.stackSize>legacy$native().getMaxStackSize())core.stackSize=legacy$native().getMaxStackSize();
            legacy$views[i]=null;
        }
    }
    @Override public void onInventoryChanged(){
        legacy$ensureViews();
        for(int i=0;i<legacy$native().getContainerSize();i++)legacy$flushSlot(i);
        legacy$native().setChanged();
    }
    @Override public boolean isUseableByPlayer(Player p){return p!=null&&legacy$native().stillValid(p);}
    @Override public boolean canInteractWith(Player p){return isUseableByPlayer(p);}
}
