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




    private static final Map<Class<?>,Integer> BETA_PASSIVE_ANCHORS=Map.of(
            net.minecraft.core.entity.animal.MobSheep.class,12,
            net.minecraft.core.entity.animal.MobPig.class,10,
            net.minecraft.core.entity.animal.MobChicken.class,10,
            net.minecraft.core.entity.animal.MobCow.class,8);
    private record Scale(int nativeFactor,int legacyFactor){}
    private static final Scale UNIT_SCALE=new Scale(1,1);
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
        if (cached != null && cached.matches(vanilla)) return cached.result;
        Scale scale=passiveScale(biome,category,vanilla,table);
        List<SpawnListEntry> out = null;
        for (Rule rule : table) {
            if (!rule.matches(biome)) continue;
            if (rule.weight > 0 && !EntityDispatcher.getInstance().classToEntryMap.containsKey(rule.type)) continue;
            if (out == null) {
                out = new ArrayList<SpawnListEntry>(vanilla.size());
                for(SpawnListEntry entry:vanilla)out.add(scale.nativeFactor==1?entry:
                        new SpawnListEntry(entry.entityClass,entry.spawnFrequency*scale.nativeFactor));
            }
            int first = -1;
            for (int i = 0; i < out.size(); i++) {
                if (out.get(i).entityClass != rule.type) continue;
                if (first < 0 && rule.weight > 0) {
                    first = i;
                    out.set(i, new SpawnListEntry(rule.type, rule.weight*scale.legacyFactor));
                } else {
                    out.remove(i--);
                }
            }
            if (first < 0 && rule.weight > 0) out.add(new SpawnListEntry(rule.type, rule.weight*scale.legacyFactor));
        }


        if (out == null) return vanilla;
        if (byCategory == null) {
            byCategory = new EnumMap<MobCategory, Cache>(MobCategory.class);
            CACHE.put(biome, byCategory);
        }
        List<SpawnListEntry> result = Collections.unmodifiableList(out);
        byCategory.put(category, new Cache(vanilla, result));
        return result;
    }





    private static Scale passiveScale(Biome biome,MobCategory category,List<SpawnListEntry> vanilla,List<Rule> table){
        if(category!=MobCategory.CREATURE)return UNIT_SCALE;
        String key=biome.getRegistryKey();
        if(key==null||!key.startsWith("minecraft:overworld.")||"minecraft:overworld.hell".equals(key))return UNIT_SCALE;
        boolean hasAddition=false;
        long legacySum=0;
        for(Rule rule:table)if(rule.weight>0&&rule.matches(biome)&&EntityDispatcher.getInstance().classToEntryMap.containsKey(rule.type)){
            hasAddition=true;legacySum+=rule.weight;
        }
        if(!hasAddition)return UNIT_SCALE;
        long nativeSum=0,reference=0,nativeTotal=0;
        Set<Class<?>> seen=Collections.newSetFromMap(new IdentityHashMap<Class<?>,Boolean>());
        for(SpawnListEntry entry:vanilla){
            if(entry.spawnFrequency<=0)return UNIT_SCALE;
            nativeTotal+=entry.spawnFrequency;
            Integer beta=BETA_PASSIVE_ANCHORS.get(entry.entityClass);
            if(beta!=null){nativeSum+=entry.spawnFrequency;if(seen.add(entry.entityClass))reference+=beta;}
        }
        if(nativeSum<=0||reference<=0||nativeSum==reference)return UNIT_SCALE;
        long gcd=gcd(nativeSum,reference);long n=reference/gcd,l=nativeSum/gcd;


        if(n>Integer.MAX_VALUE||l>Integer.MAX_VALUE||nativeTotal>Integer.MAX_VALUE/n||legacySum>Integer.MAX_VALUE/l
                ||nativeTotal*n+legacySum*l>Integer.MAX_VALUE)return UNIT_SCALE;
        return new Scale((int)n,(int)l);
    }
    private static long gcd(long a,long b){while(b!=0){long r=a%b;a=b;b=r;}return a;}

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
        final SpawnListEntry[] input;
        final Class<?>[] classes;
        final int[] weights;
        final List<SpawnListEntry> result;
        Cache(List<SpawnListEntry> list, List<SpawnListEntry> result) {
            input = list.toArray(new SpawnListEntry[0]);
            classes = new Class<?>[input.length];
            weights = new int[input.length];
            for(int i=0;i<input.length;i++) {
                classes[i]=input[i].entityClass;
                weights[i]=input[i].spawnFrequency;
            }
            this.result=result;
        }
        private boolean matchesEntry(int i,SpawnListEntry e) {
            return input[i]==e&&classes[i]==e.entityClass&&weights[i]==e.spawnFrequency;
        }
        boolean matches(List<SpawnListEntry> list) {
            if(list.size()!=input.length)return false;
            if(list instanceof java.util.RandomAccess) {
                for(int i=0;i<input.length;i++)if(!matchesEntry(i,list.get(i)))return false;
            } else {
                int i=0;
                for(SpawnListEntry e:list)if(!matchesEntry(i++,e))return false;
            }
            return true;
        }
    }
}
