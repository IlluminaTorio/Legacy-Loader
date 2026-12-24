package forge;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
                                                               
public interface IPlayerDefense {
    int onPlayerAttacked(Player player, Entity attacker, int amount);
}
