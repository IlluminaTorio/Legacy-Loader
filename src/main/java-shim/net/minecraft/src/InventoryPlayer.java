package net.minecraft.src;

import com.legacybridge.LegacyIdMap;
import com.legacybridge.VanillaItems;















public class InventoryPlayer implements IInventory {
        public InventoryPlayer() {}
        public InventoryPlayer(net.minecraft.core.entity.player.Player owner) { this.player = owner; }


        public static int SIA=200,BACKPOS=0,GLOVEPOS=1,SHIELDPOS=2,AMMOPOS=3,WILDCARDPOS=4;
        public ItemStack[] specialInventory=new ItemStack[5];
        public int enabledInventory=36;
        public void setSpecialSlotContents(int pos,ItemStack stack){if(pos>=0&&pos<5)specialInventory[pos]=stack==null?null:stack.copy();}
        public int getInventorySlotContainItem(int id){return findSpecialCandidate(id);}




        public void setCurrentItem(int id,boolean ignored){
                syncFromCore();
                int slot=-1;
                for(int i=0;i<mainInventory.length;i++)
                        if(mainInventory[i]!=null&&mainInventory[i].itemID==id){slot=i;break;}
                if(slot<0||slot>=9)return;
                var inv=core();
                if(inv!=null){
                        if(inv.currentSlotLocked())return;
                        if(inv.getHotbarOffset()!=0)inv.setHotbarOffset(0,false);
                        inv.setCurrentSlot(slot,false);
                        currentItem=inv.getCurrentSlot();
                }else currentItem=slot;
        }
        public int findSpecialCandidate(int id){syncFromCore();for(int i=0;i<enabledInventory;i++)if(mainInventory[i]!=null&&mainInventory[i].itemID==id)return i;return -1;}
        public boolean loadSpecial(int first,int second){


            int pos=second,id=first;if(first>=0&&first<5&&second>=5){pos=first;id=second;}
            if(pos<0||pos>=5)return false;int i=findSpecialCandidate(id);if(i<0)return false;
            ItemStack old=specialInventory[pos];setSpecialSlotContents(pos,mainInventory[i]);mainInventory[i]=old;syncFromCore();return true;
        }
        public ItemStack decreaseSpecialStackSize(int pos,int amount){if(pos<0||pos>=5||amount<=0)return null;ItemStack s=specialInventory[pos];if(s==null)return null;if(s.stackSize<=amount){specialInventory[pos]=null;return s;}return s.splitStack(amount);}
        public void setEnabledInventory(int count){
            enabledInventory=Math.max(9,Math.min(36,count));syncFromCore();
            if(player!=null&&player.getGamemode()!=net.minecraft.core.player.gamemode.Gamemodes.CREATIVE&&!player.world.isClientSide)for(int i=enabledInventory;i<36;i++){ItemStack s=mainInventory[i];if(s!=null&&s.stackSize>0){player.dropItem(s.toCore(),true);mainInventory[i]=null;}}
            if(player!=null&&core()!=null&&core().getHotbarOffset()+9>enabledInventory&&player.getGamemode()!=net.minecraft.core.player.gamemode.Gamemodes.CREATIVE){core().setHotbarOffset(0,true);core().setCurrentSlot(0,true);}
            syncFromCore();
        }
        public ItemStack getStackInSlot_public(int i){return i>=40&&i<45?specialInventory[i-40]:getStackInSlot(i);}
        public void setStackInSlot(int i,ItemStack s){if(i>=40&&i<45)specialInventory[i-40]=s;else setInventorySlotContents(i,s);syncFromCore();}
        public void swap(int a,int b){ItemStack old=getStackInSlot_public(b);setStackInSlot(b,getStackInSlot_public(a));setStackInSlot(a,old);}

        public ItemStack[] mainInventory = new ItemStack[36];
        public ItemStack[] armorInventory = new ItemStack[4];
        public int currentItem;
        public int currentItemIndex;
        public net.minecraft.core.entity.player.Player player;


        public ItemStack carried;










