package com.legacybridge.bridge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.block.Block;
public class LegacyEarlyAchievementPage {
    public final List<Achievement> achievementList = new ArrayList<>();
    public final String title, key;
    public LegacyEarlyAchievementPage(String title, String key) {this.title=title;this.key=key;}
    public Block<?> legacyBackgroundBlock(){return null;}
    public static final class Background {
        public void drawTexturedModalRect(int x,int y,int u,int v,int width,int height,int tile,float scale){throw new UnsupportedOperationException("Legacy immediate achievement backgrounds require native tile adaptation");}
    }
}
