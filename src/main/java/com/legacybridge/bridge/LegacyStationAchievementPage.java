package com.legacybridge.bridge;

import java.util.List;
import net.minecraft.core.achievement.Achievement;
import net.minecraft.core.achievement.Achievements;

public final class LegacyStationAchievementPage {
    private LegacyStationAchievementPage(){}
    public static Achievement[] stock(List<?> live) {
        Achievement[] values={Achievements.OPEN_INVENTORY,Achievements.MINE_WOOD,Achievements.BUILD_WORKBENCH,
            Achievements.BUILD_PICKAXE,Achievements.BUILD_FURNACE,Achievements.ACQUIRE_IRON,Achievements.BUILD_HOE,
            Achievements.MAKE_BREAD,Achievements.BAKE_CAKE,Achievements.BUILD_BETTER_PICKAXE,Achievements.COOK_FISH,
            Achievements.ON_A_RAIL,Achievements.BUILD_SWORD,Achievements.KILL_ENEMY,Achievements.KILL_COW,Achievements.FLY_PIG};
        for (Achievement value:values) if(value==null||live.stream().noneMatch(entry->entry==value))
            throw new IllegalStateException("Missing actual native source-compatible stock achievement");
        return values;
    }
}