        private final ItemStack[] lastMain = new ItemStack[36];
        private final ItemStack[] lastArmor = new ItemStack[4];
        private java.lang.ref.WeakReference<net.minecraft.core.player.inventory.container.ContainerInventory> lastNativeInventory;
        private java.lang.ref.WeakReference<net.minecraft.core.item.ItemStack[]> lastNativeMain,lastNativeArmor;





        public void syncFromCore() {
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if (inv == null) return;

                for (int i = 0; i < mainInventory.length && i < inv.mainInventory.length; i++) {
                        ItemStack cur = mainInventory[i];
                        if (cur != lastMain[i]) {

                                inv.mainInventory[i] = cur == null ? null : cur.toCore();
                        }
                }

                for (int i = 0; i < Math.min(4,armorInventory.length) && i < inv.armorInventory.length; i++) {
                        ItemStack cur = armorInventory[i];
                        if (cur != lastArmor[i]) {
                                inv.armorInventory[3 - i] = cur == null ? null : cur.toCore();
                        }
                }

                boolean sameNative=lastNativeInventory!=null&&lastNativeInventory.get()==inv;
                boolean reuseMain=sameNative&&lastNativeMain!=null&&lastNativeMain.get()==inv.mainInventory;
                boolean reuseArmor=sameNative&&lastNativeArmor!=null&&lastNativeArmor.get()==inv.armorInventory;
                for (int i = 0; i < mainInventory.length && i < inv.mainInventory.length; i++) {
                        ItemStack prior=reuseMain&&mainInventory[i]==lastMain[i]?lastMain[i]:null;
                        ItemStack v = liveView(inv,inv.mainInventory,i,prior);
                        mainInventory[i] = v;
                        lastMain[i] = v;
                }
                for (int i = 0; i < Math.min(4,armorInventory.length) && i < inv.armorInventory.length; i++) {
                        ItemStack prior=reuseArmor&&armorInventory[i]==lastArmor[i]?lastArmor[i]:null;
                        ItemStack v = liveView(inv,inv.armorInventory,3-i,prior);
                        armorInventory[i] = v;
                        lastArmor[i] = v;
                }
                if(!sameNative)lastNativeInventory=new java.lang.ref.WeakReference<>(inv);
                if(!reuseMain)lastNativeMain=new java.lang.ref.WeakReference<>(inv.mainInventory);
                if(!reuseArmor)lastNativeArmor=new java.lang.ref.WeakReference<>(inv.armorInventory);

                try {
                        currentItem = inv.getCurrentSlot();
                } catch (Throwable ignored) {
                }
        }

        public ItemStack getCarried() {
                if(player!=null&&player.containerMenu instanceof com.legacybridge.LegacyBetaMenu m&&core()!=null)return player.world.isClientSide?ItemStack.of(core().getHeldItemStack()):m.cursor;
                return carried;
        }

        public void setCarried(ItemStack stack) {
                if(player!=null&&player.containerMenu instanceof com.legacybridge.LegacyBetaMenu m&&core()!=null){if(player.world.isClientSide)core().setHeldItemStack(stack==null?null:stack.toCore());else m.cursor=stack;return;}
                this.carried = stack;
        }





        public boolean shiftShuffle(net.minecraft.src.Slot slot, ItemStack stack) {
                if (stack == null || stack.stackSize <= 0) return false;
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if (inv == null) return false;
                int idx = slot != null ? slot.slotIndex : -1;
                if (idx < 0 || idx >= 36) return false;
                boolean fromHotbar = idx < 9;
                int start = fromHotbar ? 9 : 0;
                int end = fromHotbar ? com.legacybridge.LegacyE22Compat.enabledSlots(player) : 9;
                net.minecraft.core.item.ItemStack toMove = inv.mainInventory[idx];
                if (toMove == null || toMove.stackSize <= 0) return false;
                int initialSize = toMove.stackSize;
                for (int i = start; i < end && toMove.stackSize > 0; i++) {
                        net.minecraft.core.item.ItemStack st = inv.mainInventory[i];
                        if (st == null || st == toMove || !st.canStackWith(toMove)) continue;
                        int move = Math.min(st.getMaxStackSize() - st.stackSize, toMove.stackSize);
                        if (move > 0) {
                                st.stackSize += move;
                                toMove.stackSize -= move;
                        }
                }
                for (int i = start; i < end && toMove.stackSize > 0; i++) {
                        if (inv.mainInventory[i] == null) {
                                int move = Math.min(toMove.stackSize, toMove.getMaxStackSize());
                                if (move > 0) inv.mainInventory[i] = toMove.splitStack(move);
                        }
                }
                stack.stackSize = toMove.stackSize;
                if (toMove.stackSize <= 0) inv.mainInventory[idx] = null;
                syncFromCore();
                return toMove.stackSize < initialSize;
        }


