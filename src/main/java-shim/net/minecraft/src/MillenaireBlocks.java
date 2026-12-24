package net.minecraft.src;

import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.world.World;
import org.joml.primitives.AABBd;

                                                                                         
public final class MillenaireBlocks {
    private MillenaireBlocks() {}

    public static class Building extends BlockContainer {
        public Building(int id) {
            super(id, 26, Material.wood);
        }

        @Override public TileEntity createNewBlockEntity() {
            return lb$getBlockEntityShim();
        }

        @Override public TileEntity lb$getBlockEntityShim() {
            return null;                                                           
        }
    }

    public static class BuildingTile extends net.minecraft.core.block.entity.TileEntityChest implements IInventory {
        public BuildingTile() { com.legacybridge.BridgeRuntime.shimTrackTileEntity(this); }
        @Override public int getSizeInventory() { return getContainerSize(); }
        @Override public ItemStack getStackInSlot(int slot) { return ItemStack.of(getItem(slot)); }
        @Override public ItemStack decrStackSize(int slot,int amount) { return ItemStack.of(removeItem(slot,amount)); }
        @Override public void setInventorySlotContents(int slot,ItemStack stack) { setItem(slot,stack==null?null:stack.toCore()); }
        @Override public String getInvName() { return "Chest"; }
        @Override public int getInventoryStackLimit() { return getMaxStackSize(); }
        @Override public void onInventoryChanged() { setChanged(); }
        @Override public boolean canInteractWith(net.minecraft.core.entity.player.Player player) { return stillValid(player); }
        @Override public boolean isUseableByPlayer(net.minecraft.core.entity.player.Player player) { return canInteractWith(player); }
    }

    public static java.io.File saveDirectory(net.minecraft.core.world.save.LevelStorage storage) {
        if (!(storage instanceof net.minecraft.core.world.save.LevelStorageBase)) {
            throw new IllegalStateException("Millenaire needs persistent BTA level storage");
        }
        try {
            java.lang.reflect.Method method=net.minecraft.core.world.save.LevelStorageBase.class.getDeclaredMethod("getSaveDirectory");
            method.setAccessible(true);
            return (java.io.File)method.invoke(storage);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot locate the active Millenaire world directory",e);
        }
    }

    public static int chestSize(net.minecraft.core.block.entity.TileEntityChest chest) {
        return chest.getContainerSize();
    }

    public static ItemStack chestStack(net.minecraft.core.block.entity.TileEntityChest chest,int slot) {
        return ItemStack.of(chest.getItem(slot));
    }

    public static class PanelTile extends net.minecraft.core.block.entity.TileEntitySign {
        public PanelTile() { com.legacybridge.BridgeRuntime.shimTrackTileEntity(this); }
    }

    public static class Panel extends BlockContainer {
        private final Class<? extends TileEntity> panelType;
        private final boolean standing;

        public Panel(int id, Class<?> tileType, boolean standing) {
            super(id, 4, Material.wood);
            this.standing = standing;
            this.panelType = tileType.asSubclass(TileEntity.class);
            setBlockBounds(.25F,0F,.25F,.75F,1F,.75F);
        }

        @Override public TileEntity getBlockEntity(int metadata) {
            try {
                return panelType.getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Could not construct Millenaire panel tile", e);
            }
        }

        @Override public org.joml.primitives.AABBdc getCollisionAABB(
                net.minecraft.core.world.WorldSource level,net.minecraft.core.world.pos.TilePosc pos) { return null; }

        @Override public void getCollisionAABBs(World level,net.minecraft.core.world.pos.TilePosc pos,
                org.joml.primitives.AABBdc query,java.util.List<org.joml.primitives.AABBdc> out) {}

        @Override public AABBd getCollisionBoundingBoxFromPool(World world,int x,int y,int z) { return null; }
        @Override public boolean isOpaqueCube() { return false; }
        @Override public boolean renderAsNormalBlock() { return false; }
        @Override public int getRenderType() { return -1; }
        @Override public int idDropped(int metadata, java.util.Random random) { return 0; }

        @Override public void setBlockBoundsBasedOnState(IBlockAccess level,int x,int y,int z) {
            if (standing) {
                setBlockBounds(.25F,0F,.25F,.75F,1F,.75F);
                return;
            }
            float thickness = .125F;
            float bottom = .28125F, top = .78125F;
            switch (level.getBlockMetadata(x,y,z)) {
                case 2: setBlockBounds(0F,bottom,1F-thickness,1F,top,1F); break;
                case 3: setBlockBounds(0F,bottom,0F,1F,top,thickness); break;
                case 4: setBlockBounds(1F-thickness,bottom,0F,1F,top,1F); break;
                case 5: setBlockBounds(0F,bottom,0F,thickness,top,1F); break;
                default: setBlockBounds(.25F,0F,.25F,.75F,1F,.75F); break;
            }
        }
    }
}
