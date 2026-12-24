package net.minecraft.src;

   
                                                                          
                                                                             
   
public class SlotArmor extends Slot {
	public final int armorType;

	public SlotArmor(IInventory inventory, int slotIndex, int armorType, int x, int y) {
		super((Object) inventory, slotIndex, x, y);
		this.armorType = armorType;
	}

                                                                           
    public SlotArmor(Container owner,IInventory inventory,int slot,int x,int y,int type){this(inventory,slot,type,x,y);}

	                                                          
	public boolean isItemValid(net.minecraft.core.item.ItemStack stack) {
        if(stack==null||stack.getItem()==null||armorType<0||armorType>3)return false;
        if(stack.getItem() instanceof net.minecraft.core.item.IArmorItem armor) {
            return armor.getArmorShape()==net.minecraft.core.enums.HumanArmorShape.values()[armorType];
        }
                                                                          
        return armorType==0&&stack.getItem() instanceof net.minecraft.core.item.block.ItemBlock<?> block&&
                com.legacybridge.LegacyIdMap.legacyBlockId(block.getBlock())==Block.pumpkin.blockID;
    }

	@Override
	public boolean isItemValid(ItemStack stack) {
        if(stack==null||stack.stackSize<=0)return false;
        if(stack.getItem() instanceof ItemArmor armor)return armor.getArmorPiece()==armorType;
        if(armorType==0&&stack.itemID==Block.pumpkin.blockID)return true;
        return isItemValid(stack.toCore());
    }

	@Override
	public int getSlotStackLimit() {
		return 1;
	}
}
