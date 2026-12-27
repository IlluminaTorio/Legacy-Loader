package forge;

public interface ISidedInventory extends net.minecraft.src.IInventory {
    int getStartInventorySide(int side);
    int getSizeInventorySide(int side);
}
