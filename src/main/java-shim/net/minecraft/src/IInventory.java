package net.minecraft.src;

   
                                                                        
                                                                       
                                                         
   
public interface IInventory {
	int getSizeInventory();
	ItemStack getStackInSlot(int i);
	ItemStack decrStackSize(int i, int j);
	void setInventorySlotContents(int i, ItemStack stack);
	String getInvName();
	int getInventoryStackLimit();
	void onInventoryChanged();
	boolean isUseableByPlayer(net.minecraft.core.entity.player.Player player);

                                     

                                              
        boolean canInteractWith(net.minecraft.core.entity.player.Player player);

}
