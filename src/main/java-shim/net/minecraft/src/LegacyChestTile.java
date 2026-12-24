package net.minecraft.src;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.ListTag;
import net.minecraft.core.entity.player.Player;

                                                                     
                                                                               
public class LegacyChestTile extends TileEntity implements IInventory {
    protected ItemStack[] chestContents=new ItemStack[36];
    public LegacyChestTile(){com.legacybridge.BridgeRuntime.shimTrackTileEntity(this);}
    @Override public int getSizeInventory(){return 27;}
    @Override public ItemStack getStackInSlot(int i){return i>=0&&i<chestContents.length?chestContents[i]:null;}
    @Override public ItemStack decrStackSize(int i,int amount){
        ItemStack stack=getStackInSlot(i);if(stack==null||amount<=0)return null;
        if(stack.stackSize<=amount){chestContents[i]=null;onInventoryChanged();return stack;}
        ItemStack out=stack.splitStack(amount);
        if(stack.stackSize<=0)chestContents[i]=null;
        onInventoryChanged();return out;
    }
    @Override public void setInventorySlotContents(int i,ItemStack stack){
        if(i<0||i>=chestContents.length)return;
        chestContents[i]=stack;if(stack!=null&&stack.stackSize>getInventoryStackLimit())stack.stackSize=getInventoryStackLimit();
        onInventoryChanged();
    }
    @Override public String getInvName(){return "Chest";}
    @Override public int getInventoryStackLimit(){return 64;}
    @Override public boolean isUseableByPlayer(Player p){return canInteractWith(p);}
    @Override public boolean canInteractWith(Player p){
        return p!=null&&worldObj!=null&&tilePos!=null&&worldObj.getTileEntity(tilePos)==this
            &&p.distanceToSqr(tilePos.x()+.5,tilePos.y()+.5,tilePos.z()+.5)<=64.0;
    }
    @Override public void readAdditionalData(CompoundTag tag){
        super.readAdditionalData(tag);chestContents=new ItemStack[getSizeInventory()];
        if(!tag.containsKey("Items"))return;
        ListTag list=tag.getList("Items");for(int i=0;i<list.tagCount();i++){
            if(!(list.tagAt(i) instanceof CompoundTag e))continue;
            int slot=e.getByte("Slot")&255;if(slot<chestContents.length)chestContents[slot]=ItemStack.loadItemStackFromNBT(e);
        }
    }
    @Override public void writeAdditionalData(CompoundTag tag){
        super.writeAdditionalData(tag);ListTag list=new ListTag();
        for(int i=0;i<chestContents.length;i++){ItemStack s=chestContents[i];if(s==null||s.stackSize<=0)continue;
            CompoundTag e=new CompoundTag();e.putByte("Slot",(byte)i);s.writeToNBT(e);list.addTag(e);}
        tag.putList("Items",list);
    }
}
