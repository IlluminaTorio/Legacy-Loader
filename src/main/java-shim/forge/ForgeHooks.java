package forge;

import com.legacybridge.LegacyCompat;
import com.legacybridge.bridge.LegacyEngineBridge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.player.inventory.container.Container;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;

public final class ForgeHooks {
    private static final List<ICraftingHandler> CRAFTING = new ArrayList<>();
    private static final List<IDestroyToolHandler> BROKEN = new ArrayList<>();

    private ForgeHooks() {}

    static void registerCraftingHandler(ICraftingHandler callback) {
        if (callback != null) CRAFTING.add(callback);
    }

    static void registerDestroyToolHandler(IDestroyToolHandler callback) {
        if (callback != null) BROKEN.add(callback);
    }

    static void registerHoeHandler(IHoeHandler callback){com.legacybridge.FutureForgeHoe.register(callback);}
    public static boolean hasHoeHandlers(){return com.legacybridge.FutureForgeHoe.hasHandlers();}
    public static boolean onUseHoe(ItemStack hoe,Player player,net.minecraft.core.world.World world,int x,int y,int z){
        return com.legacybridge.FutureForgeHoe.use(hoe,player,world,x,y,z);
    }
    public static boolean onUseNativeHoe(ItemStack hoe,Player player,net.minecraft.core.world.World world,int x,int y,int z){
        if(!hasHoeHandlers()||player==null||world==null||!player.getGamemode().canInteract()||
            !world.canMineBlock(player,new net.minecraft.core.world.pos.TilePos(x,y,z))||LegacyEngineBridge.spIsRemote(world))return false;
        return onUseHoe(hoe,player,world,x,y,z);
    }

    public static boolean onUseNativeItemFirst(Player player, net.minecraft.core.world.World world,
                                               net.minecraft.core.item.ItemStack core, int x, int y, int z,
                                               net.minecraft.core.util.helper.Side side) {
        if (core == null || !(core.getItem() instanceof IUseItemFirst)
                || LegacyEngineBridge.spIsRemote(world)) return false;
        ItemStack legacy = LegacyCompat.stackOf(core);
        boolean used = ((IUseItemFirst)core.getItem()).onItemUseFirst(legacy, player, world, x, y, z, side.id);
        LegacyCompat.syncBack(legacy);
        return used;
    }

    public static boolean hasCraftingHandlers(Player player) {
        return !CRAFTING.isEmpty() && player != null && !LegacyEngineBridge.spIsRemote(player.world);
    }

    public static void onTakeNativeCraft(Player player, net.minecraft.core.item.ItemStack stack, Container grid) {
        if (!hasCraftingHandlers(player)) return;
        CraftingView view = new CraftingView(grid);
        ItemStack result = LegacyCompat.stackOf(stack);
        onTakenFromCrafting(player, result, view);
        view.flush();
        LegacyCompat.syncBack(result);
    }

    public static int getItemBurnTime(ItemStack stack){return com.legacybridge.FutureForgeFuel.burn(stack);}
    public static boolean onEntityInteract(net.minecraft.core.entity.player.Player p,net.minecraft.core.entity.Entity e,boolean attack){return com.legacybridge.FutureForgeInteractions.allow(p,e,attack);}
    public static void onTakenFromCrafting(Player player, ItemStack result, IInventory grid) {
        for (ICraftingHandler callback : CRAFTING) callback.onTakenFromCrafting(player, result, grid);
    }

    public static void onBreakNativeHeld(Player player, net.minecraft.core.item.ItemStack stack) {
        if (BROKEN.isEmpty() || stack == null || LegacyEngineBridge.spIsRemote(player.world)) return;
        onDestroyCurrentItem(player, LegacyCompat.stackOf(stack));
    }

    public static void onDestroyCurrentItem(Player player, ItemStack original) {
        for (IDestroyToolHandler callback : BROKEN) callback.onDestroyCurrentItem(player, original);
    }

    private static final class CraftingView implements IInventory {
        private final Container core;
        private final net.minecraft.core.item.ItemStack[] originals;
        private final ItemStack[] views;

        CraftingView(Container grid) {
            core = grid;
            originals = new net.minecraft.core.item.ItemStack[grid.getContainerSize()];
            views = new ItemStack[originals.length];
        }

        void flush() {
            for (int i = 0; i < views.length; i++) {
                if (views[i] != null && originals[i] == core.getItem(i)) LegacyCompat.syncBack(views[i]);
            }
        }

        @Override public int getSizeInventory() { return originals.length; }

        @Override public ItemStack getStackInSlot(int i) {
            net.minecraft.core.item.ItemStack stack = core.getItem(i);
            if (stack != originals[i]) {
                originals[i] = stack;
                views[i] = LegacyCompat.stackOf(stack);
            }
            return views[i];
        }

        @Override public ItemStack decrStackSize(int i, int amount) {
            if (views[i] != null && originals[i] == core.getItem(i)) LegacyCompat.syncBack(views[i]);
            ItemStack removed = LegacyCompat.stackOf(core.removeItem(i, amount));
            originals[i] = null;
            views[i] = null;
            return removed;
        }

        @Override public void setInventorySlotContents(int i, ItemStack stack) {
            core.setItem(i, stack == null ? null : stack.toCore());
            originals[i] = null;
            views[i] = null;
        }

        @Override public String getInvName() { return core.getNameTranslationKey(); }
        @Override public int getInventoryStackLimit() { return core.getMaxStackSize(); }
        @Override public void onInventoryChanged() { flush(); core.setChanged(); }
        @Override public boolean isUseableByPlayer(Player player) { return core.stillValid(player); }
        @Override public boolean canInteractWith(Player player) { return core.stillValid(player); }
    }

    public static boolean isToolEffective(ItemStack stack,net.minecraft.src.Block block,int data) {
        if(stack==null || block==null || stack.getItem()==null)return false;
        var item=stack.getItem();
        return item.canHarvestBlock(block) || item.getStrVsBlock(stack,block)>1F;
    }
}