        public static InventoryPlayer viewOf(net.minecraft.core.entity.player.Player p) {
                return com.legacybridge.bridge.LegacyEngineBridge.getInventoryPlayer(p);
        }

        public static net.minecraft.core.player.inventory.container.ContainerInventory coreOf(net.minecraft.core.entity.player.Player p) {
                if (p == null) return null;
                return (net.minecraft.core.player.inventory.container.ContainerInventory) p.inventory;
        }

        public net.minecraft.core.player.inventory.container.ContainerInventory core() {
                return player == null ? null : (net.minecraft.core.player.inventory.container.ContainerInventory) player.inventory;
        }






        public int ll$storageSize(){
                var inv=core();
                return Math.max(0,Math.min(enabledInventory,inv==null?mainInventory.length:inv.mainInventory.length));
        }

        @Override
        public int getSizeInventory() {


                return core()==null?mainInventory.length+4:40;
        }

        @Override
        public ItemStack getStackInSlot(int i) {
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if (i < 0) return null;
                if(inv==null){ItemStack[] slots=i<mainInventory.length?mainInventory:armorInventory;int index=i<mainInventory.length?i:i-mainInventory.length;return index<slots.length?slots[index]:null;}
                if (i < 36) {
                        return liveView(inv,inv.mainInventory,i);
                }



                int a = i - 36;
                if (a > 3) return a < armorInventory.length ? armorInventory[a] : null;
                return liveView(inv,inv.armorInventory,3-a);
        }

        @Override
        public void setInventorySlotContents(int i, ItemStack stack) {
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if (i < 0) return;
                if(inv==null){ItemStack[] slots=i<mainInventory.length?mainInventory:armorInventory;int index=i<mainInventory.length?i:i-mainInventory.length;if(index<slots.length)slots[index]=stack;return;}
                if (i < 36) {
                        inv.mainInventory[i] = stack == null ? null : stack.toCore();
                        return;
                }
                int a = i - 36;
                if (a > 3) { if (a < armorInventory.length) armorInventory[a] = stack; return; }
                inv.armorInventory[3 - a] = stack == null ? null : stack.toCore();
        }

        @Override
        public ItemStack decrStackSize(int i, int j) {
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if (i < 0 || j <= 0) return null;
                if(inv==null){
                        ItemStack current=getStackInSlot(i);if(current==null||current.stackSize<=0)return null;
                        if(current.stackSize<=j){setInventorySlotContents(i,null);return current;}
                        ItemStack part=current.splitStack(j);if(current.stackSize<=0)setInventorySlotContents(i,null);return part;
                }
                if (i >= 40) {
                        int slot = i - 36;
                        if (slot >= armorInventory.length) return null;
                        ItemStack stack = armorInventory[slot];
                        if (stack == null || stack.stackSize <= 0) return null;
                        if (j >= stack.stackSize) { armorInventory[slot] = null; return stack; }
                        return stack.splitStack(j);
                }
                net.minecraft.core.item.ItemStack[] slots = i < 36 ? inv.mainInventory : inv.armorInventory;
                int index = i < 36 ? i : 39 - i;
                if (index < 0 || index >= slots.length) return null;
                net.minecraft.core.item.ItemStack stack = slots[index];
                if (stack == null || stack.stackSize <= 0) return null;
                if (j >= stack.stackSize) {
                        slots[index] = null;
                        return ItemStack.of(stack);
                }
                return ItemStack.of(stack.splitStack(j));
        }

        @Override
        public String getInvName() {
                return "inventory";
        }

        @Override
        public int getInventoryStackLimit() {
                return 64;
        }

