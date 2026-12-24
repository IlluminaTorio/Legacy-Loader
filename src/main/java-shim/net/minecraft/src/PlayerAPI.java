package net.minecraft.src;

import java.util.List;
import com.legacybridge.LegacyPlayerBases;
import net.minecraft.core.entity.player.Player;

                                                                             
                                                                                    
public final class PlayerAPI {
    private PlayerAPI(){}
    public static void RegisterPlayerBase(Class<?> baseClass){LegacyPlayerBases.register(baseClass);}
    public static Object getPlayerBase(Player player,Class<?> baseClass){return LegacyPlayerBases.get(player,baseClass);}
    public static List<Object> playerBases(Player player){return LegacyPlayerBases.bases(player);}
}
