package forge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.core.world.World;
import net.minecraft.src.ItemStack;

public interface IUseItemFirst {
    boolean onItemUseFirst(ItemStack item, Player player, World world, int x, int y, int z, int side);
}