        @Override
        public void onInventoryChanged() {
                syncFromCore();
                var inv=core();if(inv!=null)inv.setChanged();
        }

        @Override
        public boolean isUseableByPlayer(net.minecraft.core.entity.player.Player p) {
                return true;
        }

        @Override
        public boolean canInteractWith(net.minecraft.core.entity.player.Player p) {
                return true;
        }





        private static ItemStack liveView(net.minecraft.core.player.inventory.container.ContainerInventory inv,
                                          net.minecraft.core.item.ItemStack[] slots,int index) {
                return liveView(inv,slots,index,null);
        }

        private static ItemStack liveView(net.minecraft.core.player.inventory.container.ContainerInventory inv,
                                          net.minecraft.core.item.ItemStack[] slots,int index,ItemStack prior) {
                if(index<0||index>=slots.length)return null;
                var core=slots[index];
                if(core==null||core.stackSize<=0)return null;
                if(prior!=null){
                        ItemStack view=ItemStack.of(core,prior);
                        if(view==prior)return view;
                        return ItemStack.attachLiveInventory(view,()->{
                                if(slots[index]!=core)return;
                                if(core.stackSize<=0)slots[index]=null;
                                inv.setChanged();
                        });
                }
                return ItemStack.ofLiveInventory(core,()->{
                    if(slots[index]!=core)return;
                    if(core.stackSize<=0)slots[index]=null;
                    inv.setChanged();
                });
        }


        public ItemStack getCurrentItem() {
                var inv=core();
                if(inv==null)return currentItem>=0&&currentItem<9&&currentItem<mainInventory.length?mainInventory[currentItem]:null;
                var held=inv.getCurrentItem();
                if(held==null)return null;
                int slot=inv.getCurrentSlot();
                return slot>=0&&slot<inv.mainInventory.length&&inv.mainInventory[slot]==held
                        ?liveView(inv,inv.mainInventory,slot):ItemStack.of(held);
        }


        public boolean consumeInventoryItem(int legacyItemId) {
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if(inv==null){for(int i=0;i<mainInventory.length;i++){ItemStack st=mainInventory[i];if(st!=null&&st.itemID==legacyItemId){if(--st.stackSize<=0)mainInventory[i]=null;return true;}}return false;}
                net.minecraft.core.item.ItemStack[] slots = inv.mainInventory;
                for (int i = 0; i < slots.length; i++) {
                        net.minecraft.core.item.ItemStack st = slots[i];
                        if (st == null) continue;
                        if (LegacyIdMap.legacyItemId(st.getItem()) == legacyItemId) {
                                st.stackSize--;
                                if (st.stackSize <= 0) slots[i] = null;
                                return true;
                        }
                }
                return false;
        }


        public boolean addItemStackToInventory(ItemStack stack) {
                if (stack == null) return false;
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if(inv==null)return addDetached(stack);
                net.minecraft.core.item.ItemStack toAdd = stack.toCore();
                if (toAdd == null || toAdd.stackSize<=0) return false;
                net.minecraft.core.item.ItemStack[] slots = inv.mainInventory;

                if (toAdd.getMaxStackSize() > 1) {
                        for (int i = 0; i < Math.min(slots.length,com.legacybridge.LegacyE22Compat.enabledSlots(player)) && toAdd.stackSize > 0; i++) {
                                net.minecraft.core.item.ItemStack st = slots[i];
                                if (st == null || st == stack.backing || !st.canStackWith(toAdd)) continue;
                                if (st.stackSize < st.getMaxStackSize()) {
                                        int move = Math.min(st.getMaxStackSize() - st.stackSize, toAdd.stackSize);
                                        st.stackSize += move;
                                        toAdd.stackSize -= move;
                                }
                        }
                }

                for (int i = 0; i < Math.min(slots.length,com.legacybridge.LegacyE22Compat.enabledSlots(player)) && toAdd.stackSize > 0; i++) {
                        if (slots[i] == null) {
                                slots[i] = toAdd.splitStack(Math.min(toAdd.stackSize, toAdd.getMaxStackSize()));
                        }
                }
                boolean consumed = toAdd.stackSize <= 0;






                try {
                        ItemStack.legacyStackCount(stack,toAdd.stackSize);
                        inv.setChanged();
                } catch (Throwable ignored) {
                }
                return consumed;
        }




