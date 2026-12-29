package net.minecraft.src;

import java.util.ArrayList;
import java.util.List;






public class Container {
        public void onCraftMatrixChanged(IInventory inventory) { updateCraftingResults(); }
        public List<Slot> slots = new ArrayList<Slot>();
        public List<ICrafting> crafters = new ArrayList<ICrafting>();
        public void updateProgressBar(int id,int value) {}
        public List<ItemStack> inventoryItemStacks=new ArrayList<ItemStack>();
        public int windowId;



        public void addSlot(Slot slot) {


                if(com.legacybridge.LegacyE22Compat.active()&&getClass().getName().equals("E22_ContainerGrill"))
                    for(Slot old:slots)if(old.inventory==slot.inventory&&old.slotIndex==slot.slotIndex&&old.xDisplayPosition==slot.xDisplayPosition&&old.yDisplayPosition==slot.yDisplayPosition)return;
                slots.add(slot);
                inventoryItemStacks.add(null);
        }

        public Slot getSlot(int i) {
                if (i < 0 || i >= slots.size()) return null;
                return slots.get(i);
        }

        public int size() {
                return slots.size();
        }


        public ItemStack transferStackInSlot(net.minecraft.core.entity.player.Player player, int slotNum) {
                Slot slot = getSlot(slotNum);
                if (slot == null || !slot.getHasStack()) return null;
                ItemStack stack = slot.getStack();
                ItemStack original = stack.copy();
                if (slot.inventory instanceof net.minecraft.src.InventoryPlayer) {




                        net.minecraft.src.InventoryPlayer pi = (net.minecraft.src.InventoryPlayer) slot.inventory;
                        if (!pi.shiftShuffle(slot, stack)) return null;
                        if (stack.stackSize <= 0) slot.putStack(null);
                        else slot.onSlotChanged();
                        return original;
                }


                InventoryPlayer invView=containerPlayerView();
                if(invView==null)invView=InventoryPlayer.viewOf(player);
                if(invView==null)return null;
                if(isCraftOutput(slot)&&capacity(invView,stack)<stack.stackSize)return null;
                int before=stack.stackSize;
                mergeItemStack(stack,invView);
                int moved=before-stack.stackSize;
                if(moved<=0)return null;
                if (stack.stackSize <= 0) slot.putStack(null);
                else slot.onSlotChanged();
                ItemStack taken=original.copy();taken.stackSize=moved;
                slot.onPickupFromSlot(taken);
                return original;
        }

        private static boolean isCraftOutput(Slot slot) {
                for(Class<?> c=slot.getClass();c!=null;c=c.getSuperclass())
                    if(c.getName().equals("net.minecraft.src.SlotCrafting"))return true;
                return false;
        }

        private static int capacity(InventoryPlayer inv,ItemStack stack) {
                var nativeInv=inv.core();var core=stack.toCore();
                if(nativeInv==null||core==null)return 0;
                int result=0;
                for(int slot=0;slot<Math.min(nativeInv.mainInventory.length,com.legacybridge.LegacyE22Compat.enabledSlots(nativeInv.player));slot++) {var item=nativeInv.mainInventory[slot];
                    if(item==null||item.stackSize<=0)result+=core.getMaxStackSize();
                    else if(item.canStackWith(core))result+=Math.max(0,item.getMaxStackSize()-item.stackSize);
                }
                return result;
        }



        public net.minecraft.src.InventoryPlayer containerPlayerView() {
                for (Slot s : slots) {
                        if (s.inventory instanceof net.minecraft.src.InventoryPlayer) {
                                return (net.minecraft.src.InventoryPlayer) s.inventory;
                        }
                }
                return null;
        }


        protected boolean mergeItemStack(ItemStack stack, net.minecraft.src.InventoryPlayer invView) {
                if (invView == null) return false;
                return invView.addItemStackToInventory(stack);
        }


        protected boolean mergeItemStack(ItemStack stack, net.minecraft.core.entity.player.Player player) {
                InventoryPlayer view=InventoryPlayer.viewOf(player);
                return view!=null&&view.addItemStackToInventory(stack);
        }





