package net.minecraft.src;

   
                                                                               
                                                          
   
public class Slot {
        public final Object inventory;
        public final int slotIndex;
        public int xDisplayPosition;
        public int yDisplayPosition;
                                                                                
        private net.minecraft.core.player.inventory.slot.Slot nativeSlot;
        public Slot(net.minecraft.core.player.inventory.slot.Slot slot,int index){
                this((Object)null,index,slot.x,slot.y);
                this.nativeSlot=slot;this.slotNumber=slot.index;
        }


        public Slot(Object inventory, int slotIndex, int x, int y) {
                this.inventory = inventory;
                this.slotIndex = slotIndex;
                this.xDisplayPosition = x;
                this.yDisplayPosition = y;
        }

                                                                              
                                                                            
                                                                               
        public Slot(IInventory inventory, int slotIndex, int x, int y) {
                this((Object) inventory, slotIndex, x, y);
        }

        public boolean getHasStack() {
                return getStack() != null;
        }

        public ItemStack getStack() {
                if(nativeSlot!=null)return ItemStack.of(nativeSlot.getItemStack());
                if (inventory instanceof IInventory) {
                        return ((IInventory) inventory).getStackInSlot(slotIndex);
                }
                if (inventory instanceof InventoryPlayer) {
                                                                             
                                                                              
                                                          
                        return ((InventoryPlayer) inventory).getStackInSlot(slotIndex);
                }
                return null;
        }

        public void putStack(ItemStack stack) {
                if(nativeSlot!=null){nativeSlot.set(stack==null?null:stack.toCore());return;}
                if (inventory instanceof IInventory) {
                        ((IInventory) inventory).setInventorySlotContents(slotIndex, stack);
                } else if (inventory instanceof InventoryPlayer) {
                        ((InventoryPlayer) inventory).setInventorySlotContents(slotIndex, stack);
                }
        }

        public void onSlotChanged() {
                if(nativeSlot!=null){nativeSlot.setChanged();return;}
                if (inventory instanceof IInventory) {
                        ((IInventory) inventory).onInventoryChanged();
                }
        }

        public ItemStack decrStackSize(int amount) {
                if(nativeSlot!=null)return ItemStack.of(nativeSlot.remove(amount));
                if (inventory instanceof IInventory) {
                        return ((IInventory) inventory).decrStackSize(slotIndex, amount);
                }
                if (inventory instanceof InventoryPlayer) {
                        return ((InventoryPlayer) inventory).decrStackSize(slotIndex, amount);
                }
                return null;
        }

        public int getSlotStackLimit() {
                if(nativeSlot!=null)return nativeSlot.getMaxStackSize();
                if (inventory instanceof IInventory) {
                        return ((IInventory) inventory).getInventoryStackLimit();
                }
                return 64;
        }

        public boolean isItemValid(ItemStack stack) {
                if(nativeSlot!=null)return stack!=null&&nativeSlot.mayPlace(stack.toCore());
                return true;
        }

                                     

                                  
        public int slotNumber;

                                              
        public void onPickupFromSlot(net.minecraft.src.ItemStack stack) {
                if(nativeSlot!=null&&stack!=null)nativeSlot.onTake(stack.toCore());
        }

}
