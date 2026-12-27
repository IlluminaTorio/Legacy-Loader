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



        @Override public int getBlockTextureFromSide(int side) {
            return side==0||side==1?blockIndexInTexture-1:side==3?blockIndexInTexture+1:blockIndexInTexture;
        }
        @Override public int getBlockTexture(IBlockAccess a,int x,int y,int z,int side) {
            int tex=blockIndexInTexture;
            if(side==0||side==1)return tex-1;
            int n=a.getBlockId(x,y,z-1),s=a.getBlockId(x,y,z+1),w=a.getBlockId(x-1,y,z),e=a.getBlockId(x+1,y,z);
            boolean on=a.isBlockOpaqueCube(x,y,z-1),os=a.isBlockOpaqueCube(x,y,z+1),ow=a.isBlockOpaqueCube(x-1,y,z),oe=a.isBlockOpaqueCube(x+1,y,z);
            if(n==legacyId||s==legacyId){
                if(side==2||side==3)return tex;
                int dz=n==legacyId?-1:1,half=n==legacyId?-1:0;
                if(side==4)half=-1-half;
                int front=5;
                boolean nw=a.isBlockOpaqueCube(x-1,y,z+dz),ne=a.isBlockOpaqueCube(x+1,y,z+dz);
                if((oe||ne)&&!ow&&!nw)front=4;
                return (side==front?tex+16:tex+32)+half;
            }
            if(w==legacyId||e==legacyId){
                if(side==4||side==5)return tex;
                int dx=w==legacyId?-1:1,half=w==legacyId?-1:0;
                if(side==3)half=-1-half;
                int front=3;
                boolean nn=a.isBlockOpaqueCube(x+dx,y,z-1),ns=a.isBlockOpaqueCube(x+dx,y,z+1);
                if((os||ns)&&!on&&!nn)front=2;
                return (side==front?tex+16:tex+32)+half;
            }
            int front=3;
            if(on&&!os)front=3;if(os&&!on)front=2;if(ow&&!oe)front=5;if(oe&&!ow)front=4;
            return side==front?tex+1:tex;
        }

        @Override public TileEntity createNewBlockEntity() {
            return lb$getBlockEntityShim();
        }

        @Override public TileEntity lb$getBlockEntityShim() {
            return null;
        }
    }

    public static class BuildingTile extends net.minecraft.core.block.entity.TileEntityChest implements IInventory {
        public com.legacybridge.LegacyMillenaireMaterials.Reservation lb$constructionReservation;
        public BuildingTile() { com.legacybridge.BridgeRuntime.shimTrackTileEntity(this); }
        @Override public void writeAdditionalData(com.mojang.nbt.tags.CompoundTag tag) {
            super.writeAdditionalData(tag); com.legacybridge.LegacyMillenaireMaterials.write(this,tag);
        }
        @Override public void readAdditionalData(com.mojang.nbt.tags.CompoundTag tag) {
            super.readAdditionalData(tag); com.legacybridge.LegacyMillenaireMaterials.read(this,tag);
        }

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

        public boolean lb$isStandingPanel() { return standing; }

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
