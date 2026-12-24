package net.minecraft.src;

public interface ICrafting {
	void sendProgressBarUpdate(int containerId, int progressBar, int value);
	void sendSlotContents(Object container, int slot, ItemStack stack);

                                     

                                                           
        void updateCraftingInventoryInfo(Container container, int progressType, int progress);

}
