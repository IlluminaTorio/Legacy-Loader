package com.legacybridge.mixin;

import com.legacybridge.LegacySpawnOverlay;
import com.legacybridge.LegacyAetherSpawn;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.world.World;
import net.minecraft.core.world.config.spawning.SpawnerConfig;
import com.legacybridge.LegacyMobCaps;
import net.minecraft.core.entity.SpawnListEntry;
import net.minecraft.core.enums.MobCategory;
import net.minecraft.core.world.SpawnerMobs;
import net.minecraft.core.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

                                                                                                               
@Mixin(SpawnerMobs.class)
public abstract class LegacyNaturalSpawnMixin {
    @Redirect(method = "performSpawning", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/enums/MobCategory;getMaxCreaturesPerChunk()I"),
        remap = false, require = 1)
    private static int legacybridge$categoryBudget(MobCategory category) {
        return LegacyMobCaps.effective(category, category.getMaxCreaturesPerChunk());
    }

    @Redirect(method = "performSpawning", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/world/World;countEntities(Ljava/lang/Class;)I"), remap = false, require = 1)
    private static int legacybridge$categoryCount(World world, Class<?> base) {
        return LegacyAetherSpawn.categoryCount(world,base);
    }

    @Redirect(method = "performSpawning", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/entity/Mob;getMaxSpawnedInChunk()I"), remap = false, require = 1)
    private static int legacybridge$existingChunkCap(net.minecraft.core.entity.Mob mob) {
        return LegacyAetherSpawn.chunkBudget(mob,mob.getMaxSpawnedInChunk());
    }

    @Redirect(method = "performSpawning", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/world/biome/Biome;getSpawnableList(Lnet/minecraft/core/enums/MobCategory;)Ljava/util/List;"),
        remap = false, require = 1)
    private static List<SpawnListEntry> legacybridge$legacySpawnRules(Biome biome, MobCategory category, World world, SpawnerConfig config) {
        List<SpawnListEntry> aether = LegacyAetherSpawn.spawnList(world, category);
        if (aether != null) return aether;
        List<SpawnListEntry> moon=com.legacybridge.LegacyMoonDimension.spawnList(world,category);
        if(moon!=null)return moon;
        List<SpawnListEntry> pagamos=com.legacybridge.LegacyPagamosDimension.spawnList(world,category);
        if(pagamos!=null)return pagamos;
        return LegacySpawnOverlay.spawnList(biome, category, biome.getSpawnableList(category));
    }

    @Redirect(method = "performSpawning", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/world/World;entityJoinedWorld(Lnet/minecraft/core/entity/Entity;)Z"),
        remap = false, require = 1)
    private static boolean legacybridge$naturalEntityInsert(World world, Entity entity) {
        boolean inserted = world.entityJoinedWorld(entity);
        if (inserted) LegacyAetherSpawn.afterNativeNaturalSpawn(world, entity);
        return inserted;
    }
}