        public ItemStack slotClick(int slotNum, int button, boolean shift,
                                   net.minecraft.core.entity.player.Player player) {
                if (player == null) return null;




                net.minecraft.src.InventoryPlayer playerInv = containerPlayerView();
                if (playerInv == null) playerInv = net.minecraft.src.InventoryPlayer.viewOf(player);
                ItemStack carried = playerInv == null ? null : playerInv.getCarried();

                if (shift) {
                        Slot slot = getSlot(slotNum);
                        if (slot != null && slot.getHasStack()) {
                                transferStackInSlot(player, slotNum);
                        }
                        return null;
                }

                Slot slot = getSlot(slotNum);
                if (slot == null) {


                        if(slotNum==-999&&(button==0||button==1)&&carried!=null&&playerInv!=null)
                                lb$dropCursor(playerInv,player,button==0?carried.stackSize:1);
                        return null;
                }



                if (button == 2) {
                        ItemStack inSlot = slot.getStack();
                        if (inSlot != null && playerInv != null && isCreative(player)) {
                                ItemStack clone = inSlot.copy();
                                clone.stackSize = clone.getMaxStackSize();
                                playerInv.setCarried(clone);
                        }
                        return null;
                }

                ItemStack slotStack = slot.getStack();
                if (button != 0 && button != 1) return null;
                if (slotStack == null && carried == null) return null;
                if (slotStack == null) {
                        if(!slot.isItemValid(carried))return null;
                        int amount=Math.min(button==0?carried.stackSize:1,
                                Math.min(slot.getSlotStackLimit(),carried.getMaxStackSize()));
                        if(amount<=0)return null;
                        ItemStack placed=carried.splitStack(amount);
                        slot.putStack(placed);
                        if(carried.stackSize<=0)playerInv.setCarried(null);
                        slot.onSlotChanged();
                        return null;
                }
                if (carried == null) {
                        int amount=button==0||isCraftOutput(slot)?slotStack.stackSize:(slotStack.stackSize+1)/2;
                        ItemStack taken=slot.decrStackSize(amount);
                        if(taken==null)return null;
                        playerInv.setCarried(taken);
                        slot.onPickupFromSlot(taken);
                        slot.onSlotChanged();
                        return null;
                }
                if(!slot.isItemValid(carried)) {


                        if(!lb$canMerge(slotStack,carried)||carried.stackSize+slotStack.stackSize>carried.getMaxStackSize())return null;
                        ItemStack taken=slot.decrStackSize(slotStack.stackSize);
                        if(taken!=null){ carried.stackSize+=taken.stackSize;slot.onPickupFromSlot(taken);slot.onSlotChanged(); }
                        return null;
                }
                int cap=Math.min(slot.getSlotStackLimit(),carried.getMaxStackSize());
                if(lb$canMerge(slotStack,carried)) {
                        int amount=Math.min(button==0?carried.stackSize:1,Math.max(0,cap-slotStack.stackSize));
                        if(amount>0){slotStack.stackSize+=amount;carried.stackSize-=amount;slot.putStack(slotStack);if(carried.stackSize<=0)playerInv.setCarried(null);slot.onSlotChanged();}
                        return null;
                }
                if(carried.stackSize<=cap) {
                        ItemStack taken=slotStack.copy();
                        slot.putStack(carried);
                        playerInv.setCarried(taken);
                        slot.onPickupFromSlot(taken);
                        slot.onSlotChanged();
                }
                return null;
        }



        public boolean lb$canDistribute(int i,ItemStack held){
                var slot=getSlot(i);if(slot==null||held==null||held.stackSize<=0)return false;
                if(slot.getClass()!=Slot.class)return false;
                if(slot.inventory instanceof InventoryPlayer inv){
                        if(slot.slotIndex<0||slot.slotIndex>=36||slot.slotIndex>=com.legacybridge.LegacyE22Compat.enabledSlots(inv.player))return false;
                }else if(!(slot.inventory instanceof InventoryCrafting))return false;
                if(!slot.isItemValid(held))return false;
                var old=slot.getStack();return old==null||lb$canMerge(old,held);
        }

        public void lb$distribute(java.util.Collection<Integer> indices,int button,net.minecraft.core.entity.player.Player player){
                if(player==null||player.world==null||player.world.isClientSide||button<0||button>1||indices==null||indices.isEmpty())return;
                var view=containerPlayerView();var held=view==null?null:view.getCarried();
                if(held==null||held.stackSize<=0)return;


                var valid=new java.util.LinkedHashSet<Integer>();
                for(int i:indices)if(lb$canDistribute(i,held))valid.add(i);
                if(valid.isEmpty())return;
                int per=button==1?1:held.stackSize/valid.size();
                if(per<=0)return;
                for(int i:valid){
                        if(held.stackSize<=0)break;
                        var slot=getSlot(i);if(!lb$canDistribute(i,held))continue;
                        var old=slot.getStack();int cap=Math.min(held.getMaxStackSize(),slot.getSlotStackLimit());
                        int amount=Math.min(Math.min(per,held.stackSize),Math.max(0,cap-(old==null?0:old.stackSize)));
                        if(amount<=0)continue;
                        var part=held.splitStack(amount);
                        if(old==null)slot.putStack(part);
                        else{ItemStack.legacyStackCount(old,old.stackSize+amount);slot.putStack(old);}
                        slot.onSlotChanged();
                }
                if(held.stackSize<=0)view.setCarried(null);
        }

