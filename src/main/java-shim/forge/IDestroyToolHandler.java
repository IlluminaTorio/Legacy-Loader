package forge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ItemStack;

public interface IDestroyToolHandler {
    void onDestroyCurrentItem(Player player, ItemStack original);
}
