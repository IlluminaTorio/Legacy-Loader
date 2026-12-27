package forge;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;

public interface IEntityInteractHandler {
    boolean onEntityInteract(Player player, Entity entity, boolean isAttack);
}
