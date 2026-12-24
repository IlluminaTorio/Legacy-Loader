package net.minecraft.src;

   
                                                                                 
                                                                             
                                                                            
                                                                           
   
public class SlotFurnace extends Slot {
	public final net.minecraft.core.entity.player.Player thePlayer;
	private boolean crafted;

	public SlotFurnace(net.minecraft.core.entity.player.Player player, IInventory inventory, int slotIndex, int x, int y) {
		super((Object) inventory, slotIndex, x, y);
		this.thePlayer = player;
	}

	                                                               
	public void onCrafting(ItemStack stack) {
		this.crafted = true;
	}

	public void onCrafting(ItemStack stack, int amount) {
		this.crafted = true;
	}

	public boolean hasCrafted() {
		return this.crafted;
	}

	@Override
	public boolean isItemValid(ItemStack stack) {
		return false;               
	}

	@Override
	public ItemStack decrStackSize(int amount) {
		                                                                       
		ItemStack out = super.decrStackSize(amount);
		if (out != null) onCrafting(out);
		return out;
	}
}