        private boolean addDetached(ItemStack source){
                if(source.stackSize<=0)return false;
                if(source.isItemDamaged()){
                        for(int i=0;i<mainInventory.length;i++)if(mainInventory[i]==null){mainInventory[i]=source.copy();ItemStack.legacyStackCount(source,0);return true;}
                        return false;
                }
                int before;
                do{
                        before=source.stackSize;
                        int slot=-1;
                        for(int i=0;i<mainInventory.length;i++){
                                ItemStack st=mainInventory[i];
                                if(st==null||st==source||st.itemID!=source.itemID||!st.isStackable()||st.stackSize>=st.getMaxStackSize()||st.stackSize>=getInventoryStackLimit()||st.getHasSubtypes()&&st.getItemDamage()!=source.getItemDamage())continue;
                                if(st.getItem()!=source.getItem())continue;
                                var a=st.toCore();var b=source.toCore();
                                if(a==null?b!=null:b==null||a.getItem()!=b.getItem()||!java.util.Objects.equals(a.getData(),b.getData()))continue;
                                slot=i;break;
                        }
                        if(slot<0)for(int i=0;i<mainInventory.length;i++)if(mainInventory[i]==null){slot=i;break;}
                        if(slot<0)break;
                        ItemStack target=mainInventory[slot];
                        if(target==null){target=source.copy();target.stackSize=0;mainInventory[slot]=target;}
                        int move=Math.min(before,Math.min(target.getMaxStackSize(),getInventoryStackLimit())-target.stackSize);
                        if(move<=0)break;
                        ItemStack.legacyStackCount(target,target.stackSize+move);ItemStack.legacyStackCount(source,before-move);
                }while(source.stackSize>0&&source.stackSize<before);


                return source.stackSize<before;
        }




        public void setItemStack(net.minecraft.src.ItemStack stack) {
                setCarried(stack);
        }






        public net.minecraft.src.ItemStack armorItemInSlot(int slot) {
                net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
                if(slot<0||slot>3)return null;
                if(inv==null)return slot<armorInventory.length?armorInventory[slot]:null;
                return liveView(inv,inv.armorInventory,3-slot);
        }


        public net.minecraft.src.ItemStack getItemStack() {
                return getCarried();
        }





    public int canHold(net.minecraft.src.ItemStack stack) {
        net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
        if (inv == null || stack == null || stack.stackSize <= 0) return 0;
        net.minecraft.core.item.ItemStack nativeStack = stack.toCore();
        if (stack.backing != null && nativeStack != null
                && stack.backing.getItem() == nativeStack.getItem()
                && stack.backing.getMetadata() == stack.itemDamage) nativeStack = stack.backing;
        if (nativeStack == null) return 0;
        int remaining = stack.stackSize;
        for (net.minecraft.core.item.ItemStack slot : inv.mainInventory) {
            if (slot == null) remaining -= Math.min(remaining, Math.max(0, nativeStack.getMaxStackSize()));
            else if (slot.canStackWith(nativeStack)) {
                remaining -= Math.min(remaining, Math.max(0, slot.getMaxStackSize() - slot.stackSize));
            }
            if (remaining == 0) break;
        }
        return stack.stackSize - remaining;
    }


    public net.minecraft.src.ItemStack getItem(int slot) {
        net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
        if (inv == null || slot < 0) return null;
        try {
            if (slot < inv.mainInventory.length) {
                return liveView(inv,inv.mainInventory,slot);
            }
        } catch (Throwable ignore) {
        }
        return null;
    }


    public net.minecraft.src.ItemStack getItemInHand() {
        return getCurrentItem();
    }


    public int getSize() {
        net.minecraft.core.player.inventory.container.ContainerInventory inv = core();
        if (inv == null) return 0;
        try {
            return inv.mainInventory.length + inv.armorInventory.length;
        } catch (Throwable t) {
            return 36;
        }
    }


    public boolean pickup(net.minecraft.src.ItemStack stack) {
        return stack != null && addItemStackToInventory(stack);
    }
}
