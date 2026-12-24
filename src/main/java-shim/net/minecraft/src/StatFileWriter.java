package net.minecraft.src;

                                                                                       
public class StatFileWriter {
        private net.minecraft.core.achievement.stat.StatsCounter counter() {
                var mc = net.minecraft.client.Minecraft.getMinecraft();
                return mc == null ? null : mc.statsCounter;
        }

        public boolean hasAchievementUnlocked(Achievement achievement) {
                return hasAchievementUnlocked((net.minecraft.core.achievement.Achievement) achievement);
        }

        public boolean hasAchievementUnlocked(net.minecraft.core.achievement.Achievement achievement) {
                var counter = counter();
                return achievement != null && counter != null && counter.isUnlocked(achievement);
        }

        public int writeStat(net.minecraft.core.achievement.stat.Stat stat) {
                var counter = counter();
                return stat == null || counter == null ? 0 : counter.readStat(stat);
        }
}
