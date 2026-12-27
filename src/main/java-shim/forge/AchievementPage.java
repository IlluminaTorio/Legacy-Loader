package forge;

import net.minecraft.src.Achievement;
import java.util.*;

public class AchievementPage {
    private final String name;
    private final List<Achievement> achievements;
    public AchievementPage(String name, Achievement... entries) {
        this.name=name;
        achievements=new ArrayList<>(Arrays.asList(entries));
    }
    public String getName() { return name; }
    public List<Achievement> getAchievements() { return achievements; }
    public static void registerAchievementPage(AchievementPage page) { MinecraftForge.registerAchievementPage(page); }
}
