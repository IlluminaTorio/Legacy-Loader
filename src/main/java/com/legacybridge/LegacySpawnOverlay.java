package com.legacybridge;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.SpawnListEntry;
import net.minecraft.core.enums.MobCategory;
import net.minecraft.core.world.World;
import net.minecraft.core.world.biome.Biome;
import net.minecraft.src.BiomeGenBase;
import net.minecraft.src.EnumCreatureType;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

                                                                                 
public final class LegacySpawnOverlay {
    private static final Map<MobCategory, List<Rule>> RULES = new EnumMap<MobCategory, List<Rule>>(MobCategory.class);
    private static final Map<Biome, Map<MobCategory, Cache>> CACHE = new WeakHashMap<Biome, Map<MobCategory, Cache>>();
    private LegacySpawnOverlay() {}

    public static void add(Class<?> rawType, int weight, Object category, Object biomes) {
        if (weight <= 0 || rawType == null || Modifier.isAbstract(rawType.getModifiers())) return;
        MobCategory nativeCategory = category(category);
        if (nativeCategory == null || !Mob.class.isAssignableFrom(rawType)
                || (!nativeCategory.getBaseClass().isAssignableFrom(rawType)
                    && !LegacyJapaneseCompat.originalCreatureSpawn(rawType,weight,nativeCategory,biomes)
                    && !LegacyLightModCompat.originalCreatureSpawn(rawType,weight,nativeCategory,biomes))) {
            Logger.debug("Legacy AddSpawn skipped (incompatible category or class): " + rawType.getName());
            return;
        }
                                                                                                  
                                                                                     
        if (!rawType.getName().startsWith("net.minecraft.core.")) {
            try { rawType.getDeclaredConstructor(World.class); }
            catch (NoSuchMethodException absent) {
                Logger.debug("Legacy AddSpawn skipped (no World constructor): " + rawType.getName());
                return;
            }
        }
        record(rawType.asSubclass(Entity.class), weight, nativeCategory, biomes);
    }

    public static void remove(Class<?> rawType, Object category, Object biomes) {
        MobCategory nativeCategory = category(category);
        if (nativeCategory != null && rawType != null && Entity.class.isAssignableFrom(rawType))
            record(rawType.asSubclass(Entity.class), 0, nativeCategory, biomes);
    }

    static MobCategory category(Object value) {
        if (value instanceof MobCategory) return (MobCategory) value;
        if (!(value instanceof EnumCreatureType)) return null;
        switch (((EnumCreatureType) value).creatureTypeName()) {
            case "monster": return MobCategory.MONSTER;
            case "creature": return MobCategory.CREATURE;
            case "water":
            case "waterCreature": return MobCategory.WATER_CREATURE;
            case "ambient": return MobCategory.AMBIENT;
            default: return null;
        }
    }

    private static synchronized void record(Class<? extends Entity> type, int weight, MobCategory category, Object biomes) {
        Set<Object> scope = null;
        if (biomes != null) {
            scope = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
            Iterable<?> values;
            if (biomes instanceof Collection<?>) values = (Collection<?>) biomes;
            else if (biomes instanceof Object[]) values = java.util.Arrays.asList((Object[]) biomes);
            else values = Collections.singletonList(biomes);
            for (Object biome : values) {
                if (biome instanceof Biome) scope.add(biome);
                else if (biome instanceof BiomeGenBase) {
                    scope.add(biome);
                    Object direct = ((BiomeGenBase) biome).btaBiome;
                    if (direct instanceof Biome) scope.add(direct);
                }
            }
            if (scope.isEmpty()) return;
        }
        List<Rule> table = RULES.get(category);
        if (table == null) {
            table = new ArrayList<Rule>();
            RULES.put(category, table);
        }
                                                                                              
        final Set<Object> identityScope = scope;
        table.removeIf(r -> r.type == type && (r.scope == null ? identityScope == null : r.scope.equals(identityScope)));
        table.add(new Rule(type, weight, identityScope));
        CACHE.clear();
        Logger.debug("Legacy spawn rule " + (weight == 0 ? "-" : "+") + type.getName() + " " + category
                + " " + (scope == null ? "default overworld" : scope.size() + " scope keys")
                + (weight == 0 ? "" : " weight=" + weight));
    }

                                                                                                        
    public static synchronized List<SpawnListEntry> spawnList(Biome biome, MobCategory category, List<SpawnListEntry> vanilla) {
        List<Rule> table = RULES.get(category);
        if (table == null || vanilla == null || biome == null) return vanilla;
        Map<MobCategory, Cache> byCategory = CACHE.get(biome);
        Cache cached = byCategory == null ? null : byCategory.get(category);
        if (cached != null && cached.input.equals(vanilla)) return cached.result;
        List<SpawnListEntry> out = null;
        for (Rule rule : table) {
            if (!rule.matches(biome)) continue;
            if (rule.weight > 0 && !EntityDispatcher.getInstance().classToEntryMap.containsKey(rule.type)) continue;
            if (out == null) out = new ArrayList<SpawnListEntry>(vanilla);
            int first = -1;
            for (int i = 0; i < out.size(); i++) {
                if (out.get(i).entityClass != rule.type) continue;
                if (first < 0 && rule.weight > 0) {
                    first = i;
                    out.set(i, new SpawnListEntry(rule.type, rule.weight));
                } else {
                    out.remove(i--);
                }
            }
            if (first < 0 && rule.weight > 0) out.add(new SpawnListEntry(rule.type, rule.weight));
        }
                                                                                            
                                                                                                  
        if (out == null) return vanilla;
        if (byCategory == null) {
            byCategory = new EnumMap<MobCategory, Cache>(MobCategory.class);
            CACHE.put(biome, byCategory);
        }
        List<SpawnListEntry> result = Collections.unmodifiableList(out);
        byCategory.put(category, new Cache(new ArrayList<SpawnListEntry>(vanilla), result));
        return result;
    }

    public static synchronized void invalidateFactories() { CACHE.clear(); }

    private static final class Rule {
        final Class<? extends Entity> type;
        final int weight;
        final Set<Object> scope;
        Rule(Class<? extends Entity> type, int weight, Set<Object> scope) {
            this.type = type; this.weight = weight; this.scope = scope;
        }
        boolean matches(Biome biome) {
            if (scope != null) return scope.contains(biome) || scope.contains(LegacyBiomeResolver.shimFor(biome));
            String key = biome.getRegistryKey();
                                                                                                   
            return key != null && key.startsWith("minecraft:overworld.") && !"minecraft:overworld.hell".equals(key);
        }
    }

    private static final class Cache {
        final List<SpawnListEntry> input;
        final List<SpawnListEntry> result;
        Cache(List<SpawnListEntry> input, List<SpawnListEntry> result) {
            this.input = input;
            this.result = result;
        }
    }
}
