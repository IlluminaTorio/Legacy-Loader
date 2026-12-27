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


        default ItemStack getStackInSlotOnClosing(int i){ItemStack stack=getStackInSlot(i);if(stack!=null)setInventorySlotContents(i,null);return stack;}
        default void openChest(){}
        default void closeChest(){}
}
