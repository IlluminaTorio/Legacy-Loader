package forge;

import net.minecraft.core.entity.player.Player;
import net.minecraft.src.ItemStack;
import net.minecraft.src.MovingObjectPosition;
import net.minecraft.src.RenderGlobal;

public interface IHighlightHandler {
    boolean onBlockHighlight(RenderGlobal renderer, Player player,
                             MovingObjectPosition target, int pass,
                             ItemStack heldItem, float partialTick);
}
