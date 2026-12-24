  
                             
   
package com.legacybridge.bridge;

import com.legacybridge.LegacyEntityRegistry;
import com.legacybridge.Logger;
import com.legacybridge.bridge.LegacyEngineBridge;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.InventorySorter;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.server.entity.player.PlayerServer;
import net.minecraft.src.IInventory;
import net.minecraft.src.Item;

public final class TrainFreightMenu {
    private TrainFreightMenu() {
    }

    public static boolean open(Entity entity, Player player) {
        if (!(player instanceof PlayerServer) || !canReach(entity, player)) return false;
        PlayerServer server = (PlayerServer) player;
        if (server.playerNetServerHandler == null) return false;
        try {
            Class<?> type = entity.getClass();
            int minecartType = type.getField("minecartType").getInt(entity);
            if (!((Boolean)type.getMethod("isFreightCart", Integer.TYPE).invoke(null, minecartType))) return false;
            net.minecraft.src.ItemStack held = LegacyEngineBridge.getInventoryPlayer(player).getCurrentItem();
            if (held != null && held.itemID == Item.stick.shiftedIndex) return false;
            server.displayContainerScreen(new Freight(entity));
            return true;
        } catch (LinkageError | ReflectiveOperationException error) {
            Logger.warn("[train] could not open freight inventory: " + error);
            return false;
        }
    }

    private static boolean canReach(Entity entity, Player player) {
        if (player == null || player.removed || !player.isAlive() || entity == null || entity.removed || entity.world != player.world || !"EntityMinecartBis".equals(entity.getClass().getName()) || entity.world.getEntityByID(entity.id) != entity) {
            return false;
        }
        double d = entity.distanceToSqr(player);
        if (!Double.isFinite(d) || d > 64.0) {
            return false;
        }
        for (LegacyEntityRegistry.EntityEntry entityEntry : LegacyEntityRegistry.entities()) {
            if (!entityEntry.registered || entityEntry.entityClass != entity.getClass() || !"train".equals(entityEntry.modId)) continue;
            return true;
        }
        return false;
    }

    private static final class Freight
    implements Container {
        private final Entity train;
        private final IInventory inventory;
        private final int size;

        Freight(Entity entity) throws ReflectiveOperationException {
            this.train = entity;
            if (!(entity instanceof IInventory)) {
                throw new ReflectiveOperationException("No freight inventory");
            }
            this.inventory = (IInventory)((Object)entity);
            this.size = this.inventory.getSizeInventory();
            if (this.size <= 0 || this.size > 54 || this.size % 9 != 0) {
                throw new ReflectiveOperationException("Unsupported freight layout");
            }
        }

        @Override
        public int getContainerSize() {
            return this.size;
        }

        private ItemStack live(net.minecraft.src.ItemStack itemStack) {
            if (itemStack == null) {
                return null;
            }
            if (itemStack.backing == null) {
                itemStack.backing = itemStack.toCore();
            }
            return itemStack.backing;
        }

        @Override
        public ItemStack getItem(int n) {
            return n >= 0 && n < this.size ? this.live(this.inventory.getStackInSlot(n)) : null;
        }

        @Override
        public ItemStack removeItem(int n, int n2) {
            if (n < 0 || n >= this.size || n2 <= 0) {
                return null;
            }
            this.mirror(n);
            net.minecraft.src.ItemStack itemStack = this.inventory.decrStackSize(n, n2);
            net.minecraft.src.ItemStack itemStack2 = this.inventory.getStackInSlot(n);
            if (itemStack2 != null) {
                itemStack2.syncToBacking();
            }
            return this.live(itemStack);
        }

        @Override
        public void setItem(int n, ItemStack itemStack) {
            if (n < 0 || n >= this.size) {
                return;
            }
            net.minecraft.src.ItemStack itemStack2 = net.minecraft.src.ItemStack.of(itemStack);
            this.inventory.setInventorySlotContents(n, itemStack2);
            if (itemStack2 != null) {
                itemStack2.syncToBacking();
            }
        }

        @Override
        public String getNameTranslationKey() {
            return this.inventory.getInvName();
        }

        @Override
        public int getMaxStackSize() {
            return this.inventory.getInventoryStackLimit();
        }

        private void mirror(int n) {
            net.minecraft.src.ItemStack itemStack = this.inventory.getStackInSlot(n);
            if (itemStack == null || itemStack.backing == null) {
                return;
            }
            if (itemStack.backing.stackSize <= 0) {
                this.inventory.setInventorySlotContents(n, null);
            } else {
                itemStack.stackSize = itemStack.backing.stackSize;
                itemStack.itemDamage = itemStack.backing.getMetadata();
            }
        }

        @Override
        public void setChanged() {
            int n = 0;
            while (n < this.size) {
                this.mirror(n);
                ++n;
            }
            this.inventory.onInventoryChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return TrainFreightMenu.canReach(this.train, player);
        }

        @Override
        public void sort() {
            ItemStack[] itemStackArray = new ItemStack[this.size];
            int n = 0;
            while (n < this.size) {
                itemStackArray[n] = this.getItem(n);
                ++n;
            }
            InventorySorter.sortInventory(itemStackArray, new IntOpenHashSet(), 0, this.size - 1);
            n = 0;
            while (n < this.size) {
                this.setItem(n, itemStackArray[n]);
                ++n;
            }
            this.setChanged();
        }
    }
}