        private static boolean lb$canMerge(ItemStack a,ItemStack b){
                if(a==null||b==null||!a.isItemEqual(b))return false;
                var nativeA=a.toCore();var nativeB=b.toCore();
                return nativeA==null||nativeB==null?a.isItemEqual(b):nativeA.canStackWith(nativeB);
        }
        private static void lb$dropCursor(InventoryPlayer view,net.minecraft.core.entity.player.Player fallback,int amount){
                var owner=view.player!=null?view.player:fallback;
                var held=view.getCarried();
                if(owner==null||owner.world==null||owner.world.isClientSide||held==null||amount<=0)return;
                int count=Math.min(amount,held.stackSize);
                if(count<=0)return;

                var part=held.copy();part.stackSize=count;
                var core=part.toCore();if(core==null)return;
                owner.dropPlayerItem(core);
                ItemStack.legacyStackCount(held,held.stackSize-count);
                if(held.stackSize<=0)view.setCarried(null);
        }
        public void lb$returnCursor(net.minecraft.core.entity.player.Player fallback){
                var view=containerPlayerView();if(view==null)view=InventoryPlayer.viewOf(fallback);
                if(view==null||view.getCarried()==null)return;
                var held=view.getCarried();var owner=view.player!=null?view.player:fallback;
                if(owner==null||owner.world==null||owner.world.isClientSide)return;

                view.addItemStackToInventory(held);
                if(held.stackSize<=0)view.setCarried(null);
                else lb$dropCursor(view,owner,held.stackSize);
        }


        public void onCraftGuiOpened(net.minecraft.core.entity.player.Player player) {
        }


        private static boolean isCreative(net.minecraft.core.entity.player.Player player) {
                try {
                        Object caps = player.getClass().getField("capabilities").get(player);
                        if (caps != null) {
                                Object v = caps.getClass().getField("isCreativeMode").get(caps);
                                if (v instanceof Boolean) return (Boolean) v;
                        }
                } catch (Throwable ignored) {
                }
                try {
                        Object gm = player.getClass().getMethod("getGamemode").invoke(player);
                        return String.valueOf(gm).toLowerCase().contains("creative");
                } catch (Throwable ignored) {
                }
                return false;
        }

        public void detectAndSendChanges() {
        }




        public void updateCraftingResults() {
        }


        public void onCraftGuiClosed(net.minecraft.core.entity.player.Player player) {
                lb$returnCursor(player);
        }



    public void updateCraftingMatrix() {
        updateCraftingResults();
    }


        protected boolean mergeItemStack(ItemStack stack,int start,int end,boolean reverse) {
                if(stack==null || start<0 || end>slots.size() || start>=end) return false;
                int before=ItemStack.legacyStackCount(stack);
                for(int phase=0;phase<2 && ItemStack.legacyStackCount(stack)>0;phase++) {
                        for(int i=reverse?end-1:start; i>=start && i<end; i+=reverse?-1:1) {
                                int left=ItemStack.legacyStackCount(stack);
                                if(left<=0) break;
                                Slot slot=getSlot(i);
                                if(slot==null || !slot.isItemValid(stack))continue;
                                ItemStack current=slot.getStack();
                                if((current==null)!=(phase==1) || current==stack ||
                                    (current!=null && current.backing!=null && current.backing==stack.backing))continue;
                                if(current!=null && (!current.isStackable() || !current.isItemEqual(stack) ||
                                    !ItemStack.areItemStackTagsEqual(current,stack)))continue;
                                int count=current==null?0:ItemStack.legacyStackCount(current);
                                int move=Math.min(left,Math.min(slot.getSlotStackLimit(),stack.getMaxStackSize())-count);
                                if(move<=0)continue;
                                ItemStack result=current==null?stack.copy():current.copy();
                                result.stackSize=count+move;
                                slot.putStack(result);
                                ItemStack.legacyStackCount(stack,left-move);
                                slot.onSlotChanged();
                        }
                }
                return ItemStack.legacyStackCount(stack)<before;
        }
}
