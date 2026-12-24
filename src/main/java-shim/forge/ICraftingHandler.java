package forge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;

public interface ICraftingHandler {
    void onTakenFromCrafting(Player player, ItemStack result, IInventory craftingGrid);
}
